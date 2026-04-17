/**
 * Created by huangling on 11/10/2018.
 */

import React, { Component } from 'react';
import { Input, InputNumber, message, Row, Switch, Col } from 'antd';
import { LabelRow, IconButton, Modal } from '@convertlab/uilib';
var { isValidMobile } = require('@convertlab/ui-common').util.validation;
import MmsService from "../services/mms";

class SetReminderDialog extends Component {
    componentWillMount() {
        const { mobile, threshold } = this.props;

        this.state = {
            mobile,
            threshold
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
            >
                <LabelRow title="当配额低于">
                    <InputNumber value={threshold} min={1} step={100} onChange={this.onQuotaChange}/>
                </LabelRow>
                <LabelRow title="系统将短信通知到">
                    <Input
                        value={mobile}
                        onChange={this.onMobileChange}
                        placeholder="请输入手机号"
                    />
                </LabelRow>
            </Modal>
        );
    }
}

export default class Threshold extends Component {
    componentWillMount() {
        this.state = {
            mobile: '',
            threshold: '',
            enabled: false
        };
    }

    componentDidMount() {
        const { type } = this.props;
        this.getThreshold(type);
    }

    getThreshold = (type) => {
      MmsService.getQuota().then((data) => {
        this.setState({
          mobile: data.mobile,
          threshold: data.threshold,
          enabled: data.enabled
        });
      })
    };

    onConfirm = (data = {}) => {
        const { threshold, mobile } = data;
        const { type } = this.props;
        MmsService.setQuota({ threshold, mobile, enabled: !!threshold }).then((data) => {
          this.setState({
            mobile: data.mobile,
            threshold: data.threshold,
            enabled: data.enabled,
          });
        })
    };

    showSetting = () => this.setState({ showSetting: true });
    closeSetting = () => this.setState({ showSetting: false });

    render() {
        const { showSetting, threshold, mobile, enabled } = this.state;

        return (
            <Row type="flex" gutter={16} align="middle">
                <Col>
                    <Switch
                        checked={enabled}
                        checkedChildren="开"
                        unCheckedChildren="关"
                        onClick={enabled ? this.onConfirm : this.showSetting}
                    />
                </Col>
                <Col>配额不足提醒{enabled ? `(阈值：${threshold})` : '：未设定'}</Col>
                <IconButton icon="edit" onClick={this.showSetting}/>
                {showSetting &&
                <SetReminderDialog
                    threshold={threshold}
                    mobile={mobile}
                    onClose={this.closeSetting}
                    onConfirm={this.onConfirm}
                />}
            </Row>
        );
    }
}
