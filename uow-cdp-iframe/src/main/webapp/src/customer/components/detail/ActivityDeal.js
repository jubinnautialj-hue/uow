import React, { Component } from 'react';
var LoyaltyService = require('@convertlab/ui-common').service.app.loyalty;
import { Popover, Spin, Row } from 'antd';
import DealListItem from '../../../membership/components/member_detail/DealListItem';
import ExportOrderDialog from '../../../membership/components/member_detail/ExportOrderDialog';
import './ActivityDeal.less';

export default class ActivityDeal extends Component {
  state = {
    loading: false,
    data: [],
  };
  eventTitle = [
    { name: 'make_order', label: '购买商品和服务', text: '订单详情' },
    { name: 'cancel_order', label: '取消订单', text: '订单详情' },
    { name: 'refund_order', label: '商品退货', text: '退单详情' },
  ];
  fetchDetail = (visible) => {
    const data = this.state.data || [];
    if (data.length || !visible) {
      return;
    }
    const { activity } = this.props;
    const { event, targetId } = activity || {};
    this.setState({ loading: true });
    const fn =
      event === 'refund_order'
        ? LoyaltyService.deal.getRefundByOrderNo
        : LoyaltyService.deal.getDealByOrderNo;
    fn(targetId)
      .done((res) => {
        if (res && Array.isArray(res.rows)) {
          this.setState({ data: res.rows });
        } else if (res && !res.error && JSON.stringify(res) != "{}") {
          this.setState({ data: [res] });
        }
      })
      .always(() => this.setState({ loading: false }));
  };
  renderDetail = () => {
    let { loading, data } = this.state;
    if (!Array.isArray(data)) {
      data = [];
    }
    const { activity } = this.props;
    const { targetId, customerId } = activity || {};
    const hasData = Boolean(data && data.length);
    return (
      <Spin spinning={loading} delay={500}>
        <div>
          {!loading &&
            <>
              {hasData && data.map((v, i) => <DealListItem key={i} data={v} isActivityDeal />)}
              {hasData ?
                <ExportOrderDialog
                  text="下载完整订单"
                  taskDef={{ orderNo: targetId }}
                  customerId={customerId}
                />
                :
                <Row type="flex" justify="center" style={{ marginTop: 20, fontSize: 14 }}>
                  抱歉，该订单已被删除！
                </Row>
              }
            </>
          }
        </div>

      </Spin>
    );
  };

  render() {
    const { activity } = this.props;
    const { event, externalId } = activity || {};
    const { label, text } = this.eventTitle.find((v) => v.name === event) || this.eventTitle[0];
    return (
      <span>
        {label}
        <Popover
          overlayClassName="popover-activity-deal"
          placement="top"
          title={text.slice(0, 2) + '编号: ' + (externalId || '')}
          content={this.renderDetail()}
          trigger="click"
          onVisibleChange={this.fetchDetail}
        >
          <a style={{ marginLeft: '10px' }}>{text}</a>
        </Popover>
      </span>
    );
  }
}
