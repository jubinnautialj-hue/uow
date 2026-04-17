import { Avatar, ColumnSelector, service } from '@convertlab/ui-common';
import { Col, Icon, message, Row, Spin, Table } from '@convertlab/c-design';
import _ from 'lodash';
import React from 'react';
import { getLabelForId } from '../../utils';
import GetCustomerList, { SEARCH_TYPE } from '../GetCustomerList';
import CustomerSubmitLogs from './CustomerSubmitLogs';
import './CustomerTable.less';
import TableItem from './TableItem';

const MetaService = service.meta.meta;
const ListService = service.meta.list;
const CustomerService = service.user.customer;
const FormService = service.content.form;
const DEFAULT_COLs = ['mobile', 'dateCreated', 'stage'];
const QUERY_FIELDS = [
  'displayName',
  'isMember',
  'id',
  'img',
  'gender',
  'dateJoin',
  'createMethod',
  'createFrom',
  'createFromName',
  'contentName',
];

const PropMap = {
  gender: [
    { label: '未知', value: 0 },
    { label: '男', value: 1 },
    { label: '女', value: 2 },
  ],
  language: [
    { value: 'zh_CN', label: '简体中文' },
    { value: 'zh_TW', label: '繁体中文TW' },
    { value: 'zh_HK', label: '繁体中文HK' },
    { value: 'en', label: '英文' },
    { value: 'id', label: '印尼' },
    { value: 'ms', label: '马来' },
    { value: 'es', label: '西班牙' },
    { value: 'ko', label: '韩国' },
    { value: 'it', label: '意大利' },
    { value: 'ja', label: '日本' },
    { value: 'pl', label: '波兰' },
    { value: 'pt', label: '葡萄牙' },
    { value: 'ru', label: '俄国' },
    { value: 'th', label: '泰文' },
    { value: 'vi', label: '越南' },
    { value: 'ar', label: '阿拉伯语' },
    { value: 'hi', label: '北印度' },
    { value: 'he', label: '希伯来' },
    { value: 'tr', label: '土耳其' },
    { value: 'de', label: '德语' },
    { value: 'fr', label: '法语' },
  ],
};

const FREEZE_OPTIONS = [
  {
    value: '0',
    label: '0',
  },
  {
    value: '1',
    label: '1',
  },
  {
    value: '2',
    label: '2',
  },
  {
    value: '3',
    label: '3',
  },
  {
    value: '4',
    label: '4',
  },
  {
    value: '5',
    label: '5',
  },
];
export default class CustomerTable extends GetCustomerList {
  componentWillMount() {
    this.state = {
      currentPage: 1,
      pageSize: 10,
      headers: [],
      loading: true,
      errorClass: '',
      columnMetas: [],
      freezeColumn: 3,
      dialogVisible: false,
      dialogArg: {},
    };
    this.submitLogsMap = {};
  }

  componentDidMount() {
    this.loadColDefinition();

    this.getFreezeCol().then(column => this.setState({ freezeColumn: column }));
  }

  loadColDefinition = () => {
    Promise.all([this.getColProps(), this.getTheaderProps()]).then(
      ([colProps, theaderProps]) => {
        theaderProps = !theaderProps.length ? DEFAULT_COLs : _.uniq(theaderProps);
        const headers = this.getHeaders(theaderProps, colProps);

        this.setState(
          {
            headers,
            loading: false,
            columnMetas: colProps,
          },
          this.loadCustomer
        );
      }
    );
  };

  onTableChange = (pagination, filters, sorter) => {
    const { pageSize } = this.state;
    if (this.props.filters) {
      if (pageSize * pagination.current > 10000) {
        message.error('最多只能查看前10000个客户，请缩小查询范围！');
        this.setState({ loading: false });
        return;
      }
    }

    this.setState(
      {
        sidx: sorter.columnKey,
        sord: sorter.order && (sorter.order.includes('desc') ? 'desc' : 'asc'),
        currentPage: pagination.current,
      },
      () => this.loadCustomer(pagination.current, false)
    );
  };

