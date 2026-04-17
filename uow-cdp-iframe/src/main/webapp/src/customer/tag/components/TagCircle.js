import React, { Component } from 'react';
import _ from 'underscore';
import { Spin, Icon } from 'antd';
import './TagCircle.less';

export default class TagCircle extends Component {
  onClickTag = (tagId, editable) => {
    let flag = !this.props.selected;
    this.setState({ selected: flag });
    this.props.onClickTag &&
      this.props.onClickTag({ type: flag ? 'add' : 'remove', tagId: tagId, editable: editable });
  };

  render() {
    const { tag, selected, isCalc } = this.props;
    let rule = null;
    if (tag.ruleId && !_.isEmpty(tag.ruleInfo)) {
      rule = (
        <div style={{ background: tag.editable ? '#84cae5' : '#eaa49b' }} className="rule">
          <Icon type="cl:guize"></Icon>
        </div>
      );
    }
    let count = `(${tag.count})`;
    if (!isCalc) {
      count = (
        <span>
          &nbsp;
          <Spin size="small" />
          &nbsp;
        </span>
      );
    }
    let label = (
      <div>
        {tag.label}&nbsp;{count}
      </div>
    );
    if (tag.ruleId && !_.isEmpty(tag.ruleInfo)) {
      label = (
        <div>
          &nbsp;{tag.label}&nbsp;{count}
        </div>
      );
    }
    return (
      <div
        style={{ background: selected ? '#1C69D4' : '#aeb2b7', color: 'white' }}
        className="ant-tag tag-circle"
        onClick={() => this.onClickTag(tag.id, tag.editable)}
      >
        {rule}
        {label}
        {selected && (
          <div>
            &nbsp;<i className="fa fa-check"></i>
          </div>
        )}
      </div>
    );
  }
}
