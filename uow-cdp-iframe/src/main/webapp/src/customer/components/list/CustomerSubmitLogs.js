import React, { Component } from 'react';
import moment from 'moment';
import { Table, message } from 'antd';
import { Modal } from '@convertlab/uilib';
import { urls } from '@convertlab/ui-common';
var CustomerService = require('@convertlab/ui-common').service.user.customer;

export default class CustomerSubmitLogs extends Component {
  componentWillMount() {
    this.columns = [
      {
        title: '表单名称',
        dataIndex: 'formName',
        key: 'formName',
        fixed: 'left',
        width: 150,
      },
      {
        title: '提交时间',
        dataIndex: 'dateCreated',
        key: 'dateCreated',
        fixed: 'left',
        width: 140,
        render: (date) => {
          return moment(date).format('YYYY-MM-DD HH:mm:ss');
        },
      },
    ];
  }

  createNew = (record) => {
    const { tableHeaders } = this.props;
    console.log(record, this.props.tableHeaders);
    const data = {
      createMethod: 'Manual',
    };
    tableHeaders.forEach((item, index) => {
      data[item.name] = record[item.name];
    });

    CustomerService.create(data).done((res) => {
      message.success(
        <span>
          创建新客户成功,{' '}
          <a href={urls.customer + '#/list/id=' + res.id} target="_blank">
            点击查看
          </a>
        </span>,
        5
      );
    });
  };

  getColumns = () => {
    const { tableHeaders = [] } = this.props;
    let columns = [];
    tableHeaders.forEach((header, index) => {
      let obj = {
        title: header.label,
        dataIndex: header.name,
        key: header.name,
      };
      if (header.type === 'Date') {
        obj.render = (date) => {
          return moment(date).format('YYYY-MM-DD');
        };
      } else if (header.type === 'DateTime') {
        obj.render = (date) => {
          return moment(date).format('YYYY-MM-DD HH:mm:ss');
        };
      }
      columns.push(obj);
    });

    columns.push({
      title: '操作',
      dataIndex: 'operation',
      key: 'operation',
      fixed: 'right',
      width: 100,
      render: (value, record) => {
        return <a onClick={() => this.createNew(record)}>创建新客户</a>;
      },
    });

    return this.columns.concat(columns);
  };

  render() {
    const { records = [], onClose, title, loading } = this.props;
    const columns = this.getColumns();
    return (
      <Modal
        title={title}
        okText="确定"
        onOk={onClose}
        closable={true}
        onCancel={onClose}
        className="large-modal"
      >
        <Table
          rowKey="dateCreated"
          loading={loading}
          columns={columns}
          dataSource={records}
          pagination={{
            pageSize: 10,
            showTotal: (total, range) => `共${total}条记录, 第${range[0]}-${range[1]}条数据`,
          }}
          scroll={{ x: columns.length * 130 }}
        />
      </Modal>
    );
  }
}