  loadCustomer = (page = this.state.currentPage, needTotal = true, clearCache) => {
    const { loading, headers, currentPage, pageSize, sidx, sord } = this.state;
    if (loading || !headers) return;

    const { filters, query, simpleMode, updateTotal } = this.props;

    const params = {
      page: page,
      rows: pageSize,
    };
    let type;
    if (simpleMode || !filters) {
      type = SEARCH_TYPE.query;
      const fields = QUERY_FIELDS.concat(
        headers.map((h) => (h.name === 'dateCreated' ? 'dateJoin' : h.name))
      ).join(',');
      params.select = fields;
      params.q = query ? query.trim() : '';
    } else {
      type = SEARCH_TYPE.filters;
      const fields = QUERY_FIELDS.concat(
        headers.map((h) => {
          const { name } = h;
          if (name === 'dateCreated') {
            return 'dateJoin';
          } else {
            return name;
          }
        })
      ).join(',');
      params.filters = filters;
      params.select = fields;
      params.sidx = sidx;
      params.sord = sord;
    }

    this.setState({ loading: true });
    this.getData(type, params, clearCache).then((list) => {
      this.setState({ loading: false });
      if (!list) return false;
      this.loadCustomerSubmitLogs(list);
      this.updateList(list);
    });

    //查询总记录数
    if (needTotal) {
      this.setState({ total: null });
      const totalParam = type === SEARCH_TYPE.query ? { q: params.q } : { filters };
      this.getTotal(type, totalParam).then((total) => {
        this.setState({ total });
        if (updateTotal) {
          updateTotal(total);
        }
      });
    }

    this.setState({ currentPage: page });
  };

  loadCustomerSubmitLogs = (rowlist) => {
    let list = JSON.parse(JSON.stringify(rowlist));

    let countParams = list.map((v) => v.id);
    ListService.getSubmitFormCount(countParams)
      .then((res) => {
        if (res.status == 200) {
          list.map((item) => {
            let selectedItem = res.data.find((v) => v.customer_id == item.id) || 0;
            return Object.assign(item, {
              submitCount: selectedItem && selectedItem.num,
            });
          });
          this.updateList(list);
        } else {
          list.map((item) => {
            return Object.assign(item, {
              submitCount: 0,
            });
          });
          this.updateList(list);
        }
      })
      .fail((err) => {
        list.map((item) => {
          return Object.assign(item, {
            submitCount: 0,
          });
        });
        this.updateList(list);
      });
  };

  updateList = (list) => {
    list = list || [];
    this.setState({ list });
    const keys = this.state.headers.map((h) => h.name).filter((k) => k !== 'tags');
    getLabelForId(keys, list, (list) => this.setState({ list }));
  };

  onChangeColumns = ({ targetKeys, freezeCol, targetKeysChanged, freezeColChanged }) => {
    const callback = targetKeysChanged
      ? () => {
          this.updateList(this.state.list);
          this.loadCustomer(1, false, true);
        }
      : undefined;
    this.setState(
      {
        headers: this.getHeaders(targetKeys),
        freezeColumn: freezeCol,
      },
      callback
    );

    if (targetKeysChanged) MetaService.customer.setCustomerListCol(targetKeys);
    if (freezeColChanged) MetaService.customer.setCustomerListFreezeCol({ size: freezeCol });
  };

  updateCustomer = (id, data) => {
    this.setState({ loading: true });
    return CustomerService.update(id, data)
      .then((customer) => {
        this.setState({ loading: false });
        message.success('客户更新成功');
        return true;
      })
      .fail((err) => {
        this.setState({ loading: false });
        message.error('客户更新失败');
        return false;
      });
  };

  getColumns = () => {
    const columns = [];
    const { simpleMode, filters } = this.props;
    const { headers, freezeColumn, list } = this.state;

    let tableHeaders = [{ label: '客户', name: 'displayName' }].concat(headers);

    tableHeaders.forEach((header, index) => {
      const { name, label, type } = header;

      let column = {
        title: label,
        sorter: !simpleMode && filters,
        className: 'maxwidth20em f-toe table-item',
        key: name,
        render: (text, record, index) => {
          const field = name === 'dateCreated' ? 'dateJoin' : name;
          if (field === 'displayName') {
            return <Avatar {...record} router={this.props.router} />;
          } else {
            let itemValue;
            let meta = JSON.parse(JSON.stringify(header.meta));
            if (field.slice(0, 5) === 'attr.') {
              meta.name = field.slice(5);
              meta.name1 = field.slice(5);

              itemValue =
                (record['attr'] && record['attr'][meta.name]) ||
                record[meta.name] ||
                record[meta.name1];
            } else {
              meta.name = field;
              itemValue = record[meta.name];
            }
            return (
              <TableItem
                meta={meta}
                itemValue={itemValue}
                editable={header.meta.editable}
                propMap={PropMap}
                customer={record}
                updateCustomer={(data) => this.updateCustomer(record.id, data)}
                updateTable={(value, record) => {
                  if (field.slice(0, 5) === 'attr.') {
                    if (record['attr']) {
                      record['attr'][field.slice(5)] = value;
                    } else {
                      record[field.slice(5)] = value;
                    }
                  } else {
                    record[field] = value;
                  }
                  this.setState({
                    list,
                  });
                }}
              />
            );
          }
        },
      };

      if (freezeColumn < tableHeaders.length && index < freezeColumn) {
        column.fixed = 'left';
        column.width = 150;
      }

      if (index === 0) {
        // display name need enough place to show image and text
        column.width = 200;
      }

      columns.push(column);
    });

    columns.push({
      title: '表单提交记录',
      key: 'submitCount',
      dataIndex: 'submitCount',
      className: 'width5em f-toe',
      render: (text, record) => {
        if (text === undefined) {
          return <Spin />;
        }
        return (
          <a href="javascript:;" onClick={() => this.onSubmitLogsClick(record)}>{`${
            text || 0
          }次提交`}</a>
        );
      },
    });
    return columns;
  };

