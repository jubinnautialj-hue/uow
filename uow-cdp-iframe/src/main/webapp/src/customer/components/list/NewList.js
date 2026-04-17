import React, { Component } from 'react';
var CustomerService = require('@convertlab/ui-common').service.user.customer;
var Filters = require('@convertlab/ui-common').filter.Filters;
import { ExportDialog, TargetGroupEditor } from '../../../targetgroup/components/dialogs/index';
import BatchDelete from '../BatchDelete';
import CreateCustomerDialog from '../CreateCustomerDialog';
import { FilterDeptsAlert, TitleBar } from '@convertlab/ui-common';
import CustomerListLeftMenu from './NewListLeftMenu';
import { SearchInput, IconButton } from '@convertlab/uilib';
import SaveFilterDialog from './SaveFilterDialog';
import SaveGroupDialog from './SaveGroupDialog';
import { Row, Col, Icon, Input } from 'antd';
import { Button, Card, Divider, Layout } from '@convertlab/c-design';
import CustomerTable from './CustomerTable';
var { getMetas } = require('@convertlab/ui-common').filter.waitData;
var { getUrlParam } = require('@convertlab/ui-common').util;
import { urls } from '@convertlab/ui-common';
import Detail from '../detail/index';
import CustomerList from "../CustomerList";
var UserService = require('@convertlab/ui-common').service.user.user;
var TaskService = require('@convertlab/ui-common').service.task.task;

export default class NewList extends Component {
  componentWillMount() {
    this.state = {
      showDialog: false,
      simpleMode: false,
      currentPage: getUrlParam('page') || 1,
      headers: [],
      savedFilters: [],
      metas: null,
      totalResult: '',
      taskTypes: [],
      users: [],
      user: {},
      dialog: {},
    };
    this.rights = {};

    this.rights.edit = this.props.rights('customer.write');
    this.rights.task = this.props.rights('task.write');
    this.rights.list = this.props.rights('list.write');
    this.rights.import = this.props.rights('customerOperation.import');
    this.rights.export = this.props.rights('customerOperation.export');
    this.rights.merge = this.props.rights('customerOperation.merge');
    this.rights.delete = this.props.rights('customer.delete');

    const query = getUrlParam('query');
    const tips = getUrlParam('tips');
    if (tips) {
      this.state.tableTips = tips;
    }
    if (query) {
      try {
        this.state.filters = JSON.parse(decodeURIComponent(query));
        this.state.simpleMode = false;
      } catch (e) {
        // query is invalid, do nothing
      }
    }
  }

  componentDidMount() {
    this.prepareUsers();
    this.getTypes();
    this.loadSavedFilters();
    this.loadData();
    this.loadCustomer();
  }

  componentWillReceiveProps(nextProps) {
    if (!nextProps.params.id && this.props.params.id) {
      // back from customer detail
      this.loadCustomer();
    }
  }

  prepareUsers = () => {
    UserService.userInfo().then((user) => {
      this.setState({ user });
    });
    UserService.query().then((data) => {
      this.setState({ users: data });
    });
  };

  getTypes = () => {
    TaskService.queryTaskTypes().then((data) => {
      this.setState({ taskTypes: data.map((d) => ({ ...d, id: d.type, label: d.type })) });
    });
  };

  loadCustomer = () => {
    this.customerTable.loadCustomer(1, true, true);
  };

  loadSavedFilters = () => {
    CustomerService.filter.query().then((data) => {
      const savedFilters = data.map((filter) => {
        const criteria = filter.criteria;
        let filters;
        if (criteria.simpleMode) {
          const operatorMap = {
            dateCreatedFrom: 'between',
            dateCreatedTo: 'between',
            email: 'equal',
            gender: 'one_of',
            isMember: 'equal',
            mobile: 'equal',
            ownerId: 'one_of',
            referrer: 'equal',
            source: 'one_of',
            stage: 'one_of',
            tags: 'one_of',
            campaignId: 'one_of',
            ownerName: 'one_of',
          };
          const query = criteria.query;
          const conditions = [];
          Object.keys(query).map((property) => {
            const value = query[property];
            const operator = operatorMap[property];
            if (value && operator) {
              const parameter = {
                operator: operator,
                value: '',
              };

              const condition = {
                category: 'customer',
                property: property,
                parameter,
              };

              if (property.indexOf('dateCreated') === 0) {
                condition.property = 'dateJoin';
                parameter.dateFrom = query.dateCreatedFrom;
                parameter.dateTo = query.dateCreatedTo;
                condition.property_type = 'DateTime';
                delete query.dateCreatedFrom;
                delete query.dateCreatedTo;
              } else if (property === 'isMember') {
                parameter.operator = `${operator}_${value}`;
                condition.property_type = 'Boolean';
              } else if (property === 'tags') {
                condition.property = 'tag';
                condition.category = 'tag';
                parameter.value = value.join(',');
              } else if (property === 'ownerId') {
                condition.property_type = 'Integer';
                parameter.value = value;
              } else {
                parameter.value = value;
              }

              conditions.push(condition);
            }
          });

          filters = {
            version: 2,
            logicalOperator: 'and',
            subFilters: [{ conditions, logicalOperator: 'and' }],
          };
        } else {
          filters = criteria.query;
        }

        return {
          id: filter.id,
          name: criteria.name,
          filters: filters,
        };
      });
      this.setState({ savedFilters: savedFilters.reverse() });
    });
  };

