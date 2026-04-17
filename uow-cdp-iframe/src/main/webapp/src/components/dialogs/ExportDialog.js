/**
 * Created by huangling on 05/04/2017.
 */
import React, { Component } from 'react';
var ListService = require('@convertlab/ui-common').service.meta.list;
var MetaService = require('@convertlab/ui-common').service.meta.meta;
var LoyaltyService = require('@convertlab/ui-common').service.app.loyalty;
var URL = require('@convertlab/ui-common').urls;
import { Modal } from '@convertlab/uilib';
import {
  Progress,
  message,
  Input,
  Radio,
  Checkbox,
  Alert,
  Select,
  Spin,
  Row,
  Col,
  Tooltip,
} from 'antd';
const RadioGroup = Radio.Group;
const { identity } = MetaService;
import { Form, Icon } from '@convertlab/c-design';
const interval = {
  unit: 200,
  level: 1,
  round: 0,
};
const dict = ['mobile', 'email'];
const formatFields = (fields) =>
  fields
    .filter((p) => p.exportable)
    .map((x) => {
      let prefix = '';
      if (x.category === 'customer_stat') {
        prefix = 'stat.';
      } else if (x.isAttr) {
        prefix = 'attr.';
      }

      return { id: prefix + x.name, label: x.label };
    });

export default class ExportDialog extends Component {
  componentWillMount() {
    this.state = {
      prop: {},
      step: 1,
      result: {},
      selectedIdentity: [],
      identityList: [],
      selectedCustomerProps: [],
      selectedMembershipProps: [],
      customerPropsList: [],
      membershipPropsList: [],
      ConfirmTip: true,
      account: '',
      pollingPercent: 0,
      exportReason: '',
      exportType: '1',
      exportTag: false,
      exportContentTag: false,
      exportContentTagRate: false,
      exportCustomerIdentity: false,
      taskType: 'export_customer',
      md5Encode: false,
      loading: false,
    };

    if (this.props.fields) {
      this.state.customerPropsList = formatFields(this.props.fields);
    }
  }

  componentDidMount() {
    this.getIdentity();
    if (this.props.rights('feature.loyalty')) {
      this.loadProperties();
    }
  }

  loadProperties = () =>
    LoyaltyService.props.getProperty().then(({ rows, error }) => {
      if (error) {
        message.error('获取会员属性列表失败' || error.message);
      } else {
        if (!rows || !rows.length) {
          rows = [];
        }
        rows = rows.filter((row) => row && (row.used || row.isSystemMeta));
        const rowsOd = rows.filter((v) => v.order != null).sort((a, b) => a.order - b.order);
        const rowsOt = rows.filter((v) => v.order == null);
        this.setState({
          membershipPropsList: [...rowsOd, ...rowsOt].filter(t => t.exportable),
        });
      }
    });

  getIdentity = () => {
    this.setState({ loading: true });
    const priorityEnable = true;
    const getIdentity = priorityEnable ? identity.getIdentity : identity.get;
    getIdentity().then((res) => {
      const { rows } = res;
      const identityList = priorityEnable ? res : rows;
      this.setState({
        identityList: identityList
          .filter((item) => item.name)
          .map((item) => ({
            id: item.name,
            label: item.label,
          })),
        loading: false,
      });
    });
  };

  pollingTask(id) {
    ListService.getBatchTask(id).then((data) => {
      if (data.status === 'finished') {
        this.setState({ step: 3, result: data, pollingPercent: 100 });
      } else if (data.status === 'failed') {
        this.setState({ step: 3, result: { error: data.failReason || '导出失败' } });
        return;
      } else if (data.status === 'processing') {
        const truePercent = ((data.successCount + data.failedCount) / data.allCount).toFixed(2);
        if (truePercent == 1) {
          this.setState({ pollingPercent: 99 });
          clearTimeout(this.refreshPercentTimeout);
        } else if (truePercent * 100 > this.state.pollingPercent) {
          this.setState({ pollingPercent: truePercent * 100 });
        } else if (this.state.pollingPercent >= 90) {
          this.setState({ pollingPercent: truePercent * 10 + 90 });
        }
      }

      clearTimeout(this.task);
      this.task = setTimeout(() => {
        this.pollingTask(id);
      }, 5000);
    });
  }

  showPollingPercent() {
    const pollingPercent = this.state.pollingPercent;
    if (pollingPercent >= 90) {
      clearTimeout(this.refreshPercentTimeout);
      return;
    }

    if (interval.round == 20) {
      interval.unit *= 2;
      interval.round = 0;
    } else {
      interval.round++;
    }

    clearTimeout(this.refreshPercentTimeout);
    this.refreshPercentTimeout = setTimeout(() => {
      this.setState({ pollingPercent: pollingPercent < 90 ? pollingPercent + 2 : pollingPercent });
      this.showPollingPercent();
    }, interval.unit);
  }

