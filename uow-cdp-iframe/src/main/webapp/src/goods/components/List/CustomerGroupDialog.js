import React, { Component } from 'react';
import { Row, Col, Spin } from '@convertlab/c-design';
import { Modal } from '@convertlab/uilib';
import { GoodsConstraint } from '@convertlab/ui-common';
import SelectWithCreate from '../SelectWithCreate';

var ListService = require('@convertlab/ui-common').service.meta.list;
var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

export default class CustomerGroupDialog extends Component {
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
    this.getTotal();
    this.onSearchGroup();
  }

  validate = () => {};

  getTotal = () => {
    const { filters = {} } = this.props;
    let urlData = {
      rows: 1,
      page: 1,
      needTotal: true,
    };
    GoodsService.getList(urlData, { filters }).then((res) => {
      if (!res.error) {
        this.setState({ total: res.records || 0 });
      }
      this.setState({ queryLoading: false });
    });
  };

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
          if (!groupMap[r.id]) {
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
        message.success('创建成功');
      }
    });
  };

  onChangeGroup = (value) => {
    this.setState({
      groupId: value,
    });
  };

  onOk = () => {
    const filters = this.goodsUserSetter.toFilters();
    const { groupId } = this.state;

    return true;
  };

  render() {
    const { total, queryLoading, groupId, groupList, groupLoading } = this.state;
    const { onClose } = this.props;

    return (
      <Modal
        title="将关联的客户加入客户群组"
        okText="确认"
        cancelText="取消"
        onOk={this.onOk}
        onCancel={onClose}
      >
        <Row type="flex" align="middle">
          <Col span={4} className="f-tar">
            {GOODS_DISPLAY.name}数
          </Col>
          <Col span={19} offset={1}>
            {queryLoading ? <Spin /> : total}
          </Col>
        </Row>
        <Row type="flex" align="top">
          <Col span={4} className="f-tar">
            选择关联客户
          </Col>
          <Col span={19} offset={1}>
            <GoodsConstraint
              name="限制关联的客户"
              ref={(node) => (this.goodsUserSetter = node)}
              propLabelKey="attr"
            />
          </Col>
        </Row>
        <Row type="flex" align="middle">
          <Col span={4} className="f-tar">
            加入客户群组
          </Col>
          <Col span={19} offset={1}>
            <SelectWithCreate
              value={groupId}
              loading={groupLoading}
              options={groupList}
              onCreate={this.onCreate}
              onChange={this.onChangeGroup}
              onSearch={this.onSearchGroup}
              optionLabelKey="name"
              placeholder="请选择客户群组(输入群组名查询)"
            />
          </Col>
        </Row>
      </Modal>
    );
  }
}
