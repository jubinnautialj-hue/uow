/**
 * Created by huangling on 5/7/2017.
 */

import {
  Alert,
  Badge,
  Card,
  Checkbox,
  Col,
  DatePicker,
  Form,
  Icon,
  Input,
  message,
  Modal as CModal,
  Radio,
  Row,
  Select,
  Spin,
  Tooltip,
  Typography,
} from '@convertlab/c-design';
import { computeUtil, GoodsGroupSelector, service, urls } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import moment from 'moment';
import React, { Component } from 'react';
import {
  getQuotaInfo,
  getTemplate,
  immediateSend,
  mailHref,
  scheduleSend,
  testSend,
  getChannel,
} from '../actions/email';
import './SendingDialog.less';
import { GoodsGroupInfo } from './GoodsGroupInfo';

const CustomerService = service.user.customer;
const ListService = service.meta.list;
const sendingLimitService = service.setting.sendingLimit;
const FormItem = Form.Item;
const RadioGroup = Radio.Group;
const { Text, Paragraph } = Typography;

var { isValidEmail } = require('@convertlab/ui-common').util.validation;

const Info = ({ count, id, label, url }) => {
  label = `查看${label}详情`;
  return (
    <Row type="flex" justify="space-between">
      <Col>{count != null && id && `群组人数：${count}`}</Col>
      <Col>
        {id && (
          <a href={url} target="_blank">
            {label}
          </a>
        )}
      </Col>
    </Row>
  );
};

const CustomerInfo = ({ id }) => (
  <Info id={id} label="客户" url={`${urls.customer}#/list/id=${id}`} />
);

const SEND_IDENTITY = {
  Customer: 'customer',
  Member: 'membership',
};

const selections = [
  {
    iconType: 'gro',
    title: '群发',
    activeKey: 'GroupSend',
  },
  {
    iconType: 'test',
    title: '测试发送',
    activeKey: 'TestSend',
  },
];

const groupCountMap = {};
const goodsGroupCountMap = {};
class SendingDialog extends Component {
  componentWillMount() {
    const { sendGroupId, sendTime, timeType = 'now', sendable } = this.props;
    // this.type = sendable ? '' : 'TestSend'; tabs默认的是 测试发送
    this.type = 'GroupSend';
    this.state = {
      customers: [],
      sendType: 'email',
      testEmail: undefined,
      customerId: undefined,
      sendGroupId,
      timeType,
      sendCount: 0,
      intervalDescription: '',
      status: '',
      sendCountValid: 0,
      sendTime,
      sendIdentity: SEND_IDENTITY.Customer,
      groupType: 'customer',
      groups: [],
      config: false,
      noLimit: false,
      isConfirmLoading: false,
      specialDates: [],
      emailPreviewData: undefined,
      type: this.type,
      channel: [],
    };
  }

  componentDidMount() {
    const { type, sendGroupId, templateId, channelId } = this.props;

    getTemplate(templateId).then((email) => {
      this.setState({ emailPreviewData: email });
    });
    getChannel(channelId).then((channel) => {
      this.setState({ channel });
    });
    if (type === 'market') {
      this.getConfig();
    }

    if (sendGroupId) {
      this.loadCount(sendGroupId, 'sendCount');
    }
    this.onSearchGroup();
  }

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
        this.state.groups.concat(result.rows).map((r) => {
          if (!groupMap[r.id]) {
            groupMap[r.id] = r;
            groups.push(r);
          }
        });

