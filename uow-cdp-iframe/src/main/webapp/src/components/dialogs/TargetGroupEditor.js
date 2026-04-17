/**
 * @author yue on 16/11/29.
 * @fileOverview 群组批量增减标签, 增加事件, 修改属性
 */

import React, { Component } from 'react';
import { Radio } from '@convertlab/c-design';
const RadioButton = Radio.Button;
const RadioGroup = Radio.Group;
import TagEditDialogContent from './TagEditDialogContent';
import ModifyCustomerProps from './ModifyCustomerProps';
import AddCustomerEvent from './AddCustomerEvent';
import AddOrIntersection from './AddOrIntersection';
import ABTest from './ABTest';
var ListService = require('@convertlab/ui-common').service.meta.list;
var TagService = require('@convertlab/ui-common').service.user.tag;
import { message, Row, Tabs,Modal } from 'antd';
const TabPane = Tabs.TabPane;
const ACTION = {
  CUSTOMER_PROP: 'customer_prop',
  EDIT_TAG: 'add_remove_tag',
  ADD_EVENT: 'add_event',
  ABTEST: 'A/B_test',
  ADD_OR_INTERSECTION: 'add_or_intersection',
};

export default class TargetGroupEditorContainer extends Component {
  componentWillMount() {
    const { hasCustomerEditRights = true } = this.props;
    this.state = {
      action: hasCustomerEditRights ? ACTION.CUSTOMER_PROP : ACTION.ABTEST,
    };
  }

  confirm = () => {
    const { action } = this.state;
    if (this[action]) {
      this[action].onConfirm(this.props.onClose);
      return true;
    }
  };

  onActionChange = (e) => this.setState({ action: e });

  onAddEvent = (event) => {
    const batchEvent = {
      listId: this.props.group.id,
      taskType: 'add_event',
      taskDef: {
        event: event,
      },
    };

    return ListService.createBatchTask(batchEvent).then((data) => {
      message.success('事件添加成功!');
      this.props.onClose();
    });
  };

  render() {
    const {
      criteria,
      onClose,
      visible,
      metas,
      group = {},
      groups,
      hasCustomerEditRights = true,
      hasListEditRights,
      total,
    } = this.props;
    const { id, name, isStatic } = group;
    const { action } = this.state;
    const props = {
      fields: metas.customer.props,
    };
    if (criteria) {
      props.criteria = criteria;
    } else {
      props.isStatic = isStatic;
      props.group_id = id;
    }
    return (
      <Modal
        title={`批量操作（人数${total}）`}
        visible={true}
        onOk={this.confirm}
        onCancel={onClose}
        okText="确定"
        cancelText="取消"
        width={700}
      >
        <Tabs type="card" activeKey={action} onChange={this.onActionChange} className='cl-tabs-page-level'>
          {hasCustomerEditRights && ( <TabPane tab="修改客户属性" key={ACTION.CUSTOMER_PROP}>
                <ModifyCustomerProps {...props} ref={(node) => (this[ACTION.CUSTOMER_PROP] = node)} />
              </TabPane>)}
          {hasCustomerEditRights && (<TabPane tab="增减标签" key={ACTION.EDIT_TAG}>
                <TagEditDialogContent
                  onAdd={
                    criteria
                      ? TagService.addTagsForCriteria.bind(this, criteria)
                      : TagService.addTagsForList.bind(this, id)
                  }
                  onRemove={
                    criteria
                      ? TagService.removeTagsForCriteria.bind(this, criteria)
                      : TagService.removeTagsForList.bind(this, id)
                  }
                  ref={(node) => (this[ACTION.EDIT_TAG] = node)}
                />
              </TabPane>)}
          {!criteria && hasCustomerEditRights && ( <TabPane tab="记录事件" key={ACTION.ADD_EVENT}>
                <AddCustomerEvent
                  onConfirm={this.onAddEvent}
                  modalType="inline"
                  ref={(node) => (this[ACTION.ADD_EVENT] = node)}
                />
              </TabPane>)}
          {!criteria && hasListEditRights && ( <TabPane tab="随机分组" key={ACTION.ABTEST}>
                <ABTest
                  group_id={id}
                  group_name={name}
                  total={total}
                  ref={(node) => (this[ACTION.ABTEST] = node)}
                />
              </TabPane>)}
          {!criteria && hasListEditRights && ( <TabPane tab="组间运算" key={ACTION.ADD_OR_INTERSECTION}>
                <AddOrIntersection groups={groups} group={group} ref={(node) => (this[ACTION.ADD_OR_INTERSECTION] = node)} />
              </TabPane>)}
        </Tabs>
      </Modal>
    );
  }
}
