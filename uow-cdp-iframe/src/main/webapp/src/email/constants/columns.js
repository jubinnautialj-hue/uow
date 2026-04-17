/**
 * Created by huangling on 27/6/2017.
 */
import { Badge, Icon, Tooltip } from '@convertlab/c-design';
import { urls } from '@convertlab/ui-common';
import moment from 'moment';
import React from 'react';
import { NumberLink } from '../../sms/constants/columns';

const batch = {
  title: '发送批次',
  dataIndex: 'batch',
  key: 'batch',
};

const name = {
  title: '邮件名称',
  dataIndex: 'name',
  key: 'name',
  className: 'width15em',
  render: (name, record) => {
    return (
      <a href={`${urls.email_view}/id=${record.templateId}`} target="_blank">
        {record.name}
      </a>
    );
  },
};

const groupName = {
  title: `发送群组/发送时间`,
  key: 'groupName',
  dataIndex: 'groupName',
  className: 'width15em',
  render: (name, record) => {
    const { listId, sentDate, scheduledDate, sentType, status } = record;
    const date = sentType == 'schedule' && status == 'initial' ? scheduledDate : sentDate;
    return (
      <div>
        <a href={`${urls.customer_group}#/view/${listId}`} target="_blank">
          {name}
        </a>
        <div>{date ? moment(date).format('YYYY-MM-DD HH:mm:ss') : null}</div>
      </div>
    );
  },
};

const sendStatus = {
  title: '状态',
  key: 'status',
  dataIndex: 'status',
  className: 'width10em',
  render: (status, record) => {
    const reason = {};
    switch (status) {
      case 'initial':
        reason.status = 'default';
        reason.text = '创建';
        break;
      case 'processing':
        reason.status = 'warning';
        reason.text = '发送中';
        break;
      case 'finished':
        reason.status = 'success';
        reason.text = '发送成功';
        break;
      case 'failed':
        reason.status = 'error';

        reason.text = '发送失败';
        if (record.failReason == '-9999') {
          reason.text = <Tooltip title="邮件发送配额不足，请充值。">发送失败</Tooltip>;
        } else if (record.failReason == '40021') {
          reason.text = <Tooltip title="邮件发送配额不足，请充值。">发送失败</Tooltip>;
        } else {
          reason.text = <Tooltip title="未知异常，请联系管理员协助处理。">未知异常</Tooltip>;
        }
        break;
      default:
        return status;
    }
    return <Badge {...reason} />;
  },
};

const applyStatus = {
  title: '状态',
  dataIndex: 'status',
  key: 'status',
  className: 'width10em',
  render: (status, record) => {
    const reason = {};
    switch (status) {
      case 'verifying':
        reason.status = 'warning';
        reason.text = '审核中';
        break;
      case 'verifyfailed':
        reason.status = 'error';
        if (record.rejectMsg) {
          reason.text = (
            <Tooltip title={record.rejectMsg}>
              审核未通过
              <Icon type="question-circle-o" />
            </Tooltip>
          );
        } else {
          reason.text = '审核未通过';
        }
        break;
      case 'verified':
        reason.status = 'success';
        reason.text = '审核通过';
        break;
      case 'draft':
        reason.status = 'default';
        reason.text = '草稿';
        break;
    }
    return <Badge {...reason} />;
  },
};

const templateColumns = [
  name,
  {
    title: '类型',
    key: 'type',
    dataIndex: 'type',
    className: 'width10em',
    render: (value, record) => {
      return value === 'notify' ? '通知类' : value === 'market' ? '营销类' : '';
    },
  },
  {
    title: '群发记录',
    key: 'sendCount',
    dataIndex: 'sendCount',
    className: 'width10em',
  },
  {
    title: '创建人/创建时间',
    key: 'ownerName',
    dataIndex: 'ownerName',
    className: 'width10em',
    render: (name, record) => {
      return (
        <p>
          <span>{name}</span>
          <br />
          <span>{moment(record.dateCreated).format('YYYY-MM-DD')}</span>
        </p>
      );
    },
  },
];

const sendDetails = [
  {
    title: '发送数',
    key: 'sent',
    dataIndex: 'sent',
    render: (number, record) => (
      <NumberLink type="email_requested" record={record} category="event.email" />
    ),
  },
  {
    title: '送达数',
    key: 'email_delivered',
    dataIndex: 'email_delivered',
    render: (number, record) => (
      <NumberLink type="email_delivered" record={record} category="event.email" />
    ),
  },
  {
    title: '送达率',
    key: 'delivered',
    dataIndex: 'delivered',
  },
  {
    title: '打开率',
    key: 'opened',
    dataIndex: 'opened',
  },
  {
    title: '点击率',
    key: 'clicked',
    dataIndex: 'clicked',
  },
];

