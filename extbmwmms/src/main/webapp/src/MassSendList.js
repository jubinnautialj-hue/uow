import React from "react";
import { Col, message, Row, DatePicker, Table,Icon,Progress,Button,Radio } from "antd";
import MmsService from "./services/mms";
import { IconButton,Modal } from "@convertlab/uilib";
import { NumberLink } from './constants/utils'
import moment from "moment";

const RangePicker = DatePicker.RangePicker;
const RadioGroup = Radio.Group;

export default class MassSendList extends React.Component {

  componentWillMount() {
    this.state = {
      lists: [],
      templateList: {},
      page: 1,
      sendCount: 0,
      successRate: "",
      monthUploadId: "",
      customerUploadId:"",
      dateFrom: '',
      dateEnd: '',
      uploadType:"batch"
    };
    this.getReport();
    this.getMonthData();
  }

  getReport = (page = this.state.page) => {
    MmsService.massSendList(page).then(res => {
      let lists = res.rows;
      this.setState({ lists,total: res.records });
    });
  };

  getMonthData = () => {
    let myDate = new Date();
    let tYear = myDate.getFullYear();
    let tMonth = myDate.getMonth() + 1;
    if (tMonth.toString().length == 1) {
      tMonth = "0" + tMonth;
    }
    let type = tYear + "-" + tMonth;


    MmsService.monthSendList().then(res => {
      let item = res.find(v => v.statValue == type);
      let successRate = item ? ((item.batchDeliveredCount) / (item.batchCount)) : 0
      this.setState({
        sendCount: item ? item.batchCount : 0,
        successRate: item ?  (successRate * 100).toFixed(2) + "%" : 0,
        monthUploadId: item ? item.uploadId : "",
        customerUploadId:item ? item.replyUploadId : ""
      });
    });
  };

  getTemplate = (templatesIds) => {
    MmsService.getTemplate(templatesIds.join(",")).then(res => {
      let templateList = {};
      res.map(item => {
        templateList[item.id] = item;
      });
      this.setState({ templateList });
    });
  };

  upload = record => {
    this.setState({ step:1 })
    let data = {
      type:"batch",
      taskContent:{
        uploadType:"batch",
        status:"all",
        batchId:record.batchId
      }
    }
    MmsService.createTask(data).then(res => {
      this.pollingTask(res.id)
    })
    // let now = new Date()
    // if(now.getTime()- new Date(moment(record.sendDate)).getTime() > 5*24*60*60*1000){
    //   this.setState({ step: 2, attachmentId: record.uploadId });
    // }else {
    // }
  }

  pollingTask = id => {
    MmsService.getTask(id).then(res => {
      if(res.sendStatus == "success"){
        this.setState({ step: 2, attachmentId: res.uploadId });
      }else if(res.sendStatus == "failed"){
        this.setState({ step: 2, attachmentId: "" });
      } else {
        setTimeout(() => {
          this.pollingTask(id);
        }, 5000);
      }
    })
  }

  getColumns = () => {
    const columns = [
      {
        title: "彩信名称",
        dataIndex: "name",
        className: "width10em",
        render: (value, record) => {
          let meta = JSON.parse(record.meta);
          return meta.mmsName;
        }
      },
      {
        title: "发送批次",
        className: "width10em",
        dataIndex: "batchId",
        render: (value, record) => {
          return value;
        }
      },
      {
        title: "发送总数",
        className: "width10em",
        dataIndex: "sendCount",
        render: (value,record) => {
          return (
            <NumberLink record={record} type="cp_mms_event_send_mms" number="sendCount"></NumberLink>
          )
        }
      },
      {
        title: "发送到达总数",
        className: "width10em",
        dataIndex: "deliveredCount",
        render: (value,record) => {
          return <NumberLink record={record} type="cp_mms_event_mms_delivered" number="deliveredCount"></NumberLink>
          // return value;
        }
      },
      {
        title: "成功率",
        className: "width10em",
        render: (value, record) => {
          let sum = (record.deliveredCount) / (record.sendCount);
          return (sum * 100).toFixed(2) + "%";
          // return sum.toFixed(2)
        }
      },
      {
        title: "发送对象/发送时间",
        className: "width10em batchRecord",
        render: (value, record) => {
          return (
            <span>
              <a href={`/application/targetgroup/index.html#/view/${record.listId}`} target="_blank"> {JSON.parse(record.meta).groupName}</a>
              <br/>
              {moment(record.sendDate).format("YYYY-MM-DDTHH:mm:ss")}
            </span>
          );
        }
      }
    ];
    return columns.concat({
      title: "操作",
      dataIndex: "action",
      className: "width5em",
      render: (value, record) => {

        return (
          <a
            onClick = {() => this.upload(record)}
            className="download-icon"
          >
            <Icon type="download"/>&nbsp;
            下载
          </a>
        );
      }
    });
  };

