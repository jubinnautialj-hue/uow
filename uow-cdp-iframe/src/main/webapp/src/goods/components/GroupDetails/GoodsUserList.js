import React, { Component } from 'react';
import { Table, Avatar } from '@convertlab/c-design';
import { Avatar as CL_Avatar } from '@convertlab/ui-common';
import { CheckImgExists, GROUP_STATUS } from '../../constants';
var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

export default class GoodsUserList extends Component {
  componentWillMount() {
    this.state = {
      dataList: [],
      columnProps: [],
      loading: false,
      total: 0,
      page: 1,
      loadingCol: true,
    };
    this.goodsMap = {};
    this.customerMap = {};
  }

  componentDidMount() {
    this.getColumnProps();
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
      this.getDataList();
    }
  }

  getColumnProps = () => {
    GoodsService.getGoodsMetas('user').then((res) => {
      if (res.error) return;
      const columnProps = res.rows.filter((item) => item.inDetailView);
      this.setState(
        {
          columnProps,
        },
        this.getDataList
      );
    });
  };

  getDataList = (page = this.state.page) => {
    const { isStatic, groupId } = this.props;
    const { columnProps } = this.state;
    const columns = ['id', 'customerId', 'goodsId'].concat(columnProps.map((item) => item.name));
    const data = {
      columns: columns,
      page: page,
      rows: 10,
      sinceId: 0,
      needTotal: true,
    };
    if (isStatic) data.staticList = `${groupId}`;
    else data.dynamicList = `${groupId}`;
    this.setState({ loading: true });
    GoodsService.group.getGoodsUser(data).then((res) => {
      this.setState({ loading: false });
      if (res.error || !res.rows) return;
      this.setState({
        total: res.records,
        dataList: res.rows,
      });
      let goodsIds = new Set();
      let customerIds = new Set();
      res.rows.forEach((item, index) => {
        goodsIds.add(item.goodsId);
        customerIds.add(item.customerId);
      });
      this.getCustomerInfo(Array.from(customerIds));
      this.getGoodsInfo(Array.from(goodsIds));
    });
  };

  getCustomerInfo = (idList) => {
    GoodsService.getCustomers(idList).then((res) => {
      if (res.error) return;
      this.customerMap = {};
      res.rows.map((r) => {
        this.customerMap[r.id] = r;
      });
      this.setState({});
    });
  };

  getGoodsInfo = (idList) => {
    const data = {
      idList,
    };
    GoodsService.getList({}, data).then((res) => {
      if (res.error) return;
      this.goodsMap = {};
      res.rows.map((r) => {
        if (r.img)
          CheckImgExists(r.img, null, () => {
            r.img = null;
            this.setState({});
          });

        this.goodsMap[r.id] = r;
      });
    });
  };

  onTableChange = (pagination, filters, sorter) => {
    this.setState(
      {
        page: pagination.current,
      },
      () => this.getDataList(pagination.current)
    );
  };

  goGoodsDetail = (record) => {
    window.open(`/application/goods/index.html#/list/id=${record.idStr}`, '_blank');
  };

  goCustomerDetail = (id) => {
    window.open(`/application/customer/index.html#/list/id=${id}`, '_blank');
  };

  getColumns = () => {
    const { columnProps } = this.state;

    let resColumns = columnProps.map((item) => {
      return {
        title: item.label,
        dataIndex: item.name,
        render: (value, record) => {
          if (item.type === 'DateTime' && value) {
            return moment(value).format('YYYY-MM-DD HH:mm:ss');
          } else if (item.type === 'Date' && value) {
            return moment(value).format('YYYY-MM-DD');
          }
          return value;
        },
      };
    });

    let columns = [
      {
        title: GOODS_DISPLAY.name,
        dataIndex: 'goodsId',
        fixed: 'left',
        width: 160,
        render: (id, record) => {
          const item = this.goodsMap[id] || {};
          return (
            <div className="goods-avatar">
              <Avatar size="xSmall" src={item.img || '/img/shangpin_default.jpg'} />
              <a onClick={() => this.goGoodsDetail(item)} className="f-toe" style={{ width: 100 }}>
                {item.name}
              </a>
            </div>
          );
        },
      },
      {
        title: '客户',
        dataIndex: 'customerId',
        fixed: 'left',
        width: 200,
        render: (id, record) => {
          const item = this.customerMap[id] || {};
          return (
            <div title={item.displayName || '佚名'}>
              <CL_Avatar {...item} onShowCustomer={this.goCustomerDetail} />
            </div>
          );
        },
      },
      ...resColumns,
    ];

    return columns;
  };

  render() {
    const { style } = this.props;
    const { page, dataList, columnProps, total, loading } = this.state;

    return (
      <Table
        title={`共${total}条关联关系`}
        rowKey="id"
        loading={loading}
        columns={this.getColumns()}
        dataSource={dataList}
        onChange={this.onTableChange}
        pagination={{
          total: total,
          current: page,
        }}
        scroll={{ x: (columnProps.length + 2) * 120 }}
        style={style}
      />
    );
  }
}
