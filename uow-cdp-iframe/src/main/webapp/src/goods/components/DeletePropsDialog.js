import React, { Component } from 'react';
import { Modal, Alert, Spin, Button } from '@convertlab/c-design';

export default class DeletePropsDialog extends Component {
  render() {
    const { loading, confirmLoading, isError, title, message, onConfirm, onClose } = this.props;
    return (
      <Modal
        title={title}
        onCancel={onClose}
        onOk={onConfirm}
        okDisabled={loading}
        confirmLoading={confirmLoading}
        visible={true}
      >
        {loading ? (
          <Spin tip="Loading..." />
        ) : (
          message
          //   <Alert type={isError ? 'error' : 'info'} showIcon message={message} />
        )}
      </Modal>
    );
  }
}