  uploadList = () => {
    // MmsService.testUploadId().then(res => {})
    // let a = { "threshold":79,"mobile":"18252062352","enabled":true }
    // MmsService.getMonthData().then(res => {})
    MmsService.setJekins({ count:54 }).then(res => {

    })
    // MmsService.sendQuota(a).then(res => {})
    // let data = {
    //   batchId:"M1_f07a_t26"
    // }
    // MmsService.sendFlow(data).then(res => {})
    // MmsService.getReport().then(res => {
    //
    // })

    // MmsService.getTdReport().then(res => {})

    // MmsService.testUploadId().then(res => {})
  };

  onCancel = () => this.setState({ step:null })

  chooseUpload = () => this.setState({ chooseUpload:true })

  updateRange = (range) => {
    const dateFrom = moment(range[0]).format('YYYY-MM-DD HH:mm:ss');
    const dateEnd = moment(range[1]).format('YYYY-MM-DD HH:mm:ss');
    this.setState({
      dateFrom,
      dateEnd
    })
  }

  validate = () => {
    const { dateFrom, dateEnd } = this.state;
    let errMsg = '';
    if (!dateFrom || !dateEnd) {
      errMsg = '请选择发送日期';
    }
    if (errMsg) {
      message.warning(errMsg);
      return false;
    }
    return true;
  }

  onOk = () => {
    if (!this.validate()) return true;
    const { dateFrom, dateEnd,uploadType } = this.state;
    let data = {
      type:"batch",
      taskContent:{
        uploadType:uploadType,
        status:"all",
        dateFrom,
        dateTo:dateEnd
      }
    }
    MmsService.createTask(data).then(res => {
      this.setState({
        chooseUpload:false,
        step:1
      })
      this.pollingTask(res.id)
    })
  }


  render() {

    const { router } = this.props;
    const { lists, sendCount, successRate, monthUploadId,customerUploadId,
      page,total,step,attachmentId,chooseUpload,dateFrom,dateEnd,uploadType } = this.state;

    const rangeValue = dateFrom && dateEnd ? [moment(dateFrom), moment(dateEnd)] : null;


    let title,content

    if(step == 1){
      title = '导出中';
      content = (
        <div>
          <p>请稍后...</p>
          <Progress status="active" percent={80} />
        </div>
      );
    }

    if(step == 2){
      title = '导出完成';
      if (attachmentId > 0) {
        content = (
          <div>
            <p>导出完成，请点击按钮下载文件。</p>
            <a href={'/file/download/' + attachmentId} className="btn btn-primary">下载文件</a>
          </div>
        );
      } else {
        content = '导出失败';
      }
    }

    const modalOpt = {
      // onOk: this.onConfirm,
      okText: '确定',
      cancelText: "关闭",
      onCancel: this.onCancel,
      title
    };

    return (
          <div className="mass-send-record">
            <div className="cl-panel">
              <Table
                title={() => (
                  <Row type="flex" align="middle" gutter={16}>
                    <Col>
                      本月发送总数 : {sendCount}条 &nbsp; &nbsp; &nbsp;成功率:{sendCount==0 ? 0:successRate}
                    </Col>
                    <Col className="download-month" style={{ flex:"1" }}>
                      <Button
                        onClick={this.chooseUpload}
                        type="primary">下载发送报告</Button>
                    </Col>
                  </Row>
                )}
                rowKey="id"
                columns={this.getColumns()}
                dataSource={lists}
                className="report-list"
                pagination={{
                  current: page,
                  total: total,
                  size: 10,
                  onChange: (page) => {this.setState({ page },() => {this.getReport()})},
                  // showTotal: (total, range) => `共 ${total} 个, 第 ${range[0]}-${range[1]} 个`,
                }}
              />
            </div>
            {/*<div onClick={this.uploadList}>后门</div>*/}
            {/*<a href='https://app.dmhub.cn/application/page/pages.html#/'>sdfgdfg</a>*/}
            {
              step &&
              <Modal {...modalOpt}>
                {content}
              </Modal>
            }
            {
              chooseUpload &&
                <Modal
                  onOk={this.onOk}
                  okText='确定'
                  cancelText="取消"
                  onCancel = {() => this.setState({ chooseUpload:false })}
                  title = '下载发送报告'
                >
                  <div style={{ color:"#999" }}>请您可以筛选发送日期，下载彩信群发报告或客户回复明细报告</div>
                  <Row type="flex" align="middle" style={{ marginBottom: 15 }}>
                    <Col span={5}>发送日期</Col>
                    <Col span={19}>
                      <RangePicker
                        format={'YYYY/MM/DD'}
                        value={rangeValue}
                        showTime={{
                          defaultValue: [moment('00:00:00', 'HH:mm:ss'), moment('23:59:59', 'HH:mm:ss')]
                        }}
                        onChange={this.updateRange}
                      />
                    </Col>
                  </Row>
                  <Row type="flex" align="middle" style={{ marginBottom: 15 }}>
                    <Col span={5}>报告类型</Col>
                    <Col span={19}>
                      <RadioGroup value={uploadType} onChange={(e) => this.setState({ uploadType: e.target.value })}>
                        <Radio value="batch">彩信群发报告</Radio>
                        <Radio value="reply">客户回复明细报告</Radio>
                      </RadioGroup>
                    </Col>
                  </Row>
                </Modal>
            }
          </div>
    );
  }
}
