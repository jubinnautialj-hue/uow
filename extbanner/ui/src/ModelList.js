import _ from 'lodash';
import React from "react";
import FullGroupMenu from "./components/GroupMenu";
import { Layout, Table, message, Badge, Modal, Form, Input, Select, BackTop } from "@convertlab/c-design";
import BannerService from "./services/banner";
import { CHANNEL_TYPES } from './constants/index';
import FolderService from './services/list';
import './ModelList.less';

const MoveButton = FullGroupMenu.MoveButton;

var STATUS = {
    D: { status: 'default', text: "草稿" },
    P: { status: 'success', text: "在线" }
};

class ModelList extends React.Component {
    componentWillMount() {
        this.state = {
            lists: [],
            q: "",
            page: 1,
            folders: [],
            selectedFolder: { id: "ALL" },
            loading: true,
            selectedRowKeys: [],
            searchText: "",
            groupMap: {},
            resourceModelData: undefined
        };
        this.loadChannel();
        this.loadModels();
    }

    componentDidUpdate(prevProps) {
        if (this.props.params.id != prevProps.params.id)
            this.setState({ selectedFolder: { id: "ALL" } }, () => {
                this.loadChannel();
                this.loadModels();
            });
    }

    loadChannel() {
        BannerService.getChannel(this.props.params.id)
            .then(channel => {
                this.setState({ channel });
            });
    }

    loadModels = (props = this.props, query = this.state.q, page = this.state.page, folder = this.state.selectedFolder) => {
        this.setState({ loading: true });
        let groupId = folder.id;
        if (folder.id == "ALL") {
            groupId = -1;
        }
        if (folder.id == "NONE") {
            groupId = 0;
        }
        BannerService.modelList({ keyWord: query, page, groupId, channelId: props.router.params.id }).then(data => {
            let lists = data.rows;
            this.setState({ lists, loading: false, total: data.records });
            data.rows.forEach(row => {
                BannerService.resourceList({ bannerKey: row.bannerKey, page: 1, rows: 999 })
                    .then(response => {
                        row.resources = response.rows;
                        this.setState(this.state);
                    });
            })
        });
    };

    refresh = (type, data) => {
        if (type == "move") {
            let { selectedRowKeys } = this.state;
            let folderId = data.folderId;
            let body = {
                modelIds: selectedRowKeys,
                groupId: folderId == "NONE" ? 0 : folderId
            };
            BannerService.changeGroup(body).then(res => {
                if (res.code == "success") {
                    const selectedFolder = data.items.find(item => item.id == data.folderId) || this.state.selectedFolder;
                    this.setState({
                        selectedFolder,
                        selectedRowKeys: [],
                        folders: data.items,
                        page: 1
                    }, this.loadModels);
                }
            });
        } else if (type == "click") {
            this.setState({
                selectedFolder: data.item,
                page: 1
            }, this.loadModels);
        } else {
            this.setState({ folders: data.items });
        }
    };

    getColumns = () => {
        const columns = [
            { 
                title: "名称",
                dataIndex: "name", 
                className: "width10em", 
                render: (value, record) => <a href={`#/channel/${this.props.router.params.id}/model/${record.id}`}>{record.name}</a> 
            },
            {
                title: "类型",
                className: "width10em",
                dataIndex: "type",
                render: value => [, "Banner", "弹窗", "启动页"][value]
            },
            {
                title: "图片数量",
                className: "width10em",
                dataIndex: "fileCount"
            },
            {
                title: "缩略图",
                className: "model-thumbnail width10em",
                dataIndex: "resources",
                render: value => {
                    value = value && _.sortBy(value, value => value.index);
                    return value?.[0] ? <img src={value[0].fileUrl} /> : '-'
                }
            },
            {
                title: "尺寸",
                className: "width10em",
                dataIndex: "size",
            },
            {
                title: "ID",
                className: "width10em",
                dataIndex: "bannerKey"
            },
            {
                title: "状态",
                className: "width10em",
                dataIndex: "status",
                render: (value, record) => <Badge {...STATUS[value]}
                    text={
                        value == 'D' ? "草稿" :
                            value == 'P' ?
                                record.resources ?
                                    record.resources.some(resource => resource.publishType == 'schedule') ? "在线（定时在线）" :
                                        "在线" :
                                    "在线" :
                                "在线"
                    }
                />
            }
        ];
        return columns.concat({
            title: "操作",
            dataIndex: "action",
            className: "width5em",
            render: (value, record) => {

                const buttons = [];

                buttons.push({
                    icon: "edit",
                    text: "编辑",
                    onClick: () => {
                        BannerService.getModel(record.id)
                            .then(data => {
                                this.setState({ resourceModelData: data, isFromInterface: true });
                            });
                    }
                });

                buttons.push({
                    icon: "cl:th_fasong",
                    disabled: record.status == 'P',
                    confirm: {
                        title: "确定要发布资源位吗？",
                        disabled: record.status == 'P',
                        onConfirm: () => {
                            if (!record.resources.some(
                                resource => resource.publishType == 'on' && JSON.parse(resource.lists).type == 'all'
                            )) {
                                message.error("至少需要有一张一直在线的图片");
                                return;
                            }
                            BannerService.updateModel({ ...record, status: 'P' }).then(res => {
                                message.success("成功发布");
                                this.loadModels();
                            });
                        }
                    },
                    text: "发布"
                });

                return <Table.TableButton buttons={buttons} />;
            }
        });
    };

