import React from 'react';
import { Input, Button, Radio, Row, Col, message, Modal, Form } from '@convertlab/c-design';
var MultiOptions = require('@convertlab/ui-common').form.MultiOptions;

const TYPE = {
  TEXT: 'Text',
  DATETIME: 'DateTime',
  DATE: 'Date',
  BOOLEAN: 'Boolean',
  NUMBER: 'Number',
  INTEGER: 'Integer',
  STRING: 'String',
};

const defaultUdf = {
  label: '',
  type: TYPE.TEXT,
  showDialog: false,
};

const propertyCheck = (record) => {
  if (record && record.type !== 'Boolean') {
    delete record.defaultValue;
  }
  const { label, name } = record || {};
  if (/^\s*$/.test(label)) {
    return '属性名称 不能为空';
  }
  if (!/^c_[a-z][a-z0-9_]*$/i.test(name)) {
    return '属性ID 仅支持英文字母、数字和下划线，且必须以英文字母开头';
  }
  return null;
};

export default class UdfForm extends React.Component {
  componentWillMount() {
    let type = null;
    let date_type = TYPE.DATE;
    let boolean_default_value = false;

    const { udf = defaultUdf, forUpdate } = this.props;
    if (udf.type === TYPE.DATETIME) {
      type = TYPE.DATE;
      date_type = TYPE.DATETIME;
    } else if (udf.type === TYPE.BOOLEAN) {
      if (udf.defaultValue == true || udf.defaultValue === 'true') {
        boolean_default_value = true;
      }
      type = TYPE.BOOLEAN;
    } else {
      type = udf.type;
    }

    this.state = {
      forUpdate: forUpdate || false,
      type: type,
      options: [],
      udf,
      date_type: date_type,
      label: udf.label,
      boolean_default_value: boolean_default_value,
      name: udf.name || 'c_',
    };
  }

  onSubmit = () => {
    const { label, name, options, type, date_type, boolean_default_value, forUpdate } = this.state;
    const { maximum } = this.props;

    if (maximum < 1 && !forUpdate) {
      message.warning('自定义字段已经全部用完');
      return true;
    }

    if (!label || !label.trim()) {
      message.warning('请输入属性名称');
      return true;
    }
    if (!/^c_[a-z][a-z0-9_]*$/i.test(name)) {
      message.warning('属性ID 仅支持英文字母、数字和下划线，且必须以英文字母开头');
      return true;
    }

    if (type === TYPE.TEXT && this.multiOptions && !this.multiOptions.isValid()) {
      return true;
    }

    const { onSave } = this.props;

    let data = {
      label: label.trim(),
      type,
      name,
      isDropdown: options.length > 0,
      inForm: true,
      filterable: true,
      options,
      forUpdate,
    };

    if (type === TYPE.DATE) {
      data.type = date_type;
    } else if (type === TYPE.BOOLEAN) {
      data.defaultValue = boolean_default_value;
    }

    onSave && onSave(data);
    return true;
  };

  onChangeType = (e) => this.setState({ type: e.target.value });
  onChangeLabel = (e) => this.setState({ label: e.target.value });
  onChangeName = (e) => this.setState({ name: 'c_' + e.target.value });
  addOption = () => this.setState({ options: [{ label: '' }] });
  onChangeOption = (groups) => this.setState({ options: groups });
  onChangeDateType = (evt) => this.setState({ date_type: evt.target.value });
  onChangeBooleanDefaultValue = (evt) => this.setState({ boolean_default_value: evt.target.value });

  render() {
    const { modalTitle, onClose, maximum, confirmLoading } = this.props;
    const {
      type,
      label,
      options,
      date_type,
      forUpdate,
      boolean_default_value,
      udf,
      name,
    } = this.state;
    const title = modalTitle || (udf.name ? '编辑客户属性' : '新建客户属性');

    const formLayout = {
      labelCol: { span: 5 },
      wrapperCol: { span: 18 },
    };
    return (
      <Modal
        title={title}
        onCancel={onClose}
        cancelText="取消"
        onOk={this.onSubmit}
        confirmLoading={confirmLoading}
        okText="保存"
        visible={true}
      >
        <Form {...formLayout}>
          <Form.Item label="属性类型">
            <Radio.Group value={type} onChange={this.onChangeType} disabled={forUpdate}>
              <Radio.Button value={TYPE.TEXT}>文本</Radio.Button>
              <Radio.Button value={TYPE.NUMBER}>数值</Radio.Button>
              <Radio.Button value={TYPE.DATE}>日期</Radio.Button>
              {udf.name && udf.type == 'Boolean' && (
                <Radio.Button value={TYPE.BOOLEAN}>是/否</Radio.Button>
              )}
            </Radio.Group>
          </Form.Item>
          {(maximum || maximum === 0) && !forUpdate && (
            <Row style={{ marginBottom: 10 }}>
              <Col offset={5}>还可以创建{maximum}个字段</Col>
            </Row>
          )}
          {type === TYPE.DATE && (
            <Form.Item label="时间类型">
              <Radio.Group value={date_type} onChange={this.onChangeDateType} disabled={forUpdate}>
                <Radio.Button value={TYPE.DATE}>日期</Radio.Button>
                <Radio.Button value={TYPE.DATETIME}>日期和时间</Radio.Button>
              </Radio.Group>
              <div style={{ color: '#9a9a9a' }}>
                {date_type === TYPE.DATE && <div>如：1977-01-01</div>}
                {date_type === TYPE.DATETIME && <div>如：1977-01-01 23:59:59</div>}
              </div>
            </Form.Item>
          )}
          <Form.Item label="属性名称">
            <Input placeholder="请输入" value={label} onChange={this.onChangeLabel} />
          </Form.Item>
          <Form.Item label="属性ID">
            <Input
              addonBefore={<span style={{ padding: '0 5px' }}>c_</span>}
              placeholder="仅支持英文、数字和下划线"
              value={name.slice(2)}
              onChange={this.onChangeName}
              style={{ width: '100%' }}
              disabled={forUpdate}
            />
          </Form.Item>
          {type === TYPE.TEXT && options.length > 0 && (
            <Form.Item>
              <MultiOptions
                options={options}
                onOptionsChange={this.onChangeOption}
                lastOneDeletable
                ref={(node) => (this.multiOptions = node)}
              />
            </Form.Item>
          )}
          {type === TYPE.BOOLEAN && (
            <Form.Item label="默认值" titleSpan={4}>
              <Radio.Group
                value={boolean_default_value}
                onChange={this.onChangeBooleanDefaultValue}
              >
                <Radio.Button value={false}>否</Radio.Button>
                <Radio.Button value={true}>是</Radio.Button>
              </Radio.Group>
            </Form.Item>
          )}
        </Form>
      </Modal>
    );
  }
}