  confirm = () => this.setState({ ConfirmTip: !this.state.ConfirmTip });

  createTask = () => {
    const { id, criteria, customerIds, origin } = this.props;
    const {
      step,
      exportTag,
      exportContentTag,
      exportContentTagRate,
      exportCustomerIdentity,
      selectedIdentity,
      selectedCustomerProps,
      selectedMembershipProps,
      exportReason,
      exportType,
      md5Encode,
      taskType,
    } = this.state;

    if (step == 3) {
      return;
    }

    const data = { taskSource: origin };
    if (criteria) {
      data.criteria = criteria;
    } else if (customerIds) {
      data.customerIds = customerIds.join(',');
    } else {
      data.listId = id;
    }

    if (!exportReason) {
      message.warning('请输入导出理由');
      return true;
    }

    if (taskType === 'export_customer') {
      if (selectedCustomerProps.length === 0) {
        message.warning(`请选择客户属性`);
        return true;
      } else if (exportCustomerIdentity && selectedIdentity.length === 0) {
        message.warning(`请选择客户身份`);
        return true;
      }

      const hasKey = selectedCustomerProps.find((item) => dict.includes(item));
      if (hasKey)
        data.needEncryption = this.props.rights('customerOperation.exportcleartext')
          ? md5Encode
          : true;

      if (exportTag) selectedCustomerProps.push('tags');
      if (exportContentTag) selectedCustomerProps.push('contentTags');
      if (exportContentTagRate) selectedCustomerProps.push('contentTagRate');
      if (exportCustomerIdentity) selectedCustomerProps.push('customerIdentities');

      data.taskDef = {
        selectColumns: selectedCustomerProps.join(','),
      };
      if (exportCustomerIdentity) {
        data.taskDef.customerIdentities = selectedIdentity.join(',');
      }
    } else if (taskType === 'export_customer_identity') {
      if (selectedIdentity.length === 0) {
        message.warning(`请选择客户身份`);
        return true;
      }
      data.taskDef = {
        selectColumns: selectedIdentity.join(','),
      };
    } else {
      data.taskDef = {
        selectColumns: selectedMembershipProps.join(','),
        meta: selectedMembershipProps.map(
          prop => this.state.membershipPropsList.find(p => p.name == prop)
        ).map(prop => ({
          name: prop.name,
          label: prop.label,
          type: prop.type,
          innerType: prop.innerType,
          isAttr: prop.isAttr,
          attr: prop.attr
        }))
      };
    }

    data.taskType = taskType;
    data.remark = exportReason;

    // if (type == 1) {
    data.exportFileType = exportType;
    ListService.createBatchTask(data).then((json) => {
      const content = (
        <span>
          正在生成文件，<a href={URL.dataCustomerExport}>点击此处</a>前往文件下载
        </span>
      );
      message.warning(content, 5);
      this.props.onClose();
    });
    // } else {
    //     if (step == 1) {
    //         data.exportFileType = exportType;
    //         ListService.createBatchTask(data).then(json => {
    //             this.setState({step: 2});
    //             this.showPollingPercent();
    //             this.pollingTask(json.id);
    //         });
    //         return true;
    //     }
    // }
  };

  onCustomerPropsSelect = (values) => this.setState({ selectedCustomerProps: values });

  onMembershipPropsSelect = (values) => this.setState({ selectedMembershipProps: values });

  onIdentitiesSelect = (values) => this.setState({ selectedIdentity: values });

  onUpdateReason = (e) => this.setState({ exportReason: e.target.value });

  onChange = (e) => this.setState({ exportType: e.target.value });

  onSelectAllIdentity = (e) => {
    const checked = e.target.checked;
    if (checked) {
      this.setState({ selectedIdentity: this.state.identityList.map((f) => f.id) });
    } else {
      this.setState({ selectedIdentity: [] });
    }
  };

  onSelectAllCustomerProps = (e) => {
    const checked = e.target.checked;
    if (checked) {
      this.setState({ selectedCustomerProps: this.state.customerPropsList.map((f) => f.id) });
    } else {
      this.setState({ selectedCustomerProps: [] });
    }
  };

  onSelectAllMembershipProps = (e) => {
    const checked = e.target.checked;
    if (checked) {
      this.setState({ selectedMembershipProps: this.state.membershipPropsList.map((f) => f.name) });
    } else {
      this.setState({ selectedMembershipProps: [] });
    }
  };

