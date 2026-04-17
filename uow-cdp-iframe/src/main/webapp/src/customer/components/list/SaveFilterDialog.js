/**
 * Created by huangling on 13/2/2018.
 */

import React, { Component } from 'react';
import { Input, message } from 'antd';
import { LabelRow, Modal } from '@convertlab/uilib';
import { Form } from "@convertlab/c-design";

export default class SaveFilterDialog extends Component {
  constructor(props) {
    super(props);
    this.state = {
      name: '',
    };
  }

  onSave = () => {
    const { name } = this.state;

    if (!name) {
      message.error('请输入名称');
      return true;
    }

    return this.props.onSave(name);
  };

  onChangeName = (e) => this.setState({ name: e.target.value });

  render() {
    const { title, onClose } = this.props;
    const { name } = this.state;
    return (
      <Modal title={title} onOk={this.onSave} okText="保存" onCancel={onClose} cancelText="取消">
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
        <Form.Item label="名称">
          <Input value={name} onChange={this.onChangeName} placeholder="名称" />
        </Form.Item>
        </Form>
      </Modal>
    );
  }
}
