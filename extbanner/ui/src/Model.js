import { Card, Form, Input, Row, Col, Layout, Spin, Button, message, Tag, Modal, Select, Radio, DatePicker, Upload, Switch, Icon } from '@convertlab/c-design';
import React from 'react';
var MarketService = require('@convertlab/ui-common').service.market.index;
import BannerService from './services/banner';
import GroupSelector from './GroupSelector';
import { ONLINE_TYPES, GROUPTYPES, UPLOAD_IMG_MAX_SIZE, TOUCH_TYPES } from './constants/index.js';
import "./Model.less";

import { SortableContainer, SortableElement, SortableHandle } from 'react-sortable-hoc';

const DragHandle = SortableHandle(() => <span className="sortable-handle">::</span>);

const SortableItem = SortableElement(
    ({ element }) => <div>{element}</div>   // The wrapping div is necessary. See https://github.com/clauderic/react-sortable-hoc/issues/305
);

const SortableList = SortableContainer(({ items }) => {
    return <div className="cl-collapse resource-list">
        {items && items.map((value, index) =>
            <SortableItem key={`item-${index}`} index={index} element={value} />
        )}
    </div>;
});

var arrayMove = require('array-move');
class Model extends React.Component {
    constructor(props) {
        super(props);
        this.messagesEnd = React.createRef();
        // this.scrollHeight = React.createRef();
    }
    state = {
        searchParams: {
            status: ONLINE_TYPES[2].value,
            group: 'total'
        },
        isSearchAll: false,
        isScrollBottom: false
    };
    componentDidMount() {
        if (this.props.router.params.model)
            BannerService.getModel(this.props.router.params.model)
                .then(data => {
                    this.setState({ data });
                    BannerService.resourceList({ bannerKey: data.bannerKey, page: 1, rows: 999, publishType: this.state.searchParams.status })
                        .then(response => {
                            response.rows.sort((r, s) => r.index - s.index);
                            this.setState({ resources: response.rows });
                        });
                });
        else
            BannerService.createModel({
                channelId: this.props.params.id,
                name: '',
                status: 'D'
            }).then(data => {
                this.setState({
                    data: data,
                    resources: []
                });
                window.temporaryModelId = data.id;
            });
    }

    async cancel() {
        history.back();
    }

    save(publish) {
        var { data, resources } = this.state;
        if (publish)
            if (!resources.some(
                resource => resource.publishType == 'on' && JSON.parse(resource.lists).type == 'all'
            )) {
                message.error("至少需要有一张一直在线且对所有人可见的图片");
                return;
            }
        if (this.state.resourceReordered)
            for (var i in resources) {
                resources[i].index = +i;
                BannerService.updateResource(resources[i]);
            }
        BannerService.updateModel(publish ? { ...data, status: 'P' } : data)
            .then(() => {
                message.success("保存成功");
                delete window.temporaryModelId;
                history.back();
            });
    }

    onChangeStatus = (value, option) => {
        const searchParams = this.state.searchParams;
        searchParams.status = value;
        this.setState(this.state);
    }

    onChangeGroup = (value, option) => {
        const searchParams = this.state.searchParams;
        searchParams.group = value;
        this.setState(this.state);
    }

    search() {
        const { status, group } = this.state.searchParams;
        BannerService.getModel(this.props.router.params.model)
            .then(data => {
                this.setState({ data });
                BannerService.resourceList({ bannerKey: data.bannerKey, page: 1, rows: 999, publishType: status, lists: group })
                    .then(response => {
                        if (status === '0' && group === 'total') {
                            this.setState({ isSearchAll: true });
                        } else {
                            this.setState({ isSearchAll: false });
                        }
                        response.rows.sort((r, s) => r.index - s.index);
                        this.setState({ resources: response.rows });
                    });
            });
    }

    scrollToBottom() {
        this.messagesEnd.scrollIntoView({ behavior: "smooth" });
    }

