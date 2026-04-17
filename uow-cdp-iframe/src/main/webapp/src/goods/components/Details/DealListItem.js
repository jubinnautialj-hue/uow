import React, { Component } from 'react';
import { Icon, Table, Tag } from 'antd';
import moment from 'moment';

var { formatCurrency } = require('@convertlab/ui-common').util;
import './DealListItem.less';

export default class DealListItem extends Component {
  state = { showLines: false };

  switch = () => this.setState((prevState) => ({ showLines: !prevState.showLines }));

  getLable = (type, value) => {
    const { metaDeal } = this.props;
    if (metaDeal && metaDeal[type]) {
      const orderArr = Object.values(metaDeal[type]);
      const orderItem = orderArr.find((m) => m.column === value);
      if (
        orderItem &&
        (orderItem.type === 'Integer' || orderItem.type === 'Double' || value === 'orderNo')
      ) {
        return orderItem.label + ':';
      }
    }
    return false;
  };

  render() {
    let { showLines } = this.state;
    const { data = {}, isActivityDeal, metaDeal, isCustomerList, isRefund } = this.props;
    if (isActivityDeal) {
      showLines = true;
    }
    const orderLineCol =
      metaDeal && metaDeal.show.orderLine.length > 0
        ? metaDeal.show.orderLine
        : ['productName', 'priceUnit', 'qty'];
    const customerListColumns =
      isCustomerList &&
      orderLineCol.map((l) => {
        return {
          dataIndex: l,
          className: 'align-left',
          render: (text, record) => {
            const label = this.getLable('orderLine', l) || '';
            if (l === 'productName') {
              const { showTag } = record;
              const tags =
                showTag === true ? (
                  <Tag color="orange" className="cus-tag">
                    有退单
                  </Tag>
                ) : (
                  ''
                );
              return (
                <div>
                  {text}
                  {tags}
                </div>
              );
            } else if (l === 'priceUnit') {
              return formatCurrency(text || 0, {
                prefix: `单价${data.currency || '￥'}`,
                shortMode: false,
              });
            } else if (l === 'qty') {
              return 'x' + (text || 0);
            } else {
              return `${label}${text}`;
            }
          },
        };
      });
    const columns = isCustomerList
      ? customerListColumns
      : [
          {
            dataIndex: 'productName',
            width: '55%',
            className: 'align-left',
            render: (text, record, index) => {
              const { showTag } = record;
              const tags =
                showTag === true ? (
                  <Tag color="orange" className="cus-tag">
                    有退单
                  </Tag>
                ) : (
                  ''
                );
              return (
                <div>
                  {text}
                  {tags}
                </div>
              );
            },
          },
          {
            dataIndex: 'priceUnit',
            width: '30%',
            className: 'align-right',
            render: (priceUnit, record) =>
              formatCurrency(priceUnit || 0, {
                prefix: `单价${data.currency || '￥'}`,
                shortMode: false,
              }),
          },
          {
            dataIndex: 'qty',
            width: '15%',
            className: 'align-right',
            render: (qty, record) => 'x' + (qty || record.qtyRefund || 0),//再用商品接口返回的是qtyRefund
          },
        ];
    const { showTag = false } = data;
    const lines = data.dealLines || data.refundLines || data.lines || [];
    const store = data.store || '';
    const orderCol =
      metaDeal && metaDeal.show.order.length > 0
        ? metaDeal.show.order
        : ['dateOrder', 'store', 'orderNo'];
    return (
      <div className={'deal-list-item' + (data.state === '已取消' ? ' deal-cancel' : '')}>
        <div
          className="deal-list-item-head"
          onClick={lines.length && !isActivityDeal ? this.switch : null}
        >
          {!isActivityDeal && (
            <span className="space-offset">
              <Icon
                type={showLines ? 'caret-down' : 'caret-right'}
                className={showLines ? 'active-item' : ''}
                style={{ opacity: lines.length ? 1 : 0 }}
              />
              <span className="space-offset" />
              {isRefund && data.dateRefund ? moment(data.dateRefund).format('YYYY-MM-DD') : ''}
            </span>
          )}
          {isCustomerList &&
            orderCol
              .filter((o) => o !== 'amountPaid')
              .map((o) => {
                const label = this.getLable('order', o) || '';
                return <span className="space-offset">{`${label}${data[o]}`}</span>;
              })}
          {!isCustomerList && <span className="space-offset wd110">{store}</span>}
          {(!isCustomerList || isRefund) && (
            <span className="space-offset wd320">
              {data.orderNo ? '订单号: ' + data.orderNo + ' ' : ' '}
            </span>
          )}
          {showTag === true && (
            <Tag color="orange" className="cus-tag">
              有退单
            </Tag>
          )}
          {data.state === '已取消' && (
            <Tag color="rgba(154, 154, 154, .5)" className="cus-tag">
              已取消订单
            </Tag>
          )}
          <div className="pull-right">
            {data.state === '已取消' ? '已取消订单' : '' /* 订单状态,例如 已取消订单*/}
            <span className="space-offset" />
            {`${lines.length || 0} 款商品`}
            <span className="space-offset" />
            {data.refundLines ? '退款金额' : '实际支付金额'}
            {formatCurrency(data.amountPaid || data.refundTotal || data.totalRefund, { //在用商品接口返回的是totalRefund
              prefix: data.currency || '￥',
              shortMode: false,
            })}
          </div>
        </div>
        {showLines && Boolean(lines.length) && (
          <Table
            rowKey="lineId"
            dataSource={lines}
            showHeader={false}
            pagination={false}
            columns={columns}
          />
        )}
      </div>
    );
  }
}
