import { Icon, message, Table, Button } from '@convertlab/c-design';
import { Avatar, ColumnSelector, service } from '@convertlab/ui-common';
import _ from 'lodash';
import React from 'react';
import { getLabelForId, renderColumn } from '../utils';
import './CustomerList.less';
import GetCustomerList, { SEARCH_TYPE } from './GetCustomerList';

const MetaService = service.meta.meta;
const QUERY_FIELDS = ['displayName', 'id', 'img', 'gender', 'isMember'];

export default class CustomerListComponent extends GetCustomerList {
  componentWillMount() {
    this.state = {
      currentPage: 1,
      pageSize: 10,
      loading: true,
      errorClass: '',
      freezeColumn: 3,
      columnMetas: [],
    };
  }

  componentDidMount() {
    this.loadColDefinition();

    this.getFreezeCol().then((num) => this.setState({ freezeColumn: num }));
  }

  loadColDefinition = () => {
    Promise.all([this.getColProps(), this.getTheaderProps()]).then(([colProps, theaderProps]) => {
      const headers = this.getHeaders(theaderProps, colProps);

      this.setState(
        {
          headers,
          loading: false,
          columnMetas: colProps,
        },
        this.loadCustomer
      );
    });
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

  getFields = (formatter) => {
    const { headers } = this.state;

    let needAddProps;

    const fields = _.uniq(
      QUERY_FIELDS.concat(
        headers.map((h) => {
          const { name } = h;

          if (!needAddProps) {
            needAddProps = name === 'createMethod';
          }

          if (name === 'dateCreated') {
            return 'dateJoin';
          } else {
            return formatter ? formatter(name) : name;
          }
        })
      )
    );

    if (needAddProps) {
      fields.push('createFrom', 'createFromName');
    }

    return fields.join(',');
  };

  loadCustomerByProps = () => {
    // this function can be called from outside
    this.loadCustomer(1, true, true);
  };

  loadCustomer = (page = 1, needTotal = true, clearCache) => {
    const { loading, headers, pageSize, sidx, sord } = this.state;
    if (loading || !headers) {
      return;
    }
    const {
      filters,
      simpleSearchQuery,
      simpleMode,
      updateTotal,
      disableQueryOptimization,
    } = this.props;

    const params = {
      page: page,
      rows: pageSize,
    };

    let type;
    if (simpleMode || !filters) {
      type = SEARCH_TYPE.query;
      params.select = this.getFields();
      params.q = simpleSearchQuery ? simpleSearchQuery.trim() : '';
    } else {
      type = SEARCH_TYPE.filters;
      params.filters = filters;
      params.select = this.getFields();
      if (disableQueryOptimization) {
        params.sidx = sidx;
        params.sord = sord;
      } else {
        params.isInteractive = true;
      }
    }

    this.setState({ loading: true });
    this.getData(type, params, clearCache, this.props.loadWithOutFilter)
      .then((list) => {
        if (!list) return false;
        this.updateList(list);
      })
      .finally(() => this.setState({ loading: false }));

    //查询总记录数
    if (needTotal) {
      this.setState({ total: null });
      const totalParam = type === SEARCH_TYPE.query ? { q: params.q } : { filters };
      this.getTotal(type, totalParam, this.props.loadWithOutFilterGetTotal).then((total) => {
        this.setState({ total });
        if (updateTotal) {
          updateTotal(total);
        }
      });
    }
    this.setState({
      currentPage: page,
    });
  };

  updateSingleCustomer = (customer) => {
    const { list } = this.state;
    this.updateList(list.map((l) => (l.id == customer.id ? customer : l)));
  };

  updateList = (list = this.state.list) => {
    list = list || [];
    this.setState({ list });
    const { headers = [] } = this.state;
    const keys = headers.map((h) => h.name).filter((k) => k !== 'tags');
    getLabelForId(keys, list, (list) => this.setState({ list }));
  };

  onChangeColumns = ({ targetKeys, freezeCol, targetKeysChanged, freezeColChanged }) => {
    const callback = targetKeysChanged ? () => this.loadCustomer(1, false, true) : undefined;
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

  onChangeFreezeColumn = (value) => {
    this.setState({
      freezeColumn: value,
      loading: true,
    });
    setTimeout(() => {
      this.setState({ loading: false });
    }, 0);
  };

  getColumns = () => {
    const columns = [];
    const {
      getColumns,
      simpleMode,
      filters,
      onShowCustomer,
      disableQueryOptimization,
    } = this.props;
    const { headers = [], freezeColumn } = this.state;
    const tableHeaders = [{ label: '客户', name: 'displayName' }].concat(headers);
    // tableHeaders = tableHeaders.slice(0, 6);
    tableHeaders.forEach((header, index) => {
      const { name, label, type, meta } = header;
      let column = {
        title: label,
        sorter: disableQueryOptimization && !simpleMode && filters,
        key: name,
        className: name === 'displayName' ? "display-name-cell" : undefined,
        render: (text, record) => {
          const field = name === 'dateCreated' ? 'dateJoin' : name;

          if (field === 'displayName') {
            return <Avatar {...record} size="xSmall" src={record.img} onClick={onShowCustomer} />;
          } else {
            return renderColumn({
              key: field,
              record: record,
              type: type,
            });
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

    if (getColumns) {
      const extraColumns = getColumns();
      if (extraColumns) {
        columns.push(...extraColumns);
      }
    }
    return columns;
  };

  render() {
    const {
      currentPage,
      list = [],
      loading,
      total,
      pageSize,
      headers = [],
      columnMetas,
      freezeColumn,
    } = this.state;
    const { titleRight = {}, titleDescription, rights, showDialog } = this.props;

    const totalDesc = total || total === 0 ? total : '--';
    return (
      <Table
        className={'customer-list-table'}
        rowKey="id"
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
                onChange: this.onChangeFreezeColumn,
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
        title={() => (
          <>
            <span className="cl-icon-text">
              <Icon type="user" />
              {`共${totalDesc}个客户`}
            </span>
            {titleDescription && <span className="cl-description">- {titleDescription}</span>}
          </>
        )}
        tableLayout="auto"
        loading={loading}
        dataSource={list}
        columns={this.getColumns()}
        onChange={this.onTableChange}
        pagination={{
          total: list.length,
          pageSize: pageSize,
          current: currentPage,
          className: currentPage <= 3 ? 'show-first-page' : '',
          showTotal: (_, range) => `共${totalDesc}个客户, 第${range[0]}-${range[1]}条数据`,
        }}
        scroll={list.length ? { x: true } : undefined}
      />
    );
  }
}
