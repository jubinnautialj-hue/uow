import { Card, Form, Row, Col, Layout, Spin, Button, message, Tag, Select, Icon } from '@convertlab/c-design';
import React from 'react';
import BannerService from './services/banner';
import ResourceModal from './ResourceModal';
import { ONLINE_TYPES, GROUPTYPES } from './constants/index.js';
import "./Model.less";

import { SortableContainer, SortableElement, SortableHandle } from 'react-sortable-hoc';

const DragHandle = SortableHandle(() => <span className="sortable-handle">::</span>);

const SortableItem = SortableElement(
    ({ element }) => <div>{element}</div>   // The wrapping div is necessary. See https://github.com/clauderic/react-sortable-hoc/issues/305
);

const SortableList = SortableContainer(({ items }) => {
    return <div className="cl-collapse resource-list">
        {items && items.map((value, index) =>
            <>
                {index === 0 && <div>拖动可调整各弹窗优先级顺序；若同一个客户在同一时间点符合多个弹窗规则，优先级数字小的会优先显示。</div>}
                <SortableItem key={`item-${index}`} index={index} element={value} />
            </>
        )}
    </div>;
});

var arrayMove = require('array-move');
class Model extends React.Component {
    constructor(props) {
        super(props);
        this.messagesEnd = React.createRef();
    }
    state = {
        searchParams: {
            status: ONLINE_TYPES[2].value,
            group: 'total',
            isSearchAll: false
        },
        isScrollBottom: false
    };
    componentDidMount() {
        if (this.props.router.params.model)
            BannerService.getModel(this.props.router.params.model)
                .then(data => {
                    this.setState({ data, isFromInterface: true });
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
                    data: { ...data, type: 3 },
                    resources: [],
                    isFromInterface: false
                });
                window.temporaryModelId = data.id;
            });
    }
    async cancel() {
        history.back();
    }
    save(publish) {
        var { data, resources } = this.state;
        if (!data.name) { message.error("名称不能为空"); return; }
        if (this.state.resourceReordered) {
            for (var i in resources) {
                resources[i].index = +i;
                BannerService.updateResource(resources[i]);
            }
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
                if (status === '0' && group === 'total') {
                    this.setState({ isSearchAll: true });
                } else {
                    this.setState({ isSearchAll: false });
                }
                this.setState({ data, isFromInterface: true });
                BannerService.resourceList({ bannerKey: data.bannerKey, page: 1, rows: 999, publishType: status, lists: group })
                    .then(response => {
                        response.rows.sort((r, s) => r.index - s.index);
                        this.setState({ resources: response.rows });
                    });
            });
    }

    scrollToBottom() {
        this.messagesEnd.scrollIntoView({ behavior: "smooth" });
    }

    handleScroll = (e) => {
        const bottom = e.target.scrollHeight - e.target.scrollTop === e.target.clientHeight;
        if (bottom) {
            this.setState({ isScrollBottom: true });
        } else {
            this.setState({ isScrollBottom: false });
        }
    }

    render() {
        var { data, resources, searchParams, isScrollBottom } = this.state;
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
                        disabled={!data.name}
                        onClick={() => {
                            if (searchParams.status === '0' && searchParams.group === 'total') {
                                const sortResources = [...resources].sort((a, b) => { return b.index - a.index });
                                this.setState({
                                    resource: {
                                        bannerKey: data.bannerKey,
                                        index: sortResources.length ? sortResources[0].index + 1 : 0
                                    }
                                });

                            } else {
                                BannerService.resourceList({ bannerKey: data.bannerKey, page: 1, rows: 999 })
                                    .then(res => {
                                        const sortResources = [...res.rows].sort((a, b) => { return b.index - a.index });
                                        this.setState({
                                            resource: {
                                                bannerKey: data.bannerKey,
                                                index: sortResources.length ? sortResources[0].index + 1 : 0,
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
                                }
                            }, () => {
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
        </Layout.Content>

        function ResourceCard(resource, i, parent) {
            const scheduleClass = moment() > moment(resource.startTime) ? moment() < moment(resource.endTime) ? 'resource-status-online' : 'resource-status-offline' : null;
            return <Card className="resource-card">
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
                    {/* <Button type="link"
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
                    </Button> */}
                    <Button type="link" icon="cl:fuzhi" tooltip="复制" onClick={() => {
                        if (searchParams.status === '0' && searchParams.group === 'total') {
                            const sortResources = [...resources].sort((a, b) => { return b.index - a.index });
                            const resourceCopy = Object.assign({}, resource, { bannerFileTitle: `复制_${resource.bannerFileTitle}`, index: sortResources[0].index + 1, id: null, publishType: null });
                            parent.setState({ resource: resourceCopy });

                        } else {
                            BannerService.resourceList({ bannerKey: data.bannerKey, page: 1, rows: 999 })
                                .then(res => {
                                    const sortResources = [...res.rows].sort((a, b) => { return b.index - a.index });
                                    const resourceCopy = Object.assign({}, resource, { bannerFileTitle: `复制_${resource.bannerFileTitle}`, index: sortResources[0].index + 1, id: null, publishType: null });
                                    parent.setState({ resource: resourceCopy });
                                })
                                .catch(err => {
                                    console.log(err);
                                })
                        }
                    }}
                    />
                    <Button type="link" icon="edit" tooltip="编辑" onClick={() => { parent.setState({ resource: resource }); }} />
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


export default Model;
