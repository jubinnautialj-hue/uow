import { Form, Input, message } from '@convertlab/c-design';
import { computeUtil as Util, service } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import * as React from 'react';

const ListService = service.meta.list;
const { TextArea } = Input;

export default class EditDescriptionDialog extends React.Component {
  componentWillMount() {
    this.state = {
      description: this.props.description,
    };
  }

  onInputChange = (e) => this.setState({ description: e.target.value });

  onConfirm = () => {
    const description = this.state.description.trim();
    if (Util.getCharLength(description) > 300) {
      message.error('群组描述超过300个字符！');
    } else {
      ListService.update(this.props.id, { description }).then(() => {
        message.success('描述更改成功!');
        if (this.props.onConfirm) {
          this.props.onConfirm(description);
        }
        this.props.onClose();
      });
    }
    return true;
  };

  render() {
    const { description } = this.state;
    const { onClose } = this.props;

    const okDisabled =
      !description || !description.trim() || description.trim() == this.props.description;
    return (
      <Modal
        title="更改静态群组描述"
        okText="确定"
        onOk={this.onConfirm}
        okDisabled={okDisabled}
        onCancel={onClose}
        cancelText="取消"
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label="群组描述">
            <TextArea maxLength={300} value={description} onChange={this.onInputChange} />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}
