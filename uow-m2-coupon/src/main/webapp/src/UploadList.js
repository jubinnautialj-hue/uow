import React from "react";
import { Col, message, Row, DatePicker, Table,Icon,Badge,Button,Radio } from "antd";
import MmsService from "./services/mms";
import { IconButton,Modal,Select } from "@convertlab/uilib";
import { NumberLink } from './constants/utils'
import moment from "moment";

const RangePicker = DatePicker.RangePicker;
const RadioGroup = Radio.Group;

export default class UploadList extends React.Component {

  componentWillMount() {
    this.state = {
      mmsLists:[],
      lists:[],
      loadingMms:true,
      selectMms:{},
      status:"failed",
      dateFrom: '',
      dateEnd: '',
      page:1,
    };
    this.getMmsList();
    this.getTaskList()
    // this.getMonthData();
  }

  getTaskList = (page=this.state.page) => {
    MmsService.taskList(page).then(res => {
      this.setState({
        lists:res.rows,
        total: res.records
      })
    })
  }

  getMmsList = () => {
    MmsService.templateList("",1,-1,10,"pass").then(res => {
      const mmsLists = res.rows.map(item => {
        return {
          label:item.name,
          value:item.id,
          campaignUuid:item.campaignUuid
        };
      })
      this.setState({ mmsLists,loadingMms:false })
    })
  }

  getColumns = () => {
    const columns = [
      {
        title: "筛选发送日期",
        dataIndex: "name",
        className: "width10em",
        render: (value, record) => {
          let taskContent = JSON.parse(record.taskContent)
          return <div>
            {moment(taskContent.dateFrom).format("YYYY-MM-DD")} ~ {moment(taskContent.dateTo).format("YYYY-MM-DD")}
          </div>
        }
      },
      {
        title: "筛选发送状态",
        className: "width10em",
        dataIndex: "batchId",
        render: (value, record) => {
          let taskContent = JSON.parse(record.taskContent)
          return <span>
            {
              taskContent.status == "failed" ? "发送失败":"全部状态"
            }
          </span>
        }
      },
      {
        title: "筛选短信名称",
        className: "width10em",
        dataIndex: "name",
        render: (name,record) => {
          let taskContent = JSON.parse(record.taskContent)
          return <span>{taskContent.templateName}</span>
        }
      },
      {
        title: "创建人/创建时间",
        className: "width10em",
        dataIndex: "createUser",
        render: (value,record) => {
          return <div>
            <p>{record.createName}</p>
            <p>{moment(record.dateCreated).format('YYYY-MM-DD')}</p>
          </div>
        }
      },
      {
        title: "文件状态",
        className: "width10em",
        render: (value, record) => {
          const reason = {};
          switch (record.sendStatus) {
            case 'init':
              reason.status = 'warning';
              reason.text = '生成中';
              break;
            case 'processing':
              reason.status = 'warning';
              reason.text = '生成中';
              break;
            case 'success':
              reason.status = 'success';
              reason.text = '生成完成';
              break;
            default:
              reason.status = 'error';
              reason.text = '生成失败';
              break;
          }
          return <Badge {...reason} />;
        }
      },
      {
        title: "文件内容",
        className: "width10em batchRecord",
        render: (value, record) => {
          return <span>共{record.fileCount}条数据</span>
        }
      }
    ];
    return columns.concat({
      title: "下载发送明细",
      dataIndex: "action",
      className: "width5em",
      render: (value, record) => {
        return <IconButton
          icon="download"
          text="下载发送明细"
          href={'/file/download/' + record.uploadId}
          disabled={record.sendStatus !== 'success'}
        />;
      }
    });
  };

  chooseUpload = () => this.setState({ chooseUpload:true })

  changeMms = value => {
    let { selectMms,mmsLists } = this.state;
    if(value == selectMms.value){
      return;
    }
    let mms = mmsLists.find(item => item.value == value)
    this.setState({
      selectMms:mms,
    });
  }

