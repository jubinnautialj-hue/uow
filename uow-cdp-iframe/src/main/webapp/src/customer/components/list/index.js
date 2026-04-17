import React, { Component } from 'react';
import {
  Button,
  Card,
  Col,
  Divider,
  Icon,
  Layout,
  message,
  Table,
  Input,
} from '@convertlab/c-design';
import { filter, FilterDeptsAlert, service, urls, util } from '@convertlab/ui-common';
import _ from 'lodash';
import { ExportDialog, TargetGroupEditor } from '../../../targetgroup/components/dialogs/index';
import TaskEditor from '../../../task/TaskEditor';
import BatchDelete from '../BatchDelete';
import CreateCustomerDialog from '../CreateCustomerDialog';
import CustomerList from '../CustomerList';
import Detail from '../detail/index';
import CustomerListLeftMenu from './CustomerListLeftMenu';
import SaveFilterDialog from './SaveFilterDialog';
import SaveGroupDialog from './SaveGroupDialog';
const CustomerService = service.user.customer;
const Filters = filter.Filters;
const { getMetas } = filter.waitData;
const { getUrlParam } = util;
const UserService = service.user.user;
const TaskService = service.task.task;
const getDefaultFilter = () => ({
  category: 'customer',
  property: 'mobile',
  parameter: {
    operator: 'equal',
  },
});

export default class List extends Component {
  componentWillMount() {
    this.state = {
      currentPage: getUrlParam('page') || 1,
      headers: [],
      savedFilters: [],
      metas: null,
      totalResult: '',
      taskTypes: [],
      users: [],
      user: {},
      dialog: {},
      simpleMode: false,
    };
    this.rights = {};

    this.rights.create = this.props.rights('customer.create');
    this.rights.edit = this.props.rights('customer.write');
    this.rights.task = this.props.rights('task.write') && this.props.rights('feature.task');
    this.rights.list = this.props.rights('list.write');
    this.rights.import = this.props.rights('customerOperation.import');
    this.rights.export = this.props.rights('customerOperation.export');
    this.rights.merge = this.props.rights('customerOperation.merge');
    this.rights.delete = this.props.rights('customer.delete');
    this.rights.disableQueryOptimization = this.props.rights('feature.disable_query_optimization');
    const query = getUrlParam('query');
    const tips = getUrlParam('tips');
    if (tips) {
      this.state.tableTips = tips;
    }
    if (query) {
      try {
        this.state.filters = JSON.parse(query);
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

  onBackFromDetail = (customer) => {
    this.props.router.push('list');
    if (customer) {
      this.customerTable.updateSingleCustomer(customer);
    }
  };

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
    this.customerTable.loadCustomerByProps();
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
    getMetas().then((metas) => {
      this.setState({ metas });
    });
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

  createTask = (row) => {
    this.setState({
      dialog: {
        type: 'CreateTask',
        args: { customerId: row.id, customerName: row.displayName || '佚名' },
      },
    });
  };

  onSelectFilter = (filters) => {
    this.setState(
      {
        query: '',
        tableTips: '',
        filters: _.cloneDeep(filters),
      },
      () => {
        this.setState({ filters, simpleMode: !filters }, this.loadCustomer);
      }
    );
  };

  onChangeMode = (e) => this.setState({ simpleMode: !this.state.simpleMode });

  onTaskTypesChange = (taskTypes) => {
    return TaskService.setTaskTypes(taskTypes.map((t) => ({ type: t.label }))).then((data) => {
      this.setState({ taskTypes: data.map((d) => ({ ...d, id: d.type, label: d.type })) });
    });
  };

  renderDialog = (dialog) => {
    const { metas, totalResult, filters, taskTypes, users, user } = this.state;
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
        return (
          <TargetGroupEditor
            metas={metas}
            criteria={filters}
            onClose={this.closeDialog}
            total={totalResult}
          />
        );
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
                this.loadCustomer();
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
      case 'CreateTask': {
        const task = dialog.args || {};
        return (
          <TaskEditor
            {...task}
            user={user}
            canNotChangeCustomer
            users={users}
            taskTypes={taskTypes}
            onTaskTypesChange={this.onTaskTypesChange}
            onClose={this.closeDialog}
            onConfirm={() => {
              message.info('任务创建成功');
            }}
          />
        );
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

    buttons.push({
      onClick: this.onSaveFilter,
      text: '保存为过滤器',
    });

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

  getColumns = () => {
    if (this.rights.edit || this.rights.task) {
      return [
        {
          title: '操作',
          key: 'operation',
          fixed: 'right',
          width: 80,
          className: 'width5em',
          render: (text, row) => {
            const buttons = [];
            if (this.rights.task) {
              buttons.push({
                text: '创建任务',
                icon: 'plus-circle',
                onClick: () => this.createTask(row),
              });
            }
            if (this.rights.delete) {
              buttons.push({
                text: row.isMember ? '会员客户不能删除' : '删除客户',
                icon: 'delete',
                danger: true,
                disabled: row.isMember || !this.rights.delete,
                popUp: {
                  title: '确定要删除该客户吗？',
                  onConfirm: () => this.onDelete(row.id, this.loadCustomer),
                },
              });
            }
            return <Table.TableButton buttons={buttons} />;
          },
        },
      ];
    }
  };

  onDelete = (id, callback) => {
    CustomerService.delete_customer(id).done(() => {
      message.success('删除成功');
      callback && callback();
    });
  };

  renderTiTleButtons = (simpleMode) => {
    return (
      <Col className="title-button-group">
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
        {this.rights.create && (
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
      tableTips,
      simpleMode,
    } = this.state;
    const {
      router,
      params: { id },
      rights,
    } = this.props;

    return (
      <>
        <Layout.Sider hidden={id}>
          <CustomerListLeftMenu
            list={savedFilters}
            onSelect={_.debounce(this.onSelectFilter, 300)}
            onRefreshList={this.loadSavedFilters}
          />
        </Layout.Sider>
        <Layout.Content hidden={id}>
          <div style={{ marginBottom: 20 }}>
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
                  <span className="cl-icon-text">
                    <Icon type="rocket" />
                    <span>高级筛选</span>
                  </span>
                }
                extra={this.renderTiTleButtons()}
                actions={this.renderButtons()}
              >
                <FilterDeptsAlert />
                {metas && (
                  <Filters
                    metas={{ ...metas }}
                    filters={filters}
                    ref={(node) => (this.filter = node)}
                    excludeMap={{
                      'customer.goods_number': !rights('feature.goods'),
                      'customer.extended_attr': !rights('feature.customer_extended_attr'),
                    }}
                    getFilter={getDefaultFilter}
                  />
                )}
              </Card>
            )}
          </div>
          <CustomerList
            ref={(node) => (this.customerTable = node)}
            titleDescription={tableTips}
            onShowCustomer={(id) => router.push(`/list/id=${id}`)}
            filters={filters}
            simpleSearchQuery={query}
            filtered={filtered}
            titleRight={{ column: true }}
            disableQueryOptimization={this.rights.disableQueryOptimization}
            getColumns={this.getColumns}
            loadWithOutFilter={CustomerService.quickQuery}
            loadWithOutFilterGetTotal={CustomerService.quickCount}
            updateTotal={(total) => this.setState({ totalResult: total })}
            simpleMode={simpleMode}
            rights={rights}
            showDialog={this.showChidDialog}
          />
        </Layout.Content>
        {id && (
          <Detail {...this.props} id={id} onDelete={this.onDelete} onBack={this.onBackFromDetail} />
        )}
        {this.renderDialog(dialog)}
      </>
    );
  }
}

if (module.hot) {
  module.hot.accept();
}
