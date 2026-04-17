/**
 * Created by huangling on 5/7/2017.
 */
import { service } from '@convertlab/ui-common';
import moment from 'moment';
import { filterXss } from '../constants/index';
import { getDateRange } from '../../page/actions/reports';
import { getPercent } from '../../sms/actions/sms';
import { getShortLinkHref, getURLFromShortLink, replaceAll } from '../../sms/actions/template';
const DesignerService = service.content.designer;
const EmailService = service.content.email;
const TagService = service.user.tag;
const {
  queryTemplates,
  removeTemplate,
  queryChannels,
  createTemplate,
  queryTemplatesByIds,
  removeMassSend,
  getTemplate,
  getQuotaInfo,
  getDomainInfo,
  getChannelStatus,
  getChannel,
  addDomain,
  updateDomain,
  channelVerify,
  getIncorrect,
  getNotExisting,
  getUnsubscribed,
  getReportSpam,
  checkIncorrect,
  cleanIncorrect,
  getSendRecord,
  startExport,
  getExportStatus,
  updateTemplate,
  requestVerify,
  getReports,
} = EmailService;

const addToList = (type, listId) => EmailService[`add${type}ToList`](listId);

const formatReport = (record, reports) => {
  const report = reports[record.id] || {};

  const {
    email_delivered,
    email_opened,
    click_link_in_email,
    email_unsubscribed,
    email_requested,
    email_spam,
  } = report;

  record.sent = email_requested;
  record.email_delivered = email_delivered;
  record.delivered = getPercent(email_delivered, email_requested);
  record.opened = getPercent(email_opened, email_requested);
  record.clicked = getPercent(click_link_in_email, email_requested);
  record.unsubscribed = getPercent(email_unsubscribed, email_requested);
  record.spam_report = getPercent(email_spam, email_requested);
  record.report = report;

  return record;
};

const queryMassSendList = (page = 1, pageSize = 10, query = {}) => {
  return EmailService.queryMassSend(
    {
      status: '!initial',
      taskType: 'send',
      sidx: 'sentDate',
      ...query,
    },
    page,
    pageSize
  );
};

const queryScheduleList = (page = 1, pageSize = 10, query = {}) => {
  return EmailService.queryMassSend(
    {
      sentType: 'schedule',
      taskType: 'send',
      status: 'initial',
      ...query,
    },
    page,
    pageSize
  );
};

const scheduleSend = ({ sendGroupId, templateId, ...props }) => {
  return EmailService.createMassSend({
    sentType: 'schedule',
    taskType: 'send',
    listId: sendGroupId,
    template: templateId,
    ...props,
  });
};

const immediateSend = ({ sendGroupId, templateId, ...props }) => {
  return EmailService.createMassSend({
    sendType: 'manual',
    taskType: 'send',
    listId: sendGroupId,
    template: templateId,
    ...props,
  }).then((data) => {
    if (data.id) {
      return EmailService.doMassSend(data.id).then((data) => {
        if (data.code == '200') {
          return {}; // success returns nothing.
        } else if (data.code == '40021') {
          return { error: '邮件发送配额不足, 请充值' };
        } else {
          return { error: '未知异常，请联系管理员协助处理。' };
        }
      });
    }
    return data;
  });
};

const testSend = (templateId, email, customerId) => {
  const promise = EmailService.sendTest(templateId, { email, customerId });

  return promise.then((data) => {
    if (data.code == '200') {
      return {};
    } else if (data.code == '40025') {
      return { error: '邮件地址错误，发送失败。' };
    } else if (data.code == '40021') {
      return { error: '邮件发送额度不足，请充值。' };
    } else {
      return { error: '未知异常，请联系管理员协助处理。' };
    }
  });
};

var subject = '申请充值邮件配额';
var body =
  '你好，我是XXXXX公司的DM Hub用户，我的登陆用户名是：xxxxxxxx，在使用的时候发现邮件配额不足，现申请充值邮件1,000,000封，谢谢。';
const mailHref = `mailto:success@convertlab.com?subject=${encodeURIComponent(
  subject
)}&body=${encodeURIComponent(body)}`;

const getSource = (item, key, index, dateRange, sourceName, lineDataObj = {}) => {
  const value = item[key] || 0;
  const lineData = lineDataObj.data || dateRange.map((item) => 0);
  lineData[index] = value;
  lineDataObj.source = sourceName;
  lineDataObj.data = lineData;

  return lineDataObj;
};

