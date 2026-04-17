import {
  Avatar,
  Button,
  Col,
  Form,
  Icon,
  Input,
  message,
  Popconfirm,
  Popover,
  Radio,
  Row,
  Tooltip,
} from '@convertlab/c-design';
import { urls, util } from '@convertlab/ui-common';
import React, { Component } from 'react';
import './CustomerBasicInfo.less';

const { isValidEmail, isValidMobile } = util.validation;

const RadioGroup = Radio.Group;

class SmallEditor extends Component {
  componentWillMount() {
    const { input, radio } = this.props;

    this.state = {
      line1Value: input.value,
      line2Value: radio.value,
      visible: false,
    };
  }

  onLine1Change = (e) => {
    const line1Value = e.target.value;
    const { isDisabled, radio } = this.props;

    if (isDisabled && isDisabled(line1Value)) {
      this.setState({ line2Value: radio.value });
    }

    this.setState({ line1Value });
  };

  onLine2Change = (e) => this.setState({ line2Value: e.target.value });

  onConfirm = () => {
    const { onConfirm } = this.props;
    const { line1Value, line2Value } = this.state;

    if (!onConfirm(line1Value, line2Value)) {
      this.onCancel();
    }
  };

  onCancel = () => this.setState({ visible: false });

  onVisibleChange = (visible) => {
    this.setState({ visible });
  };

  render() {
    const { line1Value, line2Value, visible } = this.state;
    const {
      input,
      radio,
      radioOptions,
      writable,
      isDisabled,
      inputDisabled,
      radioDisabled,
    } = this.props;

    if (!writable) {
      return null;
    }
    return (
      <Popover
        visible={visible}
        onVisibleChange={this.onVisibleChange}
        trigger="click"
        placement="bottom"
        content={
          <Form wrapperCol={{ span: 20 }} labelCol={{ span: 4 }} size="small">
            <Form.Item label={input.label}>
              <Input value={line1Value} onChange={this.onLine1Change} disabled={inputDisabled} />
            </Form.Item>
            <Form.Item label={radio.label} labelLineHeight="35px">
              <RadioGroup
                value={line2Value}
                onChange={this.onLine2Change}
                disabled={radioDisabled || (isDisabled ? isDisabled(line1Value) : false)}
              >
                {radioOptions.map((o) => (
                  <Radio value={o.value}>{o.label}</Radio>
                ))}
              </RadioGroup>
            </Form.Item>
            <Row type="flex" justify="end" gutter={8}>
              <Col>
                <Button size="small" onClick={this.onCancel}>
                  取消
                </Button>
              </Col>
              <Col>
                <Button size="small" type="primary" onClick={this.onConfirm}>
                  确认
                </Button>
              </Col>
            </Row>
          </Form>
        }
      >
        <Icon type="edit" />
      </Popover>
    );
  }
}

export default class CustomerBasicInfo extends Component {
  constructor(props) {
    super(props);

    this.nameWritable = true;
    this.genderWritable = true;
    this.emailWritable = true;
    this.mobileWritable = true;

    const { metas } = this.props;
    if (metas) {
      const checkKeys = {
        name: true,
        gender: true,
        email: true,
        mobile: true,
      };

      metas.map((meta) => {
        if (checkKeys[meta.name]) {
          this[`${meta.name}Writable`] = meta.frontendEditable;
        }
      });
    }
    this.state = {
      decryptValMap: {},
    };
  }

  onEditName = (name, gender) => {
    if (!name) {
      message.error('请输入姓名');
      return true;
    }

    this.props.updateCustomer({ name, gender });
  };

  onEditEmail = (email, emailVerified) => {
    if (!email) {
      message.error('请输入邮箱地址');
      return true;
    } else if (!isValidEmail(email)) {
      message.error('邮箱格式不合法');
      return true;
    }

    this.props.updateCustomer({ email, emailVerified: emailVerified == 1 });
  };

  onEditMobile = (mobile, mobileVerified) => {
    if (!mobile) {
      message.error('请输入手机号');
      return true;
    } else if (!isValidMobile(mobile)) {
      message.error('手机号格式不合法');
      return true;
    }

    this.props.updateCustomer({ mobile, mobileVerified: mobileVerified == 1 });
  };

  isDisabled = (verified, oldData, newData) => verified && oldData === newData;

  renderFollowedPub = () => {
    const { channelsArray = [] } = this.props;

    let followedPub;
    if (channelsArray.length === 1) {
      followedPub = channelsArray[0].name;
    } else if (channelsArray.length === 0) {
      followedPub = '未关注任何公众号';
    } else {
      const channels = channelsArray.slice(0, 5).map((channel) => {
        const img =
          channel.img || 'http://cdn.convertwork.cn/image/16691c7087a04314827b5deea0f589af';
        return (
          <div className="channels-logo">
            <Tooltip placement="top" title={channel.name}>
              <img src={img} />
            </Tooltip>
          </div>
        );
      });

      if (channelsArray.length > 5) {
        channels.push(
          <Popover
            placement="bottomRight"
            content={
              <div className="customer-info">
                {channelsArray.slice(5).map((channel) => {
                  const img =
                    channel.img ||
                    'http://cdn.convertwork.cn/image/16691c7087a04314827b5deea0f589af';
                  return (
                    <div className="channels-logo">
                      <Tooltip placement="top" title={channel.name}>
                        <img src={img} />
                      </Tooltip>
                    </div>
                  );
                })}
              </div>
            }
            trigger="click"
          >
            <Tooltip placement="right" title="更多">
              <div className="channels-logo-empty">
                <Icon type="ellipsis" />
              </div>
            </Tooltip>
          </Popover>
        );
      }

      followedPub = [<div>关注的公众号</div>, <div>{channels}</div>];
    }

    return followedPub;
  };

