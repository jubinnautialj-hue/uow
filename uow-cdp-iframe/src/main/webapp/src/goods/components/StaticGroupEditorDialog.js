import React, { Component } from 'react';
import { Input, Form, message, Row, Col, Modal } from '@convertlab/c-design';

export default class StaticGroupEditorDialog extends Component {
  state = {
    name: this.props.name,
  };

  onConfirm = () => {
    const { name } = this.state;
    if (!name) {
      message.warning('群组名称不能为空');
      return true;
    }
    let data = this.props.name ? { name } : { name, isStatic: true };

    this.props.onConfirm && this.props.onConfirm(data);
    return true;
  };

  render() {
    const { onClose, confirmLoading } = this.props;
    const { name } = this.state;
    const okDisabled = !name || !name.trim() || name.trim() == this.props.name;

    return (
      <Modal
        title={this.props.name ? '更改静态群组名称' : '添加静态群组'}
        okDisabled={okDisabled}
        okText="确定"
        cancelText="取消"
        onOk={this.onConfirm}
        onCancel={onClose}
        confirmLoading={confirmLoading}
        visible={true}
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label={'群组名称'}>
            <Input
              value={name}
              onChange={(event) => this.setState({ name: event.target.value })}
              placeholder="请输入群组名称"
            />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}
