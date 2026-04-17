/**
 * @author yue on 16/11/30.
 * @fileOverview 给群组或者客户添加事件, 需要三个参数,
 *
 * {
 *   group_id : 可选, 群组id
 *   customer_id : 可选, 客户id
 *   confirm : 创建事件后的回调函数。
 * }
 *
 * group_id 和 customer_id不能同时为空。
 */
import { Form } from '@convertlab/c-design';
import { EventPropsConstraint, service } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import { DatePicker, message, Select } from '@convertlab/c-design';
import moment from 'moment';
import * as React from 'react';
import './AddCustomerEvent.less';
const MetaService = service.meta.meta;
const CampaignService = service.app.campaign;

const Format = 'YYYY-MM-DD HH:mm:ss';

const TYPE = {
  DECIMAL: 'Decimal',
  NUMBER: 'Number',
  DATE: 'Date',
  DATETIME: 'DateTime',
};

export default class AddCustomerEvent extends React.Component {
  componentWillMount() {
    const { eventMeta, campaignList } = this.props;

    this.state = {
      logDate: moment(),
      eventName: '',
      eventMeta: eventMeta || [],
      campaignList: campaignList || [],
      sourceList: [],
      contentNameList: [],
      contentName: [],
      eventProps: [],
    };

    this.eventPropsMap = {};
  }

  componentDidMount() {
    let { eventMeta, campaignList } = this.state;

    if (eventMeta.length === 0) {
      MetaService.customer.get().then((data) => {
        const eventMeta = Object.values(data.events).filter((e) => e.isManual);
        this.setPropsMap(eventMeta);
        this.setState({
          eventMeta: eventMeta,
        });
      });
    } else {
      this.setPropsMap(eventMeta);
    }

    if (!campaignList || campaignList.length < 1) {
      CampaignService.campaign.list().then((res) => {
        this.setState({
          campaignList: res,
        });
      });
    }
  }

  setPropsMap = (eventMeta) => {
    eventMeta.map((e) => {
      this.eventPropsMap[e.name] = e.props.filter((p) => {
        // return (p.showInTimeline && DefaultProps.indexOf(p.name) === -1);
        return p.showInTimeline;
      });
    });
  };

  onEventNameChange = (eventName) => {
    const eventProps = this.eventPropsMap[eventName] || [];

    this.setState({
      eventName,
      props: [],
      eventProps,
    });
  };

  onLogDateChange = (logDate) => this.setState({ logDate });

  onConfirm = () => {
    const { logDate, eventMeta, eventName, campaignList, loading, props } = this.state;

    if (loading) return;
    if (!eventName) return message.warn('请选择事件');

    const eventObj = eventMeta.find((event) => event.name === eventName) || {};
    const event = {
      date: logDate.utc().format(),
      event: eventName,
      targetId: '',
      targetName: eventObj.label || '',
      campaignName: '',
    };

    props.forEach((prop) => {
      if (prop.name === 'campaign' && prop.parameter.value) {
        const campaignObj = campaignList.find((c) => c.uuid == prop.parameter.value) || {};
        event.campaignName = campaignObj.title;
      }

      if (prop.parameter.value) {
        if (prop.type === TYPE.DATE) {
          prop.parameter.value = moment(prop.parameter.value).format('YYYY-MM-DD');
        }
        event[prop.name] = prop.parameter.value;
      }
    });

    this.setState({ loading: true });
    return this.props.onConfirm(event).then(() => {
      this.setState({ loading: false });
      this.props.onClose && this.props.onClose();
    });
  };

  onEventPropsChange = (props) => {
    this.setState({
      props: props,
    });
  };

  render() {
    const { eventMeta, eventName, logDate, eventProps, loading, props } = this.state;
    const { modalType, title, onClose } = this.props;

    return (
      <Modal
        okDisabled={loading}
        cancelDisabled={loading}
        modalType={modalType}
        title={title}
        onCancel={onClose}
        cancelText="取消"
        onOk={this.onConfirm}
        okText={modalType === 'inline' ? '' : '确定'}
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label={'事件名称'}>
            <Select
              onChange={this.onEventNameChange}
              value={eventName}
              showSearch
              notFoundContent="没有找到"
              optionFilterProp="children"
            >
              {eventMeta.map((m) => (
                <Select.Option value={m.name} title={m.label}>
                  {m.label}
                </Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item label={'发生时间'}>
            <DatePicker
              showTime
              format={Format}
              allowClear={false}
              placeholder="选择时间"
              value={logDate}
              onChange={this.onLogDateChange}
            />
          </Form.Item>
          {eventName && (
            <EventPropsConstraint
              property={eventName}
              options={eventProps}
              onChange={this.onEventPropsChange}
              value={props}
            />
          )}
        </Form>
      </Modal>
    );
  }
}
