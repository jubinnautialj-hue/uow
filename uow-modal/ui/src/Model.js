import {
    Card, Form, Select, Row, Col, Layout, Spin, Button, message, Tag, Icon
} from '@convertlab/c-design';
import React from 'react';
import { MODAL_STATUS, ONLINE_TYPES, GROUPTYPES } from './constants';
import BannerService from './services/banner';
import ResourceModal from './ResourceModal';
import "./Model.less";

import { SortableContainer, SortableElement, SortableHandle } from 'react-sortable-hoc';

const DragHandle = SortableHandle(() => <span className="sortable-handle">::</span>);

const SortableItem = SortableElement(
    ({ element }) => <div>{element}</div>   // The wrapping div is necessary. See https://github.com/clauderic/react-sortable-hoc/issues/305
);

const SortableList = SortableContainer(({ items }) => {
    return <div className="cl-collapse resource-list">
        {items && items.map((value, index) => {
            return <>
                {index === 0 && <div>拖动可调整各弹窗优先级顺序；若同一个客户在同一时间点符合多个弹窗规则，优先级数字小的会优先显示。</div>}
                <SortableItem key={`item-${index}`} index={index} element={value} />
            </>
        }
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
            status: '3',
            group: 'all'
        },
        isSearchAll: false,
        isScrollBottom: false,
        // hasScrollBar: false
    };
    componentDidMount() {
        if (this.props.router.params.model)
            BannerService.getModel(this.props.router.params.model)
                .then(data => {
                    this.setState({ data, isFromInterface: true });
                    BannerService.resourceList({ popupKey: data.bannerKey, page: 1, rows: 999, publishType: this.state.searchParams.status })
                        .then(response => {
                            response.rows.sort((r, s) => r.prirotiy - s.prirotiy);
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
        if (publish) {
            if (resources.filter(item => item.status === 'D').some(
                resource => Date.parse(resource.startTime) < Date.now()
            )) {
                message.error("弹窗有效期不得早于发布时间");
                return;
            }
        }
        if (this.state.resourceReordered)
            for (var i in resources) {
                // resources[i].index = +i;
                resources[i].prirotiy = +i + 1;
                resources[i].serviceSmallOrderIndex = +i + 1;
                BannerService.updateResource(resources[i]);
            }
        BannerService.updateModel(publish ? { ...data, status: 'P' } : data)
            .then((res) => {
                if (publish) {
                    if (res.code === 20003) {
                        message.error(`${res.msg}`);
                        return;
                    }
                }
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
                if (status === '0' && group === 'all') {
                    this.setState({ isSearchAll: true });
                } else {
                    this.setState({ isSearchAll: false });
                }
                this.setState({ data, isFromInterface: true });
                BannerService.resourceList({ popupKey: data.bannerKey, page: 1, rows: 999, publishType: status, lists: group })
                    .then(response => {
                        response.rows.sort((r, s) => r.prirotiy - s.prirotiy);
                        this.setState({ resources: response.rows });
                    });
            });
    }

    scrollToBottom() {
        this.messagesEnd.scrollIntoView({ behavior: "smooth" });
    }

    handleScroll = (e) => {
        const bottom = e.target.scrollHeight - e.target.scrollTop === e.target.clientHeight;
        // if (e.target.scrollHeight > e.target.clientHeight) {
        //     this.setState({ hasScrollBar: true })
        // } else {
        //     this.setState({ hasScrollBar: false })
        // }
        if (bottom) {
            this.setState({ isScrollBottom: true });
        } else {
            this.setState({ isScrollBottom: false });
        }
    };

    render() {
        var { data, resources, searchParams, isScrollBottom } = this.state;
        const statusListOptions = Array.isArray(ONLINE_TYPES) && ONLINE_TYPES.map(item => <Option key={item.value}>{item.name}</Option>);
        const groupListOptions = Array.isArray(GROUPTYPES) && GROUPTYPES.map(item => <Option key={item.value}>{item.name}</Option>);

        return <Layout.Content onScroll={this.handleScroll}>
            {data ? <Card title="" type="actions-center"
                actions={[
                    <Button onClick={this.cancel.bind(this)}>取消</Button>,
                    ...(data.status == 'D' && data.type !== 'flow' ? [<Button primary onClick={() => { this.save(); }}>保存为草稿</Button>] : []),
                    ...(data.type === 'flow' ? [] : [<Button primary disabled={!(Array.isArray(resources) && resources.some(resource => resource.status === 'D'))} confirm={{
                        title: "发布后单个弹窗不支持修改，仅支持下线。是否确认发布？",
                        onConfirm: () => { this.save(true); }
                    }}>保存并发布</Button>])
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
                            const { status, group } = searchParams;
                            if (status === '0' && group === 'all') {
                                this.setState({
                                    resource: {
                                        bannerKey: data.bannerKey,
                                        // index: resources.length ? resources[resources.length - 1].index + 1 : 1,
                                        actions: [{ title: '', action: null, type: 'weblink' }],
                                        prirotiy: resources.length ? resources[resources.length - 1].prirotiy + 1 : 1,
                                        serviceSmallOrderIndex: resources.length ? resources[resources.length - 1].serviceSmallOrderIndex + 1 : 1,
                                        serviceBigOrderIndex: 64,
                                        userOriented: false
                                    },
                                    readOnly: false
                                });
                            } else {
                                // 先获取全部资源栏位列表
                                BannerService.resourceList({ popupKey: data.bannerKey, page: 1, rows: 999 })
                                    .then(response => {
                                        response.rows.sort((r, s) => r.prirotiy - s.prirotiy);
                                        const allResources = response.rows;
                                        this.setState({
                                            resource: {
                                                bannerKey: data.bannerKey,
                                                actions: [{ title: '', action: null, type: 'weblink' }],
                                                prirotiy: allResources.length ? allResources[allResources.length - 1].prirotiy + 1 : 1,
                                                serviceSmallOrderIndex: allResources.length ? allResources[allResources.length - 1].serviceSmallOrderIndex + 1 : 1,
                                                serviceBigOrderIndex: 64,
                                                userOriented: false
                                            },
                                            readOnly: false
                                        });
                                    });
                            }
                        }}
                    >添加</Button>
                </Form>
            </Card> : <Spin />}
            {this.state.resource && <ResourceModal resource={this.state.resource} model={data}
                onOk={async (resource) => {
                    var method = resource.id ? 'update' : 'create';
                    console.log(resource, 'resource');
                    console.log(data, 'model data');
                    if (data.type === 'mass-send') {
                        if (resource.subscribers.length === 1 && resource.subscribers[0] === '7') {
                            this.state.resource.lists = { type: "all-customer" };
                            this.setState(this.state);
                        }
                    }
                    if (method == 'update')
                        resource = await BannerService.updateResource(resource);
                    else
                        resource = await BannerService.createResource(resource);
                    message.success("保存成功");
                    // 关闭弹窗
                    this.setState({ resource: undefined });
                    // 刷新下弹窗列表
                    if (this.props.router.params.model) {
                        const { status, group } = this.state.searchParams;
                        if (status === '0' && group === 'all') {
                            BannerService.getModel(this.props.router.params.model)
                                .then(data => {
                                    this.setState({ data });
                                    BannerService.resourceList({ popupKey: data.bannerKey, page: 1, rows: 999 })
                                        .then(response => {
                                            response.rows.sort((r, s) => r.prirotiy - s.prirotiy);
                                            this.setState({ resources: response.rows });
                                        });
                                });
                        } else {
                            // 群组和状态筛选条件非全部时跳转到全部筛选条件列表
                            this.setState({
                                searchParams: {
                                    status: '0',
                                    group: 'all'
                                }
                            }, () => {
                                this.search();
                            })
                        }
                    }
                }
                }
                onCancel={() => { this.setState({ resource: undefined }); }}
            />}
            {this.state.resource && this.state.readOnly && <ResourceModal resource={this.state.resource} model={data} readOnly={true}
                onOk={async (resource) => {
                    this.setState({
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
            console.log(resource, 'rer');
            console.log(parent, 'parent');
            const { status, id } = resource;
            return <Card className="resource-card">
                {parent.state.isSearchAll && <DragHandle />}
                <div name="index">{i + 1}</div>
                {
                    resource.fileUrl && (
                        <div name="picture">
                            <img src={resource.fileUrl} />
                        </div>
                    )
                }
                <div name="body">
                    <div name="title">
                        {resource.popupName}
                        &nbsp;&nbsp;&nbsp;&nbsp;
                        {(() => {
                            const timeRange = `(${moment(resource.startTime).format("YYYY-MM-DD HH:mm")} ~ ${moment(resource.endTime).format("YYYY-MM-DD HH:mm")})`;
                            const publishClass = moment() < moment(resource.startTime) ? 'resource-status-draft' : 'resource-status-publish';
                            switch (status) {
                                case 'D': return <span className="resource-status-draft">草稿</span>;
                                case 'O': return <span className="resource-status-offline">已下线{timeRange}</span>;
                                case 'P': return <span className={publishClass}>已发布{timeRange}</span>;
                            }
                        })()}
                    </div>
                    {
                        data.type === 'mass-send' && (
                            <div name="list">
                                {(() => {
                                    const { subscribers, lists } = resource;
                                    if (subscribers.length === 1 && subscribers.includes('1')) {
                                        return '所有访客';
                                    }
                                    if (subscribers.length === 1 && subscribers.includes('2')) {
                                        if (lists.type === 'all-customer') {
                                            return '所有注册客户';
                                        } else {
                                            return (
                                                <>
                                                    <span>以下群组可见：</span>
                                                    {
                                                        resource.lists.lists
                                                            .map(list =>
                                                                <Tag className="cl-tag" title={list.listName}>{list.listName}</Tag>
                                                            )
                                                    }
                                                </>
                                            )
                                        }

                                    }
                                    if (subscribers.length === 2) {
                                        if (lists.type === 'all-customer') {
                                            return '所有访客 所有注册客户';
                                        } else {
                                            return (
                                                <>
                                                    <span>所有访客和以下群组可见：</span>
                                                    {
                                                        resource.lists.lists
                                                            .map(list =>
                                                                <Tag className="cl-tag" title={list.listName}>{list.listName}</Tag>
                                                            )
                                                    }
                                                </>
                                            )
                                        }
                                    }

                                })()}
                            </div>

                        )
                    }
                </div>
                <div name="action">
                    {
                        (status === MODAL_STATUS['P'] || status === MODAL_STATUS['O']) && (
                            <Button type="link" onClick={() => { parent.setState({ resource: resource, readOnly: true }); }}>
                                查看
                            </Button>
                        )
                    }
                    {/* 只有发布状态才展示下线按钮 */}
                    {
                        status === MODAL_STATUS['P'] && parent.state.data.type === 'mass-send' && (
                            <Button type="link"
                                confirm={{
                                    title: "设置后会立即下线，确定要设置吗？",
                                    onConfirm: async () => {
                                        // todo 判断是否真正成功
                                        await BannerService.disableModal(id);
                                        message.success("下线成功");
                                        resource.status = 'O';
                                        parent.setState(parent.state);
                                    }
                                }}
                            >
                                下线
                            </Button>
                        )
                    }
                    {
                        (() => {
                            const tempResource = JSON.parse(JSON.stringify(resource));
                            delete tempResource.id;
                            if (parent.state.data.type === 'mass-send') {
                                return (status === MODAL_STATUS['P'] || status === MODAL_STATUS['O']) && (
                                    <Button type="link" tooltip="复制" onClick={
                                        async () => {
                                            const { status, group } = searchParams;
                                            if (status === '0' && group === 'all') {
                                                resource = await BannerService.createResource({
                                                    ...resource,
                                                    popupName: `复制_${resource.popupName}`,
                                                    prirotiy: resources[resources.length - 1].prirotiy + 1,
                                                    serviceSmallOrderIndex: resources[resources.length - 1].serviceSmallOrderIndex + 1
                                                });
                                            } else {
                                                // 先获取全部资源栏位列表
                                                await BannerService.resourceList({ popupKey: data.bannerKey, page: 1, rows: 999 })
                                                    .then(response => {
                                                        response.rows.sort((r, s) => r.prirotiy - s.prirotiy);
                                                        resources = response.rows;
                                                        resource = BannerService.createResource({
                                                            ...resource,
                                                            popupName: `复制_${resource.popupName}`,
                                                            prirotiy: resources[resources.length - 1].prirotiy + 1,
                                                            serviceSmallOrderIndex: resources[resources.length - 1].serviceSmallOrderIndex + 1
                                                        });
                                                    });
                                            }
                                            message.success("复制成功");
                                            if (status === '0' && group === 'all') {
                                                parent.state.resources.push(resource);
                                                parent.setState({
                                                    resources,
                                                    resource: undefined
                                                });
                                            } else {
                                                parent.setState({
                                                    searchParams: {
                                                        status: '0',
                                                        group: 'all'
                                                    }
                                                }, () => {
                                                    parent.search();
                                                    parent.setState({
                                                        resource: undefined
                                                    });
                                                })
                                            }

                                        }
                                    }>
                                        复制
                                    </Button>
                                )
                            } else {
                                return (
                                    <Button type="link" tooltip="复制" onClick={
                                        async () => {
                                            const { status, group } = searchParams;
                                            if (status === '0' && group === 'all') {
                                                parent.setState({
                                                    resource: {
                                                        ...tempResource,
                                                        popupName: `复制_${resource.popupName}`,
                                                        prirotiy: resources.length ? resources[resources.length - 1].prirotiy + 1 : 1,
                                                        serviceSmallOrderIndex: resources.length ? resources[resources.length - 1].serviceSmallOrderIndex + 1 : 1,
                                                    },
                                                    readOnly: false
                                                });
                                            } else {
                                                // 先获取全部资源栏位列表
                                                BannerService.resourceList({ popupKey: parent.state.data.bannerKey, page: 1, rows: 999 })
                                                    .then(response => {
                                                        response.rows.sort((r, s) => r.prirotiy - s.prirotiy);
                                                        const allResources = response.rows;
                                                        parent.setState({
                                                            resource: {
                                                                ...tempResource,
                                                                popupName: `复制_${resource.popupName}`,
                                                                prirotiy: allResources.length ? allResources[allResources.length - 1].prirotiy + 1 : 1,
                                                                serviceSmallOrderIndex: allResources.length ? allResources[allResources.length - 1].serviceSmallOrderIndex + 1 : 1,
                                                            },
                                                            readOnly: false
                                                        });
                                                    });
                                            }
                                        }
                                    }>
                                        复制
                                    </Button>
                                )
                            }
                        })()
                    }
                    {
                        status === MODAL_STATUS['D'] && (
                            <Button type="link" onClick={() => { parent.setState({ resource: resource, readOnly: false }); }}>
                                编辑
                            </Button>
                        )
                    }
                    {
                        (status === MODAL_STATUS['D'] || status === MODAL_STATUS['O']) && (
                            <Button type="link" danger
                                confirm={{
                                    title: "删除后配置数据不可恢复，是否确认删除？",
                                    onConfirm: async () => {
                                        await BannerService.deleteResource(resource.id);
                                        message.success("删除成功");
                                        var i = parent.state.resources.findIndex(r => r.id == resource.id);
                                        parent.state.resources.splice(i, 1);
                                        parent.setState(parent.state);
                                    }
                                }}
                            >
                                删除
                            </Button>
                        )
                    }
                </div>
            </Card>;
        }
    }
}

export default Model;
