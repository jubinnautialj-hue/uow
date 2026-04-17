import React from "react";
import FullGroupMenu from "./components/GroupMenu";
import { Layout, message, Table, Popover, Spin } from "@convertlab/c-design";
import _ from 'lodash';
import {Modal} from "antd";
import MmsService from "./services/mms";
import MassSendCmp from "./components/MassSendCom";
import Preview from './Template/Preview';
import SubmitInfo from './Template/SubmitInfo';
// constants
import { GROUP_TYPE, PUSH_STATUS } from "./constants/index";
import './TemplateList.less';

var TitleBar = require("@convertlab/ui-common").TitleBar;
var MainMenu = require("@convertlab/ui-common").MainMenu;

const MoveButton = FullGroupMenu.MoveButton;

const DIALOG_TYPE = {
    SEND_MMS: "send_mms",
    PREVIEW: "preview",
    SEND_LIST: "send_list",
};
class TemplateList extends React.Component {
    componentWillMount() {
        this.state = {
            lists: [],
            q: "",
            page: 1,
            folders: [],
            selectedFolder: { id: "ALL" },
            loading: true,
            selectedRowKeys: [],
            expandedRowKeys: [],
            searchText: "",
            groupMap: {},
            dialog: {},
            channelId: null,
            groupId: -1,
            listLoading: false
        };
    }

    componentDidMount() {
        this.loadTemplates();
    }


    loadTemplates = (query = this.state.q, page = this.state.page, folder = this.state.selectedFolder) => {
        this.setState({ loading: true });
        let groupId = folder.id;
        if (folder.id == "ALL") {
            groupId = -1;
        }
        if (folder.id == "NONE") {
            groupId = 0;
        }
        this.setState({ groupId });
        MmsService.templateList(query, page, groupId)
            .then(res => {
                if (res.errcode === 0) {
                    let lists = res.data.rows;
                    this.setState({
                        lists,
                        loading: false,
                        total: res.data.records
                    });
                } else {
                    message.error(`${res.errMessage}`);
                }
            })
            .catch(err => {
                console.error(err);
            })
    };

    refresh = (type, data) => {
        if (type == "move") {
            let { selectedRowKeys } = this.state;
            let folderId = data.folderId;
            let body = {
                templateIds: selectedRowKeys,
                groupId: folderId == "NONE" ? 0 : folderId
            };
            MmsService.changeGroup(body).then(res => {
                if (res.errcode === 0) {
                    const selectedFolder = data.items.find(item => item.id == data.folderId) || this.state.selectedFolder;
                    this.setState({
                        selectedFolder,
                        selectedRowKeys: [],
                        folders: data.items,
                        page: 1
                    }, this.loadTemplates);
                }
            });
        } else if (type == "click") {
            this.setState({
                selectedFolder: data.item,
                page: 1
            }, this.loadTemplates);
        } else {
            this.setState({ folders: data.items });
        }
    };

    getSendElement = (records) => {
        return (
            <div>
                已群发{records}次
            </div>
        );
    };

