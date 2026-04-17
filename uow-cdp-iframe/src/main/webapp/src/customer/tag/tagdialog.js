import TagEditDialogContent from './components/TagEditDialogContent';
import * as React from 'react';
import { Modal } from 'antd';

export default class ModifyGroupTagDialog extends React.Component {
  constructor(props) {
    super(props);
    this.state = {
      visible: this.props.visible,
      listId: props.group.id,
    };
    this.close = this.close.bind(this);
    this.editStatic = this.editStatic.bind(this);
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.all_tags) {
      this.setState({
        all_tags: nextProps.all_tags,
      });
    }
    this.setState({
      visible: nextProps.visible,
    });
  }

  close() {
    this.props.onClose();
  }

  editStatic() {
    this.refs.tag_content.onConfirm();
    this.props.onConfirm ? this.props.onConfirm() : null;
  }

  render() {
    return (
      <div className="tagdialog">
        <Modal
          title="批量修改群组标签"
          visible={this.state.visible}
          onCancel={this.close}
          onOk={this.editStatic}
        >
          <div className="modal-body">
            <div className="form-group">
              <TagEditDialogContent
                dispatch={this.props.dispatch}
                all_tags={this.state.all_tags}
                listId={this.state.listId}
                ref="tag_content"
              />
            </div>
          </div>
        </Modal>
      </div>
    );
  }
}
