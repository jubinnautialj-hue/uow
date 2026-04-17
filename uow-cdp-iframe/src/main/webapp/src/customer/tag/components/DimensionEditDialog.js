import React from 'react';
import ReactDOM from 'react-dom';
import { LabelRow, Modal } from '@convertlab/uilib';
import { Input, message } from 'antd';

export default class DimensionEditDialog extends React.Component {
  componentWillMount() {
    const { id, name, parentKey, parentName } = this.props;
    this.state = {
      id: id,
      name: name,
      parentKey: parentKey,
      parentName: parentName,
    };
  }

  handleCancel = () => {
    ReactDOM.unmountComponentAtNode(document.getElementById('dialog'));
  };

  handleOk = () => {
    const { id, name, parentKey } = this.state;
    if (!name) {
      message.error('分组名称不能为空！');
      return true;
    }
    const data = {
      id: id,
      name: name,
      parentKey: parentKey,
    };
    return this.props.handleOk(data);
  };

  updateName = (e) => this.setState({ name: e.target.value });

  render() {
    return (
      <Modal
        title="分组操作"
        onOk={this.handleOk}
        onCancel={this.handleCancel}
        okText="确定"
        cancelText="取消"
        width={400}
        closable
      >
        {this.state.parentName && (
          <LabelRow title="上级分组">
            <span>{this.state.parentName}</span>
          </LabelRow>
        )}
        <LabelRow title="分组名称">
          <Input value={this.state.name} onChange={this.updateName} />
        </LabelRow>
      </Modal>
    );
  }
}