    getColumns = () => {
        const columns = [
            {
                title: "MessageName",
                dataIndex: "name",
                width: 120
            },
            {
                title: "SendType",
                dataIndex: "send_type",
                width: 100
            },
            {
                title: "Title",
                dataIndex: "title",
                width: 100
            },
            {
                title: "Text",
                width: 240,
                // fixed: 'left',
                render: (value, record) => {
                    return <div className="mms-send-content">
                        <div className="mms-send-content-img">
                            {record.imgUrl && <img src={record.imgUrl} />}
                        </div>
                        <div className="mms-send-content-main">
                            {/* <h className="mms-send-content-main-title">{record.title}</h> */}
                            <Popover content={record.text} arrowPointAtCenter 
                                overlayStyle={{maxWidth: record.text.length > 2000 ? '100%' : '50%', wordBreak: 'break-all'}}>
                                {record.text}
                            </Popover>
                        </div>
                    </div>
                }
            },
            {
                title: "Preview",
                width: 100,
                render: (value, record) => {
                    return (
                        <span onClick={() => this.openPreview(record)} style={{ color: "#1C69D4", cursor: "pointer" }}>Preview</span>
                    )
                }
            },
            {
                title: "VinsListName",
                width: 100,
                align: "center",
                dataIndex: "vinsListName"
            },
            {
                title: "CampaignId",
                width: 100,
                align: "center",
                dataIndex: "xcc_campaign_id"
            },
            {
                title: "visibleFrom - visibleTo",
                width: 160,
                align: "center",
                render: (date, record) => {
                    const { visibleFrom, visibleTo } = record;
                    const result = (
                        <div>
                            {visibleFrom ? moment(visibleFrom).format("YYYY-MM-DD") : ""}&nbsp; - &nbsp;
                            {visibleTo ? moment(visibleTo).format("YYYY-MM-DD") : ""}
                        </div>
                    );
                    return result;
                }
            },
            {
                title: "Creator/DateCreated",
                dataIndex: "dateCreated",
                width: 160,
                align: "center",
                render: (date, record) => {
                    const result = (
                        <div>
                            <div>{record.creator}</div>
                            {date ? moment(date).format("YYYY-MM-DD HH:mm:ss") : ""}
                        </div>
                    );
                    return result;
                }
            },
            {
                title: "Status",
                dataIndex: "status",
                width: 100,
                align: "center"
            },
            {
                title: "Operate",
                dataIndex: "action",
                width: 130,
                render: (value, record) => {

                    const { router } = this.props;
                    const buttons = [];
                    const isPlanned = record.status === PUSH_STATUS.PLANNED;
                    const isActive = record.status === PUSH_STATUS.ACTIVE;
                    const isDeleted = record.status === PUSH_STATUS.DELETED;
                    const isExpired = record.status === PUSH_STATUS.EXPIRED;
                    buttons.push({
                        icon: "edit",
                        text: "Edit",
                        disabled: isActive || isDeleted || isExpired,
                        onClick: () => {
                            router.push({ pathname: `template/${record.id}` });
                        }
                    });

                    buttons.push({
                        icon: "cl:th_fasong",
                        disabled: isActive || isDeleted || isExpired,
                        onClick: () => this.openSubmitDiag(record),
                        text: "Submit",
                    });

                    buttons.push({
                        icon: "cl:tuichu",
                        disabled: isPlanned || isDeleted || isExpired,
                        onClick: () => this.openWithdrawDiag(record),
                        text: "Withdraw",
                    });



                    buttons.push({
                        text: "Delete",
                        disabled: isActive || isDeleted || isExpired,
                        danger: true,
                        icon: "delete",
                        popUp: {
                            title: `确定要删除车机消息吗?`,
                            onConfirm: () => {
                                MmsService.deleteTemplate(record.id).then(res => {
                                    if (res.errcode === 0) {
                                        message.success("成功删除");
                                        // FolderService.moveTo(0, [record.id], 'mms')
                                        this.loadTemplates();
                                        this.moveButton.refreshMenu();
                                    } else {
                                        message.error(`删除失败${res.errMessage}`);
                                    }
                                });
                            }
                        }
                    });
                    return <Table.TableButton buttons={buttons} />;
                }
            },
            {
                title: "Sent",
                dataIndex: "vinsTotal",
                width: 100
            },
            {
                title: "Downloads",
                dataIndex: "downloads",
                width: 100
            },
            {
                title: "Opens",
                dataIndex: "opens",
                width: 100
            },
            {
                title: "ActionsTaken",
                dataIndex: "actionsTaken",
                width: 100
            },
            {
                title: "Deletions",
                dataIndex: "deletions",
                width: 100
            }
        ];
        return columns;
    };

    openSubmitDiag = record => {
        this.setState({
            dialogVisible: true,
            dialogType: DIALOG_TYPE.SEND_MMS,
            dialogTypeProps: { record: record }
        });
    };

    openWithdrawDiag = record => {
        Modal.confirm({
            title: "Confirm",
            content: "You are about to withdraw this message.Do you want to continue?",
            onOk: () => {
                MmsService.withDrawTemplate(record.id).then(res => {
                    if (res.errcode === 0) {
                        message.success('withDraw success');
                        this.loadTemplates();
                    } else {
                        message.error('withDraw fail');
                    }
                })
            },
            okText: 'Withdraw message',
            cancelText: 'Cancel',
        });

    };


    openPreview = record => {
        this.setState({
            // dialogVisible: true,
            dialogType: DIALOG_TYPE.PREVIEW,
            dialogTypeProps: { record }
        });
    }

    showMassList = record => {
        this.setState({
            // dialogVisible: true,
            dialogType: DIALOG_TYPE.SEND_LIST,
            dialogTypeProps: { record }
        });
    }

    onClose = () => {
        this.setState({
            // dialogVisible: false,
            dialogType: null,
            dialogTypeProps: {}
        });
    };

    updateVinsListName = (name) => {
        this.setState({
          vinsListName: name
        });
    };

    updateVinsListType = (vinsListId) => {
        this.setState({
          vinsListId: vinsListId
        });
    };

    updateSendType = (type) => {
        this.setState({
          sendType: type
        });
    };

