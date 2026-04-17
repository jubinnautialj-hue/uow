import React from "react";
import { TitleBar } from "@convertlab/ui-common";
import LeftMenu from "./components/LeftMenu";
import { MainMenu } from "@convertlab/ui-common";
// import { GroupMenu } from "@convertlab/ui-common";
import FullGroupMenu from "./components/GroupMenu";
import { Tooltip, Row, Icon, Table, Col, Spin, message,Badge,Modal,Button } from "antd";
import { SearchInput, IconButton } from "@convertlab/uilib";
import { mailHref, base64 } from "./constants/index";
import Threshold from "./components/Threshold";
import MmsService from "./services/mms";
import MassSendCmp from "./components/MassSendCom";
import SendingDialog from "./components/SendingDialog";
import ConsumeDialog from "./components/ConsumeDialog";

const MoveButton = FullGroupMenu.MoveButton;

const DIALOG_TYPE = {
  SEND_MMS: "send_mms",
  CONSUME: "consume",
  PREVIEW:"preview"
};

const previewItem = (data) => {
  if(data.page.text){
    return (<li style={{ whiteSpace:"pre-line",marginBottom:"5px",color:"#444" }}>{data.page.text}</li>)
  }else{
    let val = "data:image/"+data.page.img.type+"png;base64," + data.page.img.val
    return(
      <li style={{ marginBottom:"5px" }}>
        <img style={{ maxWidth:"300px" }} src={val}></img>
      </li>
    )
  }
}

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
      quota: 0
    };
    this.loadTemplates();
  }


  loadTemplates = (props = this.props, query = this.state.q, page = this.state.page, folder = this.state.selectedFolder) => {
    this.setState({ loading: true });
    let groupId = folder.id;
    if (folder.id == "ALL") {
      groupId = -1;
    }
    if (folder.id == "NONE") {
      groupId = 0;
    }
    MmsService.templateList(query, page, groupId).then(data => {
      let lists = data.rows;
      let msgIds = lists.map(item => item.id);
      if (msgIds.length > 0) {
        this.getMassSend(msgIds);
      }
      this.setState({ lists, loading: false, total: data.records, loadingSendCount: false });
    });
    this.loadMount();
  };

  loadMount = () => {
    MmsService.remainMount().then(res => {
      if (res.code == "success") {
        this.setState({ quota: res.number });
      }
    });
  };

  getMassSend = (msgIds) => {
    MmsService.getMassSend(msgIds.join(",")).then(res => {
      if (res.code == "success") {
        let massSendList = {};
        msgIds.map(id => {
          massSendList[id] = res.list.filter(item => item.templateId == id);
        });
        this.setState({ massSendList, loadingSendCount: true });
      }
    });
  };


  getRightButtons = () => {
    const { router,channel } = this.props;
    const right_buttons = [];
    right_buttons.push({
      txt: "新建彩信",
      type: "plus",
      fn: () => {
        if(channel.error){
          message.error("请联系管理员配置通道！")
          return
        }
        router.push("template/")
      }
      // fn: () => this.createTemplate()
    });

    return right_buttons;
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
        if (res.code == "success") {
          const selectedFolder = data.items.find(item => item.id == data.folderId) || this.state.selectedFolder;
          this.setState({
            selectedFolder,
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

  onExpandedRowsChange = (recordId) => {
    const { expandedRowKeys } = this.state;

    if (expandedRowKeys.indexOf(recordId) > -1) {
      this.setState({ expandedRowKeys: expandedRowKeys.filter(id => id != recordId) });
    } else {
      this.setState({ expandedRowKeys: expandedRowKeys.concat(recordId) });
    }
  };

  getColumns = () => {
    const columns = [
      { title: "彩信名称", dataIndex: "name", className: "width10em" },
      {
        title: "类型",
        className: "width10em",
        dataIndex: "type",
        render: (value) => {
          return value == "notification" ? "通知类" : "营销类";
        }
      },
      {
        title: "状态",
        className: "width10em",
        dataIndex: "status",
        render: (value) => {
          let reason = {
            status:"default",
            text:"草稿"
          }
          if(value == "pass"){
            reason.status = 'success';
            reason.text = '审核通过';
          }
          return <Badge {...reason} />;
        }
      },
      {
        title: "彩信大小",
        className: "width10em",
        dataIndex: "status",
        render: (value, record) => {
          let meta = JSON.parse(record.meta);
          if (meta && meta.size) {
            let size = meta.size;
            return size ?
              size < 1024 ?
                "不到1K" :
                `${Math.floor(size / 1024)}K` :
              "0";
          }
          return "";
        }
      },
      {
        title: "彩信预览",
        className: "width10em",
        render: (value,record) => {
          return (
            <span onClick={() => this.openPreview(record)}  style={{ color:"#1C69D4",cursor:"pointer" }}> 预览彩信</span>
          )
        }
      },
      {
        title: "群发记录",
        // className: "width10em batchRecord",
        render: (value, record) => {
          const { massSendList, loadingSendCount } = this.state;
          if (!loadingSendCount) {
            return <Spin size="small"/>;
          } else {
            let sendList = massSendList[record.id];
            if (sendList.length === 0) {
              return "--";
            } else {
              let scheduleList = sendList.filter(item => item.status == "ready" && JSON.parse(item.meta).timeType != "now");
              let successList = sendList.filter(item => item.status == "success");
              let sendingList = sendList.filter(item => item.status == "sending"|| (JSON.parse(item.meta).timeType == "now" && item.status == "ready"));
              const textArr = [];
              if (scheduleList.length > 0) {
                textArr.push(`定时中 ${scheduleList.length} 次`);
              }
              if (successList.length > 0) {
                textArr.push(`已发送 ${successList.length} 次`);
              }
              if (sendingList.length > 0) {
                textArr.push(`正在发送 ${sendingList.length} 次`);
              }
              return (
                <span  onClick={() => this.onExpandedRowsChange(record.id)}>
                  {
                    textArr.map(text => <a style={{ display:"block" }}>{text}</a>)
                  }
                </span>
              );
            }
          }
        }
      },
      {
        title: "创建人/创建时间",
        dataIndex: "dateCreated",
        className: "width5em",
        align: "center",
        render: (date, record) => {
          const result = (
            <div style={{ whiteSpace: "nowrap" }}>
              {record.createName} <br/>
              {date ? moment(date).format("YYYY-MM-DDTHH:mm:ss") : ""}
            </div>
          );
          return result;
        }
      }
    ];
    return columns.concat({
      title: "操作",
      dataIndex: "action",
      className: "width5em",
      render: (value, record) => {
        const buttons = [];

        const sendButton = {
          icon: " fa fa-paper-plane-o",
          disabled: record.status != "pass",
          onClick: () => this.openEditDiag(record),
          text: "发送彩信"
        };

        const deleteButton = {
          text: "删除",
          danger: true,
          icon: "close",
          // disabled: loading || !this.deletable,
          popUp: {
            title: `确定要删除彩信模板吗?`,
            onConfirm: () => {
              MmsService.deleteTemplate(record.id).then(res => {
                if (res.code == "success") {
                  message.success("成功删除");
                  this.loadTemplates();
                  this.moveButton.refreshMenu();
                }
              });
            }
          }
        };
        const { router } = this.props;

        const editButton = {
          icon: "edit",
          text: "编辑",
          disabled: record.status == 'pass',
          onClick: () => router.push(`template/${record.id}`)
        };
        //
        const copyButton = {
          text: "复制",
          icon: "copy",
          // disabled: loading,
          onClick: () => {
            console.log(record)
            router.push({
              pathname:"template/",
              state:record
            })
          }
        };

        buttons.push(sendButton);
        buttons.push(editButton);
        buttons.push(copyButton);
        buttons.push(deleteButton);

        return (
          <div style={{ whiteSpace: "nowrap" }}>
            {buttons.map((btn, index) => <IconButton {...btn} key={index}/>)}
          </div>
        );
      }
    });
  };

  renderTitle = () => {
    const { quota } = this.state;
    return (
      <Row type="flex" align="middle" justify="space-between" className="mms-template-list-title cl-panel">
        <Row type="flex" align="middle" gutter={16}>
          <Col><Icon type=" icon-yuliang"/></Col>
          <Col>剩余彩信配额: <strong className={quota > 0 ? "active" : "error"}>{quota}</strong> 条</Col>
          <a href="javascript:;" className="text-dec-none" style={{ paddingRight: 0 }}
             onClick={this.showConsumeDialog}
          >
            配额明细</a>
          <span style={{ padding: "0 4px" }}>|</span>
          <Tooltip
            trigger='click'
            title={
              <div>
                发邮件至
                <a href={mailHref}>success@convertlab.com</a>，
                联系充值
              </div>
            }
            placement="bottom"
            mouseLeaveDelay={0.5}
          >
            <Icon type=" icon-chongzhi"/>
            <a href="javacript:;" className="text-dec-none">联系充值</a>
          </Tooltip>
        </Row>
        <Threshold type="mms"/>
      </Row>
    );
  };

  expandedRowRender = (record) => {
    const sendRecords = this.state.massSendList[record.id];

    return (
      <MassSendCmp
        sendRecords={sendRecords}
        // tenantId={this.props.user.tenantId}
        // refreshData={this.refreshData}
      />
    );
  };

  openEditDiag = record => {
    this.setState({
      dialogVisible: true,
      dialogType: DIALOG_TYPE.SEND_MMS,
      dialogTypeProps: { record: record }
    });

  };

  showConsumeDialog = () => {
    this.setState({
      dialogVisible: true,
      dialogType: DIALOG_TYPE.CONSUME,
      dialogTypeProps: {}
    });
  };

  openPreview = record => {
    this.setState({
      dialogVisible: true,
      dialogType: DIALOG_TYPE.PREVIEW,
      dialogTypeProps: { record }
    });
  }

  onClose = () => {
    this.setState({
      dialogVisible: false,
      dialogType: null,
      dialogTypeProps: {}
    });
  };

  renderDialog = () => {
    const { dialogType, dialogTypeProps,quota } = this.state;
    switch (dialogType) {
      case DIALOG_TYPE.SEND_MMS:
        return (
          <SendingDialog
            loadTemplates={this.loadTemplates}
            onClose={this.onClose}
            quota={quota}
            dialogTypeProps={dialogTypeProps}
          />
        );
      case DIALOG_TYPE.CONSUME:
        return (
          <ConsumeDialog
            onClose={this.onClose}
            // dialogTypeProps={dialogTypeProps}
          />
        );
      case DIALOG_TYPE.PREVIEW:
        const { record } = dialogTypeProps
        let content = JSON.parse(record.content)
        return (
          <Modal
            visible={true}
            title={
              <span style={{ display:"flex",alignItems:"center",color:"#a2b4be",fontSize:"14px" }}>
              <Icon style={{ marginRight:"10px" }} type="eye" />
                {record.name}预览
            </span>
            }
            width={350}
            closable={false}
            footer={
              <Button
                style={{ backgroundColor:"#1C69D4",
                  borderColor: "#1C69D4",
                color:"#fff" }}
                onClick={this.onClose}>确定</Button>}
            className="mms-preview"
          >
            <div style={{ maxHeight:"500px",
              // height:"500px",
              overflowY:"scroll" }}>
              <li style={{ color:"#444",marginBottom:"5px" }}>来自{record.sign}:{content.subject}</li>
              {
                content.pages.map(item => previewItem(item))
              }
            </div>
          </Modal>
        )
    }
  };

  onChangeSelectedRowKeys = (selectedRowKeys) => this.setState({ selectedRowKeys });

  search = q => {
    this.setState({ q }, () => {
      this.loadTemplates();
    });
  };

  render() {
    const { router } = this.props;
    const { folders, selectedFolder, loading, lists, expandedRowKeys, selectedRowKeys, page, total } = this.state;

    return (
      <div className="cl-layout">
        <MainMenu/>
        <TitleBar title={{ txt: "彩信" }} right_buttons={this.getRightButtons()}/>
        <div className="cl-layout-content">
          <LeftMenu router={router} selectedKey="templates">
            <FullGroupMenu
              selectedKey={selectedFolder.id}
              data={folders}
              loading={loading}
              type="mms"
              refresh={this.refresh}
            />
          </LeftMenu>
          <div className="cl-layout-page">
            {this.renderTitle()}
            <div className="cl-panel">
              <Row className="cl-panel-head" type="flex" justify="space-between">
                <Col>
                  <Row type="flex" gutter={16}>
                    <Col>
                      <SearchInput
                        placeholder="搜索彩信名称或彩信内容"
                        onSearch={(q) => this.search(q)}
                      />
                    </Col>
                    <MoveButton
                      moveIds={selectedRowKeys}
                      type="mms"
                      refresh={this.refresh}
                      data={folders}
                      ref={node => this.moveButton = node}
                    />
                  </Row>
                </Col>
              </Row>
              <Table
                expandIcon={false}
                expandIconAsCell={false}
                expandRowByClick={true}
                expandedRowRender={this.expandedRowRender}
                expandedRowKeys={expandedRowKeys}
                // loading={loading}
                rowSelection={{
                  selectedRowKeys: selectedRowKeys,
                  onChange: this.onChangeSelectedRowKeys
                }}
                rowKey="id"
                columns={this.getColumns()}
                dataSource={lists}
                pagination={{
                  current: page,
                  total: total,
                  size: 10,
                  onChange: (page) => {this.setState({ page },() => {this.loadTemplates()})},
                  showTotal: (total, range) => `共 ${total} 个, 第 ${range[0]}-${range[1]} 个`,
                }}
              />
            </div>
            {/*<div className="mms-template-list-table">*/}
            {/*</div>*/}
          </div>
        </div>
        {this.renderDialog()}
      </div>
    );
  }
}

export default TemplateList;
