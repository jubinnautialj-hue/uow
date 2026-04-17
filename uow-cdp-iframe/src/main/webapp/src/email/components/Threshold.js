/**
 * Created by huangling on 11/10/2018.
 */

import { Col, Input, InputNumber, message, Row, Switch, Form, Button } from '@convertlab/c-design';
import { IconButton, Modal } from '@convertlab/uilib';
import React, { Component } from 'react';
var { isValidMobile } = require('@convertlab/ui-common').util.validation;
var EmailService = require('@convertlab/ui-common').service.content.email;

class SetReminderDialog extends Component {
  componentWillMount() {
    const { mobile, threshold } = this.props;

    this.state = {
      mobile,
      threshold,
    };
  }

  onMobileChange = (e) => this.setState({ mobile: e.target.value });
  onQuotaChange = (threshold) => this.setState({ threshold });

  onOk = () => {
    const { threshold, mobile } = this.state;

    if (!threshold) {
      message.error('请输入阈值');
      return true;
    } else if (!mobile) {
      message.error('请输入手机号');
      return true;
    } else if (!isValidMobile(mobile)) {
      message.error('手机号不正确');
      return true;
    }

    this.props.onConfirm({ threshold, mobile });
  };

  render() {
    const { onClose } = this.props;
    const { threshold, mobile } = this.state;

    return (
      <Modal
        title="配额不足提醒"
        onOk={this.onOk}
        onCancel={onClose}
        okText="确定"
        cancelText="取消"
        closable
      >
        <Form layout="horizontal" labelCol={{ span: 6 }} wrapperCol={{ span: 18 }}>
          <Form.Item label="当配额低于">
            <InputNumber value={threshold} min={1} step={100} onChange={this.onQuotaChange} style={{ width: 280 }} />
          </Form.Item>
          <Form.Item label="系统将短信通知到">
            <Input value={mobile} onChange={this.onMobileChange} placeholder="请输入手机号" style={{ width: 280 }} />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}

export default class Threshold extends Component {
  componentWillMount() {
    this.state = {
      mobile: '',
      threshold: '',
      enabled: false,
    };
  }

  componentDidMount() {
    const { type } = this.props;
    this.getThreshold(type);
  }

  getThreshold = (type) => {
    EmailService.getThreshold(type).then((data) => {
      this.setState({
        mobile: data.mobile,
        threshold: data.threshold,
        enabled: data.enabled,
      });
    });
  };

  onConfirm = (data = {}) => {
    const { threshold, mobile } = data;
    const { type } = this.props;
    EmailService.setThreshold(type, { threshold, mobile, enabled: !!threshold }).then((data) => {
      this.setState({
        mobile: data.mobile,
        threshold: data.threshold,
        enabled: data.enabled,
      });
    });
  };

  showSetting = () => this.setState({ showSetting: true });
  closeSetting = () => this.setState({ showSetting: false });

  render() {
    const { disabled } = this.props;
    const { showSetting, threshold, mobile, enabled } = this.state;

    return (
      <Row type="flex" gutter={16} align="middle">
        <Col>
          <Switch
            disabled={disabled}
            checked={enabled}
            checkedChildren="开"
            unCheckedChildren="关"
            onClick={enabled ? this.onConfirm : this.showSetting}
          />
        </Col>
        <Col>
          配额不足提醒{enabled ? `(阈值：${threshold})` : '：未设定'}
          <Button icon="edit" disabled={disabled} type="link" onClick={this.showSetting} />
        </Col>

        {showSetting && (
          <SetReminderDialog
            threshold={threshold}
            mobile={mobile}
            onClose={this.closeSetting}
            onConfirm={this.onConfirm}
          />
        )}
      </Row>
    );
  }
}
