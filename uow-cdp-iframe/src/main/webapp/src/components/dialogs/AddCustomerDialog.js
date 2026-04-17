/**
 * Created by huangling on 26/2/2018.
 */

import React, { Component } from 'react';
import { Row, message, Form, Alert } from '@convertlab/c-design';
import { Modal, Filter } from '@convertlab/uilib';
var ListService = require('@convertlab/ui-common').service.meta.list;
import { FilterDeptsAlert, urls, filter } from '@convertlab/ui-common';
const FilterShowBoard = Filter.FilterShowBoard;
const EventLineFilterBoard = Filter.EventLineFilterBoard;
const EventLineFilters = filter.EventLineFilters;

export default class AddCustomerDialog extends Component {
  componentWillMount() {
    this.state = {
      filters: null,
      step: 1,
      total: 0,
      startService: false,
    };
  }

  back = () => this.setState({ step: 1 });

  query = () => {
    const filters = this.filters.onConfirm();
    if (filters) {
      const hasEventTimeline =
        filters.subFilters && filters.subFilters.find((sub) => sub.type === 'EventTimeline');

      if (!hasEventTimeline) {
        ListService.previewCount({ filters }).then((total) => {
          this.setState({ total: total || 0 });
        });
      }

      this.setState({
        step: 2,
        filters,
        hasEventTimeline,
      });
    }
    return true;
  };

  onAdd = () => {
    const { filters } = this.state;
    const id = this.props.id;
    const task_data = {
      listId: id,
      criteria: filters,
      taskType: 'copy_to',
      taskDef: {
        listId: id,
      },
    };

    this.setState({ startService: true });
    ListService.createBatchTask(task_data)
      .then((data) => {
        message.success('添加客户服务已启动，请稍候查看结果。');
        this.setState({ startService: false });
        this.props.onClose();
      })
      .fail(() => {
        message.error('创建任务失败');
        this.setState({ startService: false });
      });
    return true;
  };

  render() {
    const { onClose } = this.props;
    const { step, filters, total, startService, hasEventTimeline } = this.state;

    const okText = step === 1 ? '查询' : '确认添加';
    const cancelText = step === 1 ? '取消' : '上一步';
    const onConfirm = step === 1 ? this.query : this.onAdd;
    const onCancel = step === 1 ? onClose : this.back;

    return (
      <Modal
        closable
        onClose={startService ? undefined : onClose}
        okDisabled={startService}
        cancelDisabled={startService}
        title="添加客户"
        okText={okText}
        cancelText={cancelText}
        onOk={onConfirm}
        onCancel={onCancel}
        size="large"
      >
        <Row style={{ display: step === 1 ? 'block' : 'none' }}>
          <Row className={'m-b-10'}>请通过以下筛选器来添加客户</Row>
          <FilterDeptsAlert />

          <EventLineFilters ref={(node) => (this.filters = node)} />
        </Row>
        <Row style={{ display: step === 2 ? 'block' : 'none' }}>
          <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
            <Form.Item label={'客户人数'}>
              {hasEventTimeline ? (
                <Alert
                  showIcon
                  type={'warning'}
                  message={'设置了事件序列，无法实时计算出客户人数'}
                />
              ) : (
                <a target="_blank" href={`${urls.customer}?query=${JSON.stringify(filters)}`}>
                  {total}
                </a>
              )}
            </Form.Item>
            <Form.Item label={'筛选条件'}>
              <FilterShowBoard filters={filters} />
              <EventLineFilterBoard filters={filters} />
            </Form.Item>
          </Form>
        </Row>
      </Modal>
    );
  }
}
