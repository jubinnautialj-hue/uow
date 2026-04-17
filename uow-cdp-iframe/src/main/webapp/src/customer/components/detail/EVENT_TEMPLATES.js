import React, { Component } from 'react';
import { Alert, Popover, Row, Col, Spin, Table, Button, message } from 'antd';
var SmsService = require('@convertlab/ui-common').service.content.sms;
var DesignerService = require('@convertlab/ui-common').service.content.designer;
var WechatService = require('@convertlab/ui-common').service.content.wechat;
var Dict = require('@convertlab/ui-common').customer.setting.dict;
import ActivityDeal from './ActivityDeal';
import { Modal } from '@convertlab/uilib';
import { formatFormData } from '../../../page/actions/utils';

import { ReplyMenuMessageView } from '../../../wechat/components/Qrcode/QrcodeReplyView';
const URL = Dict.URL;

class SMS_TITLE extends Component {
  componentWillMount() {
    this.state = {
      loading: false,
      content: '',
      visible: false,
    };
  }

  onClick = () => {
    if (!this.state.content) {
      this.setState({ visible: true, loading: true });

      SmsService.getTemplate(this.props.pageId).then((data) => {
        this.setState({ content: data.text, loading: false, visible: undefined });
      });
    }
  };

  render() {
    const { loading, content, visible } = this.state;
    const { targetName } = this.props;
    const props = {
      onClick: this.onClick,
      content: loading ? <Spin /> : content,
    };
    if (visible !== undefined) {
      props.visible = visible;
    }
    return (
      <span>
        点击短消息
        <Popover {...props}>
          <a>{targetName}</a>
        </Popover>
        内链接
      </span>
    );
  }
}

const SubmitDataMap = {};

class SubmitForm extends Component {
  componentWillMount() {
    this.state = {
      fields: [],
      loading: false,
    };

    this.columns = [
      { dataIndex: 'label' },
      {
        dataIndex: 'value',
        render: (value, record) => {
          return formatFormData(record, value);
        },
      },
    ];
  }

  getFromData = () => {
    const { attr1 } = this.props;
    if (SubmitDataMap[attr1]) {
      this.setState({ fields: SubmitDataMap[attr1] });
    } else {
      this.setState({ loading: true });
      DesignerService.getFormDataBySubmitId(attr1).then((fields) => {
        SubmitDataMap[attr1] = fields;
        this.setState({ fields, loading: false });
      });
    }
  };

  showInfo = () => {
    this.setState({ showInfo: true });
    this.getFromData();
  };
  hideInfo = () => this.setState({ showInfo: false });

  render() {
    const { attr1, targetName, targetId } = this.props;
    const { showInfo, fields, loading } = this.state;

    const url = URL.form + targetId + '?point=true';
    return (
      <div>
        <div>
          提交表单
          <a target="_blank" href={url}>
            {targetName}
          </a>
        </div>
        <small>
          <a onClick={this.showInfo}>查看提交信息</a>
        </small>
        {showInfo && (
          <Modal
            title={targetName}
            closable={true}
            onCancel={this.hideInfo}
            cancelText="关闭"
            className="modal-overflow"
          >
            {attr1 ? (
              <Table
                loading={loading}
                dataSource={fields}
                columns={this.columns}
                pagination={false}
                showHeader={false}
              />
            ) : (
              <Alert
                message={
                  <div>
                    仅支持查看2019-03-28之后提交事件的提交信息，早期的提交信息仍可前往
                    <a target="_blank" href={url}>
                      微页面表单数据
                    </a>
                    查看
                  </div>
                }
              />
            )}
          </Modal>
        )}
      </div>
    );
  }
}

const menuMessageData = {};

class MenuMessage extends Component {
  componentWillMount() {
    this.state = {
      dataInfo: {},
      loading: true,
    };
    this.getDataInfo();
  }

  getDataInfo = (dataId = this.props.dataId) => {
    if (menuMessageData[dataId]) {
      this.state.dataInfo = { ...menuMessageData[dataId] };
      this.state.loading = false;
    } else {
      this.state.loading = true;
      WechatService.menuMessage.get(dataId).then((dataInfo) => {
        menuMessageData[dataId] = dataInfo;
        this.state.dataInfo = { ...menuMessageData[dataId] };
        this.state.loading = false;
      });
    }
  };

  render() {
    const { dataInfo, loading } = this.state;
    return <div>{loading ? <Spin /> : <ReplyMenuMessageView {...dataInfo} />}</div>;
  }
}