    getScrollTop() {
        var scrollTop = 0, bodyScrollTop = 0, documentScrollTop = 0;
        if (document.body) {
            bodyScrollTop = document.body.scrollTop;
        }
        if (document.documentElement) {
            documentScrollTop = document.documentElement.scrollTop;
        }
        scrollTop = (bodyScrollTop - documentScrollTop > 0) ? bodyScrollTop : documentScrollTop;
        console.log(scrollTop, 'scrolltop');
        return scrollTop;
    }

    getScrollHeight() {
        var scrollHeight = 0, bSH = 0, dSH = 0;
        if (document.body) {
            bSH = document.body.scrollHeight;
        }
        if (document.documentElement) {
            dSH = document.documentElement.scrollHeight;
        }
        scrollHeight = (bSH - dSH > 0) ? bSH : dSH;
        console.log(scrollHeight, 'scrollHeight');
        return scrollHeight;
    }

    getWindowHeight() {
        var windowHeight = 0;
        if (document.compatMode == "CSS1Compat") {
            windowHeight = document.documentElement.clientHeight;
        } else {
            windowHeight = document.body.clientHeight;
        }
        console.log(windowHeight, 'windowHeight');
        return windowHeight;
    }

    handleScroll = (e) => {
        const bottom = e.target.scrollHeight - e.target.scrollTop === e.target.clientHeight;
        if (bottom) {
            this.setState({ isScrollBottom: true });
        } else {
            this.setState({ isScrollBottom: false });
        }
    };

