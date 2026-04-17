import { Icon, Statistic, Button, Tag, Tooltip, Divider } from '@convertlab/c-design';
import { customer } from '@convertlab/ui-common';
import _ from 'lodash';
import moment from 'moment';
import React, { Component } from 'react';
import xss from 'xss';
import getEventTitle from './EVENT_TEMPLATES';
import './TimelineInstance.less';
const Dict = customer.setting.dict;
_.templateSettings.interpolate = /{([\s\S]+?)}/g;

const TimeLineBLock = (props) => {
  const { onClick, isSum, time, timeIcon, icon, isSystem, children } = props;
  return (
    <div className="vertical-timeline-block">
      <div className={'vertical-date can-click ' + (isSum ? 'day' : 'time')} onClick={onClick}>
        {time}
        {timeIcon && <Icon type={timeIcon} />}
      </div>
      <div
        className={'vertical-timeline-icon ' + (isSum ? 'noicon' : '')}
        style={{ color: icon ? icon.color : '' }}
      >
        {!isSum && icon.render()}
      </div>
      {children && (
        <div
          className={
            'vertical-timeline-content' +
            (isSum ? ' can-click ' : '') +
            (isSystem ? ' is_system' : '')
          }
          onClick={isSum ? onClick : undefined}
        >
          {children}
        </div>
      )}
    </div>
  );
};

const setWechatAccountName = (activity, accounts) => {
  const wechatAccount = accounts.find((x) => x.id == activity.channelAccount) || {};
  activity.wechatAccountName = wechatAccount.name || '未知';
};

const getValue = (value, meta, event) => {
  // special cases:s
  if (meta.name === 'amount') {
    if (event === 'luckydraw_win' || event === 'send_redpack') {
      return `${value / 100}元`;
    }
  } else if (meta.name === 'viewDuration') {
    return `${Math.round(value / 1000)}秒`;
  }

  // common logic
  if (meta.type === 'DateTime') {
    return moment(value).format('YYYY-MM-DD HH:mm:ss');
  } else if (meta.type === 'Date') {
    return moment(value).format('YYYY-MM-DD');
  } else if (meta.type === 'Text' && meta.options?.length > 0) {
    const label = meta.options.find((l) => l.value == value)?.label;
    return label || value || '';
  } else if (meta.type === 'Decimal' && typeof value === 'number') {
    return parseFloat(value.toFixed(2)).toLocaleString();
  }

  return value;
};

export default class TimeLineInstance extends Component {
  componentWillMount() {
    this.state = {
      expanded: this.props.expanded,
    };
    this.cacheEventMap = {};
  }

  onDayClick = () => this.setState({ expanded: !this.state.expanded });

  getTitle = (activity) => {
    const { eventMap, wechatPubAccounts, appMap, pageMap, stages, customerEvents, isUdoData } = this.props;

    let evtTitle,
      evtName = activity.event || '';

    const evt = eventMap[evtName] || {};

    if (evtName && evt.showInTimeline) {
      //客户自定义时间不显示targetName，显示自定义事件的label
      if (evtName.indexOf('c_') >= 0) {
        evtTitle = _.template(evt.label || '')(activity);
      } else {
        // 32是个magic number。因为微页面的uuid是32位长。在后台事件中,打开微页面和打开网站都是open_page只能靠pageId的长度来区分。
        if (evtName === 'open_page') {
          if (!activity.pageType) {
            if (activity.pageId && activity.pageId.length === 32) {
              activity.pageType = 'page';
            } else {
              activity.pageType = 'web';
            }
          }

          activity.pageTypeName = Dict.pageType[activity.pageType];
        } else if (evtName === 'create_customer') {
          activity.attr1 = Dict.creationMethod[activity.attr1] || '未知';
        } else if (evtName === 'create_membership') {
          activity.attr1 = Dict.creationMethodForMember[activity.attr1] || '未知';
        } else if (evtName === 'upgrade_stage' || evtName === 'downgrade_stage') {
          activity.attr1 = Dict.getLabel(stages, activity.attr1) || '未知';
          activity.targetName = Dict.getLabel(stages, activity.targetId) || '未知';
        } else if (evtName === 'wechat_receive_reply') {
          const messageType = activity.attr1;
          activity.typeContent = Dict.replyDict[messageType] || '未知';
          const mediaId = activity.attr3 ? activity.attr3 : '';

          if (mediaId) {
            switch (messageType) {
              case 'page': {
                activity.summary = (
                  <a href={`${Dict.URL.page}${mediaId}#/flowAnalysis`} target="_blank">
                    {activity.summary || ''}
                  </a>
                );
                break;
              }
              case 'news_ext': {
                activity.summary = (
                  <a href={mediaId} target="_blank">
                    {activity.summary || ''}
                  </a>
                );
                break;
              }
              case 'image': {
                if (activity.attr4) {
                  activity.summary = '';
                }
                break;
              }
              case 'wxapp': {
                activity.summary = (
                  <div>
                    <div>小程序名称：{activity.attr5}</div>
                    <div>小程序路径：{activity.attr4}</div>
                  </div>
                );
                break;
              }
            }
          }

          setWechatAccountName(activity, wechatPubAccounts);
        } else if (evtName === 'click_link_in_app') {
          if (activity.pageId && appMap[activity.pageId]) {
            activity.pageName = appMap[activity.pageId].title;
          }
        } else if (evtName === 'click_link_in_page') {
          if (activity.pageId && pageMap[activity.pageId]) {
            activity.pageName = pageMap[activity.pageId].name;
          }
        } else if (
          evtName === 'wechat_scan' ||
          evtName === 'click_menu' ||
          evtName === 'wechat_leave_message'
        ) {
          setWechatAccountName(activity, wechatPubAccounts);
        } else if (evtName === 'membership_point_incr' || evtName === 'membership_point_decr') {
          if (activity.targetId) {
            const eventItem = customerEvents.find((e) => e.name === activity.targetId);
            if (eventItem) activity.targetId = eventItem.label || '';
          }
        } else if (evtName === 'wechat_user_consume_card') {
          activity.summary = '';
        }

        const _activity = { ...activity };
        if (_activity.attr1 == null) {
          _activity.attr1 = '';
        }
        if (_activity.targetName == null) {
          _activity.targetName = '';
        }

        // 是否来自UDO自定义对象的timeline
        if (isUdoData && (evtName == 'make_order' || evtName == 'refund_order')) {
          evtTitle = evt.label;
        } else {
          evtTitle = getEventTitle(evtName, _activity) || _.template(evt.title || evt.label || '')(_activity);
        }

      }
    }

    if (typeof evtTitle === 'string') {
      evtTitle = xss(evtTitle, {});
    }
    return evtTitle;
  };