  getDecryptValue = (type, value) => {
    if (this.props.decrypt) {
      this.props.decrypt(value).then((data) => {
        if (!data || data.error) {
          message.warn('解密失败');
          this.setState({ decryptValMap: { ...this.state.decryptValMap, [type]: '' } });
        } else {
          this.setState({
            decryptValMap: { ...this.state.decryptValMap, [type]: data.decryptValue },
          });
        }
      });
    }
  };

  render() {
    const { memberId, customer, writable, decryptAttrMap, canShowMember, deletable, onDelete } = this.props;
    const {
      img,
      name,
      displayName,
      email = '',
      emailVerified,
      mobile = '',
      mobileVerified,
    } = customer;
    const { decryptValMap } = this.state;

    const displayMobile = decryptValMap.mobile || mobile;
    const displayEmail = decryptValMap.email || email;

    return (
      <Row
        className="customer-basic-info"
        data-step="1"
        data-intro="客户的姓名、头像以及联系方式"
        data-position="right"
      >
        <div className="customer-basic-info-extra">
          {!!memberId && canShowMember && (
            <Button
              type="link"
              icon="swap"
              tooltip="切换至会员视图"
              onClick={() => window.open(`${urls.membership}#/detail?id=${memberId}`, '_blank')}
            />
          )}
          {deletable && !customer.isMember && !memberId && (
            <Popconfirm title="确认删除该客户吗？" onConfirm={onDelete}>
              <Button danger icon="delete" type="link" tooltip="删除" />
            </Popconfirm>
          )}
        </div>
        <Row type="flex" justify="center">
          <Avatar
            src={img}
            size="xLarge"
            className="cl-avatar-border"
          />
          {!!memberId && <Icon type="cl:huangguan" />}
        </Row>
        <p className="editable" style={{ fontSize: 16 }}>
          <div>
            <span title={decryptValMap.name ? decryptValMap.name : name || displayName}>
              {decryptValMap.name ? decryptValMap.name : name || displayName || '暂无'}
            </span>
            {customer.gender === 1 && (
              <Icon type='man' />
            )}
            {customer.gender === 2 && (
              <Icon type='woman' />
            )}
          </div>
          <div>
            {decryptAttrMap?.name && !decryptValMap.name && name && (
              <Icon
                type="cl:mima"
                className="editor"
                onClick={() => this.getDecryptValue('name', name)}
              />
            )}
            <SmallEditor
              input={{ label: '姓名', value: name }}
              radio={{ label: '性别', value: customer.gender }}
              radioOptions={[
                { label: '男', value: 1 },
                { label: '女', value: 2 },
              ]}
              inputDisabled={!this.nameWritable}
              radioDisabled={!this.genderWritable}
              onConfirm={this.onEditName}
              writable={writable && (this.nameWritable || this.genderWritable)}
            />
          </div>
        </p>
        <p className="cl-subtitle editable">
          <div style={{ width: 280 }} className="text-overflow-ellipsis">
            <Icon type="mail" />
            <span title={displayEmail}>{displayEmail || '暂无邮件信息'}</span>
            {emailVerified && (
              <Icon type="check-circle" className="active" />
            )}
          </div>
          <div>
            {decryptAttrMap?.email && !decryptValMap.email && email && (
              <Icon
                type="cl:mima"
                className="editor"
                onClick={() => this.getDecryptValue('email', email)}
              />
            )}
            <SmallEditor
              input={{ label: '邮箱', value: displayEmail }}
              radio={{ label: '已验证', value: emailVerified ? 1 : 0 }}
              radioOptions={[
                { label: '是', value: 1 },
                { label: '否', value: 0 },
              ]}
              onConfirm={this.onEditEmail}
              isDisabled={this.isDisabled.bind(this, emailVerified, email)}
              writable={writable && this.emailWritable}
            />
          </div>
        </p>
        <p className="cl-subtitle editable">
          <div>
            <Icon type="mobile" />
            <span title={displayMobile}>{displayMobile || '暂无电话信息'}</span>
            {mobileVerified && (
              <Icon type="check-circle" className="active" />
            )}
          </div>
          <div style={{ marginLeft: 8 }}>
            {decryptAttrMap?.mobile && !decryptValMap.mobile && mobile && (
              <Icon
                type="cl:mima"
                className="editor"
                onClick={() => this.getDecryptValue('mobile', mobile)}
              />
            )}
            <SmallEditor
              input={{ label: '手机号', value: displayMobile }}
              radio={{ label: '已验证', value: mobileVerified ? 1 : 0, disabled: mobileVerified }}
              radioOptions={[
                { label: '是', value: 1 },
                { label: '否', value: 0 },
              ]}
              onConfirm={this.onEditMobile}
              isDisabled={this.isDisabled.bind(this, mobileVerified, mobile)}
              writable={writable && this.mobileWritable}
            />
          </div>
        </p>
        <p className="cl-subtitle">
          <Icon type="wechat" />
          <span>{this.renderFollowedPub()}</span>
        </p>
      </Row>
    );
  }
}
