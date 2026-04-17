import React, { Component } from "react";
import { LabelRow, TabModal, Modal, Select } from "@convertlab/uilib";
import { Row, Radio, Input, DatePicker, Col, message, Alert, Spin, Button, Checkbox, Tooltip, Icon, Badge } from "antd";
import { mailHref } from "../constants/index";
import MmsService from "../services/mms";

var CustomerService = require("@convertlab/ui-common").service.user.customer;
var ListService = require("@convertlab/ui-common").service.meta.list;
import moment from "moment";


const RadioGroup = Radio.Group;

const selections = [{
  iconType: "gro",
  title: "群发",
  activeKey: "GroupSend"
}, {
  iconType: "test",
  title: "测试发送",
  activeKey: "TestSend"
}];

const SEND_IDENTITY = {
  Customer: "customer",
  Member: "membership"
};

const groupCountMap = {}, promoCodeMap = {}, goodsGroupCountMap = {};

export const Info = ({ count, id, label, url }) => {
  if (id) {
    if (typeof (count) !== "object") {
      count = (count != null && `${label}人数：${count}`);
    }
    return (
      <Row type="flex" justify="space-between">
        <Col>{count}</Col>
        <Col>
          {url && id &&
          <a href={`/application/${url}`} target="_blank">
            {`查看${label}详情`}
          </a>
          }
        </Col>
      </Row>
    );
  } else {
    return null;
  }
};

export const renderInsufficientQuotaAlert = (quota, count) => {
  if (quota !== null && count > quota) {
    return <Alert type="error" message={(
      <span>
                短信配额不足，请发邮件至<a href={mailHref}>success@convertlab.com</a>联系充值
            </span>
    )}/>;
  }
};

const renderInsufficientPromoCodeAlert = (smsCount, promoCodeCount, promoCode) => {
  if (smsCount > promoCodeCount) {
    return (
      <Row>
        <Alert
          type="error"
          message={`该短信中包含权益码：${promoCode},该权益码库存仅剩${promoCodeCount}, 请补充库存后再发送`}
        />
      </Row>
    );
  }
};

const CustomerInfo = ({ id }) => <Info id={id} label="客户" url={`customer/index.html#/list/id=${id}`}/>;

const isValidPhoneNumber = (number) => /^1\d{10}$/.test(number);

class SendingDialog extends Component {
  componentWillMount() {
    this.state = {
      type: "GroupSend",
      customers: [],
      sendType: "number",
      testNumber: undefined,
      customerId: undefined,
      groupType: "customer",
      timeType: "now",
      groups: []
    };
  }

  componentDidMount() {
    console.log(this.props.dialogTypeProps);
    this.onSearchGroup();
  }

  componentWillReceiveProps(nextProps) {

  }

  updateType = (type) => {
    this.setState({ type });
  };

  updateTestType = (e) => this.setState({ sendType: e.target.value });

  updateTestNumber = (e) => this.setState({ testNumber: e.target.value });

  updateTimeType = (e) => this.setState({ timeType: e.target.value });

  updateSendTime = (sendTime) => this.setState({ sendTime });

  onSearchTestCustomer = (value) => {
    this.setState({
      customerDesc: value,
      testNumber: value

    });

    if (this.searchWaiting) {
      clearTimeout(this.searchWaiting);
    }

    this.searchWaiting = setTimeout(() => this.queryCustomer(value), 1000);
  };

  onSelectTestCustomer = (desc) => {
    const isSelect = this.state.customers.find(c => c.desc == desc) || {};

    this.setState({
      customerDesc: desc,
      customerId: isSelect.id,
      testNumber: isSelect.mobile
    });
  };

  queryCustomer = (query) => {
    this.setState({ fetching: true });
    CustomerService.quickQuery({ q: query, hasMobile: true, decrypt: true }).then((data) => {
      if (!data.error) {
        const options = data.rows.map(customer => ({
          id: customer.id,
          desc: (customer.name || customer.nickName) + " " + customer.mobile,
          mobile: customer.mobile
        }));

        this.setState({ customers: options });
      }
    }).always(() => this.setState({ fetching: false }));
  };

  updateSendGroupId = (sendGroupId) => {
    const { groups = [] } = this.state;
    const groupInfo = groups.find(g => g.id == sendGroupId) || {};
    const status = groupInfo.status || "";
    this.loadCount(sendGroupId, "sendCount");
    this.getIntervalDescription(sendGroupId);
    this.setState({ sendGroupId, status });
  };

  getIntervalDescription = id => {
    ListService.get(id).then(res => {
      let description = res.isStatic ? "" : (res.intervalDescription ? "(" + res.intervalDescription + "重算" + ")" : "(每天重算)");
      this.setState({ intervalDescription: description });
    });
  };