class WechatGuideMessage extends Component {
  componentWillMount() {
    this.state = {
      fields: [],
      loading: false,
    };
  }

  getFromData = () => {
    const { attr1 } = this.props;
    if (SubmitDataMap[attr1]) {
      this.setState({ fields: SubmitDataMap[attr1] });
    } else {
      this.setState({ loading: true });
      DesignerService.getFormDataBySubmitId(attr1).then((fields) => {
        SubmitDataMap[attr1] = fields;
        this.setState({ fields, loading: false });
      });
    }
  };

  showInfo = () => {
    this.setState({ showInfo: true });
    //this.getFromData();
  };
  hideInfo = () => this.setState({ showInfo: false });

  toChatList = () => {
    window.location.href = `/application/wechat/index.html#/guide/137175/chat`;
    //window.open(`/application/wechat/index.html#/guide/137175/chat`, '_blank');
  };

  render() {
    const { event, label, attr1, attr2, attr3, attr4, targetName, targetId } = this.props;
    const { showInfo, fields, loading } = this.state;

    return (
      <div>
        <div>
          {`聊天事件：${
            event == 'wechat_send_message_to_wechat_guide' ? '客户发送消息' : '回复消息给客户'
          } `}
          <small>
            <a onClick={this.showInfo}>点击查看聊天记录</a>
          </small>
        </div>
        {showInfo && (
          <Modal
            title="聊天记录详情"
            closable={true}
            onCancel={this.hideInfo}
            className="modal-overflow"
          >
            <div style={{ float: 'right' }}>
              <Button type="primary" onClick={this.toChatList}>
                查看全部聊天记录
              </Button>
            </div>
          </Modal>
        )}
      </div>
    );
  }
}