const getLineSources = (uuid, range) => {
  const data = {
    select: 'event,source,date',
    startDate: moment(range.startDate).format('YYYY-MM-DD'),
    endDate: moment(range.endDate).format('YYYY-MM-DD'),
    batchIds: [uuid],
    events: ['email_opened', 'click_link_in_email'],
  };

  return DesignerService.getPageStats(data).then((res) => {
    let lineOpenPv, lineOpenUv, lineClickPv, lineClickUv;
    const dateRange = getDateRange(data.startDate, data.endDate);
    res.map((item) => {
      'use strict';
      const index = dateRange.findIndex((date) => date == item.date);
      if (item.event === 'email_opened') {
        lineOpenPv = getSource(item, 'pv', index, dateRange, '打开邮件', lineOpenPv);
        lineOpenUv = getSource(item, 'uv', index, dateRange, '打开邮件', lineOpenUv);
      } else if (item.event === 'click_link_in_email') {
        lineClickPv = getSource(item, 'pv', index, dateRange, '点击链接', lineClickPv);
        lineClickUv = getSource(item, 'uv', index, dateRange, '点击链接', lineClickUv);
      }
    });

    if (!lineOpenPv) {
      lineOpenPv = getSource({}, 'pv', -1, dateRange, '打开邮件');
    }

    if (!lineOpenUv) {
      lineOpenUv = getSource({}, 'uv', -1, dateRange, '打开邮件');
    }

    if (!lineClickPv) {
      lineClickPv = getSource({}, 'pv', -1, dateRange, '点击链接');
    }

    if (!lineClickUv) {
      lineClickUv = getSource({}, 'uv', -1, dateRange, '点击链接');
    }

    return {
      pv: [lineOpenPv, lineClickPv],
      uv: [lineOpenUv, lineClickUv],
    };
  });
};

const formatLinkHref = (htmlText, ctnm, formatFunc) => {
  const urls = htmlText.match(/<a.*?<\/a>/gi);
  if (urls) {
    for (const shortLink of urls) {
      const $dom = $(shortLink);
      const href = $dom.attr('href');
      const url = formatFunc($dom, encodeURIComponent('邮件'), ctnm);
      htmlText = htmlText.replace(`href="${href}"`, `href="${url}"`); //防止页面上出现多个相同的地址
    }
  }

  return htmlText;
};

const getContentData = (contentText = '', links, name) => {
  let contentData = contentText;
  const matches = contentText.match(/(\?|&|&amp;)cl_ctnm=[^&'"]+/g);
  if (matches) {
    matches.map((ctnm) => {
      contentData = replaceAll(contentData, ctnm, `${ctnm[0]}cl_ctnm=${name}`);
    });
  }

  contentData = replaceAll(contentData, '&amp;', '&');

  // handle old data, delete this after a year, now is 2020/09/07
  const prefix = 'surl';
  const formatId = (id) => (id.startsWith(prefix) ? id : `${prefix}${id}`);
  // end of delete

  const urlMap = {};
  const contentTags = [];
  contentData = formatLinkHref(contentData, name, ($dom, ...args) => {
    let href = $dom.attr('href');
    //data-cl-id is target id
    const id = $dom.attr('id');
    if (id && href && !href.startsWith('${')) {
      href = getShortLinkHref(href, ...args);
      href = `\${${formatId(id)}!'${href}'}`;
    }
    const eventId = $dom.attr('data-cl-event');
    if (eventId) {
      const tags = $dom.attr('data-cl-tag')?.split(',');
      contentTags.push({
        type: eventId,
        contentId: formatId(id),
        contentName: name,
        tags,
      });

      urlMap[formatId(id)] = true;
    }
    return href;
  });

  return {
    content: filterXss(replaceAll(contentData, '&amp;', '&')),
    links: links
      .filter((l) => urlMap[formatId(l.id)])
      .map((l) => ({
        ...l,
        id: formatId(l.id),
        props: l.props?.filter((p) => p.value || p.value === 0),
      })),
    saveContentTags: async () => {
      for (const data of contentTags) {
        await TagService.saveContentTagMaps(data);
      }
    },
  };
};

export {
  getContentData,
  formatLinkHref,
  queryTemplates,
  removeTemplate,
  queryChannels,
  createTemplate,
  formatReport,
  queryMassSendList,
  queryScheduleList,
  removeMassSend,
  queryTemplatesByIds,
  getReports,
  scheduleSend,
  immediateSend,
  testSend,
  mailHref,
  getTemplate,
  getQuotaInfo,
  getDomainInfo,
  getChannelStatus,
  getChannel,
  addDomain,
  updateDomain,
  channelVerify,
  getIncorrect,
  getNotExisting,
  getUnsubscribed,
  getReportSpam,
  checkIncorrect,
  cleanIncorrect,
  getSendRecord,
  addToList,
  startExport,
  getExportStatus,
  getLineSources,
  updateTemplate,
  requestVerify,
  replaceAll,
  getShortLinkHref,
  getURLFromShortLink,
};
