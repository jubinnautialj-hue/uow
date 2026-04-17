import React, { Component } from 'react';
import { withRouter } from 'react-router';
import { Spin, message, Icon, Card, Tabs, Layout } from '@convertlab/c-design';
import { connectComponent } from '../store/reduxUtility';
import Cover from '../components/Details/Cover';
import Property from '../components/Details/Property';
import TimeAxis from '../components/Details/TimeAxis';
import PurchaseList from '../components/Details/PurchaseList';
import { UsedTime, LinkedCustomer } from '../components/Details/Block';
import './Details.less';
import EditGoodsDialog from '../components/Details/EditGoodsDialog';
var GoodsService = require('@convertlab/ui-common').service.goods.goods;

const TAB_TYPE = {
  TIMELINE: 'timeline',
  ORDER: 'order',
  REFUND: 'refund',
};

class Details extends Component {
  componentWillMount() {
    const {
      location: { query = {} },
      params: { id },
    } = this.props.router;

    this.fromPath = query.from;

    this.state = {
      id: id,
      itemData: [],
      detailLoading: true,
      itemUsers: [],
      userLoading: false,
      itemEvents: [],
      eventLoading: false,

      eventList: [],

      contentTab: TAB_TYPE.TIMELINE,

      dialogType: null,
      dialogVisible: false,
      dialogArgs: {},
    };

    this.dialogs = {
      EditGoods: EditGoodsDialog,
    };

    this.goodsMetas = [];
    this.userMetas = [];
  }

  async componentDidMount() {
    const {
      params: { id },
    } = this.props.router;

    this.goodsMetas = await this.getMetas('goods');
    this.userMetas = await this.getMetas('user');

    this.getItemData();
    this.getItemUsers();
    this.getMetasEvent();
    if (id) {
      this.getGoodsEvent(id);
    }
  }

  goBack = () => {
    if (this.fromPath) {
      if (~this.fromPath.indexOf('/application')) {
        location.href = this.fromPath;
      } else {
        this.props.router.push(this.fromPath);
      }
    } else {
      this.props.router.push('/list');
    }
  };

  onDelete = () => {
    const { id } = this.state;
    GoodsService.goods.delete(id).then(() => {
      message.success('删除成功');
      this.props.router.push('/list?refresh=true');
    });
  };

  getItemData = async () => {
    const {
      params: { id },
    } = this.props.router;
    if (!id) return false;

    this.setState({
      detailLoading: true,
    });

    let columns = this.goodsMetas.map((item) => item.key).join(',');
    let data = { columns };
    let itemDetail = await GoodsService.getGoodsDetail(id, data);
    let itemData = this.formatItemData(this.goodsMetas, itemDetail);

    this.setState({
      itemData,
      detailLoading: false,
    });
  };

  formatItemData = (metas, item) => {
    let itemData = [];
    Object.keys(item).forEach((key) => {
      let obj = { value: item[key] };
      let meta = metas.find((item) => item.key.toLocaleLowerCase() === key.toLocaleLowerCase());
      if (meta) {
        Object.assign(obj, meta);
        itemData.push(obj);
      }
    });
    return itemData;
  };

  getMetas = async (type, getAll = false) => {
    let res = await GoodsService.getGoodsMetas(type);

    if (!res.error) {
      let metas = [];
      res.rows.forEach((item) => {
        let obj = {
          key: item.name,
          label: item.label,
          innerType: item.innerType,
        };
        if (getAll || item.inDetailView) metas.push(obj);
      });
      return metas;
    }
    return false;
  };

  getItemUsers = async () => {
    const {
      params: { id },
    } = this.props.router;
    const mustConlumn = ['id', 'customerId'];
    if (!id) return false;
    this.setState({
      userLoading: true,
    });

    let columns = this.userMetas
      .map((item) => item.key)
      .concat(mustConlumn)
      .join(',');

    let data = { columns };
    let res = await GoodsService.getGoodsUser(id, data);
    res = res.rows || [];

    this.setState({
      itemUsers: res,
      // userColumns: this.userMetas,
      userLoading: false,
    });
  };

