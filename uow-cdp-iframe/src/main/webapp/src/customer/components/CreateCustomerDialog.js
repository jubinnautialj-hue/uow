/**
 * Created by huangling on 12/7/2017.
 */
import { Col, Form, Input, message, Radio, Row } from '@convertlab/c-design';
import { Modal } from '@convertlab/uilib';
import React, { Component } from 'react';

const RadioGroup = Radio.Group;
var { isValidEmail, isValidMobile } = require('@convertlab/ui-common').util.validation;
export default class CreateCustomerDialog extends Component {
  componentWillMount() {
    const {
      name = '',
      mobile = '',
      email = '',
      emailVerified = false,
      mobileVerified = false,
      gender = '0',
    } = this.props;
    this.state = {
      name,
      mobile,
      email,
      emailVerified,
      mobileVerified,
      gender,
    };
  }

  onUpdateName = (e) => this.setState({ name: e.target.value });
  onUpdateEmail = (e) => {
    const email = e.target.value;
    if (this.state.email == this.props.email) {
      // if email changed, need re-verify
      this.setState({ emailVerified: false });
    } else if (email == this.props.email && this.props.emailVerified) {
      // if email set back, and already verified, verified status can not change
      this.setState({ emailVerified: true });
    }
    this.setState({ email });
  };

  onUpdateMobile = (e) => {
    const mobile = e.target.value;
    if (this.state.mobile == this.props.mobile) {
      // if mobile changed, need re-verify
      this.setState({ mobileVerified: false });
    } else if (mobile == this.props.mobile && this.props.mobileVerified) {
      // if mobile set back, and already verified, verified status can not change
      this.setState({ mobileVerified: true });
    }
    this.setState({ mobile });
  };

  onChangeEmailValidated = (e) => this.setState({ emailVerified: e.target.value });
  onChangeMobileValidated = (e) => this.setState({ mobileVerified: e.target.value });
  onChangeGender = (e) => this.setState({ gender: e.target.value });

  onSave = () => {
    const { name, mobile, email, emailVerified, mobileVerified, gender } = this.state;
    if (!name && !mobile && !email) {
      message.error('请输入手机号');
      return true;
    }

    if (email && !isValidEmail(email)) {
      message.error('邮件格式不合法');
      return true;
    }

    if (mobile && !isValidMobile(mobile)) {
      message.error('手机号格式不合法');
      return true;
    }

    const customer = {
      createMethod: 'Manual',
      name,
      mobile,
      email,
      emailVerified: email ? emailVerified : false,
      mobileVerified: mobile ? mobileVerified : false,
      gender,
    };
    this.props.onOk(customer);
  };

  isModified = () => {
    const checkProps = ['name', 'email', 'mobile', 'emailVerified', 'mobileVerified', 'gender'];
    return checkProps.find((key) => {
      const current = this.state[key] || '';
      const origin = this.props[key] || '';
      return current != origin;
    });
  };

  render() {
    const { name, mobile, email, emailVerified, mobileVerified, gender } = this.state;
    const {
      onClose,
      modalType,
      mobile: originMobile,
      email: originEmail,
      emailVerified: eVerified,
      mobileVerified: mVerified,
      useIn,
      fieldName,
      fidldValue,
    } = this.props;
    return (
      <Modal
        onOk={this.onSave}
        onCancel={onClose}
        okText="确定"
        okDisabled={!this.isModified()}
        cancelText="取消"
        modalType={modalType}
        title="创建新客户"
        width={680}
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 18 }}>
          <Form.Item label="姓名">
            <Input value={name} onChange={this.onUpdateName} />
          </Form.Item>
          <Form.Item label="性别">
            <RadioGroup value={gender} onChange={this.onChangeGender}>
              <Radio value={1}>男</Radio>
              <Radio value={2}>女</Radio>
            </RadioGroup>
          </Form.Item>
          <Form.Item
            label="手机"
            help={
              <RadioGroup
                value={mobile ? mobileVerified : false}
                onChange={this.onChangeMobileValidated}
                disabled={mVerified && mobile == originMobile}
              >
                <Radio value={true} disabled={!mobile}>
                  已验证
                </Radio>
                <Radio value={false}>未验证</Radio>
              </RadioGroup>
            }
          >
            <Input value={mobile} onChange={this.onUpdateMobile} />
          </Form.Item>
          <Form.Item
            label="邮箱"
            help={
              <RadioGroup
                value={email ? emailVerified : false}
                onChange={this.onChangeEmailValidated}
                disabled={eVerified && email == originEmail}
              >
                <Radio value={true} disabled={!email}>
                  已验证
                </Radio>
                <Radio value={false}>未验证</Radio>
              </RadioGroup>
            }
          >
            <Input type="email" value={email} onChange={this.onUpdateEmail} />
          </Form.Item>
          {useIn === 'udoRef' && (
            <Form.Item label={fieldName || ' '}>
              <Input value={fidldValue} disabled/>
            </Form.Item>
          )}
        </Form>
      </Modal>
    );
  }
}
