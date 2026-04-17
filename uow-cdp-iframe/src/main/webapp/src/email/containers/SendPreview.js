/**
 * Created by huangling on 11/9/2017.
 */

import {
  Col,
  Layout,
  Progress,
  Radio,
  Row,
  Spin,
  Typography,
  Button,
  Card,
  Statistic,
} from '@convertlab/c-design';
import { DateSelector, LineChart, urls } from '@convertlab/ui-common';
import moment from 'moment';
import React, { Component } from 'react';
import { connect } from 'react-redux';
import { NumberLink } from '../../sms/constants/columns';
import {
  formatReport,
  getChannel,
  getExportStatus,
  getLineSources,
  getReports,
  getSendRecord,
  getTemplate,
  startExport,
} from '../actions/email';
import { PreviewEmailContent } from './Preview';
import './SendPreview.less';
import BackTitleBar from '../../floweditorV2/components/BackTitleBar';
import { Form } from 'antd';
const { Paragraph, Text } = Typography;
const RadioGroup = Radio.Group;
const RadioButton = Radio.Button;

const EXPORT_STATUS = {
  INIT: 'init',
  PROCESS: 'processing',
  DONE: 'done',
  FAIL: 'fail',
};

class SendPreview extends Component {
  componentWillMount() {
    const { email, routeParams } = this.props;

    this.state = {
      btnType: routeParams.btnType || 'pv',
      dateRange: {},
      rangeType: 7,
      sources: { pv: [{}, {}], uv: [{}, {}] },
      email: email,
      exportStatus: EXPORT_STATUS.INIT,
      templateId: null,
    };
  }

  componentDidMount() {
    const { email, routeParams } = this.props;
    if (!email) {
      if (routeParams.sendId) {
        Promise.all([getReports([routeParams.sendId]), getSendRecord(routeParams.sendId)]).then(
          ([reports, record]) => {
            const report = formatReport({ id: routeParams.sendId }, reports);

            Promise.all([getTemplate(record.template), getChannel(record.emailChannel)]).then(
              ([template, channel]) => {
                const group = this.props.groups.find((g) => g.id === record.listId) || {};
                this.setState({
                  email: {
                    template,
                    batch: record.batch,
                    batchId: record.batchId,
                    sendDate: record.sendDate,
                    listId: record.listId,
                    groupName: group.name,
                    ...report,
                    domain: channel[0].domainName,
                  },
                });
              }
            );
          }
        );
      } else {
        this.goBack();
      }
    }
  }

  goBack = () => this.props.router.push('sendRecords');

  getLineData = (dateRange) => {
    const { email } = this.state;
    if (email) {
      const batch = email.batch;
      getLineSources(batch, dateRange, 'mail').then((result) => {
        this.setState({
          sources: result,
        });
      });
    }
  };

  onDateChange = (range, rangeType) => {
    // this function will be executed as soon as DateSelector rendered
    const { dateRange } = this.state;
    if (dateRange.startDate != range.startDate || dateRange.endDate != range.endDate) {
      this.setState({ dateRange: range, rangeType });
      this.getLineData(range);
    }
  };

  updateUrl = (dateRange, rangeType) => {
    const { startDate, endDate } = dateRange;
    const { sendId } = this.props.routeParams;
    const { email, btnType } = this.state;
    const sId = email ? email.id : sendId;
    let path = `sendPreview/sendId=${sId}/btnType=${btnType}/rangeType=${rangeType}`;
    if (rangeType == 'custom') {
      path += `startDate=${startDate}/endDate=${endDate}`;
    }
    if (location.href.indexOf(path) == -1) {
      this.props.router.push(path);
    }
  };

  btnTypeChange = (evt) => this.setState({ btnType: evt.target.value });

  pollingTask(id) {
    getExportStatus(id).then((data) => {
      if (data.status === 'finish') {
        const exportUrl = `/file/download/${data.attachmentId}`;
        this.setState({
          exportUrl,
          exportStatus: EXPORT_STATUS.DONE,
        });
        const linkDOM = document.createElement('a');
        linkDOM.setAttribute('href', exportUrl);
        linkDOM.setAttribute('target', '_blank');
        linkDOM.click();
        return;
      } else if (data.status === 'failed') {
        this.setState({ exportStatus: EXPORT_STATUS.FAIL });
        return;
      } else if (data.status === 'processing') {
        this.setState({ exportStatus: EXPORT_STATUS.PROCESS });
      }

      setTimeout(() => {
        this.pollingTask(id);
      }, 1000);
    });
  }

  download = () => {
    this.setState({ exportStatus: EXPORT_STATUS.PROCESS });
    const { email } = this.state;
    if (email) {
      const batch = email.batch;
      startExport(batch).then((id) => {
        this.pollingTask(id);
      });
    }
  };

