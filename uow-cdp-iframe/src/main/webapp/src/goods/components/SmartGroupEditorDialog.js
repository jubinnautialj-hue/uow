import React, { Component } from 'react';
import { Alert, Button, Form, Input, message, Modal } from '@convertlab/c-design';
import { GoodsConstraint } from '@convertlab/ui-common';
import { CommodityCategory } from '../constants';

var Filters = require('@convertlab/ui-common').filter.Filters;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

const formLayout = {
  labelCol: { span: 5 },
  wrapperCol: { span: 18 },
};

export default class SmartGroupEditorDialog extends Component {
  componentWillMount() {
    this.state = {
      filters: {},
      groupName: '',
      goodsUserConditions: [],
    };
  }

  componentDidMount() {
    this.getData();
  }

  getData = () => {
    const { groupFilter = {}, groupName } = this.props;
    const { filters = {}, props = [] } = groupFilter;
    const goodsUserConditions = props.map((p, index) => {
      return {
        id: index + 1,
        property: p.name,
        ...(p.parameter || {}),
      };
    });

    this.setState({
      groupName,
      filters,
      goodsUserConditions,
    });
  };

  onConfirm = () => {
    const { groupName } = this.state;
    if (!groupName) {
      message.error('群组名称不能为空');
      return true;
    }

    const filters = this.filters.onConfirm();
    if (!filters) return true;

    let props = this.goodsUserSetter.toConstraint();
    if (props.hasError) {
      message.error(props.errors[0].errMsg);
      return true;
    }

    const propsDes = this.goodsUserSetter.toString() || {};

    propsDes.descArr = propsDes.descArr || [];
    propsDes.descArr[0] = propsDes.descArr[0] || {};
    let valueArr = propsDes.descArr[0].valueArr || [];

    props = props.map((p, index) => {
      p.description = valueArr[index];
      return p;
    });

    const data = {
      name: groupName,
      isStatic: false,
      filter: {
        filters,
        props,
      },
    };

    this.props.onConfirm && this.props.onConfirm(data);
    return true;
  };

  renderRightButtons = () => {
    const { onClose, confirmLoading } = this.props;

    return [
      <Button onClick={confirmLoading ? undefined : onClose}>取消</Button>,
      <Button type="primary" onClick={this.onConfirm} loading={confirmLoading}>
        确定
      </Button>,
    ];
  };

  render() {
    const {
      onClose,
      filter: { 
        metas, 
        loading 
      },
      confirmLoading,
    } = this.props;
    const { filters, groupName, goodsUserConditions } = this.state;

    return (
      <Modal
        closable
        visible
        onCancel={confirmLoading ? undefined : onClose}
        title={this.props.groupName ? '编辑智能群组' : '新建智能群组'}
        footer={this.renderRightButtons()}
        width={1050}
      >
        <Alert
          message={
            <div>
              <p>
                • {GOODS_DISPLAY.name}
                筛选条件以及关联客户的条件将作为智能群组过滤条件，每天凌晨进行计算圈群，保存的智能群组既有
                {GOODS_DISPLAY.name}，也有关联的客户
              </p>
              <p>• {GOODS_DISPLAY.name}存在满足以下条件的关联客户时，才会被添加至群组</p>
            </div>
          }
          style={{ marginBottom: 10 }}
        />
        <Form {...formLayout}>
          <Form.Item label="智能群组名称">
            <Input
              placeholder="请输入群组名称"
              value={groupName}
              onChange={(e) => this.setState({ groupName: e.target.value })}
            />
          </Form.Item>
          <Form.Item label="智能群组条件" style={{ marginBottom: 14 }}>
            {!loading && (
              <Filters
                ref={(node) => (this.filters = node)}
                filters={filters}
                categories={CommodityCategory} //第一层
                metas={metas} //第二层
                container={document.body}
                getFilter={() => ({
                  category: 'goods.prop',
                  property: 'name',
                  parameter: {
                    operator: 'not_empty',
                  },
                })}
              />
            )}
          </Form.Item>
          <Form.Item label="选择关联客户">
            <GoodsConstraint
              name="限制关联的客户"
              ref={(node) => (this.goodsUserSetter = node)}
              propLabelKey="attr"
              defaultValue={goodsUserConditions}
            />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}
