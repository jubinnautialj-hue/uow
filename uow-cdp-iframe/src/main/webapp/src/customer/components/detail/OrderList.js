/**
 * @author yue on 16/11/7.
 * @fileOverview
 */
import { Col, Row, Statistic } from '@convertlab/c-design';
import { service } from '@convertlab/ui-common';
import moment from 'moment';
import React, { useEffect, useState } from 'react';
import DealList from '../../../membership/components/member_detail/DealList';
const DealService = service.content.deal;
const MetaService = service.meta.meta;

const PAGE_SIZE = 5;
const defaultOrder = ['dateOrder', 'store', 'orderNo'];
const defaultOrderLine = ['productName', 'priceUnit', 'qty'];

const getDashCaseName = (name) => {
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

const transValue = (obj, codeOptions) => {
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
    if (obj && item[key]) {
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

const toFixed2 = (value) => {
  if (!value) return 0;
  const [intPart, floatPart] = value.toLocaleString().split('.');
  let floatPartText = '';
  if (floatPart) {
    floatPartText = '.';
    if (floatPart.length <= 2) {
      floatPartText += floatPart;
    } else {
      floatPartText += value.toFixed(2).split('.')[1];
    }
  }

  return intPart + floatPartText;
};

export default function OrderList({ statistics, id }) {
  const [rows, setRows] = useState([]);
  const [total, setTotal] = useState(0);
  const [refundList, setRefundList] = useState([]);
  const [refundTotal, setRefundTotal] = useState(0);
  const [metaDeal, setMetaDeal] = useState();

  const getCodeOptions = (metaDeal) => {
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
            MetaService.getPropsOptions(`make_order.order.${getDashCaseName(key)}`, true).then(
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
          MetaService.getPropsOptions(`make_order.item.${getDashCaseName(key)}`, true).then(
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

  const getDealPromise = (meta) => {
    const metaOrder = meta || metaDeal;
    const defaultDeal = 'currency,amountPaid,state,';
    const order = metaOrder.show.order.length > 0 ? metaOrder.show.order : defaultOrder;
    const orderLine =
      metaOrder.show.orderLine.length > 0 ? metaOrder.show.orderLine : defaultOrderLine;
    const dealSelect = defaultDeal + order.join(',');
    const dealLineSelect = 'lineId,' + orderLine.join(',');
    const selections = { dealSelect, dealLineSelect };
    return DealService.queryByCustomerId(selections, id);
  };

  async function getDealInfo() {
    const { rows: metaDeal } = await MetaService.order.getDeal();

    const [codeOptions] = await Promise.all(getCodeOptions(metaDeal));

    const data = await getDealPromise(metaDeal);
    const rows = data.rows.map((row) => {
      const orderObj = {
        meta: metaDeal,
        type: 'order',
        item: row,
      };
      row = transValue(orderObj, codeOptions);
      if (row.lines && row.lines.length > 0) {
        row.lines.map((line) => {
          const orderLineObj = {
            meta: metaDeal,
            type: 'orderLine',
            item: line,
          };
          transValue(orderLineObj, codeOptions);
        });
      }
      return row;
    });

    setRows(rows);
    setTotal(data.records);
    setMetaDeal(metaDeal);
  }
  const getRefundPromise = (page, pageSize) => {
    const dealSelect = `currency,customerId,orderNo,dateCreated,dateRefund,lastUpdated,reasonRefund,totalRefund`;
    const dealLineSelect = `lineId,category,totalRefund,priceUnit,productId,productName,qtyRefund,skuId`;
    const selections = { dealSelect, dealLineSelect };

    return DealService.queryRefundList(id, page, pageSize, selections);
  };

  async function getRefundInfo() {
    const data = await getRefundPromise();
    if (data.status != 200) {
      console.log('get refund message failed');
      return;
    }
    // const rows = data.rows.map((row) => {
    //   const orderObj = {
    //     meta: metaDeal,
    //     type: 'order',
    //     item: row,
    //   };
    //   row = transValue(orderObj, codeOptions);
    //   if (row.lines && row.lines.length > 0) {
    //     row.lines.map((line) => {
    //       const orderLineObj = {
    //         meta: metaDeal,
    //         type: 'orderLine',
    //         item: line,
    //       };
    //       transValue(orderLineObj, codeOptions);
    //     });
    //   }
    //   return row;
    // });
    // console.log(data,rows)
    setRefundList(data.rows);
    setRefundTotal(data.records);
  }

  useEffect(() => {
    getDealInfo();
    getRefundInfo();
  }, []);

  return (
    <>
      <OrderListTitle statistics={statistics} />
      <DealList
        consumeList={rows}
        id={id}
        consumeTotal={total}
        consumePromiseFn={getDealPromise}
        refundList={refundList}
        refundTotal={refundTotal}
        refundPromiseFn={getRefundPromise}
        perNum={PAGE_SIZE}
        metaDeal={metaDeal}
        isCustomerList
      />
    </>
  );
}

function OrderListTitle({ statistics = {} }) {
  const {
    orderTotal,
    orderTotalAmount,
    orderAMT,
    orderAMTA,
    orderAPCT,
    lastOrderDate,
  } = statistics;

  const lastOrderDays = moment().diff(moment(lastOrderDate), 'days');
  return (
    <Row type="flex" justify="space-between">
      <Col>
        <Statistic
          title="总订单数/实际支付金额"
          value={orderTotal || 0}
          suffix={`/ ${toFixed2(orderTotalAmount)}`}
          precision={2}
        />
      </Col>
      <Col>
        <Statistic
          title="平均每月订单数/实际支付金额"
          value={orderAMT || 0}
          suffix={`/ ${toFixed2(orderAMTA)}`}
          precision={2}
        />
      </Col>
      <Col>
        <Statistic title="平均实际支付金额" value={orderAPCT} precision={2} />
      </Col>
      <Col>
        <Statistic
          title="距离最近一次购买"
          value={orderTotal ? lastOrderDays : '--'}
          suffix={orderTotal ? '天' : ''}
        />
      </Col>
    </Row>
  );
}
