/**
 * Created by huangling on 20/7/2017.
 */

import {
  Alert,
  Button,
  Card,
  Col,
  Form,
  Input,
  Layout,
  message,
  Popconfirm,
  Row,
  Table,
  Typography,
} from '@convertlab/c-design';
import { urls, util } from '@convertlab/ui-common';
import React, { Component } from 'react';
import { connect } from 'react-redux';
import { addDomain, channelVerify, getDomainInfo, updateDomain } from '../actions/email';
import { settingColumns } from '../constants/columns';
import { SET_APPLIED } from '../constants/index';

const { isValidEmail, isValidMobile } = util.validation;
const { redirect403 } = util;
const { Text } = Typography;

class Settings extends Component {
  componentWillMount() {
    this.state = {
      rows: [],
      domain: '',
      status: '',
      error: '',
      id: '',
      mobileSettingVisible: false,
      mobile: '',
    };
  }

  componentDidMount() {
    this.loadData();
  }

  loadData = () => {
    this.setState({ loading: true });
    getDomainInfo()
      .then((data) => {
        if (data.error) {
          this.setState({ error: data.error });
        } else {
          this.updateTableRows(data);
        }
      })
      .always(() => this.setState({ loading: false }));
  };

  updateTableRows = (data) => {
    const applied = data.status !== 'none';
    this.props.setApplied(applied);

    if (applied) {
      data.dkim.item = 'DKIM';
      data.spf.item = 'SPF';
      data.mx.item = 'MX';
      const rows = [data.dkim, data.spf, data.mx];
      this.initDoamin = data.domain;
      this.setState({ rows, domain: data.domain, status: data.status, id: data.id });
    }

    this.setState({ loading: false, editing: !applied });
  };

  onInputChange = (e) => this.setState({ domain: e.target.value });

  onAdd = () => {
    const { domain } = this.state;
    const mail = 'test@' + domain;
    if (!isValidEmail(mail)) {
      message.error('域名不合法');
      return;
    } else {
      this.setState({ loading: true });
      addDomain(domain)
        .then((data) => {
          if (data.error) {
            message.error(data.error);
          } else {
            this.updateTableRows(data);
          }
        })
        .always(() => this.setState({ loading: false }));
    }
  };

  onUpdateDomain = () => {
    const { id, domain } = this.state;
    const mail = 'test@' + domain;
    if (!isValidEmail(mail)) {
      message.error('域名不合法');
      return;
    } else {
      this.setState({ loading: true });
      updateDomain(id, domain)
        .then((data) => {
          if (data.error) {
            message.error(data.error);
          } else {
            this.updateTableRows(data);
            this.initDoamin = domain;
          }
        })
        .always(() => this.setState({ loading: false }));
    }
  };

  onUpdateMobile = (e) => this.setState({ mobile: e.target.value, mobileSettingVisible: false });
  submitVerify = () => {
    const { mobile, id } = this.state;
    if (isValidMobile(mobile)) {
      this.setState({ mobileSettingVisible: undefined, status: 'verifying' });
      channelVerify(id, mobile);
    } else {
      message.error('手机格式不合法');
      this.setState({ mobileSettingVisible: true }, () =>
        this.setState({ mobileSettingVisible: false })
      );
    }
  };

