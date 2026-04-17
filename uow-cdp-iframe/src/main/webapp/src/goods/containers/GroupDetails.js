import React, { Component } from 'react';
import { Radio, Spin, message, Button, Divider, Card, Tabs, Layout } from '@convertlab/c-design';
import { connectComponent } from '../store/reduxUtility';

import { MainMenu, TitleBar } from '@convertlab/ui-common';

import { GroupDetail, GroupCondition } from '../components/GroupDetails/LeftBlocks';
import AddGoodsDialog from '../components/GroupDetails/AddGoodsDialog';
import AddCustomerDialog from '../components/GroupDetails/AddCustomerDialog';
import GoodsUserList from '../components/GroupDetails/GoodsUserList';
import GoodsList from '../components/GoodsList';
import SmartGroupEditorDialog from '../components/SmartGroupEditorDialog';
import StaticGroupEditorDialog from '../components/StaticGroupEditorDialog';
import CustomerList from '../components/CustomerList';
import { getGoodsGroupFilters, GROUP_STATUS } from '../constants';

var GoodsService = require('@convertlab/ui-common').service.goods.goods;
import vehicleService from '../../services/vehicle';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

import './GroupDetails.less';

const TAB_KEYS = {
  GOODS: 'goods',
  CUSTOMER: 'customer',
  GOODSUSER: 'goodsUser',
};
class GroupDetails extends Component {
  constructor(props) {
    super(props);

    const {
      location: { query = {} },
      routeParams: { id },
    } = this.props;

    this.fromPath = query.from;
    this.state = {
      dialogType: null,
      dialogVisible: false,
      dialogArgs: {},
      detailLoading: true,
      confirmLoading: false,
      customerTotal: 0,
      groupId: id,
      record: {},
      tableKey: 'goods',
      rightBtns: [],
    };

    this.dialogs = {
      AddGoodsDialog: AddGoodsDialog,
      AddCustomerDialog: AddCustomerDialog,
      StaticGroupEditorDialog: StaticGroupEditorDialog,
      SmartGroupEditorDialog: SmartGroupEditorDialog,
    };
  }

  componentDidMount() {
    const {
      fetchFilterData,
      filter: { metas },
    } = this.props;
    if (!metas) fetchFilterData();
    this.getGroupDetail();
  }

  getGroupDetail = async () => {
    const { groupId } = this.state;
    const {
      location: { query = {} },
    } = this.props;

    // const record = await GoodsService.group.getDetail(groupId);
    const record = await vehicleService.getGroupDetail(groupId);
    this.setState({ detailLoading: false });
    if (record.error) return false;
    if (query.total) {
      record.total = query.total;
      this.setState({ record, rightBtns: this.getRightBtns(record) });
      return;
    }
    this.setState({ record, rightBtns: this.getRightBtns(record) });

    const countRes = await GoodsService.group.getGoodsCount({ listIds: [groupId] });
    if (countRes.error) return;
    const total = (countRes[0] && countRes[0].count) || 0;
    record.total = total;
    this.setState({ record });
  };

  updateGroup = (data) => {
    this.setState({
      confirmLoading: true,
    });
    GoodsService.group.update(this.state.groupId, data).then((res) => {
      if (!res.error) {
        this.setState({ record: res });
        this.onCloseDialog();
        message.success('修改成功');
        this.props.router.push(`/groupdetail/${res.id}`);
      }
      this.setState({ confirmLoading: false });
    });
  };

  onCloseDialog = () => {
    this.setState({
      dialogVisible: false,
    });
  };

  showAddGoodsDialog = () => {
    const {
      filter,
      location: {
        query: { groupName },
      },
    } = this.props;
    this.setState({
      dialogVisible: true,
      dialogType: 'AddGoodsDialog',
      dialogArgs: {
        filter,
        groupName,
        groupId: this.state.groupId,
      },
    });
  };

  showAddCustomerDialog = () => {
    const { groupId, customerTotal, record } = this.state;
    this.setState({
      dialogVisible: true,
      dialogType: 'AddCustomerDialog',
      dialogArgs: {
        isStatic: record.isStatic,
        groupId: groupId,
        total: customerTotal,
      },
    });
  };

  showUpdateGroup = (name) => {
    this.setState({
      dialogVisible: true,
      dialogType: 'StaticGroupEditorDialog',
      dialogArgs: {
        name,
        onConfirm: this.updateGroup,
      },
    });
  };

  showSmartGroupEditorDialog = () => {
    const { record } = this.state;
    const {
      filter,
      location: {
        query: { groupName },
      },
    } = this.props;
    this.setState({
      dialogVisible: true,
      dialogType: 'SmartGroupEditorDialog',
      dialogArgs: {
        filter,
        groupName: groupName || record.name,
        groupId: this.state.groupId,
        groupFilter: record.filter,
        onConfirm: this.updateGroup,
      },
    });
  };

