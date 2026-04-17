import React, { Component } from 'react';
import { Table, Row, Col, Avatar } from '@convertlab/c-design';
import { ColumnSelector } from '@convertlab/ui-common';
import { getGoodsGroupFilters, CheckImgExists, GROUP_STATUS } from '../constants';

var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

const MustColumn = ['id', 'img', 'name'];
export default class GoodsList extends Component {
  componentWillMount() {
    this.state = {
      dataList: [],
      columnProps: [],
      targetKeys: [],
      loading: true,
      total: 0,
      page: 1,
      loadingCol: true,
    };
  }

  componentDidMount() {
    this.getColumnProps();
    this.getListCol();
  }

  componentWillReceiveProps(nextPorps) {
    if (
      this.props.status === GROUP_STATUS.processing &&
      nextPorps.status === GROUP_STATUS.processed
    ) {
      this.getDataList();
    }
  }

  getColumnProps = () => {
    GoodsService.getGoodsMetas('goods').then((res) => {
      if (res.error) return;
      let columnProps = res.rows.filter((item) => item.inDetailView);

      this.setState({
        columnProps,
      });
    });
  };

  getListCol = () => {
    GoodsService.getListColumn().then((res) => {
      if (!res.error) {
        const targetKeys = res.rows.map((r) => r.name);
        this.setState(
          {
            targetKeys,
          },
          this.getDataList
        );
      }
      this.setState({ loadingCol: false });
    });
  };

  getDataList = (page = this.state.page) => {
    const { targetKeys = [] } = this.state;
    const columns = Array.from(new Set(MustColumn.concat(targetKeys)));
    const { groupId, isStatic } = this.props;
    const urlData = {
      rows: 10,
      page,
      needTotal: true,
      columns: columns.join(','),
    };

    if (!this.state.loading) this.setState({ loading: true });
    this.setState({ page });
    const data = { filters: getGoodsGroupFilters(groupId, 'goods.list', isStatic) };
    GoodsService.getList(urlData, data).then((res) => {
      if (!res.error) {
        res.rows.map((r) => {
          CheckImgExists(r.img, null, () => {
            r.img = null;
            this.setState({});
          });
        });
        this.setState({
          dataList: res.rows,
          total: res.records,
        });
        this.props.updateTotal && this.props.updateTotal(res.records);
      }
      this.setState({ loading: false });
    });
  };

  onTableChange = (pagination, filters, sorter) => {
    const { pageSize } = this.state;

    this.setState(
      {
        page: pagination.current,
      },
      () => this.getDataList(pagination.current)
    );
  };

  goDetail = (record) => {
    window.open(`/application/goods/index.html#/list/id=${record.idStr}`, '_blank');
  };

  getColumns = (props = []) => {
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
        title: 'Vehicle',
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

    return columns;
  };

  onChangeColumn = (targetKeys) => {
    const params = targetKeys.map((key) => ({ name: key }));
    GoodsService.setListColumn(params)
      .then((res) => {
        if (!res.error) {
          this.setState({ targetKeys }, this.getDataList);
        } else {
          message.error('设置出错');
        }
      })
      .catch((err) => {
        message.error('设置出错');
      });
  };

  renderTableTitle = () => {
    return (
      <Row className="cl-panel-head">
        <Col span={12} className="cl-panel-head-title">
          <span>
            共{total}个{GOODS_DISPLAY.name}
          </span>
        </Col>
        {}
      </Row>
    );
  };

  render() {
    const { style, enableChangeColumn } = this.props;
    const { page, dataList, total, loading, columnProps, targetKeys, loadingCol } = this.state;
    const tableColumnProps = columnProps.filter((p) => !!~targetKeys.indexOf(p.name));

    const dataSource = columnProps.map((p) => {
      return {
        key: p.name,
        title: p.label,
        disabled: false,
      };
    });
    const tableActions = [];
    if (enableChangeColumn && !loadingCol) {
      tableActions.push(
        <ColumnSelector
          sourceName={`属性`}
          targetName="列名"
          targetKeys={targetKeys}
          dataSource={dataSource}
          onSelect={this.onChangeColumn}
          maxCols={6}
          fixedOptions={{ key: 'goods', label: GOODS_DISPLAY.name, disabled: true }}
        />
      );
    }

    return (
      <Table
        title={`共${total}个Vehicle`}
        tableActions={tableActions}
        rowKey="id"
        loading={loading}
        columns={this.getColumns(tableColumnProps)}
        dataSource={dataList}
        onChange={this.onTableChange}
        pagination={{
          total: total,
          current: page,
        }}
        style={style}
      />
    );
  }
}