    onOk = _.debounce(() => {
        if (!this.state.sendType) {
            message.error('Please select send type');
            return;
        }
        if (!this.state.vinsListId && this.state.sendType !== 'flow')  {
            message.error('Please select vins');
            return;
        }
        const { record } = this.state.dialogTypeProps || {};
        const params = {vinsListId: this.state.vinsListId, sendType: this.state.sendType, vinsListName: this.state.vinsListName};
        MmsService.submitTemplate(params, record.id).then(res => {
            if (res.errcode === 0) {
                this.onClose();
                message.success('submit success');
                this.loadTemplates();
            } else {
                if (res.errcode === 4) {
                    message.error(res.errmsg);
                } else {
                    message.error("submit fail");
                }
            }
            this.setState({listLoading: false});
        })
    }, 500);


    renderDialog = () => {
        const {
            dialogType,
            dialogTypeProps,
            // quota 
        } = this.state;
        const { record } = dialogTypeProps || {};
        switch (dialogType) {
            case DIALOG_TYPE.SEND_MMS:
                return (
                    <Modal
                        visible={true}
                        title="Submit message"
                        className="mms-send-dialog"
                        onOk={this.onOk}
                        onCancel={this.onClose}
                        >
                        <SubmitInfo record={record} updateVinsListName={this.updateVinsListName} updateVinsListType={this.updateVinsListType} updateSendType={this.updateSendType}/>
                    </Modal>
                );
            case DIALOG_TYPE.PREVIEW:
                const { title, text, imgUrl, isCall, callValue } = record;
                return (
                    <Modal
                        visible={true}
                        title={record.name}
                        className="mms-send-dialog"
                        onCancel={this.onClose}
                        footer={false}>
                        <Preview title={title} text={text} imgUrl={imgUrl} callValue={callValue} isCall={isCall} showDetail={false} />
                    </Modal>
                );
            case DIALOG_TYPE.SEND_LIST:
                return (
                    <Modal
                        visible={true}
                        title={`${record.internalTitle}-群发记录`}
                        width={750}
                        maskClosable={true}
                        closable={true}
                        footer={null}
                        className="mms-send-list"
                        onCancel={this.onClose}
                    >
                        <MassSendCmp
                            record={record}
                        />
                    </Modal>
                );
        }
    };

    onChangeSelectedRowKeys = (selectedRowKeys) => this.setState({ selectedRowKeys });

    search = q => {
        this.setState({ q, page: 1 }, () => {
            this.loadTemplates(q);
        });
    };

    render() {
        const { router } = this.props;
        const { folders, selectedFolder, loading, lists, selectedRowKeys, page, total, groupId } = this.state;
        const tableActions = [];
        tableActions.push({
            text: 'New Campaign',
            icon: 'plus-circle',
            onClick: () => {
                // if (channel.error) {
                //     message.error("请联系管理员配置通道！")
                //     return
                // }
                router.push(`template/?groupId=${groupId}`);
            },
        });
        return (
            <Layout>
                <Layout>
                    <Layout.Sider>
                        <FullGroupMenu
                            selectedKey={selectedFolder.id}
                            data={folders}
                            loading={loading}
                            type={GROUP_TYPE}
                            refresh={this.refresh}
                        />
                    </Layout.Sider>
                    <Layout.Content>
                        <Spin spinning={this.state.listLoading}>
                            <Table
                                expandIcon={false}
                                expandIconAsCell={false}
                                tableActions={tableActions}
                                className="mms-send-list-table"
                                searchOptions={
                                    {
                                        placeholder: "搜索车机消息内容",
                                        onSearch: this.search
                                    }
                                }
                                rowSelection={{
                                    selectedRowKeys: selectedRowKeys,
                                    onChange: this.onChangeSelectedRowKeys,
                                    rowActions: [
                                        <MoveButton
                                            moveIds={selectedRowKeys}
                                            type={GROUP_TYPE}
                                            refresh={this.refresh}
                                            data={folders}
                                            ref={node => this.moveButton = node}
                                        />
                                    ],
                                }}
                                rowKey="id"
                                columns={this.getColumns()}
                                scroll={{ x: 1600 }}
                                dataSource={lists}
                                pagination={{
                                    current: page,
                                    total: total,
                                    size: 10,
                                    onChange: (page) => {
                                        this.setState({ page }, () => {
                                            this.loadTemplates()
                                        })
                                    },
                                    showTotal: (total, range) => `共 ${total} 个, 第 ${range[0]}-${range[1]} 个`,
                                }}
                            />
                        </Spin>
                        {this.renderDialog()}
                    </Layout.Content>
                </Layout>
            </Layout>
        );
    }
}

export default TemplateList;
