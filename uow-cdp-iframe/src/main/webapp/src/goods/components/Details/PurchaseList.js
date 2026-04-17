import './PurchaseList.less';
import React, { Component } from 'react';
import RefundList from './RefundList';
import OrderList from './OrderList';
import moment from 'moment';

var DealService = require('@convertlab/ui-common').service.content.deal;
var MetaService = require('@convertlab/ui-common').service.meta.meta;

const PAGE_SIZE = 5;
const defaultOrder = ['dateOrder', 'store', 'orderNo'];
const defaultOrderLine = ['productName', 'priceUnit', 'qty'];

export default class PurchaseList extends Component {
  componentWillMount() {
    this.state = {
      rows: [],
      records: 0,
      refundRows: [],
      refundRecord: 0,
    };
  }

  componentDidMount() {
    this.getDealInfo();
    this.getRefundInfo();
  }

  getCodeOptions = (metaDeal) => {
    const orderColumns = metaDeal.show.order;
    const orderArr = Object.values(metaDeal.order);
    const orderLineColumns = metaDeal.show.orderLine;
    const orderLineArr = Object.values(metaDeal.orderLine);
    const requests = [];
    const codeOptions = {};
    orderColumns.map((key) => {
      const obj = orderArr.find((e) => e.column === key);
      if (obj && obj.meta) {
        if (obj && obj.meta) {
          requests.push(
            MetaService.getPropsOptions(`make_order.order.${this.getDashCaseName(key)}`, true).then(
              (res) => {
                codeOptions[key] = res;
                return codeOptions;
              }
            )
          );
        }
      }
    });
    orderLineColumns.map((key) => {
      const obj = orderLineArr.find((e) => e.column === key);
      if (obj && obj.meta) {
        requests.push(
          MetaService.getPropsOptions(`make_order.item.${this.getDashCaseName(key)}`, true).then(
            (res) => {
              codeOptions[key] = res;
              return codeOptions;
            }
          )
        );
      }
    });
    return requests;
  };
  getDashCaseName = (name) => {
    const lowerCaseName = name.toLowerCase();
    if (name !== lowerCaseName) {
      const newName = [];
      for (let i = 0; i < lowerCaseName.length; i++) {
        const char = lowerCaseName[i];
        if (name[i] !== lowerCaseName[i]) {
          newName.push('_' + char);
        } else {
          newName.push(char);
        }
      }
      name = newName.join('');
    }
    return name;
  };
  transValue = (obj, codeOptions) => {
    const { meta, type, item } = obj;
    const arr = Object.values(meta[type]);
    const columns =
      meta.show[type].length > 0
        ? meta.show[type]
        : type === 'order'
          ? defaultOrder
          : defaultOrderLine;
    columns.map((key) => {
      item[key] = item[key] || (typeof item[key] === 'number' ? 0 : '');
      const obj = arr.find((e) => e.column === key);
      if (obj) {
        if (obj.meta) {
          const _item = codeOptions[key] && codeOptions[key].find((v) => v.value === item[key]);
          item[key] = _item ? _item.label : item[key];
        } else if (obj.type === 'Date') {
          item[key] = moment(item[key]).format('YYYY-MM-DD');
        } else if (obj.type === 'DateTime') {
          item[key] = moment(item[key]).format('YYYY-MM-DD HH:mm:ss');
        }
      }
    });
    return item;
  };
  getDealInfo = () => {
    MetaService.order.getDeal().then((res) => {
      const metaDeal = res.rows;
      Promise.all(this.getCodeOptions(metaDeal)).then((results) => {
        const codeOptions = results[0];
        this.getDealPromise(metaDeal).then((data) => {
          const rows = data.rows.map((row) => {
            const orderObj = {
              meta: metaDeal,
              type: 'order',
              item: row,
            };
            row = this.transValue(orderObj, codeOptions);
            if (row.lines && row.lines.length > 0) {
              row.lines.map((line) => {
                const orderLineObj = {
                  meta: metaDeal,
                  type: 'orderLine',
                  item: line,
                };
                this.transValue(orderLineObj, codeOptions);
              });
            }
            return row;
          });
          this.setState({
            metaDeal,
            rows,
            records: data.records,
          });
        });
      });
    });
  };

  getRefundInfo = () =>
    this.getRefundPromise().then((data) => {
      this.setState({
        refundRows: data.rows,
        refundRecords: data.records,
      });
    });
  getDealPromise = (metaDeal) => {
    const metaOrder = this.state.metaDeal || metaDeal;
    const defaultDeal = 'currency,amountPaid,state,';
    const order = metaOrder.show.order.length > 0 ? metaOrder.show.order : defaultOrder;
    const orderLine =
      metaOrder.show.orderLine.length > 0 ? metaOrder.show.orderLine : defaultOrderLine;
    const dealSelect = defaultDeal + order.join(',');
    const dealLineSelect = 'lineId,' + orderLine.join(',');
    const selections = { dealSelect, dealLineSelect };
    return DealService.queryGoodsDealList(selections, this.props.uuid);
  };
  getRefundPromise = (page, pageSize) =>{
    const dealSelect = `currency,customerId,orderNo,dateCreated,dateRefund,lastUpdated,reasonRefund,totalRefund`;
    const dealLineSelect = `lineId,category,totalRefund,priceUnit,productId,productName,qtyRefund,skuId`;
    const selections = { dealSelect, dealLineSelect };
    return DealService.queryGoodsRefundList(this.props.uuid, page, pageSize,selections);
  }
    

  render() {
    const { id, type } = this.props;
    const { rows, records, refundRows, refundRecords, metaDeal } = this.state;

    return (
      <div className="order-info">
        {type === 'refund' && (
          <RefundList
            id={id}
            refundList={refundRows}
            refundTotal={refundRecords}
            refundPromiseFn={this.getRefundPromise}
            perNum={PAGE_SIZE}
            metaDeal={metaDeal}
            showDownload={false}
          />
        )}
        {type === 'order' && (
          <OrderList
            consumeList={rows}
            id={id}
            consumeTotal={records}
            consumePromiseFn={this.getDealPromise}
            refundList={refundRows}
            refundTotal={refundRecords}
            refundPromiseFn={this.getRefundPromise}
            perNum={PAGE_SIZE}
            metaDeal={metaDeal}
            isCustomerList
            showDownload={false}
          />
        )}
      </div>
    );
  }
}
