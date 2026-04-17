import React, { Component } from 'react';
import { withRouter } from 'react-router';
import { connectComponent } from '../store/reduxUtility';
import {
  Table,
  Row,
  Col,
  Icon,
  Button,
  Spin,
  Input,
  Card,
  Layout,
  message,
  Avatar,
} from '@convertlab/c-design';
import moment from 'moment';

import { MainMenu, ColumnSelector } from '@convertlab/ui-common';
import SideBar from '../components/SideBar';
import CustomerGroupDialog from '../components/List/CustomerGroupDialog';
import StaticGroupDialog from '../components/List/StaticGroupDialog';
import SmartGroupDialog from '../components/List/SmartGroupDialog';
import NewGoodsDialog from '../components/List/NewGoodsDialog';
import { CommodityCategory, SimpleSearchFilters, CheckImgExists } from '../constants';
import './List.less';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

var Filters = require('@convertlab/ui-common').filter.Filters;
var GoodsService = require('@convertlab/ui-common').service.goods.goods;
const MustColumn = ['id', 'img', 'name'];
const TableButton = Table.TableButton;

class List extends Component {
  constructor(props) {
    super(props);

    this.state = {
      loading: false,
      simpleMode: false,
      dialogType: null,
      dialogVisible: false,
      dialogArgs: {},
      dataList: [],
      groupList: [],
      columnProps: [],
      targetKeys: [],
      page: 1,
      total: 0,
      tableTotal: 0,
      query: '',
      filters: {},
      loadingCol: true,
      rightBtns: [],
    };

    this.dialogs = {
      CustomeGroup: CustomerGroupDialog,
      StaticGroup: StaticGroupDialog,
      SmartGroup: SmartGroupDialog,
      NewGoods: NewGoodsDialog,
    };
  }

  componentDidMount() {
    const { fetchFilterData } = this.props;
    fetchFilterData(true);

    Promise.all([this.getListCol(), this.getColumnProps()]).then(([targetKeys, columnProps]) => {
      if (!targetKeys || !columnProps) return false;
      const tableColumnProps = targetKeys.map((key) => {
        return columnProps.find((item) => item.name === key) || {};
      });
      this.setState({
        tableColumnProps,
      });
    });

    this.renderMainMenu();
    this.getGoodsGroupList();
  }

  componentWillReceiveProps(nextProps) {
    if (!this.props.refresh && nextProps.refresh) {
      setTimeout(() => this.fetchGoodsList({ filters: this.state.filters }), 500);
    }
  }

  componentWillUnmount() {
    this.props.setMainMenu({
      title: undefined,
    });
  }

  renderMainMenu = () => {
    const { rights } = this.props;
    let rightBtns = [];
    rights('goods.goods.create') &&
      rightBtns.push({
        text: '新建',
        icon: 'plus-circle-o',
        onClick: () =>
          this.openDialog('NewGoods', {
            onConfirm: () => {
              this.fetchGoodsList({ filters: this.state.filters });
            },
          }),
      });

    this.setState({
      rightBtns,
    });
  };

  getListCol = () => {
    return GoodsService.getListColumn().then((res) => {
      let targetKeys;
      if (!res.error) {
        targetKeys = res.rows.map((r) => r.name);
        this.setState(
          {
            targetKeys,
          },
          this.getFiltersFromQuery
        );
      }

      this.setState({ loadingCol: false });
      return targetKeys;
    });
  };

  getColumnProps = () => {
    return GoodsService.getGoodsMetas('goods').then((res) => {
      if (res.error) return;
      let columnProps = res.rows.filter((item) => item.inDetailView);

      this.setState({
        columnProps,
      });
      return columnProps;
    });
  };

  getFiltersFromQuery = () => {
    const { filters } = this.props.location.query;

    if (filters) {
      try {
        this.setState(
          {
            filters: JSON.parse(filters),
            simpleMode: false,
          },
          () => {
            this.fetchGoodsList({ filters: JSON.parse(filters) });
          }
        );
      } catch (error) {
        console.log(error);
      }
    } else {
      this.onSearchWithQuery();
    }
  };

  getGoodsGroupList = () => {
    let data = {
      rows: 9999,
      page: 1,
    };
    GoodsService.group.getList(data).then((res) => {
      if (!res.error) {
        this.setState({
          groupList: res.rows,
        });
      }
    });
  };

  goDetail = (record) => {
    this.props.router.push(`/list/id=${record.idStr}?name=${record.name || ''}`);
  };