  getItem = (activity) => {
    const {
      eventMap,
      data: { sum },
    } = this.props;
    const key =
      activity.__CL_TIME_LINE_KEY ||
      Object.values(activity)
        .filter((d) => d)
        .join('_') + Object.keys(this.cacheEventMap).length;
    if (!this.cacheEventMap[key]) {
      this.cacheEventMap[key] = this.getTitle(activity);
      activity.__CL_TIME_LINE_KEY = key;
    }

    const { summary } = activity;
    const { date, tag, score, event = '' } = activity;
    const eventDate = moment(date);

    const evtTitle = this.cacheEventMap[key];

    const evt = eventMap[event] || {};

    const sources = [];
    const props = evt.originProps || evt.props;

    if (props) {
      props.forEach((propMeta) => {
        const originValue =
          activity[propMeta.column] == null ? activity[propMeta.name] : activity[propMeta.column];

        if (propMeta.showInTimeline && originValue != undefined) {
          const value = getValue(originValue, propMeta, event);

          const source = <span>{`${propMeta.label}：${value}`}</span>;
          if (value == originValue) {
            sources.push(source);
          } else {
            sources.push(<Tooltip title={originValue}>{source}</Tooltip>);
          }
        }
      });
    }

    let tags = [];

    if (tag && tag !== 'undefined' && tag !== 'null') {
      let tag_str = tag;
      if (tag_str.indexOf('}') > -1) {
        try {
          tag_str = '[' + tag_str + ']';
          JSON.parse(tag_str).map((tag) => {
            tags.push(tag.label);
          });
        } catch (e) {
          tags.push(tag);
        }
      } else {
        tags = tag.split(',');
      }
    }

    const group = sum[evt.category] || {};
    return (
      <TimeLineBLock
        onClick={this.onDayClick}
        isSystem={!evt.engaged}
        time={eventDate.format('HH:mm:ss')}
        icon={{
          color: evt.pluginId ? '#4da1ff' : group.color,
          render: () => {
            if (evt.pluginId) {
              return <Icon type="user" />;
            } else {
              return <Icon type={group.icon || 'user'} />;
            }
          },
        }}
      >
        {evt.engaged ? (
          !!score && (
            <Statistic
              value={score}
              valueStyle={{ color: score > 0 ? '#059baa' : '#e74948', fontSize: 12 }}
              prefix={<Icon type={score > 0 ? 'arrow-up' : 'arrow-down'} />}
              style={{ position: 'absolute', right: '20px', top: '21px' }}
            />
          )
        ) : (
            <Button
              icon="cl:xitongshijian"
              tooltip="系统事件"
              type="link"
              style={{ position: 'absolute', right: '15px', top: '6px' }}
            />
          )}
        <p key="eventTitle" className="evt-name">
          {typeof evtTitle == 'string' ? (
            <span dangerouslySetInnerHTML={{ __html: evtTitle }} />
          ) : (
              <span>{evtTitle}</span>
            )}
        </p>
        {!!(sources.length || summary || tags.length) && <Divider />}
        <p className="source-line">{sources}</p>
        <p>{summary}</p>
        {tags.length > 0 && (
          <div className="vertical-timeline-content-label">
            <Icon type="tag" />
            {tags.map((tag) => (
              <Tag key={tag}>{tag}</Tag>
            ))}
          </div>
        )}
      </TimeLineBLock>
    );
  };

  render() {
    const { expanded } = this.state;
    const {
      data: { sum, activity, day },
    } = this.props;

    return (
      <div className="timeline-group">
        <TimeLineBLock
          isSum
          onClick={this.onDayClick}
          time={day}
          timeIcon={expanded ? 'down' : 'right'}
        >
          {expanded
            ? null
            : Object.values(sum).map((group, index) => (
              <div className="evtype" key={index}>
                <Icon type={group.icon || 'user'} style={{ color: group.color }} />
                {group.label}X{group.count}
              </div>
            ))}
        </TimeLineBLock>
        {expanded && activity.map((item, i) => <div key={i}>{this.getItem(item)}</div>)}
      </div>
    );
  }
}
