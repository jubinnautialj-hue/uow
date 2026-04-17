import React from "react";
import { Col, message, Row, DatePicker, Table,Icon,Progress,Button,Radio } from "antd";
import MmsService from "./services/mms";
import moment from "moment";
import "./MessageSendList.less";
export default class MassSendList extends React.Component {

  componentWillMount() {
    this.state = {
      lists: [],
      templateList: {},
      page: 1,
      sendCount: 0,
      successRate: "",
      monthUploadId: "",
      // channelId: "",
    };
     // 获取channelId
    //  MmsService.getChannels().then(
    //   channels => {
    //       const channelId = channels[0].id;
    //       this.setState({channelId});
    //       if (channelId) {
    this.getReport();
    //         this.getMonthData();
    //       }
    //   },
    //   (err) => {
    //       console.log(err);
    //   }
  // );
  }

  getReport = (page = this.state.page) => {
    // const channelId = this.state.channelId;
    MmsService.massSendList(page).then(res => {
      if (res.errcode === 0) {
        let lists = res.data.rows;
        this.setState({ lists, total: res.data.records });
      }
    });
  };

  // getMonthData = () => {
  //   let myDate = new Date();
  //   let tYear = myDate.getFullYear();
  //   let tMonth = myDate.getMonth() + 1;
  //   if (tMonth.toString().length == 1) {
  //     tMonth = "0" + tMonth;
  //   }
  //   let type = tYear + "-" + tMonth;


  //   MmsService.monthSendList().then(res => {
  //     let item = res.find(v => v.statValue == type);
  //     let successRate = item ? ((item.batchDeliveredCount) / (item.batchCount)) : 0
  //     this.setState({
  //       sendCount: item ? item.batchCount : 0,
  //       successRate: item ?  (successRate * 100).toFixed(2) + "%" : 0,
  //       monthUploadId: item ? item.uploadId : "",
  //       customerUploadId:item ? item.replyUploadId : ""
  //     });
  //   });
  // };

  getTemplate = (templatesIds) => {
    MmsService.getTemplate(templatesIds.join(",")).then(res => {
      let templateList = {};
      res.map(item => {
        templateList[item.id] = item;
      });
      this.setState({ templateList });
    });
  };


  getColumns = () => {
    const columns = [
      {
        title: "Title",
        dataIndex: "title",
        className: "width10em",
        width: '280px',
      },
      {
        title: "Text",
        className: "width10em",
        width: '300px',
        dataIndex: "content",
        render: (value, record) => {
            return <div className="mms-send-content">
                <div className="mms-send-content-img">
                    {record.imgUrl && <img src={record.imgUrl}/>}
                </div>
                <div className="mms-send-content-main">
                    <div>{record.text}</div>
                </div>
            </div>
        }
      },
      {
        title: "VinsListName",
        className: "width10em batchRecord",
        dataIndex: "vinsListName",
      },
      {
        title: "DateCreated",
        className: "width10em",
        render: (value, record) => {
          return moment(record.dateCreated).format("YYYY-MM-DD HH:mm:ss")
        }
      },
      // {
      //   title: "VinsTotal",
      //   className: "width10em",
      //   dataIndex: "vinsTotal"
      // },
      // {
      //   title: "Downloads",
      //   className: "width10em",
      //   dataIndex: "downloads"
      // },
      // {
      //   title: "ActionsTaken",
      //   className: "width10em",
      //   dataIndex: "actionsTaken"
      // },
      // {
      //   title: "Opens",
      //   className: "width10em",
      //   dataIndex: "opens"
      // },
      // {
      //   title: "Deletions",
      //   className: "width10em",
      //   dataIndex: "deletions"
      // }
    ];
    return columns;
  };




  render() {

    const { router } = this.props;
    const { lists, sendCount, successRate, monthUploadId,customerUploadId,
      page,total,step,attachmentId,dateFrom,dateEnd,uploadType } = this.state;

    return (
          <div className="mass-send-record">
            <div className="cl-panel">
              <Table
                title={() => (
                  <Row type="flex" align="middle" gutter={16}>
                    <Col>
                      STATISTICS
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
          </div>
    );
  }
}