        this.setState({ groups, loading: false });
      });
    }, 300);
  };

  loadCount = (id, countName) => {
    if (!id) {
      return;
    }

    const quota = this.props.quota;
    const validCountName = countName + 'Valid';
    if (groupCountMap[id]) {
      const count = groupCountMap[id];
      this.setState({ [countName]: count, [validCountName]: count });
    } else {
      this.setState({ loadingCount: true });
      ListService.getCounts([id]).done((data) => {
        this.setState({ loadingCount: false });
        let count = 0;
        if (data && data.length > 0) {
          count = data[0].count;
          groupCountMap[id] = count;
        }

        this.setState({ [countName]: count, [validCountName]: count });
      });
    }
  };

  onSend = () => {
    const {
      testEmail,
      sendCountValid,
      sendType,
      sendIdentity,
      timeType,
      sendGroupId,
      customerId,
      sendTime,
      sendCount,
      groupType,
      noLimit,
      goodsRelateUserCount,
    } = this.state;
    const quota = this.props.quota;
    this.setState({
      isConfirmLoading: true,
    });
    const errorMsg = {
      noValidEmail: '该群组中不存在有效的邮箱地址',
      noGroupSelected: '请选择群组',
      invalidEmail: '邮箱地址无效',
      inValidEmailInCustomer: '该客户的邮箱地址无效',
    };

    let goodsGroup;
    let listName;
    if (this.type == 'TestSend') {
      if (!isValidEmail(testEmail)) {
        const error = sendType == 'email' ? errorMsg.invalidEmail : errorMsg.inValidEmailInCustomer;
        message.error(error);
        return true;
      }

      if (quota !== null && quota < 1) {
        message.error(
          <span>
            邮件配额不足，请发邮件至<a href={mailHref}>success@convertlab.com</a>联系充值
          </span>
        );
      }
    } else {
      let error = '';
      if (groupType === 'goods') {
        // 选择在用商品群组
        let goodsGroupData = this.goodsGroupSetter && this.goodsGroupSetter.getValue();
        if (!goodsGroupData) return true;
        if (goodsRelateUserCount < 1) {
          error = errorMsg.noValidEmail;
        } else {
          goodsGroup = goodsGroupData.groupId;
          listName = goodsGroupData.groupName;
        }
      } else if (!sendGroupId) {
        error = errorMsg.noGroupSelected;
      } else if (!sendCountValid) {
        error = errorMsg.noValidEmail;
      }

      if (!error) {
        if (timeType === 'now' && this.checkSendTime(moment())) {
          error = (
            <span>
              操作失败！当前时间被设置为不允许营销，点击
              <a href={urls.other_setting} target="_blank">
                查看详情
              </a>
            </span>
          );
        } else if (quota !== null && quota < sendCount) {
          error = (
            <span>
              邮件配额不足，请发邮件至<a href={mailHref}>success@convertlab.com</a>联系充值
            </span>
          );
        }
      }

      if (error) {
        message.error(error);
        return true;
      }
    }

    const { templateId, channelId, router, setQuota } = this.props;
    const emailChannel = parseInt(channelId);
    let sendPromise;
    if (this.type == 'TestSend') {
      sendPromise = testSend(templateId, testEmail, customerId);
    } else {
      const data = {
        templateId,
        sendGroupId,
        emailChannel,
        noLimit,
        listName,
      };

      if (goodsGroup) {
        data.filterType = 'goods';
        data.sendGroupId = goodsGroup;
      } else {
        data.sendIdentity = sendIdentity;
      }

      if (timeType !== 'now') {
        data.scheduledDate = moment(sendTime).utc().format('YYYY-MM-DDTHH:mm:ss') + 'Z';
        sendPromise = scheduleSend(data);
      } else {
        sendPromise = immediateSend(data);
      }
    }

    sendPromise
      .then((result) => {
        this.setState({
          isConfirmLoading: false,
        });
        if (result.error) {
          message.error(result.error.message);
        } else {
          message.success('发送成功');
        }
        if (this.type != 'TestSend' && timeType != 'now' && router) {
          router.push('schedule');
        }

        const { callback, onClose } = this.props;
        callback && callback();

        if (setQuota) {
          getQuotaInfo().then((quota) => {
            setQuota(quota);
          });
        }

        onClose();
      })
      .fail((result) => {
        message.error(result.responseText);
        this.setState({
          isConfirmLoading: false,
        });
      });
  };

  updateType = (e) => {
    console.log(e.target.value);

    this.type = e.target.value;
    this.setState({ type: e.target.value });
  };

  updateTimeType = (e) => this.setState({ timeType: e.target.value });

  updateSendIdentity = (e) => this.setState({ sendIdentity: e.target.value });

  updateSendTime = (sendTime) => this.setState({ sendTime });

  updateTestEmail = (e) => this.setState({ testEmail: e.target.value });

  updateTestType = (e) => this.setState({ sendType: e.target.value });

  updateSendGroupId = (sendGroupId) => {
    const { groups = [] } = this.state;
    const groupInfo = groups.find((g) => g.id == sendGroupId) || {};
    const status = groupInfo.status || '';
    this.loadCount(sendGroupId, 'sendCount');
    this.getIntervalDescription(sendGroupId);
    this.setState({ sendGroupId, status });
  };

  getIntervalDescription = async (id) => {
    const { isStatic, intervalDescription } = await ListService.get(id);
    this.setState({
      intervalDescription: computeUtil.getCalcDesc(intervalDescription, isStatic),
    });
  };

  onSelectTestCustomer = (desc) => {
    const isSelect = this.state.customers.find((c) => c.desc == desc) || {};

    this.setState({
      customerDesc: desc,
      customerId: isSelect.id,
      testEmail: isSelect.email,
    });
  };

  updateIgnoreConfig = (e) => this.setState({ noLimit: e.target.checked });

  getConfig = () => {
    Promise.all([
      sendingLimitService.getSendingChannelList(),
      sendingLimitService.getGlobalSendingLimitConfig(),
      sendingLimitService.getSendingLimitConfig(),
    ]).then(([channelRes, globalConifgRes, configRes]) => {
      if (channelRes.error || globalConifgRes.error || configRes.error) {
        return;
      }
      let sendingLimit = {};

      let globalChannels = globalConifgRes.channels || [];
      let configRows = configRes.rows || [];

      channelRes.map(({ id }) => {
        let hasGlobal = globalChannels.some((c) => c == id);
        let hasConfig = configRows?.some(
          ({ channel, dailyLimitEnabled, weeklyLimitEnabled, monthlyLimitEnabled }) => {
            if (channel == id) {
              return dailyLimitEnabled || weeklyLimitEnabled || monthlyLimitEnabled;
            }
          }
        );
        sendingLimit[id] = hasGlobal || hasConfig;
      });

      let specialDate = (globalConifgRes.extras && globalConifgRes.extras.specialDate) || {};
      let { channels = [], dates = [] } = specialDate;
      let specialDates = [];
      if (channels.indexOf('email') > -1) {
        specialDates = dates;
      }

      this.setState({
        config: sendingLimit.email || false,
        specialDates,
      });
    });
  };

  checkSendTime = (sendTime) => {
    const { specialDates } = this.state;
    const time = moment(sendTime);
    if (
      specialDates?.find(
        ({ from, to }) => time.unix() >= moment(from).unix() && time.unix() <= moment(to).unix()
      )
    ) {
      return true;
    }
    return false;
  };

  queryCustomer = (query) => {
    this.setState({ fetching: true });
    CustomerService.quickQuery({ q: query, hasEmail: true, decrypt: true })
      .then((data) => {
        if (!data.error) {
          const options = data.rows.map((customer) => ({
            id: customer.id,
            desc: (customer.name || customer.nickName) + ' ' + customer.email,
            email: customer.email,
          }));

          this.setState({ customers: options });
        }
      })
      .always(() => this.setState({ fetching: false }));
  };

  onSearchTestCustomer = (value) => {
    this.setState({
      customerDesc: value,
    });

    if (this.searchWaiting) {
      clearTimeout(this.searchWaiting);
    }

    this.searchWaiting = setTimeout(() => this.queryCustomer(value), 1000);
  };

  renderInsufficientQuotaAlert = (quota, count) => {
    if (quota !== null && count > quota) {
      return (
        <Alert
          type="error"
          message={
            <span>
              邮件配额不足，请发邮件至<a href={mailHref}>success@convertlab.com</a>联系充值
            </span>
          }
        />
      );
    }
  };

  onChangeGoodsGroupId = (goodsGroupId) => {
    this.setState({ goodsGroupId }, () => {
      this.loadGoodsCount(goodsGroupId);
    });
  };

  loadGoodsCount = (groupId) => {
    if (goodsGroupCountMap[groupId] || goodsGroupCountMap[groupId] === 0) {
      this.setState({ goodsRelateUserCount: goodsGroupCountMap[groupId] });
    } else {
      this.setState({ queryRelateLoading: true });
      const groupData = this.goodsGroupSetter.getFilterValue('customer.goods_list') || {};
      ListService.previewCount({ filters: groupData.filters }).then((count) => {
        this.setState({
          goodsRelateUserCount: count,
          queryRelateLoading: false,
        });
        goodsGroupCountMap[groupId] = count;
      });
    }
  };

  renderGroupSend = () => {
    const {
      sendCount,
      status,
      sendTime,
      timeType,
      sendGroupId,
      sendIdentity,
      groupType,
      groups,
      config,
      noLimit,
      intervalDescription,
      loadingCount,
      goodsGroupId,
      goodsRelateUserCount,
    } = this.state;
    const { timeType: propsTimeType, isMember, quota, type } = this.props;
    const insufficientQuota = sendGroupId && this.renderInsufficientQuotaAlert(quota, sendCount);
    this.insufficient = !!insufficientQuota;
    if (timeType === 'otherDate' && sendTime && this.checkSendTime(sendTime)) {
      this.insufficient = true;
    }

    return (
      <Form key="GroupSend" labelCol={{ span: 6 }} wrapperCol={{ span: 14 }}>
        <FormItem label="发送至群组">
          <RadioGroup
            value={groupType}
            onChange={(e) => this.setState({ groupType: e.target.value })}
            style={{ marginBottom: 10 }}
          >
            <Radio value="customer">客户群组</Radio>
            <Radio value="goods">在用商品关联的客户</Radio>
          </RadioGroup>
          {groupType === 'customer' && (
            <>
              <Select
                value={sendGroupId}
                showSearch
                placeholder="请选择群组(输入群组名查询)"
                notFoundContent="找不到该群组"
                optionFilterProp="children"
                onChange={this.updateSendGroupId}
                onSearch={this.onSearchGroup}
                className="-line-start"
              >
                {groups?.map(({ id, name }) => (
                  <Select.Option title={name} value={id}>
                    {name}
                  </Select.Option>
                ))}
              </Select>
              {sendGroupId && (
                <Card size="small">
                  <div>
                    <span>
                      人数:
                      <span style={{ marginLeft: '8px' }}>
                        {loadingCount ? <Spin /> : sendCount}
                      </span>
                      <Text type="secondary">{intervalDescription}</Text>
                    </span>
                    <a
                      href={`/application/targetgroup/index.html#/view/${sendGroupId}`}
                      target="_blank"
                      style={{ float: 'right' }}
                    >
                      {`查看群组详情`}
                    </a>
                  </div>
                  <div>
                    状态:
                    <Badge
                      style={{ marginLeft: '8px' }}
                      status={status != 'processing' ? 'success' : 'warning'}
                      text={status != 'processing' ? '圈选完成' : '圈选中'}
                    />
                    {status == 'processing' && (
                      <Tooltip
                        placement="top"
                        title={
                          <div>
                            群组正在进行人群圈选，这可能需要一点
                            <br />
                            时间，建议等待状态变成“圈选完成”后再
                            <br />
                            进行相关操作
                          </div>
                        }
                      >
                        <Icon type="question-circle" style={{ marginLeft: '8px' }} />
                      </Tooltip>
                    )}
                  </div>
                </Card>
              )}
              {isMember && (
                <RadioGroup value={sendIdentity} onChange={this.updateSendIdentity}>
                  <Radio value={SEND_IDENTITY.Customer}>以客户邮箱发送</Radio>
                  <Radio value={SEND_IDENTITY.Member}>以会员邮箱发送</Radio>
                </RadioGroup>
              )}
            </>
          )}
          {groupType === 'goods' && (
            <>
              <GoodsGroupSelector
                ref={(node) => (this.goodsGroupSetter = node)}
                onChange={this.onChangeGoodsGroupId}
                value={goodsGroupId}
                propLabelKey="attr"
                className="-line-start"
              />
              <GoodsGroupInfo count={goodsRelateUserCount} id={goodsGroupId} />
            </>
          )}
          {insufficientQuota}
        </FormItem>
        {type == 'market' && config && (
          <FormItem label=" ">
            <Checkbox checked={noLimit} onChange={this.updateIgnoreConfig}>
              重要消息，忽略频次管控设置
            </Checkbox>
            <Tooltip
              placement="top"
              title={
                <div>
                  检测到您设置了
                  <a href="/application/setting/customer.html" target="_blank">
                    邮件防骚扰
                  </a>
                  ，<br />
                  如果这个消息很重要，勾选后
                  <br />
                  将无视频次管控设置
                </div>
              }
            >
              <Icon
                type="question-circle"
                theme="filled"
                style={{ fontSize: 14, cursor: 'pointer', verticalAlign: 'text-bottom' }}
              />
            </Tooltip>
          </FormItem>
        )}
        <FormItem label="发送时间">
          <RadioGroup value={timeType} onChange={!propsTimeType && this.updateTimeType}>
            <Radio value="now" disabled={propsTimeType == 'otherDate'}>
              立即发送
            </Radio>
            <Radio value="otherDate" disabled={propsTimeType == 'now'}>
              定时发送
            </Radio>
          </RadioGroup>
          <div style={{ opacity: timeType == 'now' ? 0 : 1 }}>
            <DatePicker
              disabled={timeType !== 'otherDate'}
              value={sendTime ? moment(sendTime) : null}
              showTime
              format="YYYY-MM-DD HH:mm:ss"
              onChange={this.updateSendTime}
              disabledDate={(date) =>
                date &&
                date.format('x') < new Date().getTime() &&
                date.date() !== new Date().getDate()
              }
              className="-line-start"
            />
          </div>
          {timeType === 'otherDate' && sendTime && this.checkSendTime(sendTime) && (
            <div>
              <Alert
                type="error"
                style={{ padding: '4px 15px', margin: '8px 0' }}
                message={
                  <div>
                    指定的发送时间被设置为不允许营销，点击
                    <a href={urls.other_setting} target="_blank">
                      查看详情
                    </a>
                  </div>
                }
              />
            </div>
          )}
        </FormItem>
      </Form>
    );
  };

  renderTestSend = () => {
    const { sendType, customerDesc, testEmail, customers, customerId } = this.state;
    return (
      <Form labelCol={{ span: 6 }} wrapperCol={{ span: 14 }} key="TestSend">
        <FormItem label="发送至">
          <RadioGroup value={sendType} onChange={this.updateTestType}>
            <Radio value="email">指定邮箱</Radio>
            <Radio value="customer">指定客户</Radio>
          </RadioGroup>
          <div style={{ display: sendType == 'email' ? 'block' : 'none' }}>
            <Input
              value={testEmail}
              onChange={this.updateTestEmail}
              placeholder="success@convertlab.com"
              className="-line-start"
            />
          </div>
          <Select
            value={customerDesc}
            style={{ display: sendType == 'customer' ? 'block' : 'none' }}
            mode="combobox"
            allowClear
            filterOption={false}
            placeholder="请选择客户（输入客户姓名、微信昵称或手机号查询）"
            onSearch={this.onSearchTestCustomer}
            onSelect={this.onSelectTestCustomer}
            className="-line-start"
          >
            {customers?.map(({ desc }) => (
              <Select.Option value={desc} title={desc}>
                {desc}
              </Select.Option>
            ))}
          </Select>
          {sendType == 'customer' && <CustomerInfo id={customerId} />}
        </FormItem>
        <FormItem label=" ">{this.renderInsufficientQuotaAlert(1)}</FormItem>
      </Form>
    );
  };

  render() {
    const { emailPreviewData, type, isConfirmLoading = false, channel } = this.state;
    const { onClose, sendable, channelId } = this.props;
    // if (templateId) {
    //   getTemplate(templateId).then(email => {
    //     if (!email.meta.editorType) {
    //       email.meta.editorType = 'html';
    //     }
    //     this.setState({ emailPreviewData: email })
    //   })
    // } else {
    //   this.setState({
    //     emailPreviewData: {
    //       type: 'notify',
    //       meta: { links: [], editorType: type },
    //     }
    //   })
    // }
    const defaultKey =
      this.type === selections[0].activeKey ? selections[0].activeKey : selections[1].activeKey;
    const channelDomain = channel.find((item) => item.id == channelId);
    if (!sendable) {
      return (
        <Modal
          title="测试发送"
          onOk={() => this.onSend()}
          onCancel={onClose}
          okText="确定"
          cancelText="取消"
        >
          {this.renderTestSend()}
        </Modal>
      );
    }
    this.insufficient = false;
    const content = [this.renderTestSend(), this.renderGroupSend()];

    return (
      // <TabModal
      //   title="发送邮件"
      //   onOk={this.onSend}
      //   onCancel={onClose}
      //   okText="确定"
      //   cancelText="取消"
      //   selected={this.type}
      //   onSelect={this.updateType}
      //   selections={selections}
      //   okDisabled={this.insufficient}
      // >
      //   {content}
      // </TabModal>
      <CModal
        title="发送邮件"
        onOk={this.onSend}
        onCancel={onClose}
        visible={true}
        width={900}
        className="sending-email-dialog"
        bodyStyle={{ backgroundColor: '#f7f8ff' }}
        confirmLoading={isConfirmLoading}
        okButtonProps={{ disabled: this.insufficient }}
      >
        <Row type="flex" justify="space-between">
          <Col span={10} className="preview-col">
            {emailPreviewData ? (
              <Card style={{ width: '278px' }} size="small">
                <Typography>
                  <Paragraph>邮件主题: {emailPreviewData.subject}</Paragraph>
                  <Paragraph>
                    发件人: {emailPreviewData.aliasName}
                    {`<${emailPreviewData.fromName}@${channelDomain && channelDomain.domainName}>`}
                  </Paragraph>
                </Typography>
              </Card>
            ) : (
              <Spin />
            )}
          </Col>
          <Col span={14} style={{ padding: 20 }}>
            <Row type="flex" justify="center" style={{ marginBottom: '20px' }}>
              <Radio.Group defaultValue={defaultKey} onChange={this.updateType}>
                <Radio.Button value={selections[0].activeKey}>{selections[0].title}</Radio.Button>
                <Radio.Button value={selections[1].activeKey}>{selections[1].title}</Radio.Button>
              </Radio.Group>
            </Row>
            <Row>
              {this.state.type === selections[0].activeKey
                ? this.renderGroupSend()
                : this.renderTestSend()}
            </Row>
          </Col>
        </Row>
      </CModal>
    );
  }
}
export default SendingDialog;
