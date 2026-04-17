/**
 * Created by huangling on 10/4/2018.
 */
import { urls, service, customer } from '@convertlab/ui-common';
import { Tag, Tooltip } from 'antd';
import moment from 'moment';
import React from 'react';

const UserService = service.user.user;
const TagService = service.user.tag;
const MktcmpService = service.campaign.mktcmp;
const ReferService = service.plugin.refer;
const MetaService = service.meta.meta;
const LoyaltyService = service.app.loyalty;
const Dict = customer.setting.dict;

const renderColumn = ({ key, record, type }) => {
  let label = record[key];
  if (key.indexOf('attr.') === 0) {
    const attr = key.substr(5);
    if (record.attr) {
      label = record.attr[attr];
    } else {
      label = record[attr];
    }
  }

  try {
    switch (key) {
      case 'createMethod':
        const createMethod = record.createMethod;
        const createFrom = record.createFromName ? `<${record.createFromName}>` : '';
        if (createMethod === 'ImportFromWechat') {
          return `${createFrom}微信公众号粉丝`;
        } else if (createMethod === 'SubmitForm') {
          const href = `${urls.dataMonitor}#/website/embedded/uuid=${record.createFrom}`;
          return (
            <span>
              提交表单<a href={href}>{createFrom}</a>
            </span>
          );
        } else if (createMethod === 'WechatPageAuthorization') {
          let href = '';
          if (record.createFromName) {
            href = '/application/page/pages.html?uuid=' + record.createFrom;
          }
          return <span>访问微信授权页面{href ? <a href={href}>{createFrom}</a> : ''}</span>;
        } else {
          return Dict.creationMethod[createMethod];
        }
      case 'tags':
        const tags = (label && label.split(',')) || [];
        let flag = false,
          moreTags = [];
        const tagsLabel = tags.map(function (tag, i) {
          moreTags.push(<Tag key={i}>{tag}</Tag>);
          if (i > 4) {
            flag = true;
            return;
          }
          return <Tag key={i}>{tag}</Tag>;
        });
        return (
          <div>
            {tagsLabel}
            {flag && (
              <Tooltip
                title={
                  <div>
                    <div style={{ marginBottom: 5 }}>全部标签:</div>
                    {moreTags}
                  </div>
                }
                trigger="click"
                placement="bottom"
                overlayClassName="name-tooltip"
                getPopupContainer={() => document.querySelector('.ant-table')}
              >
                <Tag key="more" className="more-tags">
                  ····
                </Tag>
              </Tooltip>
            )}
          </div>
        );
      case 'gender':
        return Dict.getLabel(Dict.gender, label);
      case 'stage':
        return record.stageName;
      case 'membershipLevel':
        return record.membershipLevel;
      case 'campaignId':
        return record.campaignTitle;
      // case 'referrer':
      //   return record.referrerName;
      case 'ownerId':
        return record.ownerName;
      case 'source':
      case 'contentName':
        try {
          label = decodeURIComponent(label || '');
        } catch (e) {
          // if decode failed, do nothing
        }
    }
  } catch (e) {
    return '--';
  }

  switch (type) {
    case 'Boolean':
      return label === 'false' || !label ? '否' : '是';
    case 'Number':
      if (key.indexOf('attr.') === 0) {
        let attr = key.substr(5);
        label = (record.attr && record.attr[attr]) || record[attr];
      }
      return label || '';
    case 'Date':
    case 'DateTime':
      if (key.indexOf('attr.') === 0) {
        let attr = key.substr(5);
        label = (record.attr && record.attr[attr]) || record[attr];
      }
      return (
        (label && moment(label).format(type === 'Date' ? 'YYYY-MM-DD' : 'YYYY-MM-DD HH:mm')) || ''
      );
    default:
      return label;
  }
};

const getLabelForId = (keys, list, onChange) => {
  const getLabelForIdMap = {
    //查询客户关联的营销活动
    campaignId: {
      exec: (ids) => MktcmpService.findByUuids(ids.join(',')),
      labelName: 'campaignTitle',
    },
    //查询客户关联的推广人
    // referrer: {
    //   exec: (ids) => ReferService.referrer.findByIds(ids.join(',')),
    //   labelName: 'referrerName',
    // },
    //查询客户关联的客户负责人
    ownerId: {
      exec: (ids) => UserService.findByIds(ids.join(',')),
      labelName: 'ownerName',
    },
    //查询客户关联的标签
    tags: {
      exec: TagService.getCustomerTags,
      labelName: 'tags',
      defaultValue: null,
    },
    stage: {
      exec: () =>
        MetaService.customer.stages().then((data) => {
          const dataMap = {};
          data.map((d) => {
            dataMap[d.key] = d.name;
          });
          return dataMap;
        }),
      labelName: 'stageName',
      defaultValue: null,
    },
    membershipLevel: {
      exec: LoyaltyService.level.getRules,
      labelName: 'membershipLevelName',
      defaultValue: null,
    },
  };

  keys.find((key) => {
    const ids = Object.keys(getLabelForIdMap);
    if (ids.length === 0) {
      return true;
    }

    ids.find((id) => {
      if (id === key) {
        const funcObj = getLabelForIdMap[id];
        const uuids = _.uniq(list.filter((l) => l[id]).map((l) => l[id]));
        if (uuids.length > 0) {
          funcObj.exec(uuids).then((dataMap) => {
            list = list.map((l) => {
              l[funcObj.labelName] =
                dataMap[l[id]] ||
                (funcObj.defaultValue === undefined ? l[id] : funcObj.defaultValue);
              return l;
            });
            onChange(list);
          });
        }
        delete getLabelForIdMap[id];
        return true;
      }
    });
  });
};

const getTargetOrigin = () => {
  switch (window.location.origin) {
    case 'https://uow-dev-app.lingyue-digital.com':
      return 'https://cdpdev-api.lingyue-digital.com';
    case 'https://uowstg-app.lingyue-digital.com':
      return 'https://cdpstg-api.lingyue-digital.com';
    case 'https://uowint-app.lingyue-digital.com':
      return 'https://cdpint-api.lingyue-digital.com';
    case 'https://uow-app.lingyue-digital.com':
      return 'https://cdp-api.lingyue-digital.com';
    default:
      return 'https://cdpdev-api.lingyue-digital.com';
  }
}

export { renderColumn, getLabelForId, getTargetOrigin };
