import _ from 'lodash';
import React from "react";
import FullGroupMenu from "./components/GroupMenu";
import { Layout, Table, message, Badge, Modal, Form, Input, Select } from "@convertlab/c-design";
import BannerService from "./services/banner";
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
            // 赵松为了解决安全部门提出的安全扫描问题，临时加了接口返回异常的数据格式(不论什么错误，都返回400，不合理，后续再优化)
            if (data.errcode === '400') {
                message.error(data.errmessage);
            } else {
                let lists = data.rows;
                this.setState({ lists, loading: false, total: data.records });
                data.rows.forEach(row => {
                    BannerService.resourceList({ popupKey: row.bannerKey, page: 1, rows: 999 })
                        .then(response => {
                            row.resources = response.rows;
                            this.setState(this.state);
                        });
                })
            }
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
                render: (value) => { return value === 'flow' ? '自动流弹窗' : '群发弹窗' }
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
                render: (value, record) => {
                    value = value && _.sortBy(value, value => value.index);
                    return value?.[0] ? <img src={value[0].fileUrl} /> : '-'
                }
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
                        record.type === 'flow' ? '发布' : value === 'P' ? "发布" : "草稿"
                    }
                />
            }
        ];
        return columns.concat({
            title: "操作",
            dataIndex: "action",
            className: "width5em",
            render: (value, record) => {

                const { router } = this.props;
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
                    // router.push(`/channel/${this.props.router.params.id}/model/${record.id}`)
                });
                buttons.push({
                    icon: "cl:th_fasong",
                    disabled: record.status !== 'D' || !record.resources?.length,
                    confirm: {
                        title: "确定要发布资源位吗？",
                        disabled: record.status !== 'D' || !record.resources?.length,
                        onConfirm: () => {
                            // todo 同一渠道下只能有一个发布状态的资源位
                            if (record.resources.some(
                                resource => Date.parse(resource.startTime) < Date.now()
                            )) {
                                message.error("弹窗有效期不得早于发布时间");
                                return;
                            }
                            BannerService.updateModel({ ...record, status: 'P', type: '弹窗' }).then(res => {
                                if (res.code === 20003) {
                                    message.error(`${res.msg}`);
                                    return;
                                }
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
                // router.push(`/channel/${this.props.params.id}/model/`)
                // BannerService.createModel({
                //     channelId: this.props.params.id,
                //     name: '',
                //     status: 'D'
                // }).then(data => {
                this.setState({
                    resourceModelData: {},
                    isFromInterface: false
                });
                // window.temporaryModelId = data.id;
                // });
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
                                <Form.Item label="渠道名称">
                                    <Input value={channelModal.name} disabled />
                                </Form.Item>
                                <Form.Item label="渠道ID">
                                    <Input value={channelModal.channelId} disabled />
                                </Form.Item>
                                <Form.Item label="渠道附加信息">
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
                                if (!resourceModelData.type) { message.error("类型不能为空"); return; }
                                if (!resourceModelData.name) { message.error("名称不能为空"); return; }
                                if (!resourceModelData.mzCm) { message.error("CMC Channel Id不能为空"); return; }
                                if (!resourceModelData.id) {
                                    BannerService.createModel({
                                        channelId: this.props.params.id,
                                        name: '',
                                        status: 'D'
                                    }).then(data => {
                                        this.setState({
                                            resourceModelData: data,
                                            isFromInterface: false
                                        }, () => {
                                            BannerService.updateModel({ ...data, ...resourceModelData })
                                            .then(() => {
                                                message.success("保存成功");
                                                this.setState({ resourceModelData: undefined });
                                                this.loadModels();
                                                delete window.temporaryModelId;
                                            });
                                        });
                                        window.temporaryModelId = data.id;
                                    });
                                } else {
                                    BannerService.updateModel(resourceModelData)
                                    .then(() => {
                                        message.success("保存成功");
                                        this.setState({ resourceModelData: undefined });
                                        this.loadModels();
                                        delete window.temporaryModelId;
                                    });
                                }
                            }}
                            onCancel={() => {
                                this.setState({ resourceModelData: undefined });
                            }}
                        >
                            <Form type="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
                                <Form.Item label="类型" required>
                                    <Select
                                        placeholder=""
                                        allowClear
                                        value={resourceModelData.type}
                                        disabled={isFromInterface && resourceModelData.type}
                                        onChange={(value) => this.setState({ resourceModelData: { ...resourceModelData, type: value } })}
                                        showSearch
                                    >
                                        <Option value="mass-send">群发弹窗</Option>
                                        <Option value="flow">自动流弹窗</Option>
                                    </Select>
                                </Form.Item>
                                <Form.Item label="名称" required>
                                    <Input value={resourceModelData.name} onChange={e => { this.setState({ resourceModelData: { ...resourceModelData, name: e.target.value } }) }} />
                                </Form.Item>
                                <Form.Item label="CMC Channel ID" required>
                                    <Input
                                        value={resourceModelData.mzCm}
                                        disabled={resourceModelData.mzCm && isFromInterface}
                                        onChange={e => { this.setState({ resourceModelData: { ...resourceModelData, mzCm: e.target.value } }) }} />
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
