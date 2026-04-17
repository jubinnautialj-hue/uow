import { Button, Empty, Pagination, Row, Spin } from '@convertlab/c-design';
import { DateSelector, service, filter } from '@convertlab/ui-common';
import moment from 'moment';
import React, { Component } from 'react';
import AddCustomerEvent from '../../../targetgroup/components/dialogs/AddCustomerEvent';
import EventFilter from './DataFilter';
import './Timeline.less';
import TimelineInstance from './TimelineInstance';
const CustomerService = service.user.customer;
const UdoImpalaService = service.udo.impala;
const DesignerService = service.content.designer;
const PageService = service.content.page;
const WechatService = service.content.wechat;
const MetaService = service.meta.meta;
const { getMetas } = filter.waitData;
const { getUdoFilterData } = filter.waitUdoData;

export default class EventTimeline extends Component {
  componentWillMount() {
    this.state = {
      customerEvents: [],
      timelineEvents: [],
      expandDates: [],
      metas: {},
      pageMap: {},
      appMap: {},
      currentPage: 1,
      pageSize: 50,
      total: 0,
      showLogDialog: false,
      metaReady: false,
      dateRange: {
        dateFrom: '1-year',
        dateTo: 'any',
        dateType: 'dynamic',
      },
    };
  }

  componentDidMount() {
    const { isUdoData } = this.props
    WechatService.pubAccount
      .query()
      .then((wechatPubAccounts) => this.setState({ wechatPubAccounts }));

    Promise.all([
      DesignerService.publishedList('title'),
      PageService.external.getList(),
      getMetas(),
      getUdoFilterData(),
      MetaService.events(),
    ]).then(([pages, apps, metas, udoMetas, events]) => {
      const pageMap = {};
      pages.content.pages = pages.content.pages || [];
      pages.content.pages.map((p) => {
        if (p.uuid) {
          pageMap[p.uuid] = p;
        }
      });
      this.setState({ pageMap: pageMap });

      const linkMap = {};
      apps = apps || [];
      apps.map((p) => {
        if (p.uuid) {
          linkMap[p.uuid] = p;
        }
      });
      this.setState({ appMap: linkMap });

      const customerEvents = [];
      events.map((e) => {
        [].push.apply(customerEvents, e.events);
      });

      this.setState({ customerEvents });

      this.setState({ metaReady: true, metas: isUdoData ? udoMetas : metas }, this.getData);
    });
  }

  changPage = (currentPage, pageSize) => {
    this.setState({ currentPage, pageSize });
  };

  getAttr = (filterEvents) => {
    const { metas } = this.state;
    let events;
    if (!filterEvents) {
      events = Object.values(metas.eventMetas);
    } else {
      events = filterEvents.map((event) => metas.eventMetas[event]);
    }

    const selectedAttr = new Set();
    events.map((event) =>
      (event.originProps || event.props).filter((p) => {
        if ((event.title || p.showInTimeline) && /[a-z]+\d+$/.test(p.column)) {
          selectedAttr.add(p.column);
        }
      })
    );
    const attrs = [];
    selectedAttr.forEach((a) => attrs.push(a));

    return attrs.sort().join(',');
  };

  getData = () => {
    const { dateRange, filterEvents, loading, metaReady, metas } = this.state;
    if (loading || !metaReady) {
      return;
    }
    this.setState({ loading: true });
    const { id, bk, isUdoData = false } = this.props;
    const dateObj = {
      dateFrom: moment(dateRange.dateFrom).utc().format(),
      dateTo: moment(dateRange.dateTo).utc().format(),
      dateType: dateRange.dateType,
    };

    const events =
      filterEvents &&
      filterEvents.split(',').map((event) => {
        if (event === 'open_site' || event === 'open_page_by_id') {
          return 'open_page';
        } else {
          return event;
        }
      });

    if (isUdoData) {
      UdoImpalaService.queryUdoEvents(
        id,
        bk,
        dateObj,
        events && events.join(','),
        this.getAttr(events)
      ).then((data) => {
        const timeLineInstance = data.filter(
          (x) => metas.eventMetas[x.event] && metas.eventMetas[x.event].showInTimeline
        );

        this.setState({
          timelineEvents: timeLineInstance,
          loading: false,
          total: timeLineInstance.length,
        });
      });
    } else {
      CustomerService.queryCustomerEvents(
        id,
        dateObj,
        events && events.join(','),
        this.getAttr(events)
      ).then((data) => {
        const timeLineInstance = data.filter(
          (x) => metas.eventMetas[x.event] && metas.eventMetas[x.event].showInTimeline
        );

        this.setState({
          timelineEvents: timeLineInstance,
          loading: false,
          total: timeLineInstance.length,
        });
      });
    }


  };

