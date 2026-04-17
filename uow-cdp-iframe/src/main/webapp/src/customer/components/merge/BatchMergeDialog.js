/**
 * Created by huangling on 8/11/2018.
 */

import { Alert, Checkbox, Progress, Row, Icon, Form } from '@convertlab/c-design';
import { service, urls, util } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import React, { Component } from 'react';
const getFakeProcess = util.fakeProcess;
const CustomerService = service.user.customer;

export default class BatchMergeDialog extends Component {
  componentWillMount() {
    const { id, processing } = this.props;

    this.state = {
      noticeAgreed: false,
      percent: 5,
      id: id,
      cancelText: processing ? '关闭' : '取消',
      processing,
    };
  }

  componentDidMount() {
    const { processing } = this.props;
    if (processing) {
      this.queryStatus();
    }
  }

  componentWillUnmount() {
    if (this.fakeProcess) {
      this.fakeProcess.stop();
    }
  }

  noticeAgreedChanged = (e) => {
    this.setState({
      noticeAgreed: e.target.checked,
    });
  };

  startMerge = () => {
    CustomerService.merge.autoMergeGroup(this.props.id).then((result) => {
      if (result) {
        this.setState({ id: result.id, cancelText: '返回', processing: true });
        this.queryStatus(result.id);
      }
    });
    return true;
  };

  queryStatus = (id = this.state.id) => {
    if (!this.fakeProcess) {
      this.fakeProcess = getFakeProcess();
    }
    this.fakeProcess.start({
      getStatus: () => CustomerService.merge.getCategory(id),
      isFinished: (task, percent) => {
        if (task.leftGroupCount === 0) {
          this.setState({
            percent: 100,
          });
          return true;
        } else {
          let displayPercent = Math.floor(task.leftCustomerCount / task.customerCount) || 0;
          displayPercent += (percent * (100 - displayPercent)) / 100;
          this.setState({
            percent: Math.floor(displayPercent),
          });
        }
      },
    });
  };

  onCancel = () => {
    this.props.onClose(this.state.processing);
  };

  render() {
    const { leftGroupCount = 0, leftCustomerCount = 0 } = this.props;
    const { noticeAgreed, processing, percent, cancelText } = this.state;

    return (
      <Modal
        title="批量合并"
        onCancel={this.onCancel}
        onOk={processing ? undefined : this.startMerge}
        okDisabled={!noticeAgreed}
        cancelText={cancelText}
        okText="一键合并"
      >
        {processing ? (
          <Row
            type="flex"
            justify="center"
            className="cl-progress-circle"
            style={{ width: '100%' }}
          >
            <Progress percent={percent} type="circle" format={(percent) => `${percent}%`} />
            <div className={`cl-progress-status ${percent == 100 ? 'success' : ''}`}>
              {percent < 100 ? (
                '正在合并客户...'
              ) : (
                <span>
                  <Icon type="check-circle" theme="filled" />
                  <span>合并完毕</span>
                </span>
              )}
            </div>
            {percent < 100 && <div>关闭当前窗口不会影响后台客户数据合并</div>}
          </Row>
        ) : (
          <Form wrapperCol={{ span: 20 }} labelCol={{ span: 4 }}>
            <Form.Item wrapperCol={{ span: 24 }} labelCol={{ span: 0 }}>
              <Alert
                showIcon
                message={
                  <div>
                    批量合并将直接按照系统默认的规则进行合并，可能会对分析统计和已进入自动流程的客户造成一定影响，建议谨慎操作。点击
                    <a
                      className="cl-help"
                      href={`${urls.help}?helpPath=/hc/kb/article/1135295`}
                      target="_blank"
                    >
                      查看详细说明
                    </a>
                  </div>
                }
                type="warning"
              />
            </Form.Item>
            <Form.Item label="分组数">{leftGroupCount}</Form.Item>
            <Form.Item label="客户数">{leftCustomerCount}</Form.Item>
            <Form.Item label=" ">
              <Checkbox noticeAgreed={noticeAgreed} onChange={this.noticeAgreedChanged}>
                我已了解并愿意承担批量合并可能带来的相关风险
              </Checkbox>
            </Form.Item>
          </Form>
        )}
      </Modal>
    );
  }
}
