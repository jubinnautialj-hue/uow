import React, { Component } from 'react';
import { Pagination, Empty } from '@convertlab/c-design';
import DealListItem from './DealListItem';

export default class RefundList extends Component {
  constructor(props) {
    super(props);
    this.state = {
      consumeMore: false,
      refundMore: false,
      consumeCurrent: 1,
      refundCurrent: 1,
      consumeFirst: [],
      consumeAllList: [],
      consumeList: [],
      consumeTotal: 0,
      refundFirst: [],
      refundList: [],
      refundTotal: 0,
    };
  }

  componentWillReceiveProps(nextProps) {
    const { consumeList = [], consumeTotal = 0, refundList = [], refundTotal = 0 } = nextProps;
    const firstPageData = {};
    if (!this.state.consumeFirst.length) {
      firstPageData.consumeFirst = consumeList;
    }
    if (!this.state.refundFirst.length) {
      firstPageData.refundFirst = refundList;
    }

    this.setState(
      Object.assign(
        {
          consumeAllList: consumeList,
          consumeList: consumeList.slice(0, 5),
          consumeTotal,
          refundList,
          refundTotal,
        },
        firstPageData
      )
    );
  }

  switchMore = (key) => () =>
    this.setState((prevState) => {
      if (prevState[key]) {
        const label = key.slice(0, -4);
        return {
          [key]: false,
          [label + 'Current']: 1,
          [label + 'List']: prevState[label + 'First'],
        };
      } else {
        return { [key]: true };
      }
    });

  renderDownload = () => {
    const { consumeTotal } = this.state;
    if (consumeTotal) {
      const { id, consumePromiseFn, frontEndDownload } = this.props;

      return (
        <ExportOrderDialog
          taskDef={{ customerId: id }}
          customerId={id}
          getMemberOrders={consumePromiseFn}
          total={consumeTotal}
          frontEndDownload={frontEndDownload}
        />
      );
    }
  };

  changePage = (key) => (page) => {
    const { refundPromiseFn, perNum = 5 } = this.props;
    if (key === 'refundCurrent' && refundPromiseFn) {
      refundPromiseFn(page, perNum).then(
        ({ rows, records, error }) =>
          !error &&
          this.setState({
            refundList: rows,
            refundTotal: records || rows.length,
            [key]: page,
          })
      );
    } else {
      this.setState({ [key]: page });
    }
  };

  render() {
    const {
      consumeList,
      consumeTotal,
      refundList,
      refundTotal,
      consumeCurrent,
      refundCurrent,
    } = this.state;
    const { perNum = 5, metaDeal, isCustomerList, showDownload = true } = this.props;
    const refundArr =
      refundList.length === refundTotal
        ? refundList.slice(perNum * (refundCurrent - 1), perNum * refundCurrent)
        : refundList;
        
    const filterConsumeList = consumeList.map((item) => {
      const index = refundArr.findIndex((it) => it.orderNo === item.orderNo);
      if (index >= 0) {
        if (!item.lines) {
          item.lines = item.dealLines;
        }
        item.lines &&
          item.lines.map((it) => {
            const refundLines = refundArr[index].refundLines;
            if (refundLines && refundLines.findIndex((its) => its.lineId === it.lineId) >= 0) {
              it.showTag = true;
              if (!item.showTag) {
                item.showTag = true;
              }
            }
            return it;
          });
      }
      return item;
    });

    return (
      <>
        {showDownload && this.renderDownload()}
        {filterConsumeList.map((data) => (
          <DealListItem
            key={data.id}
            data={data}
            metaDeal={metaDeal}
            isCustomerList={isCustomerList}
          />
        ))}
        {!consumeTotal && <Empty description="暂无消费订单" />}
        {consumeTotal > perNum && (
          <Pagination
            defaultPageSize={perNum}
            total={consumeTotal}
            current={consumeCurrent}
            onChange={this.changePage('consumeCurrent')}
          />
        )}
      </>
    );
  }
}