  loadCount = (id, countName) => {
    if (!id) {
      return;
    }

    const quota = this.props.quota;
    const validCountName = countName + "Valid";
    if (groupCountMap[id]) {
      const count = groupCountMap[id];
      this.setState({ [countName]: count, [validCountName]: count });
    } else {
      ListService.getCounts([id]).done(data => {
        let count = 0;
        if (data && data.length > 0) {
          count = data[0].count;
          groupCountMap[id] = count;
        }

        this.setState({ [countName]: count, [validCountName]: count });
      });
    }
  };


  renderTestSend = () => {
    const { type } = this.state;
    if (type !== "TestSend") {
      return;
    }
    const { sendType, customerDesc, testNumber, customers, customerId } = this.state;
    const { quota } = this.props;

    const insufficient = renderInsufficientQuotaAlert(quota, 1);
    this.insufficient = !!insufficient;

    return (
      <Row key="TestSend">
        <LabelRow title="发送至" titleAlign="right" align="top" titleSpan={4}>
          <RadioGroup value={sendType}
                      onChange={this.updateTestType}
          >
            <Radio value="number">指定号码</Radio>
            <Radio value="customer">指定客户</Radio>
          </RadioGroup>
          <Row style={{ display: sendType == "number" ? "block" : "none" }}>
            <Input value={testNumber}
                   onChange={this.updateTestNumber}
                   placeholder="请输入号码"/>
          </Row>
          <Select
            value={customerDesc}
            plain
            style={{ display: sendType == "customer" ? "block" : "none" }}
            options={customers}
            optionLabelKey='desc'
            optionValueKey='desc'
            mode="combobox"
            allowClear
            filterOption={false}
            placeholder="请选择客户（输入客户姓名、微信昵称或手机号查询）"
            onSearch={this.onSearchTestCustomer}
            onSelect={this.onSelectTestCustomer}
          />
          {sendType == "customer" && <CustomerInfo id={customerId}/>}
        </LabelRow>
      </Row>
    );
  };

  renderGroupSend = () => {
    const { type } = this.state;
    if (type !== "GroupSend") {
      return;
    }
    const {
      sendCount, status, sendTime, timeType, sendGroupId, sendIdentity,
      promoCode, promoCodeCount, groups, loading, groupType,
      goodsGroupId, goodsGroupName, goodsRelateUserCount, queryRelateLoading, config, noLimit, intervalDescription
    } = this.state;
    const { timeType: propsTimeType, quota, isMember, rights } = this.props;

    const insufficientQuota = sendGroupId && renderInsufficientQuotaAlert(quota, sendCount);
    const insufficientPromoCode = sendGroupId && renderInsufficientPromoCodeAlert(sendCount, promoCodeCount, promoCode);

    this.insufficient = !!(insufficientQuota || insufficientPromoCode);

    return (
      <Row key="GroupSend">
        <LabelRow title="发送至" titleAlign="right" align="top" titleSpan={4} style={{ marginBottom:"12px" }}>
          {groupType === "customer" && <div>
            <Select
              value={sendGroupId}
              options={groups}
              loading={loading}
              optionLabelKey='name'
              showSearch
              onSearch={this.onSearchGroup}
              placeholder="请选择客户群组(输入群组名查询)"
              notFoundContent="找不到该群组"
              optionFilterProp="children"
              onChange={this.updateSendGroupId}
              col="auto"
            />
            {sendGroupId &&
            <Row>
                                <span>人数: {sendCount}
                                  <span style={{ color: "#999999" }}>{intervalDescription}</span>
                                </span>
              <a href={`/application/targetgroup/index.html#/view/${sendGroupId}`} target="_blank"
                 style={{ float: "right" }}>
                {`查看客户群组详情`}
              </a>
            </Row>
            }
            {sendGroupId &&
            <Row>
              状态:
              <Badge style={{ marginLeft: "8px" }} status={status != "processing" ? "success" : "warning"}
                     text={status != "processing" ? "圈选完成" : "圈选中"}/>
              {status == "processing" &&
              <Tooltip placement="top" title={<div>群组正在进行人群圈选，这可能需要一点<br/>时间，建议等待状态变成“圈选完成”后再<br/>进行相关操作</div>}>
                <Icon type="question-circle" style={{ marginLeft: "8px" }}/>
              </Tooltip>
              }
            </Row>
            }
          </div>}
        </LabelRow>
        <LabelRow title="发送时间" titleAlign="right" align="top" titleSpan={4}>
          <RadioGroup value={timeType}
                      onChange={!propsTimeType && this.updateTimeType}
          >
            <Radio value="now" disabled={propsTimeType == "otherDate"}>立即发送</Radio>
            <Radio value="otherDate" disabled={propsTimeType == "now"}>定时发送</Radio>
          </RadioGroup>
          <div style={{ opacity: timeType == "now" ? 0 : 1 }}>
            <DatePicker
              disabled={timeType !== "otherDate"}
              value={sendTime ? moment(sendTime) : null}
              showTime
              format="YYYY-MM-DD HH:mm:ss"
              onChange={this.updateSendTime}
              disabledDate={(date) => date && date.format("x") < new Date().getTime() && date.date() !== new Date().getDate()}
            />
          </div>
        </LabelRow>
      </Row>
    );
  };