  onSearch = (value,type) => {
    if (this.timeout) {
      clearTimeout(this.timeout);
      this.timeout = null;
    }

    this.timeout = setTimeout(() => {
      if(type === 'mms'){
        this.searchMms(encodeURI(value));
      }
    }, 300);
  };

  searchMms = name => {
    MmsService.templateList(name).then(res => {
      const mmsLists = res.rows.map(item => {
        return {
          label:item.name,
          value:item.id,
          campaignUuid:item.campaignUuid
        };
      });
      this.setState({
        mmsLists:mmsLists
      });
    })
  };

  validate = () => {
    const { dateFrom,dateEnd,selectMms } = this.state;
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
    const { dateFrom, dateEnd,status,selectMms } = this.state;
    let data = {
      type:"all",
      taskContent:{
        uploadType:"all",
        status:status=="failed" ? status : "",
        dateFrom,
        dateTo:dateEnd,
        templateId:selectMms.value ? selectMms.value:"",
        templateName:selectMms.value ? selectMms.label:"不限"
      }
    }
    MmsService.createTask(data).then(res => {
      this.setState({
        chooseUpload:false,
      })
      this.getTaskList()
      this.pollingTask(res.id)
    })
  }

  pollingTask = id => {
    MmsService.getTask(id).then(res => {
      if(res.sendStatus != "success" && res.sendStatus != "failed"){
        setTimeout(() => {
          this.pollingTask(id);
        }, 5000);
      }else {
        this.getTaskList()
      }
    })
  }


  updateRange = (range) => {
    const dateFrom = moment(range[0]).format('YYYY-MM-DD HH:mm:ss');
    const dateEnd = moment(range[1]).format('YYYY-MM-DD HH:mm:ss');
    this.setState({
      dateFrom,
      dateEnd
    })
  }

  render() {

    const { router } = this.props;
    const { lists, mmsLists, loadingMms, monthUploadId,customerUploadId,
      page,total,step,attachmentId,chooseUpload,dateFrom,dateEnd,status } = this.state;

    const rangeValue = dateFrom && dateEnd ? [moment(dateFrom), moment(dateEnd)] : null;

    return (
          <div className="upload-list">
            <div className="cl-panel">
              <Table
                title={() => (
                  <Row type="flex" align="middle" gutter={16}>
                    <Col className="download-month" style={{ flex:"1" }}>
                      <Button
                        onClick={this.chooseUpload}
                        type="primary">生成发送明细文件</Button>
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
                  onChange: (page) => {this.setState({ page },() => {this.getTaskList()})},
                  // showTotal: (total, range) => `共 ${total} 个, 第 ${range[0]}-${range[1]} 个`,
                }}
              />
            </div>
            {
              chooseUpload &&
                <Modal
                  onOk={this.onOk}
                  okText='确定'
                  cancelText="取消"
                  onCancel = {() => this.setState({ chooseUpload:false })}
                  title = '生成发送明细文件'
                >
                  <div style={{ color:"#999" }}>请您可以筛选发送日期，下载彩信群发报告或客户明细报告</div>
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
                    <Col span={5}>发送状态</Col>
                    <Col span={19}>
                      <RadioGroup value={status} onChange={(e) => this.setState({ status: e.target.value })}>
                        <Radio value="failed">发送失败</Radio>
                        <Radio value="all">全部状态</Radio>
                      </RadioGroup>
                    </Col>
                  </Row>
                  <Row type="flex" align="middle" style={{ marginBottom: 15 }}>
                    <Col span={5}>彩信名称</Col>
                    <Col span={19}>
                      <Select
                        defaultValue = "不限"
                        options={mmsLists}
                        loading={loadingMms}
                        onSearch={value => this.onSearch(value,'mms')}
                        showSearch
                        optionFilterProp="children"
                        notFoundContent="没有找到"
                        onChange={this.changeMms}
                        optionValueKey="value"
                      />
                    </Col>
                  </Row>
                </Modal>
            }
          </div>
    );
  }
}