  renderExport = () => {
    const { exportStatus, exportUrl } = this.state;
    switch (exportStatus) {
      case EXPORT_STATUS.INIT: {
        return (
          <Button icon="export" onClick={this.download} type="link">
            导出发送明细
          </Button>
        );
      }
      case EXPORT_STATUS.PROCESS: {
        return (
          <Button loading type="link">
            正在生成文件...
          </Button>
        );
      }
      case EXPORT_STATUS.DONE: {
        return (
          <Button icon="download" type="link" href={exportUrl}>
            下载文件
          </Button>
        );
      }
      case EXPORT_STATUS.FAIL: {
        return (
          <Button icon="export" danger type="link" onClick={this.download}>
            生成文件失败，点击重新生成
          </Button>
        );
      }
    }
  };

  render() {
    const { btnType, dateRange, sources, email, rangeType } = this.state;

    this.updateUrl(dateRange, rangeType);

    const {
      clicked,
      opened,
      batchId,
      unsubscribed,
      sentDate,
      listId,
      groupName,
      spam_report,
      domain,
      template = {},
    } = email || {};
    const { subject, aliasName, fromName, id } = template;
    const chartOptions = {
      showTotal: false,
      pageType: '邮件打开量和点击',
      btnType,
      dateRange,
      sources: sources[btnType],
      exportable: false,
    };

    return (
      <>
        <Layout.Header style={{ zIndex: 1 }}>
          <BackTitleBar onBack={this.goBack} actions={[this.renderExport()]}>
            查看发送详情
          </BackTitleBar>
        </Layout.Header>
        <Layout>
          <Layout.Sider className="frame-container" collapsible={false} width={480}>
            {id && <PreviewEmailContent {...template} />}
          </Layout.Sider>
          <Layout.Content>
            {email && (
              <Row type="flex" gutter={[20,20]}>
                <Col span={24}>
                  <Card>
                    <Form labelCol={{ span: 2 }} wrapperCol={{ span: 10 }} labelAlign="left">
                      <Form.Item label="主题">
                        {subject}
                      </Form.Item>
                      <Form.Item label="发件人">
                        {aliasName && fromName && domain && `${aliasName}<${fromName}@${domain}>`}
                      </Form.Item>
                      <Form.Item label="批次号">
                        {batchId}
                      </Form.Item>
                      <Form.Item label="发送至群组">
                        <a href={`${urls.customer_group}#/view/${listId}`} target="_blank">
                          {groupName || '未知'}
                        </a>
                      </Form.Item>
                      <Form.Item label="发送时间">
                        {moment(sentDate).format('YYYY-MM-DD HH:mm:ss')}
                      </Form.Item>
                    </Form>
                  </Card>
                </Col>
                <Col span={24}>
                  <Card>
                    <Col span={4} >
                      <Statistic
                        style={{ textAlign: 'center',marginTop:5 }}
                        title="发送数"
                        prefix={
                          <NumberLink
                            type="email_requested"
                            record={email}
                            category="event.email"
                          />
                        }
                        value=" "
                      />
                      <Statistic
                        style={{ textAlign: 'center' }}
                        title="送达数"
                        prefix={
                          <NumberLink
                            type="email_delivered"
                            record={email}
                            category="event.email"
                          />
                        }
                        value=" "
                      />
                    </Col>
                    {[
                      { percent: opened, text: '打开人数', type: 'email_opened' },
                      { percent: clicked, text: '点击人数', type: 'click_link_in_email' },
                      { percent: unsubscribed, text: '退订人数', type: 'email_unsubscribed' },
                      { percent: spam_report, text: '举报人数', type: 'email_spam' },
                    ].map(({ percent, text, type }, email) => (
                      <Col span={5}>
                        <Row type="flex" align="center" justify="center">
                          <Progress
                            type="circle"
                            percent={parseInt(percent)}
                            format={(percent) => {
                              if (isNaN(percent)) {
                                return '--';
                              } else {
                                return percent + '%';
                              }
                            }}
                            width={80}
                            strokeWidth={3} strokeColor="#60c6cf"
                          />
                        </Row>
                        <Row style={{ marginTop:10 }} type="flex" align="center" justify="center">
                          {text + ': '}
                          <NumberLink
                            type={type}
                            record={email}
                            nullValue="0"
                            category="event.email"
                          />
                        </Row>
                      </Col>
                    ))}
                  </Card>
                </Col>

                <Col span={24}>
                  <Card>
                    <Row type="flex" justify="space-between" align="middle">
                      <Col>
                        <DateSelector onDateChange={this.onDateChange} dateRange={dateRange} />
                      </Col>
                      <Col>
                        <RadioGroup value={btnType} onChange={this.btnTypeChange}>
                          <RadioButton value="pv">人次</RadioButton>
                          <RadioButton value="uv">人数</RadioButton>
                        </RadioGroup>
                      </Col>
                    </Row>
                    <LineChart {...chartOptions} />
                  </Card>
                </Col>
              </Row>
            )}
          </Layout.Content>
        </Layout>
      </>
    );
  }
}

const mapStateToProps = (state) => ({
  email: state.email.email,
  groups: state.groups,
});

const mapDispatchProps = (dispatch) => ({});

export default connect(mapStateToProps, mapDispatchProps)(SendPreview);
