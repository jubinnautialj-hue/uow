import React, { Component } from 'react';
import { message, Icon, Button } from '@convertlab/c-design';
var GoodsService = require('@convertlab/ui-common').service.goods.goods;

export default class CheckingIcon extends Component {
  componentWillMount() {
    const { total, status } = this.props;

    this.state = {
      checking: status === 'InProcess',
      total: total,
    };
  }

  componentDidMount() {
    const { checking } = this.state;
    if (checking) this.checkProcessStatus();
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.total !== this.props.total) {
      this.setState({ total: nextProps.total });
    }

    if (this.props.status === 'Processed' && nextProps.status === 'InProcess') {
      this.setState({ checking: true });
      this.checkProcessStatus();
    }
  }

  componentWillUnmount() {
    clearTimeout(this.cl_timer);
  }

  checkProcessStatus = async () => {
    const id = this.props.id;

    const listDetail = await GoodsService.group.getDetail(id);
    if (listDetail.error) return;
    const checking = listDetail.status === 'InProcess';
    if (checking) {
      if (this.cl_timer) clearTimeout(this.cl_timer);
      this.cl_timer = setTimeout(this.checkProcessStatus, 2000);
      return;
    }

    const countRes = await GoodsService.group.getGoodsCount({ listIds: [id] });
    if (countRes.error) return;
    const total = (countRes[0] && countRes[0].count) || 0;
    listDetail.total = total;

    this.setState({
      checking: false,
      total: total,
    });
    this.props.onFinish(total, listDetail);
  };

  reCalc = () => {
    const id = this.props.id;
    this.setState({ checking: true });

    GoodsService.group
      .reCalc(id)
      .then((res) => {
        if (this.cl_timer) {
          clearTimeout(this.cl_timer);
        }
        setTimeout(this.checkProcessStatus, 1500);
      })
      .catch((err) => {
        message.error(err.responseText);
      });
  };

  render() {
    const { checking, total, data } = this.state;
    const { render, segmentId } = this.props;
    if (checking) {
      return (
        <span className="status-processing">
          <Icon type="clock-circle" /> 正在计算
        </span>
      );
    } else {
      const iconButtonArgs = {
        onClick: this.reCalc,
        icon: 'reload',
      };
      if (segmentId) {
        return total;
      }
      return render(
        <Button type="link" tooltip="重新计算" {...iconButtonArgs} />,
        total,
        data,
        iconButtonArgs
      );
    }
  }
}
