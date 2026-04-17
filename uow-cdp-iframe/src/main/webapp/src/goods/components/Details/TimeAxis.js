import React, { Component } from 'react';
import moment from 'moment';
import { Spin, Pagination, Row, Empty, Icon } from '@convertlab/c-design';
import TimelineInstance from './TimelineInstance';
import './TimeAxis.less';

export default class TimeAxis extends Component {
  constructor(props) {
    super(props);
    this.state = {
      page: 1,
      total: 0,
      dataList: [],
    };
  }

  componentDidMount() {
    this.formatEvents(this.props.itemEvents);
  }

  updateList = (page, pageSize) => {
    let dataList = this.events.slice((page - 1) * pageSize, page * pageSize);
    this.setState({
      page: page,
      dataList,
    });
  };

  componentWillReceiveProps(nextProps) {
    if (nextProps.itemEvents) {
      this.formatEvents(nextProps.itemEvents);
    }
  }

  formatEvents = (itemEvents) => {
    const eventsMap = {};
    itemEvents.forEach((item) => {
      const date = moment(item.dateGoods).format('YYYY-MM-DD');
      const listItem = {
        time: new Date(item.dateGoods),
        value: item.event,
        props: item,
      };
      if (eventsMap[date]) {
        eventsMap[date].push(listItem);
      } else {
        eventsMap[date] = [listItem];
      }
    });

    this.events = Object.keys(eventsMap).map((date) => {
      return {
        date,
        list: eventsMap[date],
      };
    });

    this.setState({
      total: this.events.length,
    });
    this.updateList(1, 6);
  };

  render() {
    const { eventList = [], loading = false, style } = this.props;
    const { page, total, dataList } = this.state;

    return (
      <div className="cl-panel-body vertical-timeline-container timeAxis-container " style={style}>
        <Spin spinning={loading}>
          {dataList.length === 0 && (
            <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="暂无数据" />
          )}
          <div className="vertical-timeline">
            {dataList.map((event, index) => (
              <TimelineInstance
                key={index}
                event={event}
                expanded={index == 0}
                eventList={eventList}
              />
            ))}
          </div>
          <Row type="flex" justify="end">
            {total > 6 && (
              <Pagination onChange={this.updateList} current={page} pageSize={6} total={total} />
            )}
          </Row>
        </Spin>
      </div>
    );
  }
}