  loadData = () => {
    getMetas().then((metas) => this.setState({ metas }));
  };

  onSearchWithFilter = (callback) => {
    const filters = this.filter.onConfirm();
    if (filters) {
      if (location.hostname === 'localhost') {
        console.log(filters.subFilters[0].conditions[0]);
      }

      this.setState({ filters }, () => {
        // sync customer list
        this.loadCustomer();
        if (typeof callback === 'function') {
          callback();
        }
      });
    }
    this.state.tableTips = '';
  };

  onSearchWithQuery = (query) => {
    this.setState({ query }, this.loadCustomer);
    this.state.tableTips = '';
  };

  onSaveGroup = () => {
    this.onSearchWithFilter(() => {
      this.setState({ dialog: { type: 'SaveGroupDialog' } });
    });
  };

  onSaveFilter = () => {
    this.onSearchWithFilter(() => {
      this.setState({ dialog: { type: 'SaveFilterDialog' } });
    });
  };

  batchUpdate = () => {
    this.onSearchWithFilter(() => {
      this.setState({ dialog: { type: 'BatchUpdate' } });
    });
  };

  batchDelete = () => {
    this.setState({ totalResult: '' });
    this.setState({ dialog: { type: 'BatchDelete' } });
  };

  exportCsv = () => {
    this.onSearchWithFilter(() => {
      this.setState({ dialog: { type: 'ExportDialog' } });
    });
  };

  closeDialog = () => this.setState({ dialog: {} });

  onChangeMode = (e) => this.setState({ simpleMode: !this.state.simpleMode });
  onSelectFilter = (filters) => {
    const state = {
      query: '',
      tableTips: '',
      filters: {},
      simpleMode: true,
    };

    this.setState(state, () => {
      this.setState({ filters, simpleMode: !filters }, this.loadCustomer);
    });
  };

  onTaskTypesChange = (taskTypes) => {
    return TaskService.setTaskTypes(taskTypes.map((t) => ({ type: t.label }))).then((data) => {
      this.setState({ taskTypes: data.map((d) => ({ ...d, id: d.type, label: d.type })) });
    });
  };

  renderDialog = (dialog) => {
    const { metas, totalResult, filters } = this.state;
    switch (dialog.type) {
      case 'ExportDialog': {
        return (
          <ExportDialog
            total={totalResult}
            type={1}
            criteria={filters}
            onClose={this.closeDialog.bind(this)}
            fields={metas.customer.props.filter((x) => x.exportable)}
            origin="filter"
            rights={this.props.rights}
          />
        );
      }
      case 'BatchUpdate': {
        return <TargetGroupEditor metas={metas} criteria={filters} onClose={this.closeDialog} total={totalResult} />;
      }
      case 'BatchDelete': {
        return (
          <BatchDelete
            total={totalResult}
            criteria={filters}
            onSearch={this.onSearchWithFilter}
            onClose={this.closeDialog}
          />
        );
      }
      case 'createCustomer': {
        return (
          <CreateCustomerDialog
            onClose={this.closeDialog}
            onOk={(customer) => {
              CustomerService.create(customer).done((data) => {
                window.location.href = urls.customer + '#/list/id=' + data.id;
              });
            }}
          />
        );
      }
      case 'SaveFilterDialog': {
        return (
          <SaveFilterDialog
            onClose={this.closeDialog}
            title="保存为过滤器"
            onSave={(name) => {
              const criteria = {
                simpleMode: false,
                name,
                query: filters,
              };
              CustomerService.filter.create({ criteria }).then(this.loadSavedFilters);
            }}
          />
        );
      }
      case 'SaveGroupDialog': {
        return <SaveGroupDialog onClose={this.closeDialog} title="保存到群组" filters={filters} />;
      }
      default: {
        return null;
      }
    }
  };