  onSearchGroup = (q) => {
    if (this.timeout) {
      clearTimeout(this.timeout);
      this.timeout = null;
    }

    this.timeout = setTimeout(() => {
      this.setState({ loading: true });
      ListService.query({ q }).then((result) => {
        const groupMap = {};
        const groups = [];
        this.state.groups.concat(result.rows).map(r => {
          if (!groupMap[r.id]) {
            groupMap[r.id] = r;
            groups.push(r);
          }
        });

        this.setState({ groups, loading: false });
      });
    }, 300);
  };

  renderRightButtons = () => {
    const { onClose } = this.props;
    return [<Button onClick={onClose}>取消</Button>, <Button type="primary" onClick={this.onSend}
      // disabled={this.insufficient}
    >确定</Button>];
  };

  onSend = () => {
    let {
      type,testNumber, sendCountValid, sendType, exportGroupId, exportCountValid, groups,
      timeType, sendGroupId, customerId, sendTime, sendCount, sendIdentity, groupType, goodsRelateUserCount, noLimit
    } = this.state;
    const quota = this.props.quota


    const errorMsg = {
      noValidMobileNumber: "该群组中不存在有效的手机号码",
      noGroupSelected: "请选择群组",
      invalidMobileNumber: "手机号码无效",
      inValidMobileNUmberInCustomer: "该客户的手机号码无效"
    };

    let filterType, sendGroupName;
    if (type == "TestSend") {
      if (!isValidPhoneNumber(testNumber)) {
        const error = sendType == "number" ? errorMsg.invalidMobileNumber : errorMsg.inValidMobileNUmberInCustomer;
        message.error(error);
        return true;
      }


      if (quota !== null && quota < 1) {
        message.error(<span>
                    短信配额不足，请发邮件至<a href={mailHref}>success@convertlab.com</a>联系充值
                </span>);
        return true
      }
    } else {
      let error = "";
      if (groupType === "customer") {
        if (!sendGroupId) {
          error = errorMsg.noGroupSelected;
        } else if (!sendCountValid) {
          error = errorMsg.noValidMobileNumber;
        }
        const selectedGroup = groups.find(g => g.id === sendGroupId);
        sendGroupName = selectedGroup && selectedGroup.name;
      }
      if (quota !== null && quota < sendCount) {
        error = (
          <span>
                        彩信配额不足，请发邮件至<a href={mailHref}>success@convertlab.com</a>联系充值
                    </span>
        );
      }
      if (error) {
        message.error(error);
        return true;
      }
    }
    this.setState({ sendLoading: true });

    const record = this.props.dialogTypeProps.record;


    if (type == "TestSend") {
      let data = {
        mobile: testNumber,
        mmsId:record.mmsId,
        templateId:record.templateId,
        mmsName:record.name,
        id: record.id
      };
      let type = sendType == "number" ? "phone" : "customer";
      if(type == "customer"){
        data["customerId"] = customerId
      }
      MmsService.sendSingle(type, data).then(res => {
        message.success("成功发送")
        this.props.onClose();
        this.props.loadTemplates()
      })

    } else {
      let meta = { groupName: sendGroupName,mmsName:record.name,timeType };
      let data = {
        templateId: record.templateId,
        id: record.id,
        listId: sendGroupId,
        scheduledDate: "",
        meta: JSON.stringify(meta)
      };
      if (timeType == "now") {
        data.scheduledDate = moment(new Date()).utc().format("YYYY-MM-DDTHH:mm:ss");
      } else {
        if (!sendTime) {
          return message.warn("请先选择发送时间");
        }
        data.scheduledDate = moment(sendTime).utc().format("YYYY-MM-DDTHH:mm:ss");
      }
      MmsService.createMassSend(data).then(result => {
        this.setState({ sendLoading: false });
        if (result.id) {
          message.info("成功建立发送任务！");
          this.props.onClose();
          this.props.loadTemplates()
        }
      });
    }

    return true;
  };

  render() {
    const content = [this.renderTestSend(), this.renderGroupSend()];
    return (
      <TabModal
        title="发送彩信"
        // onCancel={onClose}
        selected={this.type}
        onSelect={this.updateType}
        selections={selections}
        okDisabled={this.insufficient}
        rightButtons={this.renderRightButtons()}
      >
        {content}
      </TabModal>
    );
  }
}

export default SendingDialog;
