/**
 * Created by huhaikui on 28/04/2021.
 * 新建/编辑弹窗组件
 */
import {
    Card, Form, Input, Row, Col, Button, message, Modal, Checkbox,
    Select, Radio, DatePicker, Upload, Switch, Divider, Popconfirm
} from '@convertlab/c-design';
var MarketService = require('@convertlab/ui-common').service.market.index;

import BannerService from './services/banner';
import React from 'react';
import { UPLOAD_IMG_MAX_SIZE } from './constants/index';
import DictionaryEditor from './DictionaryEditor';
import GroupSelector from './GroupSelector';
import Preview from './Preview';
import KeyValue from './Keyvalue';
import { getJsonFromArr } from './util';
import './ResourceModal.less';
let id = 0;
const buttonDirections = {
    vertical: ['上', '下'],
    horizontal: ['左', '右']
}
class ResourceModal extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            resource: { ...props.resource },
            loadingCampaign: false,
            campaignList: [],
            showInsertVarModal: true,
            hasExtra: false
        };
        var resource = this.state.resource;
        // if (!resource.linkType) resource.linkType = 'web';
        // if (!resource.buttonLinkType) resource.buttonLinkType = 'web';
        // if (!resource.applicationLinkType) resource.applicationLinkType = 'web';
        if (!resource.lists) {
            resource.lists = { type: 'all-customer' }
        }
        // resource.fileType = 1;  // 目前只能上传图片
    }
    componentDidMount() {
        BannerService.getUploadPath()
            .then(({ url }) => {
                this.setState({ uploadPath: url });
            });
        BannerService.getCustomProperty(this.props.model.channelId).then(customProperty => {
            this.fixResource(this.state.resource, customProperty);
            customProperty?.filter(property => property.enabled && property.required).forEach(
                property => {
                    var customProperty = this.state.resource.customProperty ? JSON.parse(this.state.resource.customProperty) : {};
                    if (!customProperty[property.id]) {
                        customProperty[property.id] = property.option[0];
                    }
                    this.state.resource.customProperty = JSON.stringify(customProperty);
                }
            )
            this.setState({ customProperty });
        });
        this.getCampaignList();
        console.log(this.state, 'this state');
        if (this.props.model.type === 'flow') {
            if (this.state.resource.extra) {
                const extras_arr = [];
                const _extras = JSON.parse(this.state.resource.extra);
                for (let key in _extras) {
                    extras_arr.push([key, _extras[key]]);
                }
                this.state.resource.extra = extras_arr;
                this.state.hasExtra = !!this.state.resource.extra;
            } else {
                this.state.resource.extra = [['', '']];
            }
            this.setState(this.state);
        }

    }

    updateState = (key, value) => this.setState({ [key]: value });

    // 检查自定义属性的删除或选项修改造成的旧数据里的属性失效，把它们删除或修复为空值。
    fixResource(resource, customProperty) {
        var property = resource.customProperty ? JSON.parse(resource.customProperty) : {};
        for (var id in property) {
            var p = customProperty.find(p => p.id == id);
            // 属性被删除了
            if (!p)
                delete property[id];
            // 选项被删除了
            else if (!p.option.includes(property[id]))
                property[id] = null;
        }
        resource.customProperty = JSON.stringify(property);
    }

    onChangePopupType = (checkedValues) => {
        const resource = this.state.resource;
        if (!checkedValues.includes('word')) {
            resource.bannerFileTitle = null;
            resource.content = null;
        }
        if (!checkedValues.includes('image')) {
            resource.fileUrl = '';
            resource.imageScale = '';
        }
        resource.popupType = checkedValues;
        this.setState(this.state);
    }

    onChangeSubscriberType = (checkedValues) => {
        if (this.state.resource.lists.lists) {
            this.state.resource.lists.lists = [];
        }
        if (checkedValues.length === 1 && checkedValues.includes('7')) {
            this.state.resource.userOriented = false;
            this.state.resource.lists = { type: "all-customer" };
        }
        this.state.resource.subscribers = checkedValues;
        this.setState(this.state);
    }

    getFirstButtonName = () => {
        const actionLayout = this.state.resource.actionLayout;
        return actionLayout ? `${buttonDirections[actionLayout][0]}方按钮文字` : '按钮文字';
    }

    onPressEnter = (e) => {
        var et = e || window.event;
        var keycode = et.charCode || et.keyCode;
        if (keycode == 13) {
            if (window.event) {
                window.event.returnValue = false;
            } else {
                e.preventDefault(); //for firefox
            }
        }
    }

    range = (start, end) => {
        const result = [];
        for (let i = start; i < end; i++) {
            result.push(i);
        }
        return result;
    }

    disabledDate = (current) => {
        return current && current < moment().endOf('day');
    }

    disabledRangeTime = (_, type) => {
        if (type === 'start') {
            return {
                disabledHours: () => this.range(0, 60).splice(4, 20),
                disabledMinutes: () => this.range(30, 60),
                disabledSeconds: () => [55, 56],
            };
        }
        return {
            disabledHours: () => this.range(0, 60).splice(20, 4),
            disabledMinutes: () => this.range(0, 31),
            disabledSeconds: () => [55, 56],
        };
    }
    onConfirm = () => {
        const { resource } = this.state;
        const { readOnly, model } = this.props;
        if (!readOnly) {
            if (!resource.popupName) { message.error("弹窗名称不能为空"); return; }
            if (!(resource.startTime && resource.endTime)) {
                message.error("请选择弹窗有效期");
                return;
            }
            if (resource.clSource2 && /^[A-Za-z0-9]+$/.test(resource.clSource2) == false) {
                message.error('Material SourceId仅支持输入英文字母和数字');
                return;
            }

            if (model.type === 'mass-send' && !resource.subscribers?.length) { message.error("请选择显示人群"); return; }
            if (resource.subscribers?.includes('6') && !resource.lists.type) {
                message.error("请选择群组"); return;
            }
            if (resource.subscribers?.includes('6') && resource.lists.type === 'in' && resource.lists.lists?.length === 0) {
                message.error("请勾选群组"); return;
            }
            if (!resource.popupType) { message.error("请选择弹窗内容"); return; }
            if (resource.popupType.includes('word')) {
                if (!resource.bannerFileTitle) { message.error("标题不能为空"); return; }
                if (!resource.content) { message.error("内容不能为空"); return; }
            }
            if (resource.popupType.includes('image')) {
                if (!resource.fileUrl) { message.error("图片不能为空"); return; }
                if (!resource.imageScale) { message.error("请选择图片比例"); return; }
            }
            if (resource.actionLayout === undefined) { message.error("请选择按钮排布方式"); return; }
            if (!resource.actions[0].title) { message.error("按钮文字不能为空"); return; }
            if (resource.actions[0].type !== 'close' && !resource.actions[0].action) { message.error("按钮跳转链接不能为空"); return; }
            if (resource.actions[0].type === 'weblink') {
                if (!/^https?:\/\//.test(resource.actions[0].action)) {
                    message.error("Web跳转地址必须以http://或https://开头");
                    return;
                }
            }
            if (resource.actions[1] && !resource.actions[1].title) { message.error("按钮文字不能为空"); return; }
            if (resource.actions[1] && resource.actions[1].type !== 'close' && !resource.actions[1].action) { message.error("按钮跳转链接不能为空"); return; }
            if (resource.actions[1] && resource.actions[1].type === 'weblink') {
                if (!/^https?:\/\//.test(resource.actions[1].action)) {
                    message.error("Web跳转地址必须以http://或https://开头");
                    return;
                }
            }
            if (!resource.platform) { message.error("请选择手机类型"); return; }
            if (!resource.language) { message.error("请选择语言类型"); return; }
        }

        for (var property of this.state.customProperty) {
            if (!property.enabled) continue;
            var customProperty = resource.customProperty ? JSON.parse(resource.customProperty) : {};
            if (property.required && !customProperty[property.id]) {
                message.error(`请设置${property.label}`);
                return;
            };
        }
        if (model.type === 'flow' && resource.extra !== null) {
            const extraJson = getJsonFromArr(resource.extra);
            console.log(extraJson, 'json');
            const extraInfo = { extra: extraJson };
            this.props.onOk(Object.assign({}, this.state.resource, extraInfo));
        } else {
            this.props.onOk(this.state.resource);
        }
    }

    onCancel = () => {
        return;
    }

    renderRightButtons = () => {
        const { resource } = this.state;
        if (!resource.actions.some(item => {
            return item.type === 'close';
        })) {
            return [
                <Button onClick={this.props.onCancel}>取消</Button>,
                <Popconfirm
                    title="检查到您没有配置“关闭弹窗”按钮，确认保存吗？"
                    onConfirm={this.onConfirm}
                    onCancel={this.onCancel}
                    okText="Yes"
                    cancelText="No"
                >
                    <Button type="primary">
                        确定
                    </Button>
                </Popconfirm>
            ];
        }

        return [
            <Button onClick={this.props.onCancel}>取消</Button>,
            <Button type="primary" onClick={this.onConfirm}>
                确定
            </Button>
        ];
    };

    getImagehelpWords = () => {
        const { imageScale } = this.state.resource;
        switch (imageScale) {
            case '1': return '建议图片尺寸: 343px*343px';
            case '0.75': return '建议图片尺寸: 343px*257px';
            case '0.52': return '建议图片尺寸: 343px*193px';
        }
    }

    // 获取营销活动列表
    getCampaignList = async () => {
        this.setState({ loadingCampaign: true });
        try {
            // params is refer to dmhub-ui sms
            const params = {
                rows: 9999,
                folderId: -1,
                select: 'id,uuid,title',
                order: 'desc'
            };
            var res = await MarketService.getList(params);
            if (res.rows.length) {
                this.setState({ campaignList: res.rows });
            }
        } finally {
            this.setState({ loadingCampaign: false });
        }
    }

    onChangeCampaign = (value, option) => {
        const resource = this.state.resource;
        resource.clCp = value;
        this.setState(this.state);
    }

    beforeUpload = (file) => {
        const imageTypes = ['image/jpeg', 'image/png', 'image/jpg', 'image/gif'];
        const isUpperCaseName = file.name.endsWith('.JPEG') || file.name.endsWith('.JPG') || file.name.endsWith('.PNG') || file.name.endsWith('.GIF')
        if (isUpperCaseName) {
            message.error('图片后缀名须为小写字母');
            return false;
        }
        const isLtMaxSize = file.size / 1024 / 1024 < UPLOAD_IMG_MAX_SIZE;
        if (!imageTypes.includes(file.type)) {
            message.error('You can only upload jpg/png/jpeg/gif file!');
            return false;
        }
        if (!isLtMaxSize) {
            message.error(`Image must smaller than ${UPLOAD_IMG_MAX_SIZE}M!`);
            return false;
        }
        return true;
    }

    render() {
        const { resource, loadingCampaign, campaignList, hasExtra } = this.state;
        const { readOnly, model } = this.props;
        const { bannerFileTitle, content, fileUrl, actions, actionLayout, extras } = resource;

        console.log(resource, 'rrrre');
        const buttonHelpWords = actionLayout === 'horizontal' ? '建议：英文小于 12 个字符，中文小于 8 个字符' : '建议：英文小于 27 个字符，中文小于 18 个字符';
        const campaignListOptions = Array.isArray(campaignList) && campaignList.map(item => <Option key={item.uuid}>{item.title}</Option>);
        return <Modal visible width="80%" className="resource-modal" title="编辑弹窗"
            footer={this.renderRightButtons()}
            onCancel={this.props.onCancel}
        >
            <Row type="flex" gutter={[20, 20]}>
                <Col span={10} style={{ position: 'relative' }}>
                    <Card
                        style={{ display: 'flex', justifyContent: 'center' }}
                    >
                        <Preview actions={actions} bannerFileTitle={bannerFileTitle} bannerFileContent={content}
                            fileUrl={fileUrl} actionLayout={actionLayout} />
                    </Card>
                </Col>
                <Col span={14}>
                    <Form type="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
                        <Form.Item label="弹窗配置" className="resource-modal-label">
                            <Divider style={{ margin: '12px 0' }}></Divider>
                        </Form.Item>
                        <Form.Item label="弹窗名称" required>
                            <Input value={resource.popupName}
                                disabled={readOnly}
                                onChange={e => {
                                    resource.popupName = e.target.value.trim();
                                    this.setState(this.state);
                                }}
                            />
                        </Form.Item>
                        <Form.Item label="弹窗说明">
                            <Input.TextArea value={resource.popupExplain}
                                rows={3}
                                showCount
                                maxLength={200}
                                disabled={readOnly}
                                onChange={e => {
                                    resource.popupExplain = e.target.value;
                                    this.setState(this.state);
                                }}
                            />
                        </Form.Item>
                        <Form.Item label="弹窗有效期" required>
                            <DatePicker.RangePicker className="-line"
                                value={[
                                    resource.startTime ? moment(resource.startTime) : null,
                                    resource.endTime ? moment(resource.endTime) : null
                                ]}
                                onChange={dates => {
                                    [resource.startTime, resource.endTime] = dates.map(date => date.toISOString());
                                    this.setState(this.state);
                                }}
                                disabled={readOnly}
                                // disabledDate={this.disabledDate}
                                // disabledTime={this.disabledRangeTime}
                                showTime={{
                                    hideDisabledOptions: true,
                                    defaultValue: [moment('00:00:00', 'HH:mm:ss'), moment('11:59:59', 'HH:mm:ss')],
                                }}
                                format="YYYY-MM-DD HH:mm:ss"
                            />
                            {/* } */}
                        </Form.Item>
                        <Form.Item
                            label="关联营销活动"
                            className="form-item-campaign"
                            help="请准确选择对应的CMC活动名称，如果未选择，可能会对数据统计造成影响。">
                            <Select
                                placeholder=""
                                allowClear
                                disabled={readOnly}
                                loading={loadingCampaign}
                                value={resource.clCp}
                                showSearch
                                notFoundContent="Not Found"
                                filterOption={(input, option) =>
                                    option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
                                }
                                onChange={this.onChangeCampaign}
                            >
                                {campaignListOptions}
                            </Select>
                        </Form.Item>
                        <Form.Item label="Material SourceId">
                            <Input value={resource.clSource2}
                                maxLength={10}
                                disabled={readOnly}
                                placeholder="仅支持输入英文字母和数字"
                                onChange={e => {
                                    resource.clSource2 = e.target.value;
                                    this.setState(this.state);
                                }}
                            />
                        </Form.Item>
                        {
                            model.type === 'mass-send' && (
                                <Form.Item label="显示人群" required>
                                    <Checkbox.Group
                                        style={{ width: '100%' }}
                                        onChange={this.onChangeSubscriberType}
                                        value={resource.subscribers}
                                        disabled={readOnly}>
                                        <Checkbox value="7">所有访客</Checkbox>
                                        <Checkbox value="6">所有/部分注册客户</Checkbox>
                                    </Checkbox.Group>
                                    {
                                        Array.isArray(resource.subscribers) && resource.subscribers?.includes('6') && (
                                            <>
                                                <Radio.Group
                                                    value={resource.lists.type}
                                                    disabled={readOnly}
                                                    onChange={e => {
                                                        var type = e.target.value;
                                                        var lists = {
                                                            type: type
                                                        };
                                                        if (type == 'in') {
                                                            lists.lists = [];
                                                        }
                                                        resource.lists = lists;
                                                        resource.userOriented = false;
                                                        this.setState(this.state);
                                                    }}
                                                >
                                                    <Radio value="all-customer">所有注册客户</Radio>
                                                    <Radio value="in">以下群组可见</Radio>
                                                </Radio.Group>
                                                {resource.lists.type in { 'in': 0 } &&
                                                    <GroupSelector
                                                        value={resource.lists.lists.map(list => list.listId)}
                                                        isDisabled={readOnly}
                                                        onChange={(id, group) => {
                                                            resource.lists = {
                                                                type: resource.lists.type,
                                                                lists: group.map(g => ({
                                                                    listId: g.props.value,
                                                                    listName: g.props.children
                                                                }))
                                                            };
                                                            if (resource.lists.lists.length) {
                                                                resource.userOriented = true;
                                                            } else {
                                                                resource.userOriented = false;
                                                            }
                                                            this.setState(this.state);
                                                        }}
                                                        className="-line"
                                                    />
                                                }
                                            </>
                                        )
                                    }
                                </Form.Item>

                            )
                        }
                        <Form.Item label="弹窗内容" required>
                            <Checkbox.Group style={{ width: '100%' }} onChange={this.onChangePopupType} value={resource.popupType} disabled={readOnly}>
                                <Checkbox value="image">包含图片</Checkbox>
                                <Checkbox value="word">包含文字</Checkbox>
                            </Checkbox.Group>
                        </Form.Item>
                        {
                            Array.isArray(resource.popupType) && resource.popupType.includes('image') && (
                                <>
                                    <Form.Item label="图片配置" className="resource-modal-label">
                                        <Divider style={{ margin: '12px 0' }}></Divider>
                                    </Form.Item>
                                    <Form.Item label="图片" required help="图片大小3M以内，支持格式(后缀名须为小写字母)：jpg,jpeg,gif,png">
                                        <Upload
                                            name="file"
                                            accept=".jpg,.png,.jpeg,.gif"
                                            action={this.state.uploadPath}
                                            showUploadList={false}
                                            disabled={readOnly}
                                            beforeUpload={this.beforeUpload}
                                            onChange={info => {
                                                const response = info.file.response;
                                                if (info.file.status == 'done') {
                                                    resource.fileUrl = response.url;
                                                    this.setState(this.state);
                                                }
                                            }}
                                        >
                                            {resource.fileUrl && <img src={resource.fileUrl} />}
                                            {/* <div>支持格式: png, jig, gif</div> */}
                                            <Button icon="upload" disabled={readOnly} className="upload-btn" />
                                        </Upload>
                                        {
                                            resource.fileUrl && (
                                                <div
                                                    onClick={() => { resource.fileUrl = ''; this.setState(this.state); }}>
                                                    删除图片
                                                </div>
                                            )
                                        }
                                    </Form.Item>
                                    <Form.Item label="图片比例" required help={this.getImagehelpWords()}>
                                        <Radio.Group
                                            value={resource.imageScale}
                                            onChange={e => {
                                                resource.imageScale = e.target.value;
                                                this.setState(this.state);
                                            }}
                                            disabled={readOnly}
                                        >
                                            <Radio value="1">1:1</Radio>
                                            <Radio value="0.75">4:3</Radio>
                                            <Radio value="0.52">16:9</Radio>
                                        </Radio.Group>
                                    </Form.Item>
                                </>
                            )
                        }
                        {
                            Array.isArray(resource.popupType) && resource.popupType.includes('word') && (
                                <>
                                    <Form.Item label="文字配置" className="resource-modal-label">
                                        <Divider style={{ margin: '12px 0' }}></Divider>
                                    </Form.Item>
                                    <Form.Item label="标题" required help="建议：标题限制 2 行，超出部分显示省略号；英文小于 61 个字符，中文小于 36 个字符">
                                        <Input value={resource.bannerFileTitle}
                                            disabled={readOnly}
                                            onChange={e => {
                                                resource.bannerFileTitle = e.target.value;
                                                this.setState(this.state);
                                            }}
                                        />
                                    </Form.Item>
                                    <Form.Item label="内容" required help="建议：限制 3 行,超出部分显示省略号；英文小于 123 个字符，中文小于 66 个字符">
                                        <Input.TextArea value={resource.content}
                                            rows={4}
                                            showCount
                                            maxLength={200}
                                            onPressEnter={this.onPressEnter}
                                            disabled={readOnly}
                                            onChange={e => {
                                                resource.content = e.target.value;
                                                this.setState(this.state);
                                            }}
                                        />
                                    </Form.Item>
                                </>
                            )
                        }
                        <Form.Item label="按钮配置" className="resource-modal-label">
                            <Divider style={{ margin: '12px 0' }}></Divider>
                        </Form.Item>
                        <Form.Item label="按钮排布方式" required>
                            <Radio.Group
                                value={resource.actionLayout}
                                disabled={readOnly}
                                onChange={e => {
                                    const value = e.target.value;
                                    resource.actionLayout = value;
                                    if (actions.length > 1) {
                                        actions.splice(1, 1);
                                    }
                                    // 一个按钮
                                    if (value === '') {
                                        actions.length = 0;
                                        actions.push({ title: '', action: null, type: 'weblink' });
                                    }
                                    // 两个按钮上下排布
                                    if (value === 'vertical') {
                                        actions.length = 0;
                                        actions.push({ title: '', action: null, type: 'weblink' });
                                        actions.push({ title: '', action: null, type: 'close' });
                                    }
                                    // 两个按钮左右排布
                                    if (value === 'horizontal') {
                                        actions.length = 0;
                                        actions.push({ title: '', action: null, type: 'close' });
                                        actions.push({ title: '', action: null, type: 'weblink' });
                                    }
                                    this.setState(this.state);
                                }}
                            >
                                <Radio value="">一个按钮</Radio>
                                <Radio value="vertical">2个按钮上下排布</Radio>
                                <Radio value="horizontal">2个按钮左右排布</Radio>
                            </Radio.Group>
                        </Form.Item>
                        <>
                            <Form.Item label={this.getFirstButtonName()} required help={buttonHelpWords}>
                                <Input value={actions[0].title}
                                    disabled={readOnly}
                                    onChange={e => {
                                        actions[0].title = e.target.value;
                                        this.setState(this.state);
                                    }}
                                />
                            </Form.Item>
                            <Form.Item label="按钮跳转链接" required>
                                <Input className="-line" value={actions[0].action} disabled={readOnly || actions[0].type === 'close'}
                                    addonBefore={
                                        <Select value={actions[0].type} disabled={readOnly || (actions[0].type === 'close' && actions.length === 2)} onChange={value => {
                                            actions[0].type = value;
                                            this.setState(this.state);
                                        }} style={{ width: 130 }} dropdownMatchSelectWidth>
                                            <Select.Option value="weblink">Web链接</Select.Option>
                                            <Select.Option value="applink">App链接</Select.Option>
                                            <Select.Option value="close">不做跳转(关闭)</Select.Option>
                                        </Select>
                                    }
                                    onChange={e => {
                                        actions[0].action = e.target.value;
                                        this.setState(this.state);
                                    }}
                                />
                            </Form.Item>
                        </>
                        {
                            (resource.actionLayout === 'vertical' || resource.actionLayout === 'horizontal') && (
                                <>
                                    <Form.Item label={`${buttonDirections[resource.actionLayout][1]}方按钮文字`} required help={buttonHelpWords}>
                                        <Input value={actions[1].title}
                                            disabled={readOnly}
                                            onChange={e => {
                                                actions[1].title = e.target.value;
                                                this.setState(this.state);
                                            }}
                                        />
                                    </Form.Item>
                                    <Form.Item label="按钮跳转链接" required>
                                        <Input className="-line" value={actions[1].action} disabled={readOnly || actions[1].type === 'close'}
                                            addonBefore={
                                                <Select value={actions[1].type} disabled={readOnly || actions[1].type === 'close'} onChange={value => {
                                                    actions[1].type = value;
                                                    this.setState(this.state);
                                                }} style={{ width: 130 }} dropdownMatchSelectWidth>
                                                    <Select.Option value="weblink">Web链接</Select.Option>
                                                    <Select.Option value="applink">App链接</Select.Option>
                                                    <Select.Option value="close">不做跳转(关闭)</Select.Option>
                                                </Select>
                                            }
                                            onChange={e => {
                                                actions[1].action = e.target.value;
                                                this.setState(this.state);
                                            }}
                                        />
                                    </Form.Item>
                                </>
                            )
                        }
                        <Form.Item label="其他配置" className="resource-modal-label">
                            <Divider style={{ margin: '12px 0' }}></Divider>
                        </Form.Item>
                        <Form.Item label="手机类型" required>
                            <Radio.Group
                                disabled={readOnly}
                                value={resource.platform}
                                onChange={e => {
                                    resource.platform = e.target.value;
                                    this.setState(this.state);
                                }}
                            >
                                <Radio value="1">IOS</Radio>
                                <Radio value="2">ANDROID</Radio>
                                <Radio value="3">IOS & ANDROID</Radio>
                            </Radio.Group>
                        </Form.Item>
                        <Form.Item label="语言类型" required>
                            <Radio.Group
                                value={resource.language}
                                disabled={readOnly}
                                onChange={e => {
                                    resource.language = e.target.value;
                                    this.setState(this.state);
                                }}
                            >
                                <Radio value="zh">中文</Radio>
                                <Radio value="en">英文</Radio>
                            </Radio.Group>
                        </Form.Item>
                        <Form.Item label="附加信息">
                            {
                                model.type === 'flow' ? (
                                    <Switch
                                        checked={hasExtra}
                                        onChange={
                                            value => {
                                                this.updateState('hasExtra', value);
                                                if (!value) {
                                                    resource.extra = null;
                                                }
                                            }
                                        }
                                        checkedChildren={'开'}
                                        unCheckedChildren={'关'}
                                        disabled={readOnly}
                                    />
                                ) : (
                                    <Switch checked={resource.extra} disabled={readOnly}
                                        onChange={checked => {
                                            resource.extra = checked ? "{}" : null;
                                            this.setState(this.state);
                                        }}
                                    />
                                )
                            }
                            {
                                model.type === 'flow' ? (hasExtra && <KeyValue value={resource.extra || [['', '']]}
                                    onChange={value => {
                                        console.log('change');
                                        console.log(value, 'vvv');
                                        resource.extra = value;
                                        this.setState(this.state);
                                    }}
                                    disabled={readOnly}

                                />) : (
                                    resource.extra &&
                                    <DictionaryEditor value={JSON.parse(resource.extra)}
                                        onChange={value => {
                                            console.log(value, 'dict value');
                                            resource.extra = JSON.stringify(value);
                                            this.setState(this.state);
                                        }}
                                    />
                                )
                            }
                        </Form.Item>
                        {
                            this.state.customProperty?.filter(property => property.enabled).map(
                                property => <Form.Item label={property.label} required={property.required}>
                                    <Select value={resource.customProperty ? JSON.parse(resource.customProperty)[property.id] || (property.required ? property.option[0] : '') : ''}
                                        onChange={value => {
                                            var customProperty = resource.customProperty ? JSON.parse(resource.customProperty) : {};
                                            customProperty[property.id] = value || null;
                                            resource.customProperty = JSON.stringify(customProperty);
                                            this.setState(this.state);
                                        }}
                                        disabled={readOnly}
                                    >
                                        {
                                            property.option.map(
                                                (option, i) => <Option key={i} value={option}>{option}</Option>
                                            )
                                        }
                                    </Select>
                                </Form.Item>
                            )
                        }
                    </Form>
                </Col>
            </Row>
        </Modal>;
    }
}
export default ResourceModal;