  enableEncode = (e) => this.setState({ md5Encode: e.target.checked });

  selectExportTag = (e) => this.setState({ exportTag: e.target.checked });

  selectExportContentTag = (e) => this.setState({ exportContentTag: e.target.checked });

  selectExportContentTagFrequency = (e) =>
    this.setState({ exportContentTagRate: e.target.checked });

  onChangTaskType = (e) => this.setState({ taskType: e.target.value });

  render() {
    const { type, pubAccounts = [], total, onClose } = this.props;
    const {
      step,
      account,
      result,
      pollingPercent,
      selectedCustomerProps,
      selectedMembershipProps,
      customerPropsList,
      membershipPropsList,
      selectedIdentity,
      identityList,
      exportReason,
      exportTag,
      exportContentTag,
      exportContentTagRate,
      exportCustomerIdentity,
      exportType,
      md5Encode,
      taskType,
      loading,
    } = this.state;
    const hasKey = selectedCustomerProps.find((item) => dict.includes(item));
    let content,
      title,
      okDisabled = false,
      cancelDisabled = false;

    switch (step) {
      case 1:
        title = '导出客户';
        if (type === 1) {
          const selectAllCustomerProps =
            selectedCustomerProps.length === customerPropsList.length &&
            customerPropsList.length > 0;
          const selectAllMembershipProps =
            selectedMembershipProps.length === membershipPropsList.length &&
            membershipPropsList.length > 0;
          const selectAllIdentity =
            selectedIdentity.length === identityList.length && identityList.length > 0;

          content = (
            <Form labelCol={{ span: 6 }} wrapperCol={{ span: 18 }}>
              {total > 1000000 && (
                <Alert
                  message="抱歉，一次至多导出100万客户，超过部分请分多次导入"
                  type="error"
                  showIcon
                />
              )}
              <Form.Item label="客户人数">{total}</Form.Item>
              <Form.Item label="数据类型">
                <RadioGroup
                  onChange={this.onChangTaskType}
                  value={taskType}
                  className={'cl-radio-group-vertical'}
                >
                  <Radio value="export_customer">导出属性、标签和身份</Radio>
                  <Radio value="export_customer_identity">仅导出客户身份</Radio>
                  {this.props.rights('feature.loyalty') && <Radio value="export_membership">导出会员属性</Radio>}
                </RadioGroup>
              </Form.Item>
              <Form.Item label="导出理由">
                <Input value={exportReason} onChange={this.onUpdateReason} />
              </Form.Item>
              {taskType === 'export_customer' && (
                <Form.Item label="客户属性" className={'cl-form-item-first-line-input export-customer-props'}>
                  <Row type={'flex'} justify={'space-between'}>
                    <Col span={20}>
                      <Select
                        style={{ maxHeight: 400, overflow: 'auto' }}
                        mode="multiple"
                        value={selectedCustomerProps}
                        optionFilterProp="children"
                        showSearch
                        onChange={this.onCustomerPropsSelect}
                        className={'-line'}
                      >
                        {customerPropsList.map((l) => (
                          <Select.Option value={l.id}>{l.label}</Select.Option>
                        ))}
                      </Select>
                    </Col>
                    <Col>
                      <Checkbox
                        checked={selectAllCustomerProps}
                        onChange={this.onSelectAllCustomerProps}
                      >
                        全选
                      </Checkbox>
                    </Col>
                  </Row>
                </Form.Item>
              )}

              {taskType === 'export_membership' && (
                <Form.Item label="会员属性" className={'cl-form-item-first-line-input export-customer-props'}>
                  <Row type={'flex'} justify={'space-between'}>
                    <Col span={20}>
                      <Select
                        style={{ maxHeight: 400, overflow: 'auto' }}
                        mode="multiple"
                        value={selectedMembershipProps}
                        optionFilterProp="children"
                        showSearch
                        onChange={this.onMembershipPropsSelect}
                        className={'-line'}
                      >
                        {membershipPropsList.map((l) => (
                          <Select.Option value={l.name}>{l.label}</Select.Option>
                        ))}
                      </Select>
                    </Col>
                    <Col>
                      <Checkbox
                        checked={selectAllMembershipProps}
                        onChange={this.onSelectAllMembershipProps}
                      >
                        全选
                      </Checkbox>
                    </Col>
                  </Row>
                </Form.Item>
              )}

              {taskType === 'export_customer' && hasKey && (
              <Form.Item label=" " className={'cl-form-item-first-line-input'}>
                <Checkbox
                  checked={
                    this.props.rights('customerOperation.exportcleartext') ? md5Encode : true
                  }
                  disabled={!this.props.rights('customerOperation.exportcleartext')}
                  onChange={this.enableEncode}
                >
                  <span className={'cl-text-icon'}>
                    <span>对手机号或邮箱进行MD5加密</span>
                    <Tooltip
                      placement="top"
                      title={
                        '通过MD5加密后,保证了客户的PII(个人可标识信息)信息不被泄露,并且加密后的数据仍可以在第三方平台用于广告精准投放'
                      }
                    >
                      <Icon type={'question-circle-o'} />
                    </Tooltip>
                  </span>
                </Checkbox>
              </Form.Item>
              )}
              {taskType === 'export_customer' && (
                <Form.Item label="客户标签">
                  <Checkbox checked={exportTag} onChange={this.selectExportTag}>
                    导出客户标签
                  </Checkbox>
                </Form.Item>
              )}
              {taskType === 'export_customer' && (
                <Form.Item label="内容标签">
                  <div>
                    <Checkbox checked={exportContentTag} onChange={this.selectExportContentTag}>
                      导出内容标签
                    </Checkbox>
                  </div>
                  <div>
                    <Checkbox
                      checked={exportContentTagRate}
                      onChange={this.selectExportContentTagFrequency}
                    >
                      在文件中显示内容标签的频次
                    </Checkbox>
                  </div>
                </Form.Item>
              )}
              {(taskType === 'export_customer' || taskType === 'export_customer_identity') && <Form.Item label="客户身份">
                <div>
                  {taskType === 'export_customer' && (
                    <div>
                      <Checkbox
                        checked={exportCustomerIdentity}
                        onChange={(e) =>
                          this.setState({ exportCustomerIdentity: e.target.checked })
                        }
                      >
                        导出客户身份
                      </Checkbox>
                    </div>
                  )}
                  {(exportCustomerIdentity || taskType === 'export_customer_identity') && (
                    <div>
                      <Select
                        loading={loading}
                        className={'-line'}
                        mode="multiple"
                        showSearch
                        optionFilterProp="children"
                        value={selectedIdentity}
                        onChange={this.onIdentitiesSelect}
                      >
                        {identityList.map((l) => (
                          <Select.Option value={l.id}>{l.label}</Select.Option>
                        ))}
                      </Select>
                      <Checkbox checked={selectAllIdentity} onChange={this.onSelectAllIdentity}>
                        全选
                      </Checkbox>
                      <p style={{ color: '#ffa22c' }}>
                        {taskType === 'export_customer'
                          ? '客户同一身份类型如果有多个身份，多个身份将通过“;”隔开'
                          : '导出的文件中每行显示一个客户id和一条身份记录，客户拥有多个身份，将导出为多行显示'}
                      </p>
                    </div>
                  )}
                </div>
              </Form.Item>}
              <Form.Item label="文件格式">csv文件</Form.Item>
            </Form>
          );
        } else if (type === 2) {
          content = (
            <Form labelCol={{ span: 6 }} wrapperCol={{ span: 18 }}>
              <Form.Item label="公众号">
                <Select value={account} onChange={(account) => this.setState({ account })}>
                  {pubAccounts.map((item) => (
                    <Select.Option value={item.id}>{item.label}</Select.Option>
                  ))}
                </Select>
              </Form.Item>
            </Form>
          );
        }
        break;
      case 2:
        title = '导出中';
        okDisabled = true;
        cancelDisabled = true;
        content = (
          <div>
            <p>请稍后</p>
            <Progress percent={pollingPercent} />
          </div>
        );
        break;
      case 3:
        title = '导出完成';
        clearTimeout(this.refreshPercentTimeout);
        if (result.error) {
          content = result.error;
        } else {
          content = (
            <div>
              <p>
                导出完成。请<a href={'/file/download/' + result.attachmentId}>下载文件</a>
              </p>
              <p>共{result.allCount}条记录</p>
              <p>成功{result.successCount}条</p>
              <p>失败{result.failedCount}条</p>
            </div>
          );
        }
    }

    let leftButtons = [];
    let okText = step == 3 ? '' : '确定';
    if (type == 1) {
      okText = '生成文件';
      leftButtons.push({
        text: '查看历史导出文件',
        onClick: () => window.open(URL.dataCustomerExport),
      });
    }

    if (total > 1000000) {
      okDisabled = true;
    }

    return (
      <Modal
        title={title}
        onOk={this.createTask}
        onCancel={onClose}
        cancelDisabled={cancelDisabled}
        okDisabled={okDisabled}
        maskClosable={false}
        leftButtons={leftButtons}
        okText={okText}
        cancelText="取消"
      >
        {content}
      </Modal>
    );
  }
}