    render() {
        var { data, resources, searchParams, isSearchAll, isScrollBottom } = this.state;
        const statusListOptions = Array.isArray(ONLINE_TYPES) && ONLINE_TYPES.map(item => <Option key={item.value}>{item.name}</Option>);
        const groupListOptions = Array.isArray(GROUPTYPES) && GROUPTYPES.map(item => <Option key={item.value}>{item.name}</Option>);
        return <Layout.Content onScroll={this.handleScroll}>
            {data ? <Card title="" type="actions-center"
                actions={[
                    <Button onClick={this.cancel.bind(this)}>取消</Button>,
                    ...(data.status == 'D' ? [<Button primary onClick={() => { this.save(); }}>保存</Button>] : []),
                    <Button primary confirm={{
                        title: "发布会立即发布到线上，确定吗？",
                        onConfirm: () => { this.save(true); }
                    }}>保存并发布</Button>
                ]}
            >
                <Form className="model-form" labelCol={{ span: 4 }} wrapperCol={{ span: 18 }} layout="horizontal">
                    <Row style={{ margin: '20px 0' }}>
                        <Col span={8} >
                            <Form.Item label="状态:">
                                <Select
                                    placeholder=""
                                    allowClear={false}
                                    value={searchParams.status}
                                    showSearch
                                    notFoundContent="Not Found"
                                    onChange={this.onChangeStatus}
                                >
                                    {statusListOptions}
                                </Select>
                            </Form.Item>
                        </Col>
                        <Col span={8} >
                            <Form.Item label="群组:">
                                <Select
                                    placeholder=""
                                    allowClear={false}
                                    value={searchParams.group}
                                    showSearch
                                    notFoundContent="Not Found"
                                    onChange={this.onChangeGroup}
                                >
                                    {groupListOptions}
                                </Select>
                            </Form.Item>
                        </Col>
                        <Col span={8} >
                            <Form.Item label="">
                                <Button primary onClick={() => {
                                    this.search();
                                }}>查询</Button>
                            </Form.Item>
                        </Col>
                    </Row>
                    <SortableList ref="sortableList" distance={1} useDragHandle onSortEnd={({ oldIndex, newIndex }) => {
                        arrayMove.mutate(resources, oldIndex, newIndex);
                        this.setState({ resourceReordered: true });
                        this.setState(this.state);
                    }} items={
                        resources && resources.map((resource, i) => ResourceCard(resource, i, this))
                    } helperContainer={
                        ReactDOM.findDOMNode(this.refs.sortableList)
                    } />
                    <Button block type="dashed" icon="plus-circle"
                        disabled={!(data.type && data.name && data.size)}
                        onClick={() => {
                            if (searchParams.status === '0' && searchParams.group === 'total') {
                                const sortResources = [...resources].sort((a,b) => {return b.index - a.index});
                                this.setState({
                                    resource: {
                                        bannerKey: data.bannerKey,
                                        index: sortResources.length ? sortResources[0].index + 1 : 0,
                                        materialId: null
                                    }
                                });
                            } else {
                                BannerService.resourceList({ bannerKey: data.bannerKey, page: 1, rows: 999 })
                                    .then(res => {
                                        const sortResources = [...res.rows].sort((a,b) => {return b.index - a.index});
                                        this.setState({
                                            resource: {
                                                bannerKey: data.bannerKey,
                                                index: sortResources.length ? sortResources[0].index + 1 : 0,
                                                materialId: null
                                            }
                                        });
                                    })
                                    .catch(err => {
                                        console.log(err);
                                    })
                            }
                        }}
                    >添加</Button>
                </Form>
            </Card> : <Spin />}
            {this.state.resource && <ResourceModal resource={this.state.resource} model={data}
                onOk={async (resource) => {
                    var method = resource.id ? 'update' : 'create';
                    if (method == 'update')
                        resource = await BannerService.updateResource(resource);
                    else
                        resource = await BannerService.createResource(resource);
                    message.success("保存成功");
                    if (method == 'update') {
                        var i = resources.findIndex(r => r.index == resource.index);
                        resources.splice(i, 1, resource);
                    } else {
                        const { status, group } = this.state.searchParams;
                        if (status === '0' && group === 'total') {
                            resources.push(resource);
                        } else {
                            // 群组和状态筛选条件非全部时跳转到全部筛选条件列表
                            this.setState({
                                searchParams: {
                                    status: '0',
                                    group: 'total'
                            } }, () => {
                                this.search();
                            })
                        }
                    }
                    this.setState({
                        resources,
                        resource: undefined
                    });
                }}
                onCancel={() => { this.setState({ resource: undefined }); }}
            />}
            {
                !isScrollBottom && (
                    <Button className="resource-scroll-button" onClick={() => this.scrollToBottom()}>
                        <Icon type="vertical-align-bottom" />
                    </Button>
                )
            }
            <div style={{ float: "left", clear: "both" }}
                ref={(el) => { this.messagesEnd = el; }}>
            </div>
        </Layout.Content>;


        function ResourceCard(resource, i, parent) {
            const scheduleClass = moment() > moment(resource.startTime) ? moment() < moment(resource.endTime) ? 'resource-status-online' : 'resource-status-offline' : null;
            return <Card className="resource-card">
                {/* 只有查询全部列表时才可以拖动排序 */}
                {parent.state.isSearchAll && <DragHandle />}
                <div name="index">{i}</div>
                <div name="picture">
                    <img src={resource.fileUrl} />
                </div>
                <div name="body">
                    <div name="title">
                        {resource.bannerFileTitle}
                        &nbsp;&nbsp;&nbsp;&nbsp;
                        {
                            resource.publishType == 'on' ? <span className="resource-status-online">一直在线</span> :
                                resource.publishType == 'off' ? <span className="resource-status-offline">一直离线</span> :
                                    resource.publishType == 'schedule' ?
                                        <span name="scheduledTime" className={scheduleClass}>
                                            {moment(resource.startTime).format("YYYY-MM-DD HH:mm")}
                                            ~
                                            {moment(resource.endTime).format("YYYY-MM-DD HH:mm")}
                                            在线
                                        </span> : undefined
                        }
                    </div>
                    <div name="list">{
                        JSON.parse(resource.lists).type != 'all' ?
                            JSON.parse(resource.lists).type != 'all-customer' ?
                                <>
                                    {
                                        JSON.parse(resource.lists).type == 'in' ?
                                            "以下群组可见：" :
                                            JSON.parse(resource.lists).type == 'not-in' ?
                                                "以下群组不可见：" : undefined
                                    }
                                    {
                                        JSON.parse(resource.lists).lists
                                            .map(list =>
                                                <Tag className="cl-tag" title={list.listName}>{list.listName}</Tag>
                                            )
                                    }
                                </> :
                                "所有客户" :
                            "所有人"
                    }</div>
                </div>
                <div name="action">
                    <Button type="link"
                        confirm={{
                            title: "设置后会在线上立即生效，确定要设置吗？",
                            onConfirm: async () => {
                                await BannerService.updateResource({ ...resource, lists: JSON.stringify({ type: 'all' }) });
                                message.success("设置成功");
                                resource.lists = JSON.stringify({ type: 'all' });
                                parent.setState(parent.state);
                            }
                        }}
                    >
                        设为对所有人可见
                    </Button>
                    <Button type="link" icon="cl:fuzhi" tooltip="复制" onClick={() => {
                        if (resource.materialId === undefined) {
                            resource.materialId = null;
                        }
                        if (searchParams.status === '0' && searchParams.group === 'total') {
                            const sortResources = [...resources].sort((a,b) => {return b.index - a.index});
                            const resourceCopy = Object.assign(
                                {},
                                resource,
                                { bannerFileTitle: `复制_${resource.bannerFileTitle}`, index: sortResources[0].index + 1, id: null, publishType: null }
                            );
                            parent.setState({ resource: resourceCopy });
                        } else {
                            BannerService.resourceList({ bannerKey: data.bannerKey, page: 1, rows: 999 })
                                .then(res => {
                                    const sortResources = [...res.rows].sort((a,b) => {return b.index - a.index});
                                    const resourceCopy = Object.assign(
                                        {},
                                        resource,
                                        { bannerFileTitle: `复制_${resource.bannerFileTitle}`, index: sortResources[0].index + 1, id: null, publishType: null }
                                    );
                                    parent.setState({ resource: resourceCopy });
                                })
                                .catch(err => {
                                    console.log(err);
                                })
                        }
                    }} />
                    <Button type="link" icon="edit" tooltip="编辑" onClick={() => {
                        if (resource.materialId === undefined) {
                            resource.materialId = null;
                        }
                        parent.setState({ resource: resource });
                    }} />
                    <Button type="link" icon="delete" tooltip="删除" danger
                        confirm={{
                            title: "删除后会在线上立即生效，确定要删除吗？",
                            onConfirm: async () => {
                                await BannerService.deleteResource(resource.id);
                                message.success("删除成功");
                                var i = parent.state.resources.findIndex(r => r.id == resource.id);
                                parent.state.resources.splice(i, 1);
                                parent.setState(parent.state);
                            }
                        }}
                    />
                </div>
            </Card>;
        }
    }
}

