/**
 * Created by jun.zhang on 2018/6/20.
 */

import React, { Component } from 'react';
import { Modal, Row, Col, Select, message } from 'antd';
var ListService = require('@convertlab/ui-common').service.meta.list;
// import CreateGroupModal from '../../../import/components/CreateGroupModal';
import { urls } from '@convertlab/ui-common';
import './AddOrIntersection.less';
import { Form, Button, Icon, Card } from '@convertlab/c-design';

const Option = Select.Option;

const TYPE = {
  ADD: 'add', //并集
  SUB: 'sub', //差集
  INTER: 'inter', //交集
};

export default class AddOrIntersection extends Component {
  componentWillMount() {
    this.state = {
      type: TYPE.INTER,
      targetGroup: '',
      finalGroup: '',
      groupName: null,
      createGroupModalVisible: false,
      groups: [],
    };
  }

  componentDidMount() {
    this.getGroup();
  }

  getGroup = (callBack) => {
    ListService.query({ isSystem: false }, 1, 999, 'dateCreated', 'desc').then((data) => {
      this.setState({ groups: data.rows }, () => {
        if (callBack) {
          callBack();
        }
      });
    });
  };

  setType = (type) => this.setState({ type });

  setGroup = (targetGroup) => this.setState({ targetGroup });

  setFinalGp = (finalGroup) => this.setState({ finalGroup });

  onConfirm = (close) => {
    const {
      group: { id },
    } = this.props;
    const { targetGroup, type, finalGroup } = this.state;
    if (targetGroup.trim() == '') {
      message.info('请选择群组');
      return;
    }
    if (finalGroup.trim() == '') {
      message.info('请选择结果群组');
      return;
    }
    const data = {
      taskType: 'collection_operation',
      remark: null,
      taskDef: {
        listId: finalGroup, //复制到目标群组ID
        listId1: id, //被操作群组
        listId2: targetGroup, //操作群组
        operator: type, //操作符，add为加，sub为减，inter为交集
      },
    };

    ListService.createBatchTask(data).then((res) => {
      Modal.success({
        title: '操作成功,正在进行群组运算',
        content: '完成运算可能需要一点时间',
        okText: '前往新群组',
        onOk: () => {
          window.open(`${urls.customer_group}#/view/${finalGroup}`);
        },
      });
      close();
    });
  };

  closeCreateGroupModal = () => this.setState({ createGroupModalVisible: false });

  setFinalGroup = (finalGroup) => {
    this.getGroup(() => {
      this.setState({ finalGroup: finalGroup.toString() });
    });
  };

  render() {
    const { type, createGroupModalVisible, groups, targetGroup, finalGroup } = this.state;
    const {
      group: { name, id },
    } = this.props;
    return (
      <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }} className="addOrIntersection">
        <Row type="flex" justify="space-around" align="middle" className={'m-b-10'}>
          <Col span={6}>
            <Card
              className="block"
              onClick={this.setType.bind(this, TYPE.INTER)}
              selected={type === TYPE.INTER}
            >
              <div>交集</div>
              <Icon type="cl:jiaoji" />
              <div>取两个群组中相同的客户</div>
            </Card>
          </Col>
          <Col span={6}>
            <Card
              className="block"
              onClick={this.setType.bind(this, TYPE.ADD)}
              selected={type === TYPE.ADD}
            >
              <div>并集</div>
              <Icon type="cl:bingji" />
              <div>合并两个群组的客户</div>
            </Card>
          </Col>
          <Col span={6}>
            <Card
              className="block"
              onClick={this.setType.bind(this, TYPE.SUB)}
              selected={type === TYPE.SUB}
            >
              <div>差集</div>
              <Icon type="cl:buji" />
              <div>在群组X而不在群组Y的客户</div>
            </Card>
          </Col>
        </Row>
        <Form.Item label={'群组X'}>{name}</Form.Item>
        <Form.Item label={'群组Y'}>
          <Select value={targetGroup} onChange={this.setGroup}>
            {groups
              .filter((item) => item.id != id)
              .map((item) => (
                <Option key={item.id} value={item.id.toString()}>{`${item.name}(${
                  item.isStatic == true ? '静态' : '智能'
                })`}</Option>
              ))}
          </Select>
        </Form.Item>
        <Form.Item label={'运算结果'}>
          <Select
            value={finalGroup}
            onChange={this.setFinalGp}
            dropdownRender={(menu) => (
              <div className="ant-select-extend">
                {menu}
                <div onMouseDown={(e) => e.preventDefault()} className="antd-select-button-outer">
                  <Button
                    icon={'plus-circle'}
                    type="link"
                    onClick={() => this.setState({ createGroupModalVisible: true })}
                  >
                    新建群组
                  </Button>
                </div>
              </div>
            )}
          >
            {groups
              .filter((item) => item.isStatic == true)
              .map((item) => (
                <Option key={item.id} value={item.id.toString()}>{`${item.name}`}</Option>
              ))}
          </Select>
        </Form.Item>
        <Form.Item label={' '}>运算结果将保存至该静态群组</Form.Item>
        {/* {createGroupModalVisible && (
          <CreateGroupModal onCancel={this.closeCreateGroupModal} setGroup={this.setFinalGroup} />
        )} */}
      </Form>
    );
  }
}
