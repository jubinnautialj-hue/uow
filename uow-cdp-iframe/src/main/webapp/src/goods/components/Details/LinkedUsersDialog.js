import React, { Component } from 'react';
import { Modal, Table, message } from '@convertlab/c-design';
import moment from 'moment';
import { Button } from 'antd';

var GoodsService = require('@convertlab/ui-common').service.goods.goods;
const TableButton = Table.TableButton;

export default class LinkedUsersDialog extends Component {
  constructor(props) {
    super(props);
  }

  deleteLinkUser = (record) => {
    const { onConfirm } = this.props;
    GoodsService.relation.delete(record.idStr).then((data) => {
      if (data.success) {
        message.success('解除关联关系成功');
        setTimeout(onConfirm, 1000);
      } else {
        message.error('解除关联关系失败');
      }
    });
  };

  getColumns = () => {
    const { userColumns = [], showLinkUser } = this.props;
    let columns = [
      {
        title: '客户',
        key: 'displayName',
        dataIndex: 'displayName',
        fixed: 'left',
        width: 120,
        render: (displayName, record) => {
          return (
            <div className="cl-avatar" style={{ fontSize: 12 }}>
              <span className="wechat-icon" style={{ width: 30, height: 30 }}>
                <img src={record.img || '/img/a4.jpg'} alt="" style={{ width: 30, height: 30 }} />
              </span>
              <a
                href={`/application/customer/index.html#/list/id=${record.customerIdStr}`}
                target="_blank"
              >
                {displayName || '佚名'}
              </a>
            </div>
          );
        },
      },
    ];

    userColumns.forEach((item) => {
      let column = {
        title: item.label,
        key: item.key,
        dataIndex: item.key,
        render: (text, record) => {
          if (!text) return null;
          if (item.innerType === 'DateTime') {
            return text && moment(text).format('YYYY-MM-DD HH:mm:ss');
          } else if (item.innerType === 'Date') {
            return text && moment(text).format('YYYY-MM-DD');
          } else {
            return text;
          }
        },
      };
      columns.push(column);
    });

    columns.push({
      title: '操作',
      key: 'operation',
      fixed: 'right',
      width: 100,
      render: (_, record) => {
        const buttons = [
          {
            icon: 'edit',
            text: '编辑',
            onClick: () => showLinkUser(record, 'edit'),
          },
          {
            danger: true,
            icon: 'cl:jiebang',
            text: '解除关联',
            popUp: {
              title: `确定要解除关联关系吗？`,
              onConfirm: () => this.deleteLinkUser(record),
              placement: 'topLeft',
            },
          },
        ];
        return <TableButton buttons={buttons} />;
      },
    });
    return columns;
  };

  render() {
    const { onClose, list = [], userColumns = [] } = this.props;

    return (
      <Modal
        title={`关联客户(${list.length}位)`}
        onCancel={onClose}
        visible={true}
        width={800}
        footer={null}
      >
        <Table
          rowKey="id"
          columns={this.getColumns()}
          dataSource={list}
          tableActions={[]}
          scroll={{ x: userColumns.length * 120 }}
          pagination={{
            pageSize: 8,
          }}
        />
      </Modal>
    );
  }
}