  renderButtons = () => {
    const buttons = [];
    if (this.rights.list) {
      buttons.push({
        onClick: this.onSaveGroup,
        text: '保存到群组',
      });
    }

    if (this.rights.edit) {
      buttons.push({
        onClick: this.onSaveFilter,
        text: '保存为过滤器',
      });
    }
    buttons.push({
      onClick: this.onSearchWithFilter,
      text: '查询',
      name: 'search',
      primary: true,
    });
    return buttons.map((b, index) => (
      <Button key={index} onClick={b.onClick} primary={b.primary} danger={b.danger}>
        {b.text}
      </Button>
    ));
  };

  renderTiTleButtons = (simpleMode) => {
    return (
      <Col className="cl-button-group">
        {!simpleMode && (
          <Button onClick={this.onChangeMode} icon="rollback" type={'link'} primary>
            返回简单筛选
          </Button>
        )}
        {simpleMode && (
          <Button onClick={this.onChangeMode} type={'link'} primary icon="rocket">
            前往高级筛选
          </Button>
        )}
        {<Divider type="vertical" />}
        {this.rights.edit && (
          <Button
            type={'link'}
            icon="plus-circle"
            onClick={() =>
              this.setState({
                dialog: {
                  type: 'createCustomer',
                },
              })
            }
          >
            创建客户
          </Button>
        )}
        {this.rights.merge && <Divider type="vertical" />}
        {this.rights.merge && (
          <Button type={'link'} icon="cl:qunzu" onClick={() => this.props.router.push('merge')}>
            合并客户
          </Button>
        )}
        {this.rights.import && <Divider type="vertical" />}
        {this.rights.import && (
          <Button
            type={'link'}
            icon="upload"
            onClick={() =>
              (window.location.href = '/application/import/index.html#/customer/upload')
            }
          >
            导入客户
          </Button>
        )}
      </Col>
    );
  };
  showChidDialog = (type) => {
    switch (type) {
      case 'delete':
        this.batchDelete();
        break;
      case 'edit':
        this.batchUpdate();
        break;
      case 'export':
        this.exportCsv();
        break;
      default:
        break;
    }
  };
  render() {
    const {
      dialog,
      savedFilters,
      metas,
      query,
      filters,
      filtered,
      simpleMode,
      tableTips,
    } = this.state;
    const {
      router,
      params: { id },
      rights
    } = this.props;

    return (
      <>
        <Layout.Sider hidden={id}>
          <CustomerListLeftMenu
            list={savedFilters}
            onSelect={this.onSelectFilter}
            onRefreshList={this.loadSavedFilters}
          />
        </Layout.Sider>
        <Layout.Content hidden={id}>
          <div style={{ flex: 1 }}>
            {simpleMode ? (
              <Card
                className={'customer-filter'}
                title={
                  <span className="cl-icon-text">
                    <Icon type="search" />
                    <span>简单筛选</span>
                  </span>
                }
                extra={this.renderTiTleButtons(simpleMode)}
              >
                <div className={'simple-area'}>
                  <Input.Search
                    placeholder="搜索客户名,手机号,微信昵称"
                    onSearch={this.onSearchWithQuery}
                  />
                </div>
              </Card>
            ) : (
              <Card
                className={'customer-filter'}
                title={
                  <div className={'cl-icon-text'}>
                    <Icon type="rocket" className="cl-panel-head-title-icon" />
                    <span>高级筛选</span>
                  </div>
                }
                extra={this.renderTiTleButtons()}
                actions={this.renderButtons()}
              >
                <FilterDeptsAlert />
                <Filters
                  metas={metas}
                  filters={filters}
                  ref={(node) => (this.filter = node)}
                  getFilter={() => ({
                    category: 'customer',
                    property: 'name',
                    parameter: {
                      operator: 'not_empty',
                    },
                  })}
                />
              </Card>
            )}
            <CustomerTable
              ref={(node) => (this.customerTable = node)}
              titleDescription={tableTips}
              router={router}
              filters={filters}
              query={query}
              filtered={filtered}
              simpleMode={simpleMode}
              titleRight={{ column: true }}
              loadWithOutFilter={CustomerService.quickQuery}
              loadWithOutFilterGetTotal={CustomerService.count}
              updateTotal={(total) => this.setState({ totalResult: total })}
              metas={metas}
              rights={rights}
              showDialog={this.showChidDialog}
            />
          </div>
        </Layout.Content>
        {id && <Detail {...this.props} id={id} />}
        {this.renderDialog(dialog)}
      </>
    );
  }
}

if (module.hot) {
  module.hot.accept();
}
