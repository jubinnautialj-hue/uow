/**
 * @author yue on 16/11/21.
 * @fileOverview
 */

import { Form, Input, message } from '@convertlab/c-design';
import { computeUtil as Util, service } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import * as React from 'react';
const ListService = service.meta.list;
const NameReg = /^[^!\@\$#%^&*+|\\{}\[\]:;?<>`\'\"\=,/]+$/;

export default class EditNameDialog extends React.Component {
  componentWillMount() {
    this.state = {
      name: this.props.name,
    };
  }

  onInputChange = (e) => this.setState({ name: e.target.value });

  onConfirm = () => {
    const name = this.state.name.trim();

    if (Util.getCharLength(name) > 60) {
      message.error('群组名称超过60个字符！');
    } else if (!NameReg.test(name)) {
      message.error('群组名称存在特殊符号');
    } else {
      ListService.checkName(name).then((data) => {
        if (!data.success) {
          message.error('Sorry, 该群组名称已经存在, 请选择其他名称!');
        } else {
          ListService.update(this.props.id, { name }).then(() => {
            message.success('名称更改成功!');
            if (this.props.onConfirm) {
              this.props.onConfirm(name);
            }
            this.props.onClose();
          });
        }
      });
    }

    return true;
  };

  render() {
    const { name } = this.state;
    const { onClose } = this.props;

    const okDisabled = !name || !name.trim() || name.trim() == this.props.name;
    return (
      <Modal
        title="更改静态群组名称"
        okText="确定"
        onOk={this.onConfirm}
        okDisabled={okDisabled}
        onCancel={onClose}
        cancelText="取消"
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label={'群组名称'}>
            <Input maxLength={60} value={name} onChange={this.onInputChange} />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}