  getGoodsEvent = async (id) => {
    this.setState({
      eventLoading: true,
    });
    let data = { columns: 'id' };
    let res = await GoodsService.getGoodsEvent(id, data);

    if (!res.error) {
      const events = res.rows.sort((a, b) => {
        return new Date(b.dateGoods) - new Date(a.dateGoods);
      });
      this.setState({
        itemEvents: events,
      });
    }
    this.setState({
      eventLoading: false,
    });
  };

  getMetasEvent = async () => {
    let res = await GoodsService.getGoodsMetas('event');
    if (!res.error) {
      this.setState({
        eventList: res.rows,
      });
    }
    return false;
  };

  openEditDialog = () => {
    const {
      params: { id },
    } = this.props.router;
    this.setState({
      dialogVisible: true,
      dialogArgs: {
        id,
        onConfirm: (itemDetail) => {
          let itemData = this.formatItemData(this.goodsMetas, itemDetail);
          this.setState({ itemData });
        },
      },
      dialogType: 'EditGoods',
    });
  };

  onContentTabChange = (value) => this.setState({ contentTab: value });

  render() {
    const {
      location: {
        query: { name },
      },
      rights,
    } = this.props;
    const {
      id,
      itemData,
      itemEvents,
      itemUsers,
      detailLoading,
      eventLoading,
      userLoading,
      // userColumns,
      eventList,

      contentTab,

      dialogType,
      dialogVisible,
      dialogArgs,
    } = this.state;

    const Dialog = this.dialogs[dialogType] || null;

    const uuid = ((itemData && itemData.find((n) => n.key == 'uuid')) || {}).value || '';

    return (
      <Layout className="goods-detail">
        <Layout.Sider width={320} collapsible={false}>
          <Cover itemData={itemData} rights={rights} onDelete={this.onDelete} />
          <Property itemData={itemData} rights={rights} openEditDialog={this.openEditDialog} />
        </Layout.Sider>
        {detailLoading ? (
          <Spin />
        ) : (
          <Layout.Content>
            <div className="flex-box">
              <UsedTime itemData={itemData} />
              <LinkedCustomer
                rights={rights}
                itemUsers={itemUsers}
                userColumns={this.userMetas}
                itemData={itemData}
                loading={userLoading}
                onConfirm={this.getItemUsers}
              />
            </div>
            <Card>
              <Tabs type="card" activeKey={contentTab} onChange={this.onContentTabChange}>
                <Tabs.TabPane
                  key={TAB_TYPE.TIMELINE}
                  tab={
                    <span className="cl-icon-text">
                      <Icon type="share-alt" />
                      <span>时间轴</span>
                    </span>
                  }
                >
                  <TimeAxis itemEvents={itemEvents} eventList={eventList} loading={eventLoading} />
                </Tabs.TabPane>
                <Tabs.TabPane
                  key={TAB_TYPE.ORDER}
                  tab={
                    <span className="cl-icon-text">
                      <Icon type="shopping-cart" />
                      <span>消费订单</span>
                    </span>
                  }
                >
                  <PurchaseList uuid={uuid} type={TAB_TYPE.ORDER} />
                </Tabs.TabPane>
                <Tabs.TabPane
                  key={TAB_TYPE.REFUND}
                  tab={
                    <span className="cl-icon-text">
                      <Icon type="shopping-cart" />
                      <span>退货订单</span>
                    </span>
                  }
                >
                  <PurchaseList uuid={uuid} type={TAB_TYPE.REFUND} />
                </Tabs.TabPane>
              </Tabs>
            </Card>
          </Layout.Content>
        )}
        {dialogVisible && (
          <Dialog
            {...dialogArgs}
            onClose={() =>
              this.setState({
                dialogVisible: false,
              })
            }
          />
        )}
      </Layout>
    );
  }
}

export default connectComponent({
  component: withRouter(Details),
  stateProps: [],
  actionProps: [],
});
