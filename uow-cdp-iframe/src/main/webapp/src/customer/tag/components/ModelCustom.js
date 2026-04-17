import React, { Component } from 'react';
import { Alert, Icon, Row, Col, Form, Cascader } from '@convertlab/c-design';
import Brand from './ModelBrand';

const Query = location.hash.split("query=")[1];

export default class Custom extends Component {
  componentWillMount() {
    this.state = {
      options: [],
      modelType: [],
      categoryName: "",
      ...this.getOptions(),
    };
  }

  getOptions = () => {
    const { orderDeal = {}, rules = [] } = this.props;
    const state = {};
    const { order, orderLine } = orderDeal;
    const disabledItems = [];
    rules.map(r => {
      if (r.modelType.indexOf("model_deal_") > -1) {
        disabledItems.push(r.modelType.split("model_deal_")[1]);
      }
    });
    const filterOptions = (item) => {
      return Object.values(item).filter(e => e.type === "String").map(v => ({
        value: v.column,
        label: v.label,
        key: v.column,
      }));
    };
    const headOptions = filterOptions(order) || [];
    const lineOptions = filterOptions(orderLine) || [];
    if (Query) {
      const query = JSON.parse(decodeURI(Query));
      const attr = query.modelType.split("model_deal_")[1];
      const modelType = [undefined, attr];
      let categoryName;
      const orderObj = headOptions.find(o => o.value === attr) || {};
      const orderLineObj = lineOptions.find(o => o.value === attr) || {};
      if (headOptions.find(o => o.value === attr)) {
        modelType[0] = "order";
        categoryName = orderObj.label;
      } else {
        modelType[0] = "line";
        categoryName = orderLineObj.label;
      }
      state.modelType = modelType;
      state.categoryName = categoryName;
    }
    state.options = [{
      value: "order",
      label: "订单信息",
      children: headOptions.map(o => {
        if (disabledItems.find(i => i === o.value)) {
          // o.disabled = true;
        }
        return o;
      }),
    }, {
      value: "line",
      label: "商品信息",
      children: lineOptions.filter(o => o.value !== 'brandName' && o.value !== 'category')
        .map(o => {
          if (disabledItems.find(i => i === o.value)) {
            // o.disabled = true;
          }
          return o;
        }),
    }];
    return state;
  };
  onChange = (e, node) => {
    this.setState({ modelType: e, categoryName: node[1].label });
  };
  onConfirm = () => {
    if (!this.state.categoryName) {
      return false
    }
    return this.brand.onConfirm();
  };

  render() {
    const { rules } = this.props;
    const { modelType, categoryName, options } = this.state;
    return (
      <Row gutter={[20, 20]}>
        <Col span={24}>
          <Alert message={<span>用户可以选择订单中任意字段(包含任意字段)创建偏好标签。</span>}
            type="info"
            showIcon
          />
        </Col>
        <Form.Item label="计算偏好的订单字段" className="cl-form-item-first-line-input" wrapperCol={{ span: 18 }}>
          <Col span={24}>
            <Cascader
              style={{ width: 341 }}
              className="-line-start"
              disabled={Query}
              value={modelType}
              options={options}
              showSearch
              onChange={this.onChange}
            />
          </Col>
        </Form.Item>
        <div >
          <Brand
            ref={node => this.brand = node}
            type={`model_deal_${modelType[1]}`}
            categoryName={categoryName}
            rules={rules}
          />
        </div>
      </Row>
    );
  }
}