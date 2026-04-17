import { IconButton, LabelRow, Select } from '@convertlab/uilib';
import { Checkbox, Input, Radio, Row } from 'antd';
import React, { Component } from 'react';
// import ContentTagSelector from './ContentTagSelector';
// import EventPropsConstraint from './EventPropsConstraint';
import './TrakingDialog.less';

const RadioGroup = Radio.Group;

const EVENT_TYPE = {
  CUSTOMER_CLICK: 'custom_click',
  IN_PAGE: 'click_link_in_page',
  IN_EMAIL: 'click_link_in_email',
};

export const getEventProps = (events, event) => {
  const eventMeta = events.find((item) => item.event === event);
  if (eventMeta) {
    return eventMeta.props
      .filter((item) => item.showInFilter && ['Date', 'DateTime'].indexOf(item.type) < 0)
      .map((item) => ({ ...item, value: '' }));
  } else {
    return [];
  }
};

export default class TrackSetting extends Component {
  constructor(props) {
    super(props);

    const { event, defaultEvent } = props;

    this.state = {
      eventType: event === defaultEvent ? defaultEvent : EVENT_TYPE.CUSTOMER_CLICK,
    };
  }

  componentDidMount() {
    this.setSelectedProps();
  }

  setSelectedProps = () => {
    const { eventMetaProps, event, events } = this.props;

    if (eventMetaProps) {
      this.setState({
        eventsProperty: getEventProps(events, event),
        selectedProps: eventMetaProps
          .filter((p) => p.value)
          .map((p) => ({
            name: p.name,
            isAttr: p.isAttr,
            parameter: {
              operator: 'equal',
              property_type: p.type,
              value: p.value,
            },
          })),
      });
    } else {
      this.setState({ selectedProps: [] });
    }
  };

  onEventChange = (event) => {
    const { eventType } = this.state;
    const { defaultEvent, setEvent, events } = this.props;
    if (eventType === defaultEvent) {
      setEvent({ name: event, event: defaultEvent, selectedProps: [] });
    } else {
      this.setState(
        {
          eventsProperty: getEventProps(events, event),
          selectedProps: [],
        },
        () => this.propsNode && this.propsNode.reset(),
      );

      const eventObj = events.find((e) => e.event === event) || {};
      setEvent({
        name: eventObj.name,
        event,
        selectedProps: [],
      });
    }
  };

  onEventTypeChange = (e) => {
    const eventType = e.target.value;
    this.setState({ eventType }, () => {
      this.onEventChange('');
    });
  };

  onEventPropsChange = (selectedProps) => {
    const { setEvent } = this.props;
    const { eventsProperty } = this.state;
    setEvent({
      selectedProps: eventsProperty.map((prop) => {
        const valueItem = selectedProps.find((p) => p.name === prop.name);
        if (valueItem && valueItem.parameter.value) {
          prop.value = valueItem.parameter.value;
        }
        return prop;
      }),
    });
    this.setState({ selectedProps });
  };

  render = () => {
    const { eventsProperty, eventType, selectedProps } = this.state;
    const {
      event,
      contentTags,
      disabled,
      setContentTags,
      name,
      events,
      showSetting,
      setShowTrackSetting,
      defaultEvent = 'click_link_in_page',
    } = this.props;

    return (
      <>
        <Row type="flex" align="middle">
          <Checkbox onChange={setShowTrackSetting} disabled={disabled} checked={showSetting}>
            追踪链接
          </Checkbox>
          <IconButton
            icon="question-circle-o"
            theme="filled"
            text={
              <>
                <span>你可以为链接设置点击事件并添加内容标签.</span>
                <span>一旦客户点击链接, 将记录对应事件或内容标签; </span>
                <span>
                  追踪设置完成后, 链接旁边会有
                  <small className="cl-link-tracked" />
                  标记.{' '}
                </span>
                <span>
                  {`点击查看 `}
                  <a
                    className="cl-help"
                    target="_blank"
                    href="http://help.convertlab.com/hc/kb/article/1036425/"
                  >
                    自定义事件和点击链接事件的区别
                  </a>
                </span>
              </>
            }
          />
        </Row>
        {!!showSetting && !disabled && (
          <div className="inner-content">
            <Row>
              <RadioGroup onChange={this.onEventTypeChange} value={eventType}>
                <Radio value={defaultEvent}>记录为点击链接事件</Radio>
                <Radio value={EVENT_TYPE.CUSTOMER_CLICK}>记录为自定义事件</Radio>
              </RadioGroup>
            </Row>
            {eventType === defaultEvent ? (
              <LabelRow title="事件名" titleSpan={3}>
                <Input value={name} onChange={(e) => this.onEventChange(e.target.value)} />
              </LabelRow>
            ) : (
              <Row>
                <Select
                  value={event}
                  loading={!events}
                  options={events || []}
                  optionValueKey="event"
                  optionLabelKey="name"
                  onChange={this.onEventChange}
                  getPopupContainer={(triggerNode) => triggerNode.parentNode}
                />
              </Row>
            )}
            <LabelRow title="请选择内容标签">
              {/*<ContentTagSelector onChange={setContentTags} value={contentTags} />*/}
            </LabelRow>
            {/*{event && event !== defaultEvent && (*/}
              {/*<>*/}
                {/*<div>*/}
                  {/*<strong>记录事件属性</strong>(可选,仅支持记录文本或数值类型的事件属性)*/}
                {/*</div>*/}
                {/*<EventPropsConstraint*/}
                  {/*className="props-constraint-container"*/}
                  {/*ref={(node) => (this.propsNode = node)}*/}
                  {/*category="event.c_events"*/}
                  {/*property={event}*/}
                  {/*eventsProperty={eventsProperty || []}*/}
                  {/*onChange={this.onEventPropsChange}*/}
                  {/*props={selectedProps || []}*/}
                  {/*propsCount={{}}*/}
                  {/*staticDatePicker*/}
                {/*/>*/}
              {/*</>*/}
            {/*)}*/}
          </div>
        )}
      </>
    );
  };
}