const templateSendColumns = [
  batch,
  {
    title: '发送群组',
    key: 'groupName',
    dataIndex: 'groupName',
    width:"20%",
    render: (name, record) => {
      return (
        <a href={`${urls.customer_group}#/view/${record.listId}`} target="_blank">
          {name}
        </a>
      );
    },
  },
  {
    title: '发送时间',
    key: 'sentDate',
    dataIndex: 'sentDate',
    className: 'width15em',
    width:"15%",
    render: (sentDate, record) => {
      if (!sentDate && !record.scheduledDate) {
        return '--';
      }
      let icon = 'cl:th_fasong';
      if (record.sentType == 'schedule' && record.status == 'initial') {
        icon = 'clock-circle';
        sentDate = record.scheduledDate;
      }
      return (
        <div>
          <Icon type={icon} />
          {moment(sentDate).format('YYYY-MM-DD HH:mm:ss')}
        </div>
      );
    },
  },
  ...sendDetails,
];

const sendColumns = [name, batch, groupName, sendStatus, ...sendDetails];

const scheduleColumns = [
  name,
  {
    title: '发送群组',
    key: 'groupName',
    dataIndex: 'groupName',
    className: 'width10em',
    render: (name, record) => {
      return (
        <a href={`${urls.customer_group}#/view/${record.listId}`} target="_blank">
          {name}
        </a>
      );
    },
  },
  {
    title: '发送时间',
    key: 'sentDate',
    dataIndex: 'sentDate',
    className: 'width15em',
    render: (sentDate, record) => {
      let icon = 'cl:th_fasong';
      if (record.sentType == 'schedule' && record.status == 'initial') {
        icon = 'clock-circle';
        sentDate = record.scheduledDate;
      }
      return (
        <div>
          <Icon type={icon} />
          {sentDate ? moment(sentDate).format('YYYY-MM-DD HH:mm:ss') : '--'}
        </div>
      );
    },
  },
];

const settingColumns = [
  {
    title: '配置项',
    className: 'width5em',
    dataIndex: 'item',
    key: 'item',
  },
  {
    title: '状态',
    className: 'width5em',
    dataIndex: 'verify',
    key: 'verify',
    render: (verify) =>
      verify ? (
        <Icon type="check-circle" className="active" style={{ color:"#6fd028" }} />
      ) : (
        <Icon type="close-circle" className="inActive" style={{ color:"#f16b6f" }} />
      ),
  },
  {
    title: '类型',
    className: 'width5em',
    dataIndex: 'type',
    key: 'type',
  },
  {
    title: '主机记录',
    className: 'width20em',
    key: 'domain',
    dataIndex: 'domain',
  },
  {
    title: '需配置的值',
    key: 'value',
    dataIndex: 'value',
    render: (value) => {
      return value.split('\n').map((v) => <div>{v}</div>);
    },
  },
];

const NotExistingColumns = [
  {
    title: '邮箱地址',
    className: 'width5em',
    dataIndex: 'email',
    key: 'email',
  },
  {
    title: '关联客户',
    className: 'width5em',
    dataIndex: 'customerId',
    key: 'customerId',
    render: (customerId, record) => {
      const url = `${urls.customer}#/list/id=${customerId}`;
      return <a onClick={() => window.open(url)}>{record.customerName}</a>;
    },
  },
];

const ReportSpamColumns = [
  ...NotExistingColumns,
  {
    title: '举报时间',
    className: 'width5em',
    dataIndex: 'timestamp',
    key: 'timestamp',
    render: (time) => (time ? moment(time).format('YYYY-MM-DD HH:mm:ss') : '--'),
  },
];

const UnsubscribedColumns = [
  ...NotExistingColumns,
  {
    title: '发信域名',
    className: 'width5em',
    dataIndex: 'domain',
    key: 'domain',
  },
  {
    title: '退订时间',
    className: 'width5em',
    dataIndex: 'timestamp',
    key: 'timestamp',
    render: (time) => (time ? moment(time).format('YYYY-MM-DD HH:mm:ss') : '--'),
  },
];

export {
  templateColumns,
  templateSendColumns,
  sendColumns,
  scheduleColumns,
  sendStatus,
  settingColumns,
  UnsubscribedColumns,
  ReportSpamColumns,
  NotExistingColumns,
  NotExistingColumns as IncorrectColumns,
};
