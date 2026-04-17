import React, { Component } from 'react';
import { Icon } from 'antd';
import moment from 'moment';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

const TimeLineBLock = (props) => {
  const { onClick, isSum, time, timeIcon, isSystem, children } = props;
  return (
    <div className="vertical-timeline-block">
      <div
        className={'vertical-date can-click ' + (isSum ? 'day' : 'time')}
        onClick={onClick}
      >
        {time}
        {timeIcon && <Icon type={timeIcon} />}
      </div>
      <div
        className={
          isSum ? 'vertical-timeline-icon noicon' : 'vertical-timeline-icon noicon time-node'
        }
      ></div>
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

export default class TimeLineInstance extends Component {
  componentWillMount() {
    this.state = {
      expanded: this.props.expanded,
    };

    this.notDisplayProps = ['id', 'dateGoods', 'idStr', 'event'];
  }

  onDayClick = () => this.setState({ expanded: !this.state.expanded });

  getItem = (item) => {
    const { time, label, props } = item;
    const content = [];
    content.push(
      <p key="eventTitle" className="evt-name">
        {label}
      </p>
    );
    content.push(
      <p key="source" className="source-line">
        {props.map((prop, index) => {
          if (!prop.showInTimeline) return null;
          let value =
            prop.type.toLocaleLowerCase() === 'datetime'
              ? moment(prop.value).format('YYYY-MM-DD HH:mm:ss')
              : prop.value;
          return (
            <span key={`props${index}`}>
              {prop.label}: {value}
            </span>
          );
        })}
      </p>
    );

    return (
      <TimeLineBLock onClick={this.onDayClick} time={moment(time).format('HH:mm:ss')}>
        {content}
      </TimeLineBLock>
    );
  };

  formatEvent = () => {
    let {
      event: { list = [] },
      eventList,
    } = this.props;
    let repeatObj = {};
    let eventNameMap = {};
    let newList = [];
    //获取事件的名称, 属性的名称, 属性值的格式
    list = list.sort((item1, item2) => {
      return item2.time - item1.time;
    });

    list.forEach((item) => {
      if (!repeatObj[item.value]) {
        repeatObj[item.value] = 1;
      } else {
        repeatObj[item.value] += 1;
      }

      let eventMap = eventList.find((e) => e.name === item.value) || {};
      eventNameMap[item.value] = eventMap.label || `${GOODS_DISPLAY.name}事件`;

      let propsMaps = eventMap.props || [];
      let obj = {
        key: item.value,
        time: item.time,
        label: eventMap.label || '', //获取事件名称
      };

      obj.props = Object.keys(item.props)
        .filter((key) => !~this.notDisplayProps.indexOf(key.toLocaleLowerCase()))
        .map((key) => {
          //获取属性的名称
          let propsMap = propsMaps.find((p) => p.name === key) || {};
          propsMap = JSON.parse(JSON.stringify(propsMap));
          propsMap.value = item.props[key];
          return propsMap;
        });
      newList.push(obj);
    });

    let repeatArr = [];
    Object.keys(repeatObj).forEach((key) => {
      //获取事件发生次数, 在时间轴收起来的时候使用
      repeatArr.push({
        value: eventNameMap[key],
        count: repeatObj[key],
      });
    });
    return {
      newList: newList,
      repeatArr: repeatArr,
    };
  };

  render() {
    const { expanded } = this.state;
    const {
      event: { date },
    } = this.props;
    const { repeatArr, newList } = this.formatEvent();

    return (
      <div className="timeline-group">
        <TimeLineBLock
          isSum
          onClick={this.onDayClick}
          time={date}
          timeIcon={expanded ? 'caret-down' : 'caret-right'}
        >
          {expanded
            ? null
            : repeatArr.map((item, index) => {
                return (
                  <div className="evtype" key={index}>
                    {item.count > 1 && `${item.value} x${item.count}`}
                    {item.count < 2 && `${item.value}`}
                  </div>
                );
              })}
        </TimeLineBLock>
        {expanded && newList.map((item, i) => <div key={i}>{this.getItem(item)}</div>)}
      </div>
    );
  }
}