  getRightButtons = () => {
    const { mobile, mobileSettingVisible, status } = this.state;
    const verifyProps = {
      placement: 'bottom',
      trigger: 'click',
      onConfirm: this.submitVerify,
    };
    if (mobileSettingVisible) {
      verifyProps.visible = true;
    }

    const buttons = [
      {
        text: '如何配置',
        onClick: () => window.open(`${urls.help}?helpPath=/hc/kb/article/226897`, '_blank'),
        icon: 'question-circle',
        className: 'cl-help',
      },
      {
        text: '导出配置信息',
        onClick: () => window.open('/email/channels/getdomainconfig', '_blank'),
        icon: 'export',
      },
    ];

    const verifyDisabled = status !== 'pending' && status !== 'verifyFailed';

    buttons.push(
      verifyDisabled ? (
        {
          text: '提交验证',
          icon: 'cl:shenpi',
          disabled: verifyDisabled,
        }
      ) : (
        <Popconfirm
          title={
            <Form>
              验证结果将在1-3天内以短信的方式通知到下方填写到联系人
              <Form.Item label="联系人手机">
                <Input value={mobile} onChange={this.onUpdateMobile} />
              </Form.Item>
            </Form>
          }
          {...verifyProps}
        >
          <Button icon="cl:shenpi" type="link">
            提交验证
          </Button>
        </Popconfirm>
      )
    );

    return buttons;
  };

  enableEdit = () => this.setState({ editing: true });
  disabledEdit = () => {
    this.setState({ editing: false, domain: this.initDoamin });
  };

  renderEditDomain = () => {
    const { domain, status, editing, loading } = this.state;
    const { applied } = this.props;

    if (editing) {
      return (
        <Row gutter={8} type="flex" align="middle">
          <Col>
            域名：
            <Input
              value={domain}
              onChange={this.onInputChange}
              style={{ width: 300 }}
              placeholder="设置发信域名， 如：convertlab.com"
            />
          </Col>
          {applied && (
            <Col>
              <Button
                type="link"
                disabled={loading || domain == this.initDoamin}
                onClick={this.onUpdateDomain}
              >
                确认
              </Button>
            </Col>
          )}
          {applied && (
            <Col>
              <Button disabled={loading} type="link" onClick={this.disabledEdit} danger>
                取消
              </Button>
            </Col>
          )}
          {!applied && (
            <Col>
              <Button onClick={this.onAdd} disabled={loading} type="primary">
                添加域名
              </Button>
            </Col>
          )}
        </Row>
      );
    } else {
      return (
        <Row gutter={8} type="flex" align="middle">
          <Col>{domain}</Col>
          <Button
            type="link"
            icon="edit"
            disabled={loading || status == 'active' || status == 'verifying'}
            onClick={this.enableEdit}
          >
            {domain ? '修改' : '设置域名'}
          </Button>
        </Row>
      );
    }
  };

  render() {
    const { rows, loading, error } = this.state;
    const { rights } = this.props;

    if (!rights.configurable) {
      redirect403();
      return null;
    }

    return (
      <Layout.Content>
        {error && <Alert message={error} type="error" showIcon style={{ marginBottom: 20 }} />}
        <Card>
          {this.renderEditDomain()}
          <Row style={{ color: '#6583bc' }}>
            域名可由英文字母、数字、-（中横线）构成，不能使用空格及特殊字符（如!、$、&、？、_等）,
            不能含有中文
          </Row>
          <Row style={{ color: '#6583bc' }}>
            由于企业有效域名等特殊性，不建议您创建企业邮箱域名作为发信域名，可以创建与企业有效域名不同的子域
          </Row>
        </Card>
        <Table
          loading={loading}
          tableActions={this.getRightButtons()}
          columns={settingColumns}
          dataSource={rows}
          pagination={false}
          title={() => {
            return (
              <>
                <p style={{ fontWeight: 400, fontSize: 12 }}>
                  <Text type="secondary">只有SPF、DKIM、MX三项全部验证通过才能使用该发信域名</Text>
                </p>
                <p style={{ fontWeight: 400, fontSize: 12 }}>
                  <Text type="secondary">
                    域名DNS配置和验证不会即时生效，可能需要几十分钟或几小时
                  </Text>
                </p>
              </>
            );
          }}
        />
      </Layout.Content>
    );
  }
}

const mapStateToProps = (state) => ({
  applied: state.email.applied,
});

const mapDispatchProps = (dispatch) => ({
  setApplied: (applied) => dispatch({ type: SET_APPLIED, applied }),
});

export default connect(mapStateToProps, mapDispatchProps)(Settings);
