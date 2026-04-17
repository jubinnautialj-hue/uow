import React, { Component } from 'react';
import { Alert, Input, message, Form, Modal } from '@convertlab/c-design';
var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

const FormItem = Form.Item;
const formItemLayout = {
  labelCol: {
    xs: { span: 24 },
    sm: { span: 4 },
  },
  wrapperCol: {
    xs: { span: 24 },
    sm: { span: 19, offset: 1 },
  },
};

export default class NewGoodsDialog extends Component {
  state = {
    name: '',
    uuid: null,
    confirmLoading: false,
  };

  componentDidMount() {}

  onOk = () => {
    const { onClose, onConfirm } = this.props;
    const { name, uuid } = this.state;

    if (!uuid) {
      message.warning('唯一识别码不能为空');
      return true;
    }
    this.setState({ confirmLoading: true });
    GoodsService.goods.create([{ name, uuid }]).then((res) => {
      if (!res.error) {
        message.success('创建成功');
        onClose && onClose();
        setTimeout(onConfirm, 1000);
      } else {
        message.error('创建失败');
      }
      this.setState({ confirmLoading: false });
    });
    return true;
  };

  render() {
    const { name, uuid, confirmLoading } = this.state;
    const { onClose } = this.props;

    return (
      <Modal
        title={`新建${GOODS_DISPLAY.name}`}
        okText="确认"
        cancelText="取消"
        onOk={this.onOk}
        onCancel={onClose}
        confirmLoading={confirmLoading}
        visible={true}
      >
        <Alert
          type="info"
          message="更多属性字段可以在新建后继续完善"
          style={{ marginBottom: 20 }}
        />
        <FormItem label="名称" {...formItemLayout}>
          <Input value={name} onChange={(e) => this.setState({ name: e.target.value })} />
        </FormItem>
        <FormItem label="唯一识别码" {...formItemLayout} required={true}>
          <Input
            placeholder="外部id，接口可根据该id来更新信息"
            value={uuid}
            onChange={(e) => this.setState({ uuid: e.target.value })}
          />
        </FormItem>
      </Modal>
    );
  }
}
