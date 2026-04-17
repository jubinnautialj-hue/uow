/**
 * Created by huangling on 26/2/2018.
 */

import React, { Component } from 'react';
import { message, Radio, Spin, Modal, Alert, Form, Select } from '@convertlab/c-design';
const RadioButton = Radio.Button;
const RadioGroup = Radio.Group;
var ListService = require('@convertlab/ui-common').service.meta.list;

const MOVE_TYPE = {
  TO_OTHER: 'to_other',
  OUT: 'move_out',
};

export default class MoveDialog extends Component {
  componentWillMount() {
    const { type } = this.props;
    this.state = {
      groupId: '',
      title: type === 'move_to' ? '移动到群组' : '复制到群组',
      moveType: MOVE_TYPE.TO_OTHER,
      total: null,
    };
  }

  componentDidMount() {
    this.query();
  }

  query = () => {
    const { filters, group } = this.props;
    if (filters.subFilters.length === 1) {
      this.setState({ total: group.total });
    } else {
      ListService.previewCount({ filters }).then((total) => {
        this.setState({ total: total || 0 });
      });
    }
  };

  onGroupSelect = (groupId) => this.setState({ groupId });
  onMoveTypeChange = (e) => this.setState({ moveType: e.target.value });

  onOk = async () => {
    const { groupId, moveType } = this.state;
    const { type } = this.props;
    let id;
    if (moveType === MOVE_TYPE.OUT) {
      id = '';
    } else if (!groupId) {
      message.error('请选择群组!');
      return true;
    } else {
      id = groupId;
    }

    await this.props.onOk(id, type);
    this.props.onClose();
  };

  render() {
    const { groups = [], onClose, type } = this.props;
    const { groupId, title, moveType, total } = this.state;

    return (
      <Modal
        title={title}
        okText="确定"
        cancelText="取消"
        onOk={this.onOk}
        onCancel={onClose}
        visible={true}
        className={'move-out'}
      >
        <Alert
          message={
            <div>
              <span>群组操作会针对"过滤筛选"出来的所有用户进行操作</span>
              <br />
              <span key="2">没有设置"过滤筛选"则针对整个群组客户</span>
            </div>
          }
        />
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label="客户人数">{total === null ? <Spin /> : total}</Form.Item>
          {type === 'move_to' && (
            <Form.Item label="移动方式">
              <RadioGroup value={moveType} onChange={this.onMoveTypeChange}>
                <RadioButton value={MOVE_TYPE.TO_OTHER}>移动到其他静态群组</RadioButton>
                <RadioButton value={MOVE_TYPE.OUT}>从当前群组移除</RadioButton>
              </RadioGroup>
            </Form.Item>
          )}
          {moveType !== MOVE_TYPE.OUT && (
            <Form.Item label="选择群组">
              <Select
                value={groupId}
                onChange={this.onGroupSelect}
                placeholder="请选择群组"
                showSearch
                optionFilterProp="children"
              >
                {groups
                  .filter((g) => g.isStatic)
                  .map(({ id, name }) => (
                    <Select.Option value={id} title={name}>
                      {name}
                    </Select.Option>
                  ))}
              </Select>
            </Form.Item>
          )}
        </Form>
      </Modal>
    );
  }
}
