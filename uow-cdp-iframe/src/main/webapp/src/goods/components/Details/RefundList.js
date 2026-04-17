import React, { Component } from 'react';
import { Pagination, Empty } from '@convertlab/c-design';
import DealListItem from './DealListItem';

export default class RefundList extends Component {
  constructor(props) {
    super(props);
    this.state = {
      refundCurrent: 1,
      refundFirst: [],
      refundList: [],
      refundTotal: 0,
    };
  }

  componentWillReceiveProps(nextProps) {
    const { refundList = [], refundTotal = 0 } = nextProps;

    this.setState(
      Object.assign({
        refundList,
        refundTotal,
      })
    );
  }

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
    const { refundList, refundTotal, refundCurrent } = this.state;
    const { perNum = 5, metaDeal } = this.props;
    const refundArr =
      refundList.length === refundTotal
        ? refundList.slice(perNum * (refundCurrent - 1), perNum * refundCurrent)
        : refundList;

    return (
      <>
        {refundArr.map((data, idx) => (
          <DealListItem key={idx} data={data} metaDeal={metaDeal} isRefund />
        ))}
        {!refundTotal && <Empty description="暂无退货订单" />}
        {refundTotal > perNum && (
          <Pagination
            defaultPageSize={perNum}
            total={refundTotal}
            current={refundCurrent}
            onChange={this.changePage('refundCurrent')}
          />
        )}
      </>
    );
  }
}
