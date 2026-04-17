import React, { Component } from "react";
import moment from "moment";
import { Modal } from "@convertlab/uilib";
import { Alert, Table, Row, Col, Radio, Spin } from "antd";
import MmsService from "../services/mms";
// import { getSendingStat, getBillLog } from '../actions/sms';

const RadioButton = Radio.Button;
const RadioGroup = Radio.Group;

const getCount = (res) => {
  let count = 0;
  res.map(item => {
    count += (item.count - item.failedCount || 0);
  });
  return count
}


const getAllCount = (res) => {
  let count = 0;
  res.map(item => {
    count += item.count;
  });
  return count
}

export default class ConsumeDialog extends Component {
  componentWillMount() {
    this.state = {
      sendList: [],
      billList: [],
      sendLoading: true,
      billLoading: true,
      totalSend: 0,
      totalPay: 0,
      type: "consume"
    };
  }

  componentDidMount() {
    this.fetchSendList();
    this.fetchBillList();
  }

  fetchSendList = () => {
    MmsService.monthSendList().then(res => {
      this.setState({
        sendList: res.reverse(),
        totalSend: getCount(res),
        sendLoading: false
      });
    });

  };

  fetchBillList = () => {
    MmsService.rechargeList().then(res => {
      this.setState({
        billList: res,
        totalPay: getAllCount(res),
        billLoading: false
      });
    });

  };

  getConsumColumns = () => {
    return [
      {
        title: "日期",
        key: "statValue",
        dataIndex: "statValue"

      }, {
        title: "发送总数",
        key: "count",
        dataIndex: "count",
        render:(count,record) => {
          return record.count - record.failedCount || 0
        }
      }
    ];
  };

  getPayColumns = () => {
    return [
      {
        title: "日期",
        key: "rechargeDate",
        dataIndex: "rechargeDate",
        render: (date) => {
          return moment(date).format("YYYY-MM-DD");
        }

      }, {
        title: "充值配额数",
        key: "count",
        dataIndex: "count"

      }
    ];
  };

  onChangeType = (e) => {
    this.setState({
      type: e.target.value
    });
  };

  render() {
    const { onClose } = this.props;
    const { sendLoading, billLoading, sendList, totalSend, billList, totalPay, type } = this.state;

    return (
      <Modal
        title="配额明细"
        okText="关闭"
        onOk={onClose}
        closable={true}
        onCancel={onClose}
      >
        <Row type="flex" justify="center">
          <RadioGroup
            defaultValue="consume"
            size="large"
            className="consum-radio"
            value={type}
            onChange={this.onChangeType}
          >
            <RadioButton value="consume">消耗明细</RadioButton>
            <RadioButton value="pay">充值明细</RadioButton>
          </RadioGroup>
        </Row>
        {type === 'consume' && <Alert
          message="针对发送失败的彩信，系统陆陆续续会进行配额的回补，因此近期消耗配额的统计可能存在一定误差"
          type="warning"
          showIcon
          style={{ paddingRight: 20, marginBottom: 10, marginTop: 10 }}
        />}
        {type === "consume" && <Row type="flex" align="middle">
          <Col span={4} style={{ color: "#aaa" }}>总消耗配额</Col>
          <Col span={18} style={{ fontSize: 14 }}>{sendLoading ? <Spin/> : totalSend}</Col>
        </Row>}
        {type === "pay" && <Row type="flex" align="middle">
          <Col span={4} style={{ color: "#aaa" }}>总充值配额</Col>
          <Col span={18} style={{ fontSize: 14 }}>{billLoading ? <Spin/> : totalPay}</Col>
        </Row>}
        {type === "consume" && <Table
          rowKey="id"
          loading={sendLoading}
          pagination={{
            pageSize: 6,
            total: sendList.length,
            size: "small",
            showTotal: (total, range) => `共 ${total} 条, 第 ${range[0]}-${range[1]} 条`
          }}
          columns={this.getConsumColumns()}
          dataSource={sendList}
        />}
        {type === "pay" && <Table
          rowKey="id"
          loading={billLoading}
          pagination={{
            pageSize: 6,
            total: billList.length,
            // showQuickJumper: true,
            size: "small",
            showTotal: (total, range) => `共 ${total} 条, 第 ${range[0]}-${range[1]} 条`
          }}
          columns={this.getPayColumns()}
          dataSource={billList}
        />}
      </Modal>
    );
  }
}