  getColumns = (props = []) => {
    props = props.filter((p) => p.name);
    let resColumns = props.map((item) => {
      return {
        title: item.label,
        dataIndex: item.name,
        render: (value, record) => {
          if (item.type === 'DateTime') {
            return value && moment(value).format('YYYY-MM-DD HH:mm:ss');
          } else if (item.type === 'Date') {
            return value && moment(value).format('YYYY-MM-DD');
          }
          return value;
        },
      };
    });

    let columns = [
      {
        title: `${GOODS_DISPLAY.name}`,
        dataIndex: 'goods',
        render: (name, record) => {
          return (
            <div className="goods-avatar">
              <Avatar size="xSmall" src={record.img || '/img/shangpin_default.jpg'} />
              <a onClick={() => this.goDetail(record)}>{record.name}</a>
            </div>
          );
        },
      },
      ...resColumns,
    ];

    const { rights } = this.props;
    if (rights('goods.goods.delete')) {
      columns.push({
        title: '操作',
        dataIndex: 'operation',
        render: (value, record) => {
          const buttons = [
            {
              icon: 'delete',
              danger: true,
              text: '删除',
              popUp: {
                title: `确认要删除该${GOODS_DISPLAY.name}吗?`,
                onConfirm: () => this.deleteGoods(record),
              },
            },
          ];
          return <TableButton buttons={buttons} />;
        },
      });
    }
    return columns;
  };

  deleteGoods = async (record) => {
    const delRes = await GoodsService.goods.delete(record.id);
    if (delRes.error) {
      message.error(`删除${GOODS_DISPLAY.name}失败`);
      return;
    } else {
      message.success(`成功删除${GOODS_DISPLAY.name}`);
      setTimeout(() => this.fetchGoodsList({ filters: this.state.filters }), 1000);
    }
  };

  onSearchWithQuery = (page = this.state.page, query = this.state.query) => {
    let data = { filters: undefined };

    if (query) data.filters = SimpleSearchFilters(query);

    this.setState({ page, query }, () => {
      this.fetchGoodsList(data);
    });
  };

  onSearchWithFilter = () => {
    const filters = this.filter.onConfirm();

    if (filters) {
      this.setState({ filters }, () => {
        this.setState({ page: 1 }, () => this.fetchGoodsList({ filters }));
      });
    }
  };

  fetchGoodsList = (data) => {
    const { targetKeys = [], page, tableTotal } = this.state;
    let columns = Array.from(new Set(MustColumn.concat(targetKeys)));
    let urlData = {
      page: page,
      needTotal: true,
      rows: 10,
      columns: columns,
    };
    this.setState({ loading: true });
    GoodsService.getList(urlData, data)
      .then((res) => {
        if (!res.error) {
          res.rows.map((r) => {
            if (r.img)
              CheckImgExists(r.img, null, () => {
                r.img = null;
                this.setState({});
              });
          });

          this.setState({
            dataList: res.rows,
            total: res.records || 0,
          });

          const newTotal = (page + 5) * 10;
          if (newTotal < res.records && newTotal > tableTotal) {
            this.setState({
              tableTotal: newTotal,
            });
          } else if (newTotal > res.records) {
            this.setState({
              tableTotal: res.records,
            });
          }
        }
        this.setState({
          loading: false,
        });
      })
      .catch((err) => {
        this.setState({
          loading: false,
        });
      });
  };

  onChangeMode = (e) => this.setState({ simpleMode: !this.state.simpleMode });

  openDialog = (dialogType, dialogArgs = {}) => {
    this.setState({
      dialogVisible: true,
      dialogArgs,
      dialogType,
    });
  };

  renderButtons = () => {
    const { rights } = this.props;

    const buttons = [];
    if (rights('goods.goods.write')) {
      buttons.push({
        onClick: () => {
          let filters = this.filter.onConfirm();
          if (!filters) return;
          this.openDialog('StaticGroup', {
            groupList: this.state.groupList,
            filters,
          });
        },
        text: '添加到静态群组',
      });
      buttons.push({
        onClick: () => {
          let filters = this.filter.onConfirm();
          if (!filters) return;
          this.openDialog('SmartGroup', {
            groupList: this.state.groupList,
            filters,
          });
        },
        text: '保存为智能群组',
      });
    }

    buttons.push({
      onClick: this.onSearchWithFilter,
      text: '查询',
      primary: true,
    });
    // buttons.push({
    //     onClick: () => this.openDialog("CustomeGroup"),
    //     text: '将关联的客户加入客户群组'
    // });

    return buttons.map((b, index) => (
      <Button key={index} onClick={b.onClick} primary={b.primary} danger={b.danger}>
        {b.text}
      </Button>
    ));
  };