import DictionaryEditor from './DictionaryEditor';
class ResourceModal extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            resource: { ...props.resource },
            loadingCampaign: false,
            campaignList: []
        };
        var resource = this.state.resource;
        if (!resource.linkType) resource.linkType = 'web';
        if (!resource.lists) resource.lists = JSON.stringify({ type: 'all' });
        if (!resource.touchType) resource.touchType = 0;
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

    beforeUpload = (file) => {
        const isUpperCaseName = file.name.endsWith('.JPEG') || file.name.endsWith('.JPG') || file.name.endsWith('.PNG');
        const isLtMaxSize = file.size / 1024 / 1024 < UPLOAD_IMG_MAX_SIZE;
        if (!isLtMaxSize) {
            message.error("图片大小要在3M以内");
            return false;
        }
        if (isUpperCaseName) {
            message.error('图片后缀名须为小写字母');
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

    onChangeTouchType = (value) => {
        const resource = this.state.resource;
        resource.touchType = +value;
        this.setState(this.state);
    }

    render() {
        var { resource, loadingCampaign, campaignList, customProperty } = this.state;
        const campaignListOptions = Array.isArray(campaignList) && campaignList.map(item => <Option key={item.uuid}>{item.title}</Option>);
        const touchTypeListOptions = TOUCH_TYPES.map(item => <Option key={item.value}>{item.name}</Option>);
        return <Modal visible className="resource-modal" title="编辑资源"
            onOk={() => {
                if (!resource.bannerFileTitle) { message.error("名称不能为空"); return; }
                if (!resource.fileUrl) { message.error("图片不能为空"); return; }
                if (JSON.parse(resource.lists).type in { 'in': 0, 'not-in': 0 })
                    if (!JSON.parse(resource.lists).lists.length) {
                        message.error("群组不能为空");
                        return;
                    }
                if (!resource.link) { message.error("跳转地址不能为空"); return; }
                if (resource.linkType == 'web')
                    if (!/^https?:\/\//.test(resource.link)) {
                        message.error("Web跳转地址必须以http://或https://开头");
                        return;
                    }
                if (!resource.publishType) { message.error("请选择上线状态"); return; }
                if (resource.publishType == 'schedule')
                    if (!(resource.startTime && resource.endTime)) {
                        message.error("请设置上线时间");
                        return;
                    }
                if (resource.materialId && /^[A-Za-z0-9]+$/.test(resource.materialId) == false) {
                    message.error('Material SourceId仅支持输入英文字母和数字');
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
            <Form type="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
                <Form.Item label="名称" required>
                    <Input value={resource.bannerFileTitle}
                        onChange={e => {
                            resource.bannerFileTitle = e.target.value;
                            this.setState(this.state);
                        }}
                    />
                </Form.Item>
                <Form.Item label="图片" required>
                    <Upload
                        name="file"
                        accept=".jpg,.png,.jpeg"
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
                        <p className="ant-form-explain">推荐尺寸：{this.props.model.size},图片大小要在3M以内,支持格式(后缀名须为小写字母): jpg, jpeg, png</p>
                        <Button icon="upload" />
                    </Upload>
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
                <Form.Item label="跳转地址" required className="cl-form-item-first-line-input">
                    <Input className="-line" value={resource.link}
                        addonBefore={
                            <Select value={resource.linkType} onChange={value => {
                                resource.linkType = value;
                                this.setState(this.state);
                            }} style={{ width: 100 }} dropdownMatchSelectWidth>
                                <Select.Option value="web">web链接</Select.Option>
                                <Select.Option value="app">app链接</Select.Option>
                                <Select.Option value="other">其它链接</Select.Option>
                            </Select>
                        }
                        onChange={e => {
                            resource.link = e.target.value;
                            this.setState(this.state);
                        }}
                    />
                </Form.Item>
                <Form.Item label="上线状态" required>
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
                <Form.Item label="关联营销活动" help="请准确选择对应的CMC活动名称，如果未选择，可能会对数据统计造成影响。">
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
                    {/* todo 这里要限制只能输入数字和英文字母 */}
                    <Input value={resource.materialId}
                        maxLength={10}
                        placeholder="仅支持输入英文字母和数字"
                        onChange={e => {
                            resource.materialId = e.target.value;
                            this.setState(this.state);
                        }}
                    />
                </Form.Item>
                <Form.Item label="touchType">
                    <Select
                        placeholder=""
                        allowClear
                        value={String(resource.touchType)}
                        showSearch
                        notFoundContent="Not Found"
                        onChange={this.onChangeTouchType}
                    >
                        {touchTypeListOptions}
                    </Select>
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
        </Modal>;
    }
}

export default Model;
