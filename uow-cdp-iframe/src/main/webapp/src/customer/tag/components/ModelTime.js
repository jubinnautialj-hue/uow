import React, { Component } from 'react';
import { Row, Col, InputNumber, Input, Spin, message, Button, Form } from '@convertlab/c-design';
import { filter } from '@convertlab/ui-common';
const Filters = filter.Filters;
const { getMetas } = filter.waitData;
const Query = location.hash.split('query=')[1];

export default class ModelTime extends Component {
  constructor(props) {
    super(props);
    this.state = {
      rules: [
        { label: '凌晨', start: 1, end: 6 },
        { label: '上午', start: 6, end: 12 },
      ],
      metas: null,
      ...this.getState(),
    };
    this.loadData();
  }

  loadData = () => {
    getMetas().then((metas) => {
      this.setState({ metas });
    });
  };

  getState = () => {
    if (!Query) {
      return;
    }
    const query = JSON.parse(decodeURI(Query));
    if (query) {
      const {
        definition: { date_interval, rules, filters },
      } = query;
      return {
        rules,
        filters,
      };
    }
  };

  onConfirm = () => {
    const { rules } = this.state;
    const valuesArr = [];
    const filters = this.filter.onConfirm();
    rules.map((rule) => {
      valuesArr.push(rule.label ? rule.label : null);
      valuesArr.push(rule.start);
      valuesArr.push(rule.end);
    });
    const err = valuesArr.includes(null) || valuesArr.includes(undefined);
    if (err || !filters) {
      return false;
    }
    this.setState({ filters });
    const definition = {
      version: 1,
      category: 'model_time',
      rules,
      filters,
    };
    return definition;
  };
  onRulesChange = (value, index, key) => {
    if (value > 24 && (key === 'start' || key === 'end')) {
      return message.error('时间设置不允许超过24：00');
    }
    const { rules } = this.state;
    rules.find((rule, i) => {
      if (i === index) {
        rule[key] = value;
        return true;
      }
    });
    this.setState({ rules });
  };
  addRange = () => {
    const { rules } = this.state;
    rules.push({
      label: '',
      start: rules[rules.length - 1].end + 1,
      end: rules[rules.length - 1].end + 2,
    });
    this.setState({ rules });
  };
  delRange = (index) => {
    const rules = this.state.rules.filter((rule, i) => index !== i);
    this.setState({ rules });
  };
  filterChange = (filters) => console.log(filters);
  render() {
    const { filters, rules, metas } = this.state;
    return (
      <>
        <Form.Item label={'选择计算的事件'}>
          {metas ? (
            <Filters
              categories={['customer.events']}
              metas={{ ...metas }}
              filters={filters}
              maxCount={{ groups: 1, conditions: 1 }}
              minCount={{ conditions: 1 }}
              ref={(node) => (this.filter = node)}
              getFilter={() => ({
                category: 'event.wechat',
                property: 'subscribe',
                property_type: '',
                parameter: {},
              })}
              constraintDisplay={{
                dateRange: false,
                totalScore: false,
              }}
              excludeMap={{
                'event.campaign': true,
                submit_form_data: true,
                'customer.event': true,
              }}
              onChange={this.filterChange}
            />
          ) : (
            <Spin />
          )}
        </Form.Item>
        <Form.Item label={'时间区间设置'} className="cl-form-item-first-line-input">
          <div>
            {rules.map((rule, index) => {
              const { label, start, end } = rule;
              return (
                <Row gutter={5} type={'flex'} justify={'middle'}>
                  <Col span={4}>
                    <Input
                      value={label}
                      onChange={(e) => this.onRulesChange(e.target.value, index, 'label')}
                    />
                  </Col>
                  <Col span={10}>
                    <InputNumber
                      value={start}
                      onChange={(e) => this.onRulesChange(e, index, 'start')}
                      min={rules[index - 1] ? rules[index - 1].end : 0}
                      max={24}
                    />
                    :00 -
                    <InputNumber
                      value={end}
                      onChange={(e) => this.onRulesChange(e, index, 'end')}
                      min={start + 1}
                      max={24}
                    />
                    :00
                  </Col>
                  <Col span={2}>
                    <Button
                      icon={'minus-circle'}
                      type={'link'}
                      danger
                      disabled={rules.length < 2}
                      onClick={() => this.delRange(index)}
                    />
                  </Col>
                </Row>
              );
            })}
            <Button
              icon={'plus-circle'}
              type={'link'}
              onClick={this.addRange}
              disabled={rules[rules.length - 1].end >= 24}
            >
              新增区间
            </Button>
          </div>
        </Form.Item>
      </>
    );
  }
}
