import React, { Component } from 'react';
import { Row, Col, Input, message, Button, Modal, Form } from '@convertlab/c-design';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

const style = {
  row: {
    marginTop: '0px',
    marginBottom: '0px',
  },
  colLabel: {
    lineHeight: '31px',
    textAlign: 'left',
  },
};

const KEYS = [
  'attr',
  'quantity',
  // 'amount',
  'date',
];
const KEY_LABEL = {
  Text: '文本',
  // Number: '数量',
  Decimal: '数值',
  Date: '日期',
  DateTime: '日期时间',
};

class EventProp extends Component {
  onChange = (column, key, value) => {
    const { items, onChange } = this.props;
    onChange(
      items.map((item) => {
        if (item.column === column) {
          return {
            ...item,
            [key]: value,
          };
        }
        return item;
      })
    );
  };

  updateLabel = (column) => (e) => this.onChange(column, 'label', e.target.value);

  updateName = (column) => (e) => this.onChange(column, 'name', `c_${e.target.value}`);

  render() {
    const { items = [], onDelete } = this.props;

    const formLayout = {
      labelCol: { span: 8 },
      wrapperCol: { span: 16 },
    };

    return (
      <Form {...formLayout}>
        {items.map((item) => (
          <Row key={item.column} type="flex" align="middle">
            <Col span={23}>
              <Row>
                <Col span={12}>
                  <Form.Item label={`${KEY_LABEL[item.type]}属性名称`}>
                    <Input value={item.label} onChange={this.updateLabel(item.column)} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="属性ID">
                    <Input
                      addonBefore={<span style={{ padding: '0 5px' }}>c_</span>}
                      placeholder="仅支持英文、数字和下划线"
                      value={item.name.slice(2)}
                      onChange={this.updateName(item.column)}
                      style={{ width: '100%' }}
                    />
                  </Form.Item>
                </Col>
              </Row>
            </Col>
            <Col span={1}>
              <Button onClick={() => onDelete(item.column)} type="link" icon="minus-circle" />
            </Col>
          </Row>
        ))}
      </Form>
    );
  }
}

export default class EventsEditor extends Component {
  componentWillMount() {
    const { eventName = '', event = '', events, props } = this.props;
    this.state = {
      eventName: eventName,
      eventId: event ? event.slice(2) : '',
      events: event ? events.filter((e) => e.event != event) : events,
      attrs: [], //自定义属性 - 文本
      quantitys: [], //自定义属性 - 数值
      dates: [],
      maximum: 70,
    };

    if (props) {
      props.map((item) => {
        if (item.isAttr) {
          KEYS.find((k) => {
            if (item.column.indexOf(k) === 0) {
              this.state[`${k}s`].push({
                column: item.column,
                type: item.type,
                name: item.name,
                label: item.label,
                isAttr: item.isAttr,
              });
            }
          });
        }
      });
    }
  }

  eventIdExist = (id) => {
    const { events = [] } = this.state;
    return events.find((e) => e.event === `c_${id}`);
  };

  onConfirm = () => {
    const { eventName, eventId } = this.state;

    if (eventName.trim() === '') {
      message.warning('请输入事件名称');
      return true;
    }
    if (eventId.trim() === '') {
      message.warning('请输入事件ID');
      return true;
    }
    if (!/^[a-z0-9_]*$/i.test(eventId)) {
      message.warning('请输入正确的事件ID, 只能包含字母、数字和下划线');
      return true;
    } else if (this.eventIdExist(eventId.trim())) {
      message.warning('事件ID 已存在，请重新输入');
      return true;
    }

    const data = {
      eventName: eventName.trim(),
      eventId: `c_${eventId.trim()}`,
      props: [],
    };

    const uniqueMap = {};
    const systemPropMap = {};

    const isNotValid = (item) => {
      const { label, name, type } = item;
      if (!label) {
        return `请先输入${KEY_LABEL[type]}属性名称`;
      }
      if (!/^c_[a-z0-9_]*$/i.test(name)) {
        return '请输入正确的事件属性ID, 只能包含字母、数字和下划线';
      }
    };

    const saveAttr = (key) => {
      const items = this.state[key];
      return items.find((item) => {
        const error = isNotValid(item);
        if (error) {
          message.warning(error);
          return true;
        }

        if (uniqueMap[item.name]) {
          message.warning(`存在相同的属性ID: ${item.name} ！`);
          return true;
        } else if (systemPropMap[item.name]) {
          message.warning(`已存在相同的系统属性ID: ${item.name} ！`);
          return true;
        } else {
          uniqueMap[item.name] = item.label;
        }

        item.isAttr = true;
        data.props.push(item);
      });
    };

    const error = KEYS.find((key) => {
      if (saveAttr(key + 's')) {
        return true;
      }
    });

    if (error) {
      return true;
    }

    this.props.onConfirm && this.props.onConfirm(data);
  };

