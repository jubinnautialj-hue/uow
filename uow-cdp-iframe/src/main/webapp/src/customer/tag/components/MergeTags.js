/**
 * Created by yue on 16/9/28.
 */
import React, { Component } from 'react';

import TagSelect from '../tagselect';
import tagStore from '../reducers/store';
import { Provider } from 'react-redux';
import { connect } from 'react-redux';
import { Modal } from '@convertlab/uilib';
import { message } from '@convertlab/c-design';
const TagList = connect((state) => state)(TagSelect);

export default class CreateTags extends Component {
  constructor(props) {
    super(props);
    this.state = {
      fromTag: 0,
      toTag: 0,
      visible: this.props.visible,
    };
    this.onSave = this.onSave.bind(this);
    this.close = this.close.bind(this);
  }

  componentWillReceiveProps(nextProps) {
    this.setState({
      visible: nextProps.visible,
    });
  }

  close() {
    this.setState({
      visible: false,
    });
  }

  onSave() {
    if (this.state.fromTag == 0) {
      message.error('请选择要合并的标签!');
      return true;
    }
    if (this.state.toTag == 0) {
      message.error('请选择合并到的标签!');
      return true;
    }
    if (this.state.toTag == this.state.fromTag) {
      message.error('两个标签不能一样!');
      return true;
    }
    this.props.tag_merge(this.state.fromTag, this.state.toTag);
  }
  fromTagChanged(tag) {
    this.state.fromTag = tag.id;
  }

  toTagChanged(tag) {
    this.state.toTag = tag.id;
  }

  render() {
    var tag_names = this.props.all_tags.map((tag) => tag.label);
    return (
      <Modal
        title="合并标签"
        onOk={this.onSave}
        onCancel={this.props.onClose}
        okText="确定"
        cancelText="取消"
        width={450}
        closable
      >
        <div style={{ marginBottom: '20px', color: '#9a9a9a' }}>
          将标签A合并到标签B，合并后保留B的标签规则。
        </div>
        <div className="form-horizontal">
          <div className="form-group">
            <label className="control-label col-sm-3" htmlFor="tags_name">
              将标签：
            </label>
            <div className="col-sm-9">
              <Provider store={tagStore}>
                <TagList onChange={this.fromTagChanged.bind(this)} single={true} />
              </Provider>
            </div>
          </div>
          <div className="form-group">
            <label className="control-label col-sm-3">合并到：</label>
            <div className="col-sm-9">
              <Provider store={tagStore}>
                <TagList onChange={this.toTagChanged.bind(this)} single={true} />
              </Provider>
            </div>
          </div>
        </div>
      </Modal>
    );
  }
}
