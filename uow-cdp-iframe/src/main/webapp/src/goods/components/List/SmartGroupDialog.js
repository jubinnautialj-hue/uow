import React, { Component } from 'react';
import { Row, Col, message, Alert, Input, Form, Modal } from '@convertlab/c-design';
import { GoodsConstraint } from '@convertlab/ui-common';
var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

export default class SmartGroupDialog extends Component {
  constructor(props) {
    super(props);
    this.state = {
      total: 0,
      queryLoading: true,
      groupName: '',
      confirmLoading: false,
    };
    this.timeout = null;
  }

  onConfirm = () => {
    const { filters = {}, onClose } = this.props;
    const { groupName } = this.state;
    let props = this.goodsUserSetter.toConstraint();

    if (props.hasError) {
      message.warning(props.errors[0].errMsg);
      return true;
    }
    if (!groupName) {
      message.warning('群组名称不能为空');
      return true;
    }

    const propsDes = this.goodsUserSetter.toString() || {};
    propsDes.descArr = propsDes.descArr || [];
    propsDes.descArr[0] = propsDes.descArr[0] || {};
    const valueArr = propsDes.descArr[0].valueArr || [];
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

    this.setState({ confirmLoading: true });
    GoodsService.group.create(data).then((res) => {
      if (!res.error) {
        message.success(
          <span>
            创建智能群组成功,{' '}
            <a
              href={`/application/goods/index.html#/groupdetail/${res.id}?groupName=${res.name}`}
              target="_blank"
            >
              点击查看详情
            </a>
          </span>,
          6
        );
        onClose();
      } else if (res.error.code === '414011') {
        message.error('群组名已存在');
      } else {
        message.error('添加失败');
      }

      this.setState({ confirmLoading: false });
    });
    return true;
  };

  render() {
    const { onClose } = this.props;
    const { confirmLoading, groupName } = this.state;

    return (
      <Modal
        title="保存为智能群组"
        onCancel={onClose}
        okText="确认"
        cancelText="取消"
        onOk={this.onConfirm}
        confirmLoading={confirmLoading}
        visible={true}
        closable={true}
      >
        <Alert
          message={
            <div>
              <p>
                • {GOODS_DISPLAY.name}
                筛选条件以及关联客户的条件将作为智能群组过滤条件，每天凌晨进行计算圈群，保存的智能群组既有
                {GOODS_DISPLAY.name}，也有关联的客户
              </p>
              <p style={{ marginTop: 5 }}>
                • {GOODS_DISPLAY.name}存在满足以下条件的关联客户时，才会被添加至群组
              </p>
            </div>
          }
          className="mb20"
        />
        <Form labelCol={{ span: 5 }} wrapperCol={{ span: 19 }}>
          <Form.Item label="选择关联客户">
            <GoodsConstraint
              name="限制关联的客户"
              ref={(node) => (this.goodsUserSetter = node)}
              propLabelKey="attr"
            />
          </Form.Item>
          <Form.Item label="智能群组名称">
            <Input
              placeholder="请输入群组名称"
              value={groupName}
              onChange={(e) => this.setState({ groupName: e.target.value })}
            />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}
