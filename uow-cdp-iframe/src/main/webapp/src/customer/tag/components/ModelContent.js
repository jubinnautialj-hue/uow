import React, { Component } from 'react';
import { Alert, InputNumber, Form, Select, Row, Col } from '@convertlab/c-design';
import { DateSelection } from '@convertlab/uilib';
const urls = require('@convertlab/ui-common').urls;

const { getDateFromInterval, getDateInterval } = DateSelection;
const Query = location.hash.split('query=')[1];

export default class ModeltagContent extends Component {
  componentWillMount() {
    const { rules } = this.props;
    const contentTagRules = rules.filter((r) => r.modelType === 'model_content_tag') || [];
    this.state = {
      contentTagRules,
      // definition: contentRules.definition || {},
      ...this.getState(),
    };
  }

  getState = () => {
    if (!Query) {
      return;
    }
    const query = JSON.parse(decodeURI(Query));
    if (query.definition && Object.values(query.definition).length > 0) {
      const {
        definition: { group_id, date_interval, group_name, times },
      } = query;
      const date = getDateFromInterval(date_interval).dateFrom.split('-')[0];
      return {
        date,
        times,
        group_id: group_id.toString().split(',')[0],
        group_name,
      };
    }
  };

  findChild = (arr, groupId) => {
    const { contentTagDimensions } = this.props;
    const obj = contentTagDimensions.find((d) => d.parentId == groupId);
    if (obj) {
      arr.push(obj.id);
      arr.concat(this.findChild(arr, obj.id));
    }
    return arr;
  };
  onConfirm = () => {
    const { group_id, times, date, group_name } = this.state;
    const date_interval = getDateInterval({ dateFrom: `${date}-day`, dateTo: '0-day' });
    const errArr = [date, group_id, date_interval];
    const err = errArr.includes(null) || errArr.includes(undefined);
    if (err) return false;
    const groupArr = [group_id];
    groupArr.concat(this.findChild(groupArr, group_id));
    return {
      category: 'model_content_tag',
      times,
      group_id: groupArr.join(','),
      group_name,
      date_interval,
    };
  };
  onGroupChange = (e) => {
    const { contentTagDimensions } = this.props;
    const obj = contentTagDimensions.find((c) => c.id == e) || {};
    this.setState({ group_id: e, group_name: obj.name });
  };

  updateState = (valueName, value) => this.setState({ [valueName]: value });

  render() {
    const { contentTagDimensions } = this.props;
    const { group_id, times, date, contentTagRules } = this.state;
    const disabledItems = [];
    contentTagRules.map((m) => {
      m.definition &&
        m.definition.group_id &&
        m.definition.group_id
          .toString()
          .split(',')
          .map((v) => disabledItems.push(v));
    });
    const options = contentTagDimensions.map((item) => {
      if (disabledItems.find((d) => d == item.id)) {
        item.disabled = true;
      }
      return item;
    });
    return (
      <>
        <Alert
          type="info"
          showIcon
          message={
            <>
              <span>
                统计一段时间内客户身上某组内容标签的标记频次，将标记次数最高的内容标签转化为对应的客户标签
              </span>
              <a href={`${urls.help}?helpPath=/hc/kb/article/1231730`} target="_blank">
                点击查看详细说明
              </a>
            </>
          }
          style={{ marginBottom: '20px' }}
        />
        <Form.Item
          label="客户身上属于"
          wrapperCol={{ span: 18 }}
          className="cl-form-item-first-line-input"
        >
          <Select
            style={{ width: 180 }}
            disabled={Query}
            value={group_id}
            // options={options}
            dropdownMatchSelectWidth={false}
            onChange={this.onGroupChange}
          >
            {options.map((item) => (
              <Select.Option key={item.id} value={item.id}>
                {item.label}
              </Select.Option>
            ))}
          </Select>
          分组的内容标签
        </Form.Item>
        <Form.Item label="在最近" wrapperCol={{ span: 18 }}>
          <InputNumber
            style={{ width: 180 }}
            value={date}
            min={1}
            defaultValue={20}
            onChange={(e) => this.updateState('date', e)}
          />
          天内标记次数最多
        </Form.Item>
        <Form.Item label="且至少被标记" wrapperCol={{ span: 18 }}>
          <InputNumber
            style={{ width: 180 }}
            value={times}
            min={1}
            defaultValue={30}
            onChange={(e) => this.updateState('times', e)}
          />
          次的将被转化为客户标签
        </Form.Item>
      </>
    );
  }
}
