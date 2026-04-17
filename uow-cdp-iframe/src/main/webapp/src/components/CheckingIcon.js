/**
 * Created by huangling on 24/2/2018.
 */

import React, { Component } from 'react';
import { message, Icon } from 'antd';
import { IconButton } from '@convertlab/uilib';
var ListService = require('@convertlab/ui-common').service.meta.list;

export default class CheckingIcon extends Component {
  componentWillMount() {
    const { total, defaultChecking = true } = this.props;
    this.state = {
      checking: defaultChecking,
      total: total,
    };
  }

  componentDidMount() {
    if (this.state.checking) {
      this.checkProcessStatus();
    }
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.total !== this.props.total) {
      this.setState({ total: nextProps.total });
    }
  }

  componentWillUnmount() {
    clearTimeout(this.cl_timer);
  }

  checkProcessStatus = () => {
    const id = this.props.id;

    ListService.get(id).then((data) => {
      const { status = '' } = data;
      const checking = status.toLowerCase() === 'processing';

      if (!checking) {
        ListService.getCounts([id], 'dynamic').then((result) => {
          const total = result[0] ? result[0].count : 0;
          this.setState({ checking: false, total, data });
          this.props.onFinish(total, data);
        });
      } else {
        if (this.cl_timer) {
          clearTimeout(this.cl_timer);
        }
        this.cl_timer = setTimeout(this.checkProcessStatus, 5000);
        this.setState({ checking });
      }
    });
  };

  reCalc = () => {
    const { id, onStart } = this.props;
    this.setState({ checking: true });
    onStart && onStart();
    ListService.refreshGroup([id])
      .fail((error) => {
        message.error(error.responseText);
      })
      .done(() => {
        if (this.cl_timer) {
          clearTimeout(this.cl_timer);
        }
        setTimeout(this.checkProcessStatus, 5000);
      });
  };

  render() {
    const { checking, total, data } = this.state;
    const { render } = this.props;
    if (checking) {
      return (
        <span className="status-processing">
          <Icon type="clock-circle" /> 正在计算
        </span>
      );
    } else {
      const iconButtonArgs = {
        onClick: this.reCalc,
        text: '重新计算',
        icon: 'reload',
      };

      return render(<IconButton {...iconButtonArgs} />, total, data, iconButtonArgs);
    }
  }
}
