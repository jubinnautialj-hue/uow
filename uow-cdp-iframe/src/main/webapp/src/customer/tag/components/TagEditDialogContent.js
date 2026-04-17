/**
 * @author yue on 16/11/29.
 * @fileOverview
 */

import * as React from 'react';
import { Select, Row, Col } from 'antd';
const Option = Select.Option;
import TagList from '../tagselect';
import {
  add_customer_tags_batch,
  add_customer_tags_batch_for_criteria,
  remove_customer_tags_batch,
  remove_customer_tags_batch_for_criteria,
} from '../reducers/actions';
import './TagEditDialogContent.less';
import { message, Modal } from 'antd';

export default class TagEditDialogContent extends React.Component {
  constructor(props) {
    super(props);

    this.state = {
      op: 'add',
      listId: props.listId,
      tags: [],
    };

    this.opChanged = this.opChanged.bind(this);
  }

  //外部页面在确认的时候会调用此方法。
  onConfirm() {
    const { dispatch, criteria } = this.props;

    if (this.state.op == 'add') {
      if (criteria) {
        dispatch(
          add_customer_tags_batch_for_criteria(
            criteria,
            this.state.tags.map((x) => x.value).reduce((a, b) => a + ',' + b)
          )
        );
      } else {
        dispatch(
          add_customer_tags_batch(
            this.state.listId,
            this.state.tags.map((x) => x.value).reduce((a, b) => a + ',' + b)
          )
        );
      }
      Modal.success({
        title: '添加成功',
        content: '添加的标签可能需要一段处理时间才能最终在界面显示出来,请耐心等待...',
      });
    } else if (this.state.op == 'remove') {
      if (criteria) {
        dispatch(
          remove_customer_tags_batch_for_criteria(
            criteria,
            this.state.tags.map((x) => x.value).reduce((a, b) => a + ',' + b)
          )
        );
      } else {
        dispatch(
          remove_customer_tags_batch(
            this.state.listId,
            this.state.tags.map((x) => x.value).reduce((a, b) => a + ',' + b)
          )
        );
      }
      Modal.success({
        title: '删除成功',
        content: '删除标签可能需要一小段时间,请耐心等待...',
      });
    }
    this.props.onConfirm ? this.props.onConfirm() : null;
  }

  tagsChanged(tags) {
    this.setState({ tags: tags });
  }

  opChanged(value) {
    this.setState({ op: value });
  }

  render() {
    return (
      <div className="tag-edit-dialog-content">
        <Row gutter={16}>
          <Col span={8}>
            <Select value={this.state.op} onChange={this.opChanged}>
              <Option value="add">添加</Option>
              <Option value="remove">删除</Option>
            </Select>
          </Col>
          <Col span={16}>
            <TagList
              all_tags={this.props.all_tags}
              dispatch={this.props.dispatch}
              onChange={this.tagsChanged.bind(this)}
            />
          </Col>
        </Row>
      </div>
    );
  }
}
