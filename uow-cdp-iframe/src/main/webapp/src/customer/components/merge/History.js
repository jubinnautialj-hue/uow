/**
 * Created by huangling on 11/4/2018.
 */

import { Table, Layout } from '@convertlab/c-design';
import moment from 'moment';
import React, { Component } from 'react';
import { MERGE_DESC } from './index';
import { service } from '@convertlab/ui-common';
const CustomerService = service.user.customer;

export default class MergeHistory extends Component {
  componentWillMount() {
    this.state = {
      data: [],
      loading: true,
    };

    this.columns = [
      {
        title: '扫描开始时间',
        key: 'dateScan',
        dataIndex: 'dateScan',
        render: (dateScan, record) => {
          return dateScan ? moment(dateScan).format('YYYY-MM-DD HH:mm:ss') : '';
        },
      },
      {
        title: '扫描结束时间',
        key: 'dateFinish',
        dataIndex: 'dateFinish',
        render: (dateFinish, record) => {
          return dateFinish ? moment(dateFinish).format('YYYY-MM-DD HH:mm:ss') : '';
        },
      },
      {
        title: '操作用户',
        key: 'userName',
        dataIndex: 'userName',
      },
      {
        title: '扫描结果',
        key: 'result',
        dataIndex: 'result',
        render: (result, record) => {
          return `${record.groupCount}组相同${MERGE_DESC[record.type]}，共${
            record.customerCount
          }客户`;
        },
      },
      {
        title: '合并后消失的客户数',
        key: 'removeCustomerCount',
        dataIndex: 'removeCustomerCount',
      },
      {
        title: '合并后留下的客户数',
        key: 'reserveCustomerCount',
        dataIndex: 'reserveCustomerCount',
      },
    ];
  }

  componentDidMount() {
    this.getData({ needTotal: true });
  }

  getData = ({ needTotal = false, page = 1 }) => {
    this.setState({ loading: true });
    CustomerService.merge.getTaskList({ page, needTotal }).then((result) => {
      if (result && result.rows.length > 0) {
        const ids = [],
          taskMap = {};
        result.rows.map((task) => {
          ids.push(task.id);
          task.groupCount = 0;
          task.customerCount = 0;
          task.removeCustomerCount = 0;
          task.reserveCustomerCount = 0;
          task.leftCustomerCount = 0;
          taskMap[task.id] = task;
        });

        CustomerService.merge.getTaskListDetail(ids).then((data) => {
          if (data) {
            const taskIdMap = {};
            data.map((d) => {
              const task = taskMap[d.taskId];
              task.groupCount = task.groupCount + d.groupCount;
              task.customerCount = task.customerCount + d.customerCount;
              task.removeCustomerCount = task.removeCustomerCount + d.removeCustomerCount;
              task.reserveCustomerCount =
                task.reserveCustomerCount +
                d.reserveCustomerCount +
                task.leftCustomerCount +
                d.leftCustomerCount;
              taskIdMap[d.taskId] = task;
            });

            this.setState({
              data: ids.map((id) => taskIdMap[id]).filter((t) => t),
              total: result.records || this.state.records,
            });
          }
          this.setState({ loading: false });
        });
      }
      this.setState({ loading: false });
    });
  };

  onPageChange = (page) => this.getData({ page });

  render() {
    const { loading, data, total } = this.state;
    return (
      <Layout>
        <Layout.Content>
          <Table
            title="客户合并历史"
            rowKey="id"
            loading={loading}
            dataSource={data}
            columns={this.columns}
            pagination={{
              total: total,
              pageSize: 15,
              onChange: this.onPageChange,
            }}
          />
        </Layout.Content>
      </Layout>
    );
  }
}