const EVENT_MAP = {
  create_customer: ({ attr1 }) => `客户被创建，创建方式:${attr1}`,
  upgrade_stage: ({ attr1, targetName }) => `阶段从 ${attr1} 推进为 ${targetName}`,
  downgrade_stage: ({ attr1, targetName }) => `阶段从 ${attr1} 降低为 ${targetName}`,
  change_owner: ({ attr1, attr2 }) => `负责人从 ${attr1} 变为 ${attr2}`,
  merge_customer: () => `客户记录合并`,
  referrer_register: () => `成为推广人`,
  subscribe: ({ targetName }) => `关注微信公众号 [${targetName}]`,
  unsubscribe: ({ targetName }) => `取消关注微信公众号 [${targetName}]`,
  wechat_leave_message: ({ wechatAccountName }) => `向微信公众号 [${wechatAccountName}] 留言:`,
  click_menu: ({ wechatAccountName, targetName }) =>
    `点击微信公众号 [${wechatAccountName}] 菜单 ${targetName}`,
  wechat_scan: ({ wechatAccountName, targetName }) =>
    `扫描公众号 [${wechatAccountName}] 的二维码 ${targetName}`,
  wechat_user_get_card: ({ targetName, targetId }) => `领取微信卡券 ${targetName}`,
  wechat_user_del_card: ({ targetName, targetId }) => `删除微信卡券 ${targetName}`,
  wechat_user_consume_card: ({ targetName, targetId }) => `核销微信卡券 ${targetName}`,
  wechat_user_gifting_card: ({ targetName, targetId }) => `转赠微信卡券 ${targetName}`,
  wechat_user_active_membercard: ({ targetName, targetId }) => `激活微信会员卡 ${targetName}`,
  wechat_send_template_message: ({ targetName }) => `发送微信模板消息  ${targetName}`,
  cashcoupon_sent: ({ targetName }) => `发放微信代金券  ${targetName}`,
  cashcoupon_claimed: ({ targetName }) => `领取微信代金券  ${targetName}`,
  cashcoupon_used: ({ targetName }) => `核销微信代金券  ${targetName}`,
  wechat_wifi_connected: ({ attr2 }) => `​连接到微信WiFi，店铺id ${attr2}`,
  open_app: ({ targetName, pageId }) =>
    `访问外部应用 <a target='_blank' href='${URL.h5}${pageId}'>${targetName}</a>`,
  click_link_in_app: ({ targetName, pageName, pageId }) =>
    `触发外部应用<a target='_blank' href='${URL.h5}${pageId}'>${
      pageName || pageId
    }</a>中的埋点${targetName}`, //如果没有找到就是已经删除了
  open_page: ({ targetName, targetId, pageType, pageTypeName, attr1, attr3 }) => {
    let url = URL[pageType];
    if (pageType === 'web') {
      url += `/data/url=${encodeURIComponent(`${attr1}${attr3}`)}/name=${encodeURIComponent(
        targetName
      )}`;
    } else {
      url += targetId;
      if (pageType === 'page') {
        url += '#/flowAnalysis';
      }
    }

    return `访问${pageTypeName} <a target='_blank' href='${url}'>${targetName}</a>`;
  },
  submit_form: (props) => <SubmitForm {...props} />,
  share_to_wechat_timeline: ({ targetName, targetId }) =>
    `转发微信朋友圈 <a target='_blank' href='${URL.page}${targetId}#/sharingPath'>${targetName}</a>`,
  share_to_wechat_friends: ({ targetName, targetId }) =>
    `转发微信好友 <a target='_blank' href='${URL.page}${targetId}#/sharingPath'>${targetName}</a>`,
  click_link_in_page: ({ targetName, pageName, pageId }) =>
    `点击微页面<a target='_blank' href='${URL.page}${pageId}#/flowAnalysis'>${
      pageName || pageId
    }</a>中的链接${targetName}`,
  email_requested: ({ targetName, targetId }) =>
    `系统发送邮件<a target='_blank' href='${URL.email}${targetId}'>${targetName}</a>`,
  email_delivered: ({ targetName, targetId }) =>
    `收到邮件<a target='_blank' href='${URL.email}${targetId}'>${targetName}</a>`,
  email_opened: ({ targetName, targetId }) =>
    `打开邮件<a target='_blank' href='${URL.email}${targetId}'>${targetName}</a>`,
  email_unsubscribed: ({ targetName, targetId }) =>
    `取订邮件<a target='_blank' href='${URL.email}${targetId}'>${targetName}</a>`,
  email_spam: ({ targetName, targetId }) =>
    `客户举报垃圾邮件<a target='_blank' href='${URL.email}${targetId}'>${targetName}</a>`,
  click_link_in_email: ({ contentName, pageId, targetName }) =>
    `点击邮件<a target='_blank' href='${URL.email}${pageId}'>${contentName}</a>内链接${targetName}`,
  email_routed: ({ contentName, pageId, targetName }) =>
    `回复邮件<a target='_blank' href='${URL.email}${pageId}'>${contentName}</a>内链接${targetName}`,
  click_link_in_sms: (props) => <SMS_TITLE {...props} />,
  send_sms: ({ targetName }) => `发送短消息 ${targetName}`,
  // make_order: ({ customerId }) => `购买商品和服务 <a target='_blank' href='${URL.order}${customerId}'>订单详情</a>`,
  make_order: (activity) => <ActivityDeal activity={activity} />,
  cancel_order: (activity) => <ActivityDeal activity={activity} />,
  refund_order: (activity) => <ActivityDeal activity={activity} />,

  open_mobile_app: ({ targetName }) => `打开手机应用 ${targetName}`,
  open_mobile_view: ({ targetName }) => `进入手机视图 ${targetName}`,
  mobile_app_notification_received: ({ channelAccount, targetName }) =>
    `收到手机应用通知 ${targetName}`,
  click_mobile_app_notification: ({ channelAccount, targetName }) =>
    `点击手机应用通知 ${targetName}`,
  wechat_confirm_subscribe_message: ({ targetName }) =>
    `接受公众号 [${targetName}] 的一次性订阅消息推送`,
  wechat_receive_reply: ({ wechatAccountName, attr1, summary, targetName, attr4, typeContent }) => {
    const text = `公众号 [${wechatAccountName}] 向客户回复 ${typeContent}`;
    if (attr1 === 'image' && attr4) {
      return (
        <span>
          {text}:
          <Popover content={<img src={attr4} style={{ maxWidth: 200 }} />} placement="leftBottom">
            <a>{targetName || '未命名'}</a>
          </Popover>
        </span>
      );
    } else {
      return text + (summary ? ':' : '');
    }
  },
  wechat_click_menu_message: ({ targetName, attr5, attr6 }) => {
    return (
      <span>
        {`点击公众号 [${targetName}] 菜单消息 `}
        <Popover
          overlayClassName="popover-menu-message"
          content={<MenuMessage dataId={attr5} />}
          placement="top"
        >
          <a>{attr6 || '未命名'}</a>
        </Popover>
      </span>
    );
  },
};

export default (type, props = {}) => EVENT_MAP[type] && EVENT_MAP[type](props);