  formateSubmitRecords = (list) => {
    const { metas } = this.props;
    let customerProps = metas.customer && metas.customer.props;
    customerProps = customerProps || [];

    let records = [],
      tableHeaders = [];
    list.forEach((item, index) => {
      //
      item.names.forEach((name, index) => {
        const seletedProp = customerProps.find((prop) => prop.name === name);
        if (seletedProp && !tableHeaders.find((prop) => prop.name === name)) {
          tableHeaders.push(seletedProp);
        }
      });
      item.values.forEach((value, index) => {
        records.push({
          ...value,
          formUuid: item.formUuid,
          formName: item.formName,
        });
      });
    });
    return { records, tableHeaders };
  };

  onSubmitLogsClick = (record) => {
    const { dialogArg } = this.state;

    this.setState({
      dialogVisible: true,
      dialogArg: Object.assign(dialogArg, {
        title: `${record.displayName}的提交记录`,
      }),
    });
    if (!this.submitLogsMap[record.id]) {
      this.setState({
        dialogArg: Object.assign(dialogArg, {
          loading: true,
        }),
      });
      FormService.getDataByCustomer(record.id).then((res) => {
        const { records, tableHeaders } = this.formateSubmitRecords(res);
        this.submitLogsMap[record.id] = records;
        this.setState({
          dialogArg: Object.assign(dialogArg, {
            records,
            tableHeaders,
            loading: false,
          }),
        });
      });
    } else {
      this.setState({
        dialogArg: Object.assign(dialogArg, {
          records: this.submitLogsMap[record.id],
        }),
      });
    }
  };

  render() {
    const {
      currentPage,
      list,
      loading,
      total,
      pageSize,
      headers,
      columnMetas,
      freezeColumn,
      dialogVisible,
      dialogArg,
    } = this.state;
    const { titleRight = {}, titleDescription, rights, showDialog } = this.props;

    return (
      <>
        {dialogVisible && (
          <CustomerSubmitLogs
            onClose={() =>
              this.setState({
                dialogVisible: false,
              })
            }
            {...dialogArg}
          />
        )}
        <Table
          rowKey="id"
          className="crm-table"
          title={() => (
            <>
              <span className="cl-icon-text">
                <Icon type="user" />
                {`共${total || total === 0 ? total : '--'}个客户`}
              </span>
              {titleDescription && <span className="cl-description">- {titleDescription}</span>}
            </>
          )}
          tableActions={
            titleRight.column &&
            [
              <ColumnSelector
                targetKeys={headers.map((h) => h.name)}
                dataSource={columnMetas}
                onSelect={this.onChangeColumns}
                fixedOptions={{ key: 'customer', label: '客户', disabled: true }}
                hasFreeze={{
                  value: freezeColumn,
                  onChange: (value) => {
                    this.setState({
                      freezeColumn: value,
                      loading: true,
                    });
                    setTimeout(() => {
                      this.setState({ loading: false });
                    }, 0);
                  },
                  options: FREEZE_OPTIONS,
                }}
              />,
              rights('customer.delete') && {
                text: '批量删除客户',
                icon: 'delete',
                danger: true,
                onClick: () => showDialog('delete'),
              },
              rights('customer.write') && {
                text: '批量修改',
                icon: 'edit',
                onClick: () => showDialog('edit'),
              },
              rights('customerOperation.export') && {
                text: '导出',
                icon: 'export',
                onClick: () => showDialog('export'),
              },
            ].filter(Boolean)
          }
          loading={loading}
          dataSource={list}
          columns={this.getColumns()}
          onChange={this.onTableChange}
          pagination={{
            total: list ? list.length : 0,
            pageSize: pageSize,
            current: currentPage,
            className: currentPage <= 3 ? 'show-first-page' : '',
            // showQuickJumper: true,
            showTotal: (total, range) => `共${total}个客户, 第${range[0]}-${range[1]}条数据`,
          }}
          scroll={{ x: headers.length * 185 }}
        />
      </>
    );
  }
}