  showLogDialog = () => this.setState({ showLogDialog: true });

  onDateChange = (dateRange) => {
    this.setState(
      {
        dateRange: {
          dateFrom: dateRange.startDate,
          dateTo: dateRange.endDate,
          dateType: 'static',
        },
        currentPage: 1,
      },
      this.getData
    );
  };

  onFilterEventsChange = (filterEvents) => {
    this.setState({ filterEvents, currentPage: 1 }, this.getData);
  };

  addCustomerEvent = (event) => {
    event.customerId = this.props.id;

    return CustomerService.createEvent(event).then(this.getData);
  };

  getActivityMap = () => {
    const { timelineEvents, pageSize, currentPage, metas } = this.state;
    const data = timelineEvents.slice((currentPage - 1) * pageSize, currentPage * pageSize);
    const activityMap = {};
    data.map((eventObj) => {
      if (eventObj.event === 'view_page') {
        eventObj.event = 'open_page';
      }

      const date = moment(eventObj.date).format('YYYY-MM-DD');
      if (!activityMap[date]) {
        activityMap[date] = {
          day: date,
          sum: {},
          activity: [],
        };
      }

      activityMap[date].activity.push(eventObj);
      const eventName = eventObj.event;

      // just in case the custom event is deleted
      if (eventName && !metas.eventMetas[eventName] && eventName.startsWith('c_')) {
        metas.eventMetas[eventName] = {
          name: eventName,
          category: 'event.c_events',
          props: [],
        };
      }

      const event = metas.eventMetas[eventName];
      let group;
      if (event.pluginId) {
        group = metas['event.cp_events'].props.find(
          (p) => `event.${p.groupName}` === event.category
        );
      } else {
        group = metas[event.category];
      }

      if (group) {
        const sum = activityMap[date].sum;
        if (sum[group.groupName]) {
          sum[group.groupName].count++;
        } else {
          sum[group.groupName] = {
            icon: group.icon,
            color: group.color,
            label: group.groupLabel,
            count: 1,
          };
        }
      }
    });

    return activityMap;
  };

  render() {
    const {
      showLogDialog,
      pageSize,
      currentPage,
      metas,
      metaReady,
      loading,
      total,
      wechatPubAccounts,
      appMap,
      pageMap,
      dateRange,
      customerEvents,
    } = this.state;
    const { stages, eventMeta, campaign, sources, editable, style, isUdoData = false } = this.props;

    const activityMap = this.getActivityMap();
    const events = Object.keys(activityMap);

    return (
      <Row
        className="vertical-timeline-container"
        data-step="5"
        data-intro="DM Hub捕捉到客户的所有行为都会记录到该时间轴里"
        data-position="left"
        style={style}
      >
        <div onClick={this.getData} style={{ display: 'none' }}>
          refresh Data
        </div>
        <Spin spinning={loading}>
          <Row type="flex" align="middle" justify="space-between">
            <Row type="flex">
              <DateSelector
                onDateChange={this.onDateChange}
                range={90}
                dateRange={dateRange}
                getContainer={() =>
                  document.getElementsByClassName('vertical-timeline-container')[0]
                }
              />
              {metaReady && <EventFilter onChange={this.onFilterEventsChange} metas={metas} isUdoData={isUdoData} />}
            </Row>
            {editable && (
              <Button onClick={this.showLogDialog} type="link" icon="plus-circle">
                记录事件
              </Button>
            )}
          </Row>

          {events.length === 0 && (
            <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="暂无数据" />
          )}
          <div className="vertical-timeline">
            {events.map((day, index) => (
              <TimelineInstance
                expanded={index == 0}
                key={day + '' + index}
                data={activityMap[day]}
                wechatPubAccounts={wechatPubAccounts}
                eventMap={metas.eventMetas}
                appMap={appMap}
                stages={stages}
                pageMap={pageMap}
                customerEvents={customerEvents}
                isUdoData={isUdoData}
              />
            ))}
          </div>
          <Row type="flex" justify="end">
            {total > pageSize && (
              <Pagination
                onChange={this.changPage}
                pageSize={pageSize}
                current={currentPage}
                total={total}
              />
            )}
          </Row>
        </Spin>
        {showLogDialog && (
          <AddCustomerEvent
            title="记录事件"
            eventMeta={eventMeta}
            campaignList={campaign}
            sources={sources}
            onConfirm={this.addCustomerEvent}
            onClose={() => this.setState({ showLogDialog: false })}
          />
        )}
      </Row>
    );
  }
}