  onTableChange = (pagination) => {
    const { simpleMode, filters, query, total } = this.state;

    if (!simpleMode || query) {
      if (pagination.pageSize * pagination.current > 10000) {
        message.warn('带有查询参数时, 最多只能查看前10000条数据，请缩小查询范围！', 6);
        return;
      }
    }

    if (simpleMode) {
      this.onSearchWithQuery(pagination.current);
    } else {
      this.setState(
        {
          page: pagination.current,
        },
        () => this.fetchGoodsList({ filters })
      );
    }
  };

  renderSimpleSearch = () => {
    return (
      <Card
        className={'customer-filter'}
        title={
          <span className="cl-icon-text">
            <Icon type="search" />
            <span>简单筛选</span>
          </span>
        }
        extra={
          <Button onClick={this.onChangeMode} type={'link'} primary icon="rocket">
            前往高级筛选
          </Button>
        }
      >
        <div className={'simple-area'}>
          <Input.Search
            placeholder="搜索名称,唯一识别码"
            onSearch={(value) => this.onSearchWithQuery(1, value.trim())}
          />
        </div>
      </Card>
    );
  };

  renderFilterSearch = () => {
    const { filters } = this.state;
    const {
      filter: { metas, loading = true },
    } = this.props;

    return (
      <Card
        className={'customer-filter'}
        title={
          <span className="cl-icon-text">
            <Icon type="rocket" />
            <span>高级筛选</span>
          </span>
        }
        extra={
          <Button type="link" icon="rollback" onClick={this.onChangeMode}>
            返回简单筛选
          </Button>
        }
        actions={!loading && this.renderButtons()}
      >
        {CommodityCategory && (
          <div>
            {loading ? (
              <Spin />
            ) : (
              <Filters
                categories={CommodityCategory} //第一层
                metas={metas} //第二层
                filters={filters}
                ref={(node) => (this.filter = node)}
                getFilter={() => ({
                  category: 'goods.prop',
                  property: 'name',
                  parameter: {
                    operator: 'not_empty',
                  },
                })}
                handlerProps={{
                  udo: {
                    tableName: "goods",
                    objId: "goods",
                    columnName: "goods_id",
                  },
                }}
              />
            )}
          </div>
        )}
      </Card>
    );
  };

  onChangeColumn = ({ targetKeys }) => {
    const params = targetKeys.map((key) => ({ name: key }));
    GoodsService.setListColumn(params)
      .then((res) => {
        if (!res.error) {
          const { columnProps } = this.state;
          const tableColumnProps = targetKeys.map((key) => {
            return columnProps.find((item) => item.name === key) || {};
          });

          this.setState(
            {
              targetKeys,
              tableColumnProps,
            },
            this.onSearchWithQuery
          );
        } else {
          message.error('设置出错');
        }
      })
      .catch((err) => {
        message.error('设置出错');
      });
  };

  render() {
    const {
      page,
      total,
      tableTotal,
      loading,
      simpleMode,
      dialogType,
      dialogVisible,
      dialogArgs,
      dataList,
      tableColumnProps = [],
      columnProps,
      targetKeys,
      loadingCol,
      rightBtns,
    } = this.state;

    const { className } = this.props;
    const Dialog = this.dialogs[dialogType] || null;
    const tableActions = [];
    if (!loadingCol) {
      const dataSource = columnProps.map((p) => {
        return {
          key: p.name,
          label: p.label,
          // description: 'nothing',
          disabled: false,
        };
      });
      tableActions.push(
        <ColumnSelector
          sourceName={`属性`}
          targetName="列名"
          targetKeys={targetKeys}
          onSelect={this.onChangeColumn}
          dataSource={dataSource}
          maxCols={6}
          fixedOptions={{ key: 'goods', label: GOODS_DISPLAY.name, disabled: true }}
        />
      );
    }

    return (
      <Layout.Content className={className}>
        <div className="goods-list">
          {dialogVisible && (
            <Dialog
              {...dialogArgs}
              onClose={() =>
                this.setState({
                  dialogVisible: false,
                })
              }
            />
          )}
          {simpleMode ? this.renderSimpleSearch() : this.renderFilterSearch()}
          <Table
            title={`共${total}个${GOODS_DISPLAY.name}`}
            rowKey="idStr"
            loading={loading}
            columns={this.getColumns(tableColumnProps)}
            dataSource={dataList}
            onChange={this.onTableChange}
            className="good-list-table"
            pagination={{
              total: tableTotal,
              current: page,
              showTotal: (_, range) =>
                `共${total}个${GOODS_DISPLAY.name}, 第${range[0]}-${range[1]}条数据`,
            }}
            tableActions={[...tableActions, ...rightBtns]}
          />
        </div>
      </Layout.Content>
    );
  }
}

export default connectComponent({
  component: withRouter(List),
  stateProps: ['filter', 'rights'],
  actionProps: ['setMainMenu', 'fetchFilterData'],
});
