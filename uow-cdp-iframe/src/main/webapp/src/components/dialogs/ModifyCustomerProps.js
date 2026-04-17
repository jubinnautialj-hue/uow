/**
 * @author yue on 16/11/29.
 * @fileOverview
 */

import * as React from 'react';
import { message, Row, Col, Select } from 'antd';
import { CustomerPropertyInput } from '@convertlab/ui-common';
const { getFullValue, getOptions, getPropName } = CustomerPropertyInput;
var ListService = require('@convertlab/ui-common').service.meta.list;
var { OPERATORs } = require('@convertlab/ui-common').filter.Constants;
import { Alert, Button, Form } from '@convertlab/c-design';
import './ModifyCustomerProps.less';
class CustomerProperty extends React.Component {
  componentWillMount() {
    const { property } = this.props;
    this.state = {
      parameter: {
        operator: 'equal',
        value: null,
        property: property,
      },
    };

    this.getProp(property);
  }

  getProp = (name) => {
    const param = getPropName(name);

    this.prop = this.props.fields.find((p) => p.name === param);

    if (this.prop) {
      if (this.prop.type === 'FullLocat') {
        this.style = this.prop.type;
      } else {
        this.style = OPERATORs[this.prop.type][0].style;
      }
    }
  };

  onPropChange = (property) => {
    this.getProp(property);

    const parameter = this.state.parameter;
    this.setState({
      parameter: {
        ...parameter,
        property: this.prop.isAttr ? 'attr.' + property : property,
        value: null,
        operator:
          this.prop.type === 'Boolean' || this.prop.type === 'Gender'
            ? 'equal'
            : parameter.operator,
      },
    });
  };

  onValueChange = (value) => {
    this.setState({
      parameter: {
        ...this.state.parameter,
        value,
      },
    });
  };

  onOperatorChange = (operator) => {
    const parameter = this.state.parameter;
    this.setState({
      parameter: {
        ...parameter,
        operator,
        value: operator === 'empty' ? null : parameter.value,
      },
    });
  };

  getValue = () => {
    const { parameter } = this.state;

    const { operator, value } = parameter;

    const propObj = getFullValue(parameter);
    if (operator !== 'empty' && (value == null || value === '')) {
      propObj.invalid = true;
    }

    return propObj;
  };

  render() {
    const { fields, onRemove } = this.props;
    const { parameter } = this.state;
    const operators = [{ id: 'equal', label: '修改为' }];
    if (this.prop && this.prop.type !== 'Boolean') {
      operators.push({ id: 'empty', label: '置空' });
    }

    return (
      <Row gutter={5} type={'flex'} align={'middle'}>
        <Col span={7}>
          <Select
            showSearch
            optionFilterProp="children"
            onChange={this.onPropChange}
            value={getPropName(parameter.property)}
            dropdownMatchSelectWidth={false}
          >
            {fields
              .filter((x) => x.category !== 'customer_stat')
              .map((field) => (
                <Select.Option value={field.name}>{field.label}</Select.Option>
              ))}
          </Select>
        </Col>
        <Col span={5}>
          <Select onChange={this.onOperatorChange} value={parameter.operator} options={operators}>
            {operators.map((o) => (
              <Select.Option value={o.id}>{o.label}</Select.Option>
            ))}
          </Select>
        </Col>
        <Col span={10}>
          {parameter.operator !== 'empty' && this.prop && (
            <CustomerPropertyInput
              parameter={parameter}
              prop={this.prop}
              style={this.style}
              onValueChange={this.onValueChange}
            />
          )}
        </Col>
        <Col span={2}>
          <Button type="link" icon="minus-circle" onClick={onRemove} disabled={!onRemove} danger/>
        </Col>
      </Row>
    );
  }
}

let id = 0;
const getId = () => new Date().getTime() + id++;
export default class ModifyCustomerProps extends React.Component {
  componentWillMount() {
    let { fields } = this.props;
    fields = getOptions(fields);
    this.state = {
      prop: {},
      result: {},
      customerProps: [],
      attrOptionMap: {},
      fields: fields,
    };

    this.defaultProp = 'name';
    if (!fields.find((item) => item.name === 'name')) {
      this.defaultProp = fields[0] && fields[0].name;
    }
  }

  componentDidMount() {
    this.addProperty();
  }

  addProperty = () => {
    this.setState({
      customerProps: this.state.customerProps.concat({ name: this.defaultProp, uuid: getId() }),
    });
  };

  updateProperty = (data, uuid) => {
    this.setState({
      customerProps: this.state.customerProps.map((prop) => (prop.uuid === uuid ? data : prop)),
    });
  };

  removeProperty = (uuid) => {
    this.setState({
      customerProps: this.state.customerProps.filter((prop) => prop.uuid !== uuid),
    });
  };

  pollingTask = (id) => {
    ListService.getBatchTask(id).then((json) => {
      if (json.status === 'finished') {
        message.success('修改成功');
      } else if (json.status === 'failed') {
        if (json.failReason !== 'no list member in the list.') {
          message.error('批量修改失败');
        }
      } else {
        setTimeout(() => this.pollingTask(id), 5000);
      }
    });
  };

  onConfirm = (callback) => {
    const { group_id, criteria } = this.props;
    const properties = this.state.customerProps.reduce((pre, x) => {
      return pre.concat(this[`property_${x.uuid}`].getValue());
    }, []);

    const hasError = properties.find((property) => {
      if (property.invalid) {
        message.error('请在输入框填写对应值');
        return true;
      }
    });

    if (hasError) {
      return;
    }

    const data = {
      taskType: 'modify_property',
      taskDef: {
        properties,
        forceUpdate: true,
        nullAble: true,
      },
    };

    if (criteria) {
      data.criteria = criteria;
    } else {
      data.listId = group_id;
    }

    ListService.createBatchTask(data).then((json) => {
      this.pollingTask(json.id);
      callback && callback();
    });
  };

  render() {
    const { fields, customerProps } = this.state;
    const { isStatic } = this.props;

    return (
      <div className="modify-customer-props">
        {!isStatic && (
          <Alert
            message={'修改客户属性可能导致满足该智能群组筛选条件的客户发生变化'}
          />
        )}
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label={'属性'} className={'cl-form-item-first-line-input'}>
            {customerProps.map((x, i) => (
              <CustomerProperty
                fields={fields}
                key={x.uuid}
                ref={(node) => (this[`property_${x.uuid}`] = node)}
                property={x.name}
                updateProperty={(data) => this.updateProperty(data, x.uuid)}
                onRemove={customerProps.length > 1 && (() => this.removeProperty(x.uuid))}
              />
            ))}
          </Form.Item>
          <Form.Item label={' '}>
            <Button icon="plus-circle" type="link" onClick={this.addProperty} size="small">
              添加修改属性
            </Button>
          </Form.Item>
        </Form>
      </div>
    );
  }
}
