import React, { Component } from 'react';
import { DateSelection,  Filter } from '@convertlab/uilib';
import { Row, Col, InputNumber, Checkbox, Spin, message, Tooltip, Icon ,Form } from '@convertlab/c-design';

const PropsConstraint = Filter.Constraints.PropsConstraint;
var { Service, getMetas } = require('@convertlab/ui-common').filter.waitData;
const urls = require('@convertlab/ui-common').urls;

const Query = location.hash.split('query=')[1];

const { getDateFromInterval, getDateInterval } = DateSelection;
export default class RFM extends Component {
  componentWillMount() {
    this.state = {
      loading: true,
      date: 300,
      r_interval: 45,
      f_interval: 3,
      m_interval: 100,
      onceMeantime: false,
      onceDaily: false,
      props: [],
      enabled: false,
      ...this.getState(),
    };
  }

  componentDidMount() {
    getMetas().then((metas) => {
      let eventsProperty = metas.eventMetas['make_order'].props;
      const { excludeMap } = this.props;
      if (excludeMap) {
        eventsProperty = eventsProperty.filter((item) => !excludeMap[item.value]);
      }
      this.setState({ eventsProperty, loading: false });
    });
  }

  getState = () => {
    if (!Query) {
      return;
    }
    const query = JSON.parse(decodeURI(Query));
    if (query) {
      const {
        definition: { date_interval, rules: _rules, onceMeantime, onceDaily, props },
      } = query;
      const date = getDateFromInterval(date_interval).dateFrom.split('-')[0];
      return {
        date,
        ..._rules,
        onceMeantime,
        onceDaily,
        props,
        enabled: props && props.length > 0,
      };
    }
  };

  isPropsValid = () => {
    const { enabled, props } = this.state;
    if (enabled) {
      if (
        props.find((prop) => {
          const { operator, value, value2, dateType, dateFrom, dateTo } = prop.parameter;
          const property_type = prop.parameter.property_type || prop.property_type;

          if (property_type === 'Date' || property_type === 'DateTime') {
            const noDate = !dateFrom || !dateTo;
            return dateType === 'dynamic' ? noDate : operator === 'between' ? noDate : !value;
          } else if (
            operator !== 'not_empty' &&
            operator !== 'empty' &&
            property_type !== 'Boolean'
          ) {
            return (!value && value !== 0) || (operator === 'between' && !value2 && value2 !== 0);
          }
        })
      ) {
        // message.error('限制事件属性的值不能为空');
        return false;
      }
    }

    return true;
  };

  getPropsData = (noChecking) => {
    if (noChecking === true || this.isPropsValid()) {
      const { enabled, props } = this.state;
      if (enabled) {
        return props.map((prop) => {
          if (Array.isArray(prop.name)) {
            return {
              ...prop,
              name: prop.name[1],
            };
          }
          return { ...prop };
        });
      }
    }
  };

  onConfirm = () => {
    const { date, r_interval, f_interval, m_interval, onceMeantime, onceDaily } = this.state;
    const valuesArr = [date, r_interval, f_interval, m_interval];
    let props = [];
    if (this.isPropsValid()) {
      props = this.getPropsData();
    } else {
      return;
    }

    const err = valuesArr.includes(null) || valuesArr.includes(undefined);
    if (err) {
      return false;
    }
    const date_interval = getDateInterval({ dateFrom: `${date}-day`, dateTo: '0-day' });
    const definition = {
      version: 1,
      category: 'model_rfm',
      date_interval,
      rules: {
        r_interval,
        f_interval,
        m_interval,
      },
      onceMeantime,
      onceDaily,
      props,
    };
    return definition;
  };

  updateState = (valueName, value) => this.setState({ [valueName]: value });
  onEnableChange = (e) => this.setState({ enabled: e.target.checked });

  render() {
    const {
      date,
      r_interval,
      f_interval,
      m_interval,
      onceMeantime,
      onceDaily,
      props,
      eventsProperty,
      loading,
      enabled,
    } = this.state;
    return (
      <Form className="model-rfm " labelCol={{ span:4 }} warpperCol={{ span:20 }}>
        <Form.Item label=" ">
          <span>根据设置，系统会自动为客户分成8类人群，打上RFM标签。</span>
          <Tooltip
            placement="top"
            title={
              <ul>
                <li>RFM含义如下：</li>
                <li>R：Recency 最后一次采购距离今天的天数。</li>
                <li>F：Frequency 一定时间内购买的次数。</li>
                <li>M：Monetary订单金额。</li>
              </ul>
            }
          >
            <Icon type="question-circle-o" />
          </Tooltip>

          <a href={`${urls.help}?helpPath=/hc/kb/article/1092677`} target="_blank">
            RFM分析介绍
          </a>
        </Form.Item>
        <Form.Item label=" ">
          <Col style={{ lineHeight:'44px' }} span={2}>计算窗口期</Col>
            <div>
              过去
              <InputNumber min={1} value={date} onChange={(e) => this.updateState('date', e)} />天
              <span>(标签计算的数据为选择窗口期内客户订单数据)</span>
            </div>
        </Form.Item>
        <Form.Item label=" ">
          R &lt;=
          <InputNumber
            min={1}
            value={r_interval}
            onChange={(e) => this.updateState('r_interval', e)}
          />
          天为近期高度活跃用户
        </Form.Item>
        <Form.Item label=" ">
          F &gt;=
          <InputNumber
            min={1}
            value={f_interval}
            onChange={(e) => this.updateState('f_interval', e)}
          />
          为高忠诚度客户
        </Form.Item>
        <Form.Item label=" ">
          M &gt;=
          <InputNumber
            min={1}
            value={m_interval}
            onChange={(e) => this.updateState('m_interval', e)}
          />
          为高购买力客户
        </Form.Item>
        <Form.Item label=" ">
          <Checkbox
            disabled={onceMeantime}
            checked={onceDaily}
            onChange={(e) => this.updateState('onceDaily', e.target.checked)}
          >
            一天之内重复下单只算一次
          </Checkbox>
        </Form.Item>
        <Form.Item label=" ">
          <Checkbox
            disabled={onceDaily}
            checked={onceMeantime}
            onChange={(e) => this.updateState('onceMeantime', e.target.checked)}
          >
            相同下单时间只算一次
          </Checkbox>
        </Form.Item>
        <Form.Item label=" ">
          <Checkbox checked={enabled} disabled={loading} onChange={this.onEnableChange}>
            限制订单属性
          </Checkbox>
        </Form.Item>
        <div >
          {enabled &&
            (loading ? (
              <Spin />
            ) : (
                <Row type="flex" className="row-lay">
                  <Col offset={1} span={21}>
                    <PropsConstraint
                      onChange={(props) => this.updateState('props', props)}
                      eventsProperty={eventsProperty}
                      category={'event.deal'}
                      constraint={{ props: props }}
                      property={'make_order'}
                      parameter={{}}
                      props={props}
                      getEventPropsData={Service.getEventPropsData}
                      label={'订单属性'}
                    />
                  </Col>
                </Row>
              ))}
        </div>
      </Form>
    );
  }
}
