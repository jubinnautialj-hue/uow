import React, { Component } from 'react';
import { Form, Select } from '@convertlab/c-design';

class ModelGroup extends Component {
  render() {
    const { dimensions, dimension } = this.props;
    return (
      <Form.Item label="加入标签组">
        <Select
          value={dimension}
          onChange={this.props.onChange}
          placeholder={'请选择分组'}
          style={{ width: 310 }}
          showSearch
          optionFilterProp={'children'}
        >
          {dimensions.map((item) => (
            <Select.Option key={item.id} value={item.dimensionKey}>
              {item.name}
            </Select.Option>
          ))}
        </Select>
      </Form.Item>
    );
  }
}

export default ModelGroup;