    onChangeSelectedRowKeys = (selectedRowKeys) => this.setState({ selectedRowKeys });

    search = q => {
        this.setState({ q }, () => {
            this.loadModels();
        });
    };

    render() {
        const { router } = this.props;
        const { folders, selectedFolder, loading, lists, selectedRowKeys, page, total, channelModal, resourceModelData, isFromInterface } = this.state;
        const tableActions = [];
        tableActions.push({
            type: "dashed",
            onClick: () => {
                router.push(`/channel/${this.props.params.id}/custom-property`);
            },
            text: "附加信息管理"
        }, {
            text: '查看渠道信息',
            primary: true,
            onClick: () => {
                this.setState({
                    channelModal: { ...this.state.channel }
                });
            }
        }, {
            text: '新建资源位',
            icon: 'plus-circle',
            onClick: () => {
                BannerService.createModel({
                    channelId: this.props.params.id,
                    name: '',
                    status: 'D'
                }).then(data => {
                    this.setState({
                        resourceModelData: { ...data, type: '1' },
                        // resources: [],
                        isFromInterface: false
                    });
                    window.temporaryModelId = data.id;
                });
            },
        });
        return (
            <Layout>
                <Layout.Sider>
                    <FullGroupMenu
                        selectedKey={selectedFolder.id}
                        data={folders}
                        loading={loading}
                        type={`bmwbn-${this.props.params.id}`}
                        refresh={this.refresh}
                    />
                </Layout.Sider>
                <Layout.Content>
                    <Table
                        tableActions={tableActions}
                        searchOptions={
                            {
                                placeholder: "搜索资源位名称或ID",
                                onSearch: this.search
                            }
                        }
                        rowSelection={{
                            selectedRowKeys: selectedRowKeys,
                            onChange: this.onChangeSelectedRowKeys,
                            rowActions: [
                                <MoveButton
                                    moveIds={selectedRowKeys}
                                    type={`bmwbn-${this.props.params.id}`}
                                    refresh={this.refresh}
                                    data={folders}
                                    ref={node => this.moveButton = node}
                                />
                            ],
                        }}
                        rowKey="id"
                        columns={this.getColumns()}
                        dataSource={lists}
                        pagination={{
                            current: page,
                            total: total,
                            size: 10,
                            onChange: (page) => {
                                this.setState({ page }, () => {
                                    this.loadModels()
                                })
                            },
                            showTotal: (total, range) => `共 ${total} 个, 第 ${range[0]}-${range[1]} 个`,
                        }}
                    />
                    {this.state.channelModal &&
                        <Modal visible title="渠道信息"
                            onOk={async () => {
                                await BannerService.updateChannel(channelModal);
                                this.setState({ channel: channelModal });
                                this.setState({ channelModal: undefined });
                            }}
                            onCancel={() => {
                                this.setState({ channelModal: undefined });
                            }}
                        >
                            <Form type="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
                                <Form.Item label="名称">
                                    <Input value={channelModal.name} disabled />
                                </Form.Item>
                                <Form.Item label="渠道ID">
                                    <Input value={channelModal.channelId} disabled />
                                </Form.Item>
                                {/* <Form.Item label="渠道类型">
                                    <Input value={channelTypeName ? channelTypeName : ""} disabled />
                                </Form.Item> */}
                                <Form.Item label="附加信息">
                                    <Input value={channelModal.attachInfo}
                                        onChange={e => {
                                            channelModal.attachInfo = e.target.value;
                                            this.setState(this.state);
                                        }}
                                    />
                                </Form.Item>
                            </Form>
                        </Modal>
                    }
                    {this.state.resourceModelData &&
                        <Modal visible title="资源位信息"
                            width="680px"
                            onOk={async () => {
                                if (!resourceModelData.name) { message.error("名称不能为空"); return; }
                                if (!resourceModelData.size) { message.error("尺寸不能为空"); return; }
                                if (!resourceModelData.cmcChannelId) { message.error("CMC Channel Id不能为空"); return; }
                                BannerService.updateModel(resourceModelData)
                                    .then(() => {
                                        message.success("保存成功");
                                        this.setState({ resourceModelData: undefined });
                                        delete window.temporaryModelId;
                                    });
                            }}
                            onCancel={() => {
                                this.setState({ resourceModelData: undefined });
                            }}
                        >
                            <Form type="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
                                <Form.Item label="类型">
                                    <Select
                                        placeholder=""
                                        allowClear
                                        value="1"
                                        showSearch
                                        disabled
                                    >
                                        <Option value="1">Banner</Option>
                                    </Select>
                                </Form.Item>
                                <Form.Item label="名称" required>
                                    <Input value={resourceModelData.name} onChange={e => { this.setState({ resourceModelData: { ...resourceModelData, name: e.target.value } }) }} />
                                </Form.Item>
                                <Form.Item label="尺寸" required>
                                    <Input value={resourceModelData.size} onChange={e => { this.setState({ resourceModelData: { ...resourceModelData, size: e.target.value } }) }} />
                                </Form.Item>
                                <Form.Item label="CMC Channel ID" required>
                                    <Input 
                                    value={resourceModelData.cmcChannelId}
                                    disabled={resourceModelData.cmcChannelId && isFromInterface}
                                    onChange={e => { this.setState({ resourceModelData: { ...resourceModelData, cmcChannelId: e.target.value } }) }} />
                                </Form.Item>
                            </Form>
                        </Modal>
                    }
                </Layout.Content>
            </Layout>
        );
    }
}

export default ModelList;
