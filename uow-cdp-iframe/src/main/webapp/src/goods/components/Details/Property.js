import React, { Component } from 'react';
import { Form, Card, Button } from '@convertlab/c-design';
import moment from 'moment';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

export default class Property extends Component {
  renderItem(item) {
    const { label, key, value, innerType } = item;
    const notDisplayProps = ['img', 'uuid', 'name'];

    let displayValue;
    switch (innerType) {
      case 'DateTime':
        displayValue = value && moment(value).format('YYYY-MM-DD HH:mm:ss');
        break;
      case 'Date':
        displayValue = value && moment(value).format('YYYY-MM-DD');
        break;
      default:
        displayValue = value;
        break;
    }
    if (~notDisplayProps.indexOf(key)) {
      return null;
    }

    return <Form.Item label={label}>{displayValue}</Form.Item>;
  }

  render() {
    const { itemData, openEditDialog, rights } = this.props;

    return (
      <Card
        className="property-container cl-section-card"
        title={`${GOODS_DISPLAY.name}属性`}
        extra={
          rights('goods.goods.write') && (
            <Button type="link" onClick={openEditDialog}>
              编辑
            </Button>
          )
        }
      >
        <Form
          wrapperCol={{ span: 12 }}
          labelCol={{ span: 12 }}
          className={`cl-form-readonly cl-form-property-list`}
          layout="horizontal"
        >
          {itemData.map((item, index) => {
            return this.renderItem(item);
          })}
        </Form>
      </Card>
    );
  }
}
