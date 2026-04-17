import _ from "lodash";
import { Card, Form, Input, Layout, Spin, Button, message, Modal, Checkbox, Radio, Select } from '@convertlab/c-design';
import React from 'react';
import BannerService from './services/banner';
import "./CustomProperty.less";

class CustomProperty extends React.Component {
    state = {};
    oldData;    // 初始值，用来在保存时比较有哪些属性删除了
    componentDidMount() {
        BannerService.getCustomProperty(this.props.params.id)
            .then((data = []) => {
                this.setState({ data });
                this.oldData = data.slice();
            });
    }
    async cancel() {
        history.back();
    }
    async save() {
        var { data } = this.state;
        for (var property of data) {
            if (!property.label) { message.error("名称不能为空"); return; }
            if (!property.option.length) { message.error("选项不能为空"); return; }
        }
        var deleted = _.differenceBy(this.oldData, data, p => p.id);
        if (deleted.length) {
            var usage = await BannerService.checkCustomPropertyUsage(deleted.map(p => p.id));
            var used = Object.keys(usage).filter(id => usage[id]);
            if (used.length)
                Modal.confirm({
                    content: `以下属性：${used.map(id => deleted.find(p => p.id == id).label).join(',')}已经被使用，删除该属性会清空当前的属性值，确定要删除吗？`,
                    onOk: async () => {
                        await BannerService.setCustomProperty(this.props.params.id, data);
                        message.success("保存成功");
                        history.back();
                    }
                });
            else
                await BannerService.setCustomProperty(this.props.params.id, data)
                    .then(() => {
                        message.success("保存成功");
                        history.back();
                    });
        } else
            await BannerService.setCustomProperty(this.props.params.id, data)
                .then(() => {
                    message.success("保存成功");
                    history.back();
                });
    }
    render() {
        var { data } = this.state;
        return <Layout.Content>
            {data ? <Card title="附加信息管理" type="actions-center"
                actions={[
                    <Button onClick={this.cancel.bind(this)}>取消</Button>,
                    <Button primary onClick={() => { this.save(); }}>保存</Button>
                ]}
            >
                <p>配置后key和value将作为常用选项显示在界面上，方便每次操作，修改需要在此处进行。点击保存后修改生效。</p>
                {
                    data.map((property, i) => <Form className="meta-form" layout="horizontal">
                        <Form.Item label="" required>
                            <Checkbox checked={property.enabled}
                                onChange={e => { property.enabled = e.target.checked; this.setState(this.state); }}
                            >启用</Checkbox>
                        </Form.Item>
                        <Form.Item label="Key" required>
                            <Input value={property.label}
                                onChange={e => { property.label = e.target.value; this.setState(this.state); }}
                            />
                        </Form.Item>
                        <Form.Item label="Value" required className="meta-form-item-value cl-form-item-first-line-input">
                            <Select>{
                                property.option.map(
                                    (option, i) => <Select.Option key={i} value={i}>{option}</Select.Option>
                                )
                            }</Select>
                            <Button type="link" onClick={() => {
                                this.setState({
                                    option: property.option.join('\n'),
                                    property: property
                                });
                            }}>设置Value</Button>
                        </Form.Item>
                        <Form.Item label="" required>
                            <Radio.Group value={property.required ? 'required' : 'optional'}
                                onChange={e => {
                                    property.required = e.target.value == 'required'; this.setState(this.state);
                                }}
                            >
                                <Radio value="optional">选填</Radio>
                                <Radio value="required">必填</Radio>
                            </Radio.Group>
                        </Form.Item>
                        <Form.Item label="" required className="cl-form-item-first-line-input">
                            <Button type="link" danger onClick={() => {
                                data.splice(i, 1);
                                this.setState(this.state);
                             }}>删除</Button>
                        </Form.Item>
                    </Form>)
                }
                <Button block type="dashed" icon="plus-circle"
                    onClick={() => {
                        data.push({ id: new Date().valueOf(), enabled: true, required: false, option: [] });
                        this.setState(this.state);
                    }}
                >添加</Button>
                {this.state.option != undefined && <OptionModal option={this.state.option}
                    onOk={option => {
                        this.state.property.option = option ? option.split('\n') : [];
                        this.setState({ option: undefined });
                    }}
                    onCancel={() => { this.setState({ option: undefined }); }}
                />}
            </Card> : <Spin />}
        </Layout.Content>;
    }
}

class OptionModal extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            option: props.option
        };
    }
    render() {
        var { option } = this.state;
        return <Modal visible className="option-modal" title="编辑选项"
            onOk={() => {
                this.props.onOk(this.state.option);
            }}
            onCancel={this.props.onCancel}
        >
            <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
                <Form.Item label="选项" required help="换行输入多个值">
                    <Input.TextArea value={option} rows={4}
                        onChange={e => {
                            this.setState({ option: e.target.value });
                        }}
                    />
                </Form.Item>
            </Form>
        </Modal>;
    }
}

export default CustomProperty;