  updateRecord = (record) => {
    if (
      this.state.record.status === GROUP_STATUS.processing &&
      record.status === GROUP_STATUS.processed
    ) {
      this.setState({
        tableKey: TAB_KEYS.GOODS,
      });
    }
    this.setState({
      record,
    });
  };

  getRightBtns = (record = {}) => {
    const { rights } = this.props;
    let rightBtns = [];

    // if (record.isStatic && rights('goods.group.write'))
    //   rightBtns.unshift({
    //     text: `添加${GOODS_DISPLAY.name}与客户`,
    //     icon: 'plus',
    //     onClick: this.showAddGoodsDialog,
    //   });

    // if (!record.isStatic && rights('goods.group.write'))
    //   rightBtns.unshift({
    //     text: '编辑',
    //     icon: 'edit',
    //     onClick: this.showSmartGroupEditorDialog,
    //   });
    return rightBtns;
  };

  render() {
    const {
      detailLoading,
      dialogType,
      dialogVisible,
      dialogArgs,
      record = {},
      confirmLoading,
      groupId,
      tableKey,
      rightBtns,
    } = this.state;
    const { rights } = this.props;

    const Dialog = this.dialogs[dialogType] || null;

    const { filter = {} } = record;

    if (detailLoading) {
      return (
        <Layout className="goods-group-detail">
          <Layout.Header>
            <MainMenu title="车辆群组详情" />
          </Layout.Header>
          <Layout.Content>
            <Spin />
          </Layout.Content>
        </Layout>
      );
    }
    return (
      <Layout className="goods-group-detail">
        {dialogVisible && (
          <Dialog {...dialogArgs} onClose={this.onCloseDialog} confirmLoading={confirmLoading} />
        )}
        <Layout.Header>
          <MainMenu title="车辆群组详情" />
        </Layout.Header>
        <Layout>
          <Layout.Sider width={320} collapsible={false} className="content-left">
            <Spin spinning={detailLoading}>
              <GroupDetail
                showUpdateGroup={this.showUpdateGroup}
                groupId={groupId}
                data={record}
                rights={rights}
                updateData={this.updateRecord}
              />
              {!record.isStatic && (
                <GroupCondition
                  filters={filter && filter.filters}
                  conditions={(filter && filter.props) || []}
                />
              )}
            </Spin>
          </Layout.Sider>
          <div style={{ overflowX: 'hidden', flex: 1 }}>
            <Tabs
              className="cl-tabs-page-level ant-tabs-no-animation"
              type="card"
              activeKey={tableKey}
              onChange={(tableKey) => this.setState({ tableKey })}
              tabBarExtraContent={rightBtns.map((btn, index) => (
                <>
                  <Button type="link" {...btn}>
                    {btn.text}
                  </Button>
                  {index !== rightBtns.length - 1 && <Divider type="vertical" />}
                </>
              ))}
            >
              <Tabs.TabPane
                key={TAB_KEYS.GOODS}
                tab="Vehicle"
                style={{ padding: 0 }}
              ></Tabs.TabPane>
              <Tabs.TabPane
                key={TAB_KEYS.CUSTOMER}
                tab="关联客户"
                style={{ padding: 0 }}
              ></Tabs.TabPane>
              <Tabs.TabPane
                key={TAB_KEYS.GOODSUSER}
                tab="关联关系"
                style={{ padding: 0 }}
              ></Tabs.TabPane>
            </Tabs>
            <Layout.Content>
              {tableKey === TAB_KEYS.GOODS && (
                <GoodsList groupId={groupId} isStatic={record.isStatic} status={record.status} />
              )}
              {tableKey === TAB_KEYS.CUSTOMER && (
                <CustomerList
                  rights={rights}
                  showDialog={this.showAddCustomerDialog}
                  groupFilters={getGoodsGroupFilters(
                    groupId,
                    'customer.goods_list',
                    record.isStatic
                  )}
                  updateTotal={(total) => this.setState({ customerTotal: total })}
                  status={record.status}
                  isShow={tableKey === TAB_KEYS.CUSTOMER}
                />
              )}
              {tableKey === TAB_KEYS.GOODSUSER && (
                <GoodsUserList
                  groupId={groupId}
                  isStatic={record.isStatic}
                  status={record.status}
                  isShow={tableKey === TAB_KEYS.GOODSUSER}
                />
              )}
            </Layout.Content>
          </div>
          {/* </Card> */}
          {/* </Layout.Content> */}
        </Layout>
      </Layout>
    );
  }
}

export default connectComponent({
  component: GroupDetails,
  stateProps: ['filter', 'rights'],
  actionProps: ['fetchFilterData'],
});

// export default GroupDetails;

