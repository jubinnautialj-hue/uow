import React, { Component } from 'react';
import { Row, Col, Form, message, Modal } from '@convertlab/c-design';
import SelectWithCreate from '../SelectWithCreate';
import { getGoodsGroupFilters } from '../../constants';

var ListService = require('@convertlab/ui-common').service.meta.list;

export default class AddCustomerDialog extends Component {
  constructor(props) {
    super(props);
    this.state = {
      groupId: null,
      groupList: [],
      groupLoading: false,
      confirmLoading: false,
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
      ListService.query({ q }).then((result) => {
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
    ListService.create({ name, isStatic: true, folderId: '' }).then((res) => {
      if (!res.error) {
        groupList.unshift(res);
        message.success('创建成功');
        this.setState({
          groupLoading: false,
          groupId: res.id,
          groupList,
        });
      }
    });
  };

  onChangeGroup = (value) => {
    this.setState({
      groupId: value,
    });
  };

  onOk = () => {
    const { groupId } = this.state;
    if (!groupId) {
      message.warning('请选择客户静态群组');
      return true;
    }

    const task_data = {
      listId: this.props.groupId,
      criteria: getGoodsGroupFilters(
        this.props.groupId,
        'customer.goods_list',
        this.props.isStatic
      ),
      taskType: 'copy_to',
      isOtherList: true, //除了客户群组那边,应该都要加上这个参数
      taskDef: {
        listId: groupId,
      },
    };

    this.setState({
      confirmLoading: true,
    });

    ListService.createBatchTask(task_data)
      .then((data) => {
        message.success('添加客户服务已启动，请稍候查看结果。');
        this.props.onClose();

        this.setState({
          confirmLoading: false,
        });
      })
      .fail(() => {
        message.error('创建任务失败');

        this.setState({
          confirmLoading: false,
        });
      });
    return true;
  };

  render() {
    const { groupId, groupList, groupLoading, confirmLoading } = this.state;
    const { total, onClose } = this.props;

    return (
      <Modal
        title="添加到客户群组"
        confirmLoading={confirmLoading}
        okText="确认"
        okDisabled={total < 1}
        cancelText="取消"
        onOk={this.onOk}
        onCancel={onClose}
        visible={true}
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label="关联客户人数">{total}</Form.Item>
          <Form.Item label="客户静态群组" className="cl-form-item-first-line-input">
            <SelectWithCreate
              value={groupId}
              loading={groupLoading}
              options={groupList}
              onCreate={this.onCreate}
              onChange={this.onChangeGroup}
              onSearch={this.onSearchGroup}
              optionLabelKey="name"
              placeholder="请选择客户群组或新建群组(输入群组名查询)"
              createText="创建客户静态群组"
            />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}
