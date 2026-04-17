import React, { Component } from 'react';
import { Icon, Spin, Divider, Button, Row, Col, Card, Empty } from '@convertlab/c-design';
import moment from 'moment';
import LinkedUsersDialog from './LinkedUsersDialog';
import LinkUserDialog from './LinkUserDialog';
var GoodsService = require('@convertlab/ui-common').service.goods.goods;

const formateDuration = (date) => {
  if (!date) return;
  const current = moment().add('days', 1);
  let duration = current.diff(moment(date));
  if (duration < 0) {
    return { duration, years: 0, months: 0, days: 0 };
  }
  duration = moment.duration(duration);
  const { years, months, days } = duration._data;

  return { duration, years, months, days };
};

export class UsedTime extends Component {
  render() {
    const { itemData = [] } = this.props;
    const dateItem = itemData.find((item) => item.key.toLocaleLowerCase() === 'datedeal') || {};
    const duration = formateDuration(dateItem.value) || {};
    return (
      <Card className="block-item use-time" title="使用时长">
        <Row type="flex" justify="space-around" align="middle" className="card-grid brief">
          <Col span={6} className="avatar">
            <Icon type="clock-circle" />
          </Col>
          <Col span={16}>
            <span className="time-value">{duration.years}</span>
            <span className="time-unit">年</span>
            <span className="time-value">{duration.months}</span>
            <span className="time-unit">个月</span>
            <span className="time-value">{duration.days}</span>
            <span className="time-unit">天</span>
          </Col>
        </Row>
      </Card>
    );
  }
}

export class LinkedCustomer extends Component {
  componentWillMount() {
    const { itemData = [] } = this.props;

    let uuidItem = itemData.find((item) => item.key === 'uuid');
    this.state = {
      dialogVisible: false,
      type: 'new',
      showLinkUser: false,
      goodsUuid: (uuidItem && uuidItem.value) || '',
      linkUser: {},
      dataList: [],
      infoLoading: false,
    };
  }

  componentDidMount() {
    this.getList(this.props);
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.itemUsers !== this.props.itemUsers) {
      this.getList(nextProps);
    }
  }

  getList = (props) => {
    const { itemUsers = [] } = props;
    if (itemUsers && itemUsers.length < 1) return false;

    this.setState({ infoLoading: true });
    const idList = itemUsers.map((item) => item.customerId);
    GoodsService.getCustomers(idList)
      .then((res) => {
        if (!res.error) {
          let dataList = itemUsers.map((item) => {
            let customer = res.rows.find((c) => c.id == item.customerId) || { id: item.customerId };
            return Object.assign(item, customer, { id: item.id, idStr: item.idStr });
          });

          this.setState({ dataList });
        }
        this.setState({
          infoLoading: false,
        });
      })
      .catch((err) => {});
  };

  goCustomer = (id) => {
    window.open(`/application/customer/index.html#/list/id=${id}`, '_blank');
  };

  renderOne = () => {
    const { dataList } = this.state;
    let customer = dataList[0] || {};

    return (
      <div className="customer-card" onClick={() => this.goCustomer(customer.customerId)}>
        <div className="cl-avatar">
          <span className="wechat-icon">
            <img src={customer.img || '/img/a4.jpg'} alt="" />
          </span>
        </div>
        <div lassName="customer-info">
          <div>
            <span className="info-name">{customer.displayName || '佚名'}</span>
            <span> - </span>
            <span className="info-role">{customer.customerRole || '无'}</span>
          </div>
          <div className="info-item">
            <Icon type="mail" />
            <span className="marL5">{customer.email || '无'}</span>
          </div>
          <div className="info-item">
            <Icon type="mobile" />
            <span className="marL5">{customer.mobile || '无'}</span>
          </div>
        </div>
      </div>
    );
  };

  renderMore = () => {
    const { dataList } = this.state;

    let displayList = dataList.slice(0, 5);

    let className = '';
    switch (displayList.length) {
      case 2:
        className = 'two';
        break;
      case 3:
        className = 'three';
        break;
      case 4:
        className = 'four';
        break;
      case 5:
        className = 'five';
        break;
      default:
        break;
    }

    return (
      <div className="f-cb">
        <div className={`${className} customer-list f-fl`}>
          {displayList.map((customer) => {
            return (
              <div className="customer-item" onClick={() => this.goCustomer(customer.customerId)}>
                <div className="cl-avatar">
                  <span className="wechat-icon">
                    <img src={customer.img || '/img/a4.jpg'} alt="" />
                  </span>
                </div>
                <div className="customer-name">
                  <p className="f-toe">{customer.displayName || '佚名'}</p>
                  <p className="customer-role">{customer.customerRole || '无'}</p>
                </div>
              </div>
            );
          })}
        </div>
        {dataList.length > 5 && (
          <div
            className="remain-count f-fr"
            onClick={() =>
              this.setState({
                dialogVisible: true,
              })
            }
          >
            +{dataList.length - 5}
          </div>
        )}
      </div>
    );
  };

  showAllCustomers = () => {
    if (this.state.dataList.length > 0) {
      this.setState({
        dialogVisible: true,
      });
    }
  };

  showLinkUser = (linkUser = {}, type = 'new') => {
    this.setState({ showLinkUser: true, dialogVisible: false, linkUser });
  };

  render() {
    const { dialogVisible, showLinkUser, linkUser, dataList, infoLoading, goodsUuid } = this.state;
    const { rights, loading, userColumns, onConfirm } = this.props;

    return (
      <Card
        className="block-item linked-customer"
        title={`关联客户（${dataList.length}）`}
        extra={
          <>
            <Button
              type="link"
              icon="plus-circle"
              disabled={!rights('goods.goods.write')}
              onClick={() => {
                this.showLinkUser();
              }}
              tooltip="新增"
            ></Button>
            <Divider type="vertical" />
            <Button
              type="link"
              icon="setting"
              disabled={!rights('goods.goods.write') || dataList.length == 0}
              onClick={this.showAllCustomers}
              tooltip="管理"
            ></Button>
          </>
        }
      >
        {dialogVisible && (
          <LinkedUsersDialog
            onConfirm={onConfirm}
            onClose={() => this.setState({ dialogVisible: false })}
            userColumns={userColumns}
            list={dataList}
            showLinkUser={this.showLinkUser}
          />
        )}
        {showLinkUser && (
          <LinkUserDialog
            type="user"
            linkUser={linkUser}
            goodsUuid={goodsUuid}
            list={dataList}
            onConfirm={onConfirm}
            onClose={() => this.setState({ showLinkUser: false })}
          />
        )}
        {(loading || infoLoading) && <Spin />}
        {!loading && !infoLoading && dataList.length === 0 && <Empty></Empty>}
        {!loading && !infoLoading && dataList.length === 1 && this.renderOne()}
        {!loading && !infoLoading && dataList.length > 1 && this.renderMore()}
      </Card>
    );
  }
}
