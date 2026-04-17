import React from 'react';
import { Table, Button, Card } from '@convertlab/c-design';
import _ from 'lodash';
import './CustomerList.less';
import { renderColumn, getLabelForId } from '../../customer/utils';
import GetCustomerList, { SEARCH_TYPE } from '../../customer/components/GetCustomerList';
import { Avatar } from '@convertlab/ui-common';
import { GROUP_STATUS } from '../constants';

var Filters = require('@convertlab/ui-common').filter.Filters;

const QUERY_FIELDS = ['displayName', 'id', 'img', 'gender', 'isMember'];
export default class CustomerList extends GetCustomerList {
  componentWillMount() {
    this.state = {
      currentPage: 1,
      pageSize: 10,
      total: 0,
      list: [],
      headers: [],
      loading: true,
      filters: undefined,
      freezeColumn: 3,
    };
  }

  componentDidMount() {
    this.loadColDefinition();
    this.getFreezeCol().then((num) => this.setState({ freezeColumn: num }));
  }

  componentWillReceiveProps(nextPorps) {
    if (
      this.props.status === GROUP_STATUS.processing &&
      nextPorps.status === GROUP_STATUS.processed
    ) {
      this.needUpdate = true;
    }
    if (nextPorps.isShow && this.needUpdate) {
      this.needUpdate = false;
      this.loadCustomer(1, true, undefined, true);
    }
  }

  loadColDefinition = () => {
    Promise.all([this.getColProps(), this.getTheaderProps()]).then(([colProps, theaderProps]) => {
      const headers = this.getHeaders(theaderProps);

      this.setState(
        {
          loading: false,
          headers,
        },
        this.loadCustomer
      );
    });
  };

  onTableChange = (pagination) => {
    const { filters } = this.state;
    this.setState(
      {
        currentPage: pagination.current,
      },
      () => this.loadCustomer(pagination.current, false, filters)
    );
  };

  getAll = () => {
    this.setState({
      filters: undefined,
      filterValue: {},
    });
    this.loadCustomer(1, undefined, undefined, true);
  };

  onSearch = () => {
    const { groupFilters } = this.props;
    const filters = this.filter.onConfirm();
    if (!filters) return;
    filters.subFilters = filters.subFilters.concat(groupFilters.subFilters);
    this.loadCustomer(1, true, filters, true);
    this.setState({ filters });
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

  loadCustomer = (
    page = this.state.currentPage,
    needTotal = true,
    filters = this.props.groupFilters,
    clearCache
  ) => {
    const { pageSize } = this.state;
    const fields = this.getFields();

    const params = {
      page,
      rows: pageSize,
      filters,
      select: fields,
      isInteractive: true,
    };

    this.setState({ loading: true, currentPage: page });
    this.getData(SEARCH_TYPE.filters, params, clearCache)
      .then((list) => {
        if (!list) return false;
        this.setState({ list: list });

        const { headers = [] } = this.state;
        const keys = headers.map((h) => h.name).filter((k) => k !== 'tags');
        getLabelForId(keys, list, (list) => this.setState({ list }));
      })
      .finally(() => this.setState({ loading: false }));

    if (needTotal) {
      this.getTotal(SEARCH_TYPE.filters, { filters }).then((total) => {
        this.setState({ total });
        if (this.props.updateTotal) {
          this.props.updateTotal(total);
        }
      });
    }
  };

  getColumns = () => {
    const columns = [];
    const { getColumns } = this.props;
    const { headers, freezeColumn } = this.state;
    let tableHeaders = [{ label: '客户', name: 'displayName' }].concat(headers);
    // tableHeaders = tableHeaders.slice(0, 6);
    tableHeaders.forEach((header, index) => {
      const { name, label, type } = header;
      let column = {
        title: label,
        sorter: false,
        key: name,
        className: 'maxwidth20em f-toe',
        render: (text, record) => {
          const field = name === 'dateCreated' ? 'dateJoin' : name;

          if (field === 'displayName') {
            return (
              <Avatar
                {...record}
                onShowCustomer={() => {
                  window.open(`/application/customer/index.html#/list/id=${record.id}`, '_blank');
                }}
              />
            );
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
        column.width = 140;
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
    const { currentPage, list, loading, headers, total, pageSize, filterValue } = this.state;
    const { showDialog, rights } = this.props;

    return (
      <div>
        <Card
          title={
            <span className="cl-icon-text">
              <span>筛选条件</span>
            </span>
          }
          actions={[
            <Button ghost type="primary" onClick={this.getAll}>
              重置
            </Button>,
            <Button type="primary" onClick={this.onSearch}>
              查询
            </Button>,
          ]}
          style={{ marginBottom: 20 }}
        >
          <Filters
            ref={(node) => (this.filter = node)}
            excludeMap={{
              'customer.goods_number': !rights('feature.goods'),
              'customer.extended_attr': !rights('feature.customer_extended_attr'),
            }}
            filters={filterValue}
            maxCount={{
              groups: 1,
              conditions: 7,
            }}
          />
        </Card>
        <Table
          rowKey="id"
          title={`共${total}个客户`}
          tableActions={[
            {
              text: '添加到客户群组',
              onClick: showDialog,
            },
          ]}
          loading={loading}
          dataSource={list}
          columns={this.getColumns()}
          onChange={this.onTableChange}
          pagination={{
            total: total ? parseInt(total) : 0,
            pageSize: pageSize,
            current: currentPage,
            className: currentPage <= 3 ? 'show-first-page' : '',
          }}
          scroll={{ x: headers.length * 150 }}
        />
      </div>
    );
  }
}
