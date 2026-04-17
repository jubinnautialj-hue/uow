import React from 'react';
var MarketService = require('@convertlab/ui-common').service.market.index;
import BannerService from './services/banner';
import DictionaryEditor from './DictionaryEditor';
import Preview from './Preview';
import './ResourceModal.less';
import {
    Form, Input, Button, message, Modal, Select, Radio, DatePicker, Upload, Switch, Row, Col,
    Card, Divider
} from '@convertlab/c-design';
import { UPLOAD_IMG_MAX_SIZE } from './constants/index';
import GroupSelector from './GroupSelector';
class ResourceModal extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            resource: { ...props.resource },
            loadingCampaign: false
        };
        var resource = this.state.resource;
        if (!resource.linkType) resource.linkType = 'app';
        if (!resource.lists) resource.lists = JSON.stringify({ type: 'all' });
        resource.fileType = 1;  // 目前只能上传图片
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
    }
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
    // 限制上传img图片的大小为3M
    beforeUpload = (file) => {
        const imageTypes = ['image/jpeg', 'image/png', 'image/jpg', 'image/gif'];
        const isLtMaxSize = file.size / 1024 / 1024 < UPLOAD_IMG_MAX_SIZE;
        const isUpperCaseName = file.name.endsWith('.JPEG') || file.name.endsWith('.JPG') || file.name.endsWith('.PNG') || file.name.endsWith('.GIF');
        if (isUpperCaseName) {
            message.error('图片后缀名须为小写字母');
            return false;
        }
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
            console.log(res, 'res');
            if (res.rows.length) {
                this.setState({ campaignList: res.rows });
            }
        } finally {
            this.setState({ loadingCampaign: false });
        }
    }

    onChangeCampaign = (value, option) => {
        const resource = this.state.resource;
        resource.campaignUuid = value;
        this.setState(this.state);
    }

    render() {
        const { resource, loadingCampaign, campaignList } = this.state;
        const { fileUrl, stayTime } = resource;
        const campaignListOptions = Array.isArray(campaignList) && campaignList.map(item => <Option key={item.uuid}>{item.title}</Option>);
        return <Modal visible width="80%" className="resource-modal" title="编辑资源"
            onOk={() => {
                if (!resource.bannerFileTitle) { message.error("广告名称不能为空"); return; }
                if (!resource.fileUrl) { message.error("图片不能为空"); return; }
                if (JSON.parse(resource.lists).type in { 'in': 0, 'not-in': 0 })
                    if (!JSON.parse(resource.lists).lists.length) {
                        message.error("群组不能为空");
                        return;
                    }
                if (resource.materialId && /^[A-Za-z0-9]+$/.test(resource.materialId) == false) {
                    message.error('Material SourceId仅支持输入英文字母和数字');
                    return;
                }
                if (!resource.link) { message.error("图片跳转链接不能为空"); return; }
                if (!resource.publishType) { message.error("请选择上线状态"); return; }
                if (resource.publishType == 'schedule')
                    if (!(resource.startTime && resource.endTime)) {
                        message.error("请设置上线时间");
                        return;
                    }
                for (var property of this.state.customProperty) {
                    if (!property.enabled) continue;
                    var customProperty = resource.customProperty ? JSON.parse(resource.customProperty) : {};
                    if (property.required && !customProperty[property.id]) {
                        message.error(`请设置${property.label}`);
                        return;
                    };
                }
                this.props.onOk(this.state.resource);
            }}
            onCancel={this.props.onCancel}
        >
            <Row type="flex" gutter={[20, 20]}>
                <Col span={10} style={{ position: 'relative' }}>
                    <Card
                        style={{ display: 'flex', justifyContent: 'center' }}
                    >
                        <Preview fileUrl={fileUrl} stayTime={stayTime} />
                    </Card>
                </Col>
                <Col span={14}>
                    <Form type="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
                        <Form.Item label="开屏广告配置" className="resource-modal-label">
                            <Divider style={{ margin: '12px 0' }}></Divider>
                        </Form.Item>
                        <Form.Item label="广告名称" required>
                            <Input value={resource.bannerFileTitle}
                                onChange={e => {
                                    resource.bannerFileTitle = e.target.value;
                                    this.setState(this.state);
                                }}
                            />
                        </Form.Item>
                        <Form.Item label="上线时间" required>
                            <Radio.Group
                                value={resource.publishType}
                                onChange={e => {
                                    resource.publishType = e.target.value;
                                    this.setState(this.state);
                                }}
                            >
                                <Radio value="on">一直在线</Radio>
                                <Radio value="off">一直离线</Radio>
                                <Radio value="schedule">定时在线</Radio>
                            </Radio.Group>
                            {resource.publishType == 'schedule' &&
                                <DatePicker.RangePicker className="-line" showTime
                                    value={[
                                        resource.startTime ? moment(resource.startTime) : null,
                                        resource.endTime ? moment(resource.endTime) : null
                                    ]}
                                    onChange={dates => {
                                        [resource.startTime, resource.endTime] = dates.map(date => date.toISOString());
                                        this.setState(this.state);
                                    }}
                                />
                            }
                        </Form.Item>
                        <Form.Item label="群组" required>
                            <Radio.Group
                                value={JSON.parse(resource.lists).type}
                                onChange={e => {
                                    var type = e.target.value;
                                    var lists = {
                                        type: type
                                    };
                                    if (type == 'in' || type == 'not-in')
                                        lists.lists = [];
                                    resource.lists = JSON.stringify(lists);
                                    this.setState(this.state);
                                }}
                            >
                                <Radio value="all">所有人</Radio>
                                <Radio value="all-customer">所有客户</Radio>
                                <Radio value="in">以下群组可见</Radio>
                                <Radio value="not-in">以下群组不可见(其余所有人可见)</Radio>
                            </Radio.Group>
                            {JSON.parse(resource.lists).type in { 'in': 0, 'not-in': 0 } &&
                                <GroupSelector
                                    value={JSON.parse(resource.lists).lists.map(list => list.listId)}
                                    onChange={(id, group) => {
                                        resource.lists = JSON.stringify({
                                            type: JSON.parse(resource.lists).type,
                                            lists: group.map(g => ({
                                                listId: g.props.value,
                                                listName: g.props.children
                                            }))
                                        });
                                        this.setState(this.state);
                                    }}
                                    className="-line"
                                />
                            }
                        </Form.Item>
                        <Form.Item label="关联营销活动" help="请准确选择对应的CMC活动名称，如果未选择，可能会对数据统计造成影响">
                            <Select
                                placeholder=""
                                allowClear
                                loading={loadingCampaign}
                                value={resource.campaignUuid}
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
                            <Input value={resource.materialId}
                                maxLength={10}
                                placeholder="仅支持输入英文字母和数字"
                                onChange={e => {
                                    resource.materialId = e.target.value;
                                    this.setState(this.state);
                                }}
                            />
                        </Form.Item>
                        <Form.Item label="图片配置" className="resource-modal-label">
                            <Divider style={{ margin: '12px 0' }}></Divider>
                        </Form.Item>
                        <Form.Item label="图片" required help="建议图片大小小于3M，上传尺寸: 720*1280，支持格式（后缀名须为小写字母）：jpg,jpeg,gif,png">
                            <Upload
                                name="file"
                                accept=".jpg,.png,.jpeg,.gif"
                                action={this.state.uploadPath}
                                showUploadList={false}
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
                                <Button icon="upload" className="upload-btn" />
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
                        <Form.Item label="图片跳转链接" required>
                            <Input className="-line" value={resource.link}
                                onChange={e => {
                                    resource.link = e.target.value;
                                    this.setState(this.state);
                                }} />
                        </Form.Item>
                        <Form.Item label="其他配置" className="resource-modal-label">
                            <Divider style={{ margin: '12px 0' }}></Divider>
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
                                    >
                                        {/* <Option key="" value="">(空)</Option> */}
                                        {
                                            property.option.map(
                                                (option, i) => <Option key={i} value={option}>{option}</Option>
                                            )
                                        }
                                    </Select>
                                </Form.Item>
                            )
                        }
                        <Form.Item label="附加信息">
                            <Switch checked={resource.extra}
                                onChange={checked => {
                                    resource.extra = checked ? "{}" : null;
                                    this.setState(this.state);
                                }}
                            />
                            {resource.extra &&
                                <DictionaryEditor value={JSON.parse(resource.extra)}
                                    onChange={value => {
                                        resource.extra = JSON.stringify(value);
                                        this.setState(this.state);
                                    }}
                                />
                            }
                        </Form.Item>
                    </Form>
                </Col>
            </Row>
        </Modal>
    }
}
export default ResourceModal;
