import React, { Component } from 'react';
import { Row, Col, Input ,Form } from '@convertlab/c-design';

export default class ModelName extends Component {
  render() {
    const { name, type, disabled } = this.props;

    return (
      <Form.Item label="标签名称" className="cl-form-item-first-line-input">
          <Input value={name} onChange={this.props.onChange} disabled={disabled} style={{ width: 310 }} />
        {type === 'model_stat' && <Col span={4} offset={1}>注：该模型的标签最多可创建10个</Col>}
      </Form.Item>
    );
  }
}
