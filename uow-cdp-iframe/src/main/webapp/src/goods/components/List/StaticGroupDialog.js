import React, { Component } from 'react';
import { Row, Col, message, Form, Alert, Modal } from '@convertlab/c-design';
import { GoodsConstraint } from '@convertlab/ui-common';
import SelectWithCreate from '../SelectWithCreate';

var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

export default class StaticGroupDialog extends Component {
  constructor(props) {
    super(props);
    this.state = {
      total: 0,
      queryLoading: true,
      groupId: null,
      groupList: [],
      groupLoading: false,
    };
    this.timeout = null;
  }

  componentDidMount() {
    this.onSearchGroup();
  }

  onSearchGroup = (q) => {
    if (this.timeout) {
      clearTimeout(this.timeout);
      this.timeout = null;
    }

    this.timeout = setTimeout(() => {
      this.setState({ groupLoading: true });
      GoodsService.group.getList({ q, rows: 20, page: 1 }).then((result) => {
        const groupMap = {};
        const groupList = [];
        this.state.groupList.concat(result.rows).map((r) => {
          if (!groupMap[r.id] && r.isStatic) {
            groupMap[r.id] = r;
            groupList.push(r);
          }
        });
        this.setState({ groupList, groupLoading: false });
      });
    }, 300);
  };

  onCreate = (name) => {
    this.setState({
      groupLoading: true,
    });
    const { groupList } = this.state;
    GoodsService.group.create({ name, isStatic: true }).then((res) => {
      if (!res.error) {
        groupList.unshift(res);
        this.setState({
          groupLoading: false,
          groupId: res.id,
          groupList,
        });
        message.success('创建静态群组成功');
      }
    });
  };

  onChangeGroup = (value) => {
    this.setState({
      groupId: value,
    });
  };

  onConfirm = () => {
    const { filters = {} } = this.props;
    const props = this.goodsUserSetter.toConstraint();

    if (props.hasError) {
      message.warning(props.errors[0].errMsg);
      return true;
    }
    if (!this.state.groupId) {
      message.warning('请选择群组');
      return true;
    }

    const task_data = {
      listId: this.state.groupId,
      criteria: {
        filters,
        props,
      },
      taskType: 'add_goods',
    };

    this.setState({ startService: true });
    GoodsService.group
      .addGoods(task_data)
      .then((data) => {
        message.success(`添加${GOODS_DISPLAY.name}服务已启动，请稍候查看结果。`, 5);
        this.setState({ startService: false });
        this.props.onClose();
      })
      .catch(() => {
        message.error('创建任务失败');
        this.setState({ startService: false });
      });
    return true;
  };

  render() {
    const { onClose } = this.props;
    const { groupId, groupList, groupLoading, startService } = this.state;

    return (
      <Modal
        title="添加到静态群组"
        onCancel={onClose}
        onOk={this.onConfirm}
        confirmLoading={startService}
        okText="确认"
        cancelText="取消"
        visible={true}
      >
        <Alert
          message={
            <div>
              <p>
                • 可以将筛选的{GOODS_DISPLAY.name}
                以及关联的客户一次性加入一个已有的静态群组，或者保存到一个新建的静态群组
              </p>
              <p style={{ marginTop: 5 }}>
                • {GOODS_DISPLAY.name}存在满足以下条件的关联客户时，才会被添加至群组
              </p>
            </div>
          }
          className="mb20"
        />
        <Form labelCol={{ span: 5 }} wrapperCol={{ span: 19 }}>
          <Form.Item label="选择关联客户">
            <GoodsConstraint
              name="限制关联的客户"
              ref={(node) => (this.goodsUserSetter = node)}
              propLabelKey="attr"
            />
          </Form.Item>
          <Form.Item label="选择静态群组" className="cl-form-item-first-line-input">
            <SelectWithCreate
              value={groupId}
              onCreate={this.onCreate}
              onChange={this.onChangeGroup}
              onSearch={this.onSearchGroup}
              loading={groupLoading}
              options={groupList}
              optionLabelKey="name"
              placeholder="请选择一个群组或新建群组(输入群组名查询)"
              createText="创建静态群组"
            />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}
