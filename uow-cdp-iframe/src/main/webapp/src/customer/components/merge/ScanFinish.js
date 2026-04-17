/**
 * Created by huangling on 15/04/2018.
 */
import { Button, Col, Divider, Icon, Result, Row, Table, Typography } from '@convertlab/c-design';
import { dialog, service, urls } from '@convertlab/ui-common';
import React, { Component } from 'react';
import BatchMergeDialog from './BatchMergeDialog';
import { MERGE_DESC } from './index';
import './index.less';

const AddToGroup = dialog.AddToGroup;
const CustomerService = service.user.customer;
const { Text } = Typography;

export const CONFLICT_DESC = {
  mobile: '邮箱',
  email: '手机号',
};

const DIALOG_TYPE = {
  AddToGroup: 'AddToGroup',
  BatchMergeDialog: 'BatchMergeDialog',
};

export default class ScanFinish extends Component {
  componentWillMount() {
    this.state = {
      dialog: false,
    };

    const { onStartMerge, mergeType, onRefresh } = this.props;
    this.columns = [
      {
        title: '合并建议',
        key: 'type',
        dataIndex: 'type',
        render: (type, record) => {
          switch (record.type) {
            case 'recommended':
              return (
                <Text type="success" className="cl-icon-text">
                  <Icon type="check-circle" />
                  推荐合并
                </Text>
              );
            case 'cautious':
              return (
                <Text type="warning" className="cl-icon-text">
                  <Icon type="exclamation-circle" />
                  谨慎合并
                </Text>
              );
            case 'forbid':
              return (
                <Text type="danger" className="cl-icon-text">
                  <Icon type="close-circle" />
                  无法合并
                </Text>
              );
          }
        },
      },
      {
        title: '描述',
        key: 'description',
        dataIndex: 'description',
        render: (text, record) => {
          switch (record.type) {
            case 'recommended':
              return `组内客户不存在${CONFLICT_DESC[mergeType]}或身份冲突`;
            case 'cautious':
              return (
                <div>
                  组内客户存在{CONFLICT_DESC[mergeType]}冲突
                  <div>或部分客户存在身份冲突</div>
                </div>
              );
            case 'forbid':
              return '组内所有客户彼此身份冲突';
          }
        },
      },
      {
        title: '扫描结果',
        key: 'result',
        dataIndex: 'result',
        render: (result, record) => {
          return `${record.groupCount}分组,${record.customerCount}客户`;
        },
      },
      {
        title: '剩余待合并',
        key: 'left',
        dataIndex: 'left',
        render: (left, record) => {
          if (record.type === 'forbid') {
            return '--';
          }
          return (
            <span>
              {`${record.leftGroupCount}分组,${record.leftCustomerCount}客户`}
              <Button
                type="link"
                className="absolute"
                icon="reload"
                tooltip="刷新"
                onClick={() => onRefresh(record.id)}
              />
            </span>
          );
        },
      },
      {
        title: '操作',
        key: 'action',
        dataIndex: 'action',
        render: (text, record) => {
          const mergeLabel = record.type === 'forbid' ? '查看详情' : '合并客户';
          const mergeIcon = record.type === 'forbid' ? 'cl:chaxun' : 'cl:shoudong';
          const disabled = record.leftGroupCount === 0;

          return (
            <Table.TableButton
              buttons={[
                {
                  disabled,
                  icon: mergeIcon,
                  onClick: () => {
                    if (record.status === 'autoMerge') {
                      this.setState({
                        dialog: {
                          type: DIALOG_TYPE.BatchMergeDialog,
                          args: {
                            id: record.id,
                          },
                        },
                      });
                    } else {
                      onStartMerge(record);
                    }
                  },
                  text: mergeLabel,
                },
                {
                  disabled,
                  icon: 'usergroup-add',
                  onClick: () => this.showAddToGroup(record.id),
                  text: '加入群组',
                },
              ]}
            />
          );
        },
      },
    ];
  }

  showAddToGroup = (id) => {
    this.setState({
      dialog: {
        type: DIALOG_TYPE.AddToGroup,
        args: {
          onSave: (listId) => {
            return CustomerService.merge.addToGroup(id, listId).then((result) => {
              return {
                error: result.error || !result.success,
              };
            });
          },
        },
      },
    });
  };

  closeDialog = () => this.setState({ dialog: false });

  renderDialog = () => {
    const { dialog } = this.state;

    switch (dialog.type) {
      case DIALOG_TYPE.AddToGroup: {
        return <AddToGroup {...dialog.args} onClose={this.closeDialog} />;
      }
      case DIALOG_TYPE.BatchMergeDialog: {
        return <BatchMergeDialog processing onClose={this.closeDialog} {...dialog.args} />;
      }
    }
  };

  render() {
    const {
      categories,
      mergeType,
      dataSummary: { totalGroup = '--', totalCustomer = '--' },
      scan,
      loading,
      onFinishTask,
      isBatchRunning,
    } = this.props;
    const mergeTypeDesc = MERGE_DESC[mergeType];
    return (
      <Row type="flex">
        <Col span={6}>
          <Result
            status="success"
            title="扫描完成"
            subTitle={<div>扫描时间: {scan.dateScan}</div>}
          />
        </Col>
        <Col span={1}>
          <Divider type="vertical" style={{ height: '100%' }} />
        </Col>
        <Col span={17}>
          <Table
            title={
              <Row type="flex" className="cl-customer-merge-title">
                <Text type="warning">{totalGroup}</Text>
                组相同{mergeTypeDesc}, 共计
                <Text type="warning">{totalCustomer}</Text>
                客户
              </Row>
            }
            className="cl-customer-merge-content"
            tableActions={[
              {
                type: 'link',
                icon: 'question-circle',
                href: `${urls.help}?helpPath=/hc/kb/article/1135295`,
                target: '_blank',
                className: 'cl-help',
                text: '相关说明',
              },
              {
                type: 'link',
                icon: 'clock-circle',
                href: `${urls.customer}#/mergeHistory`,
                target: '_blank',
                text: '查看合并历史',
              },
              {
                type: 'link',
                icon: 'setting',
                href: `${urls.customer}#/mergeSetting`,
                target: '_blank',
                text: '合并逻辑设置',
              },
              {
                disabled: loading,
                popUp: {
                  title: isBatchRunning
                    ? '检测到后台正在处理批量合并，需要强制停止吗?'
                    : '确定要结束本次合并吗?',
                  onConfirm: onFinishTask,
                },
                danger: true,
                text: '结束本次合并',
                icon: 'stop',
              },
            ]}
            rowKey="id"
            loading={loading}
            pagination={false}
            dataSource={categories || []}
            columns={this.columns}
          />
          {this.renderDialog()}
        </Col>
      </Row>
    );
  }
}