  handleEventChange = (e) => this.setState({ eventName: e.target.value });
  handleEventIdChange = (e) => this.setState({ eventId: e.target.value });

  addAttr = (key, columnKey, type) => {
    const items = this.state[key];

    for (let i = 1; i <= this.state.maximum; i++) {
      let column = columnKey + i;
      if (!items.find((item) => item.column === column)) {
        this.setState({
          [key]: items.concat({
            column: column,
            type: type,
            name: '',
            label: '',
          }),
        });
        return;
      }
    }
  };

  addText = () => this.addAttr('attrs', 'attr', 'Text');
  addQuantity = () => this.addAttr('attrs', 'attr', 'Decimal');
  addDate = () => this.addAttr('attrs', 'attr', 'Date');
  addDateTime = () => this.addAttr('attrs', 'attr', 'DateTime');

  onDelete = (name) => (column) => {
    const items = this.state[name];
    const newItems = items.filter((item) => item.column !== column);
    this.setState({ [name]: newItems });
  };

  onAttrChange = (name) => (items) => this.setState({ [name]: items });

  render() {
    const { eventName, eventId, dates, attrs, quantitys, maximum } = this.state;
    const { isSystem, onClose, confirmLoading, forUpdate } = this.props;

    let propsLength = dates.length + attrs.length + quantitys.length;

    const formLayout = {
      labelCol: { span: 4 },
      wrapperCol: { span: 20 },
    };

    return (
      <Modal
        title={`${GOODS_DISPLAY.name}事件`}
        onCancel={onClose}
        onOk={this.onConfirm}
        cancelText="取消"
        okText="保存"
        confirmLoading={confirmLoading}
        width={800}
        visible={true}
      >
        <Row>
          <Col span={23}>
            <Form {...formLayout}>
              <Form.Item label="事件名称">
                <Input
                  disabled={isSystem}
                  placeholder="事件名称"
                  value={eventName}
                  onChange={this.handleEventChange}
                />
              </Form.Item>
              <Form.Item label="事件ID">
                <Input
                  addonBefore={<span style={{ padding: '0 5px' }}>c_</span>}
                  disabled={forUpdate}
                  placeholder="仅支持英文、数字和下划线"
                  value={eventId}
                  style={{ width: '100%' }}
                  onChange={this.handleEventIdChange}
                />
              </Form.Item>
              <Form.Item label="事件附加属性">
                <Row gutter={8} className="input-row">
                  <Col span={6}>
                    <Button
                      // disabled={attrs.length >= 40}
                      disabled={maximum - propsLength < 1}
                      onClick={this.addText}
                    >
                      添加文本属性
                    </Button>
                  </Col>
                  <Col span={6}>
                    <Button
                      // disabled={quantitys.length >= 3}
                      disabled={maximum - propsLength < 1}
                      onClick={this.addQuantity}
                    >
                      添加数值属性
                    </Button>
                  </Col>
                  <Col span={6}>
                    <Button disabled={maximum - propsLength < 1} onClick={this.addDate}>
                      添加日期属性
                    </Button>
                  </Col>
                  <Col span={6}>
                    <Button disabled={maximum - propsLength < 1} onClick={this.addDateTime}>
                      添加日期时间属性
                    </Button>
                  </Col>
                </Row>
              </Form.Item>
            </Form>
          </Col>
        </Row>
        <Row className="mb10">
          <Col offset={5} style={{ color: '#7a96c2' }}>
            还可以创建{maximum - propsLength + ''}个事件属性
          </Col>
        </Row>
        {KEYS.map((k) => {
          const key = k + 's';
          return (
            <EventProp
              key={key}
              items={this.state[key]}
              onChange={this.onAttrChange(key)}
              onDelete={this.onDelete(key)}
            />
          );
        })}
      </Modal>
    );
  }
}
