import { message, Table, Row, Col } from '@convertlab/c-design';
import { Avatar, service, urls, util } from '@convertlab/ui-common';
import React, { Component } from 'react';
import LinkUserDialog from '../../../goods/components/Details/LinkUserDialog';
const GoodsService = service.goods.goods;
const { GOODS_DISPLAY } = util;

const MustColumn = ['id', 'goodsId', 'customerId'];
const CheckImgExists = (imgUrl, success, err) => {
  let ImgObj = new Image(); //判断图片是否存在
  ImgObj.onload = function () {
    success && success(ImgObj);
  };
  ImgObj.onerror = function () {
    err && err(ImgObj);
  };
  ImgObj.src = imgUrl;
};

export default class GoodsList extends Component {
  componentWillMount() {
    this.state = {
      dataList: [],
      columnProps: [],
      loading: false,
      showLinkUser: false,
    };

    this.goodsMap = {};
  }

  componentDidMount() {
    this.getData();
  }

  getColumnProps = async () => {
    let res = await GoodsService.getGoodsMetas('user');

    if (!res.error) {
      let columnProps = res.rows.filter((item) => item.inDetailView);

      return columnProps;
    }
    return false;
  };

  getData = async () => {
    const { id } = this.props;

    let metas = await this.getColumnProps();
    if (!metas) return false;
    let columns = metas
      .map((item) => item.name)
      .concat(MustColumn)
      .join(',');

    this.setState({ loading: true });
    const relateRes = await GoodsService.getCustomerGoods(id, { columns });
    if (relateRes.error || relateRes.rows.length < 1) {
      this.setState({ columnProps: metas, dataList: [], loading: false });
      return;
    }

    let goodsIds = new Set();
    relateRes.rows.forEach((item, index) => {
      goodsIds.add(item.goodsIdStr);
    });
    this.getGoodsInfo(Array.from(goodsIds));

    this.setState({
      columnProps: metas,
      dataList: relateRes.rows,
      loading: false,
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

  goDetail = (goodsIdStr) => {
    window.open(`${urls.goods}#/list/id=${goodsIdStr}`, '_blank');
  };

  deleteLinkUser = (record) => {
    GoodsService.relation.delete(record.idStr).then((data) => {
      if (data.success) {
        message.success('解除关联关系成功');
        setTimeout(this.getData, 1000);
      } else {
        message.error('解除关联关系失败');
      }
    });
  };

  getColumns = (props = []) => {
    const resColumns = props.map((item) => {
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

    const columns = [
      {
        title: GOODS_DISPLAY.name,
        dataIndex: 'goods',
        width: 200,
        fixed: 'left',
        render: (name, record) => {
          const item = this.goodsMap[record.goodsIdStr] || {};
          return (
            <Avatar
              img={item.img || '/img/shangpin_default.jpg'}
              displayName={item.name}
              id={record.goodsIdStr}
              onShowCustomer={() => this.goDetail(record.goodsIdStr)}
            />
          );
        },
      },
      ...resColumns,
      {
        title: '操作',
        key: 'operation',
        fixed: 'right',
        width: 100,
        render: (_, record) => {
          return (
            <Table.TableButton
              buttons={[
                {
                  icon: 'edit',
                  text: '编辑',
                  onClick: () => {
                    this.setState({ showLinkUser: true, linkUser: record });
                  },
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
              ]}
            />
          );
        },
      },
    ];

    return columns;
  };

  render() {
    const { dataList, loading, columnProps, showLinkUser, linkUser } = this.state;
    const tableColumnProps = columnProps;
    const { id, rights } = this.props;

    return (
      <>
        <Table
          tableActions={[
            rights('goods.goods.write') && {
              icon: 'plus-circle',
              text: `添加关联${GOODS_DISPLAY.name}`,
              onClick: () => {
                this.setState({ showLinkUser: true, linkUser: {} });
              },
            },
          ]}
          title={`共${dataList.length}个${GOODS_DISPLAY.name}`}
          rowKey="id"
          loading={loading}
          columns={this.getColumns(tableColumnProps)}
          dataSource={dataList}
          scroll={{ x: (tableColumnProps.length + 2) * 120 }}
        />
        {showLinkUser && (
          <LinkUserDialog
            type="goods"
            linkUser={linkUser}
            goodsMap={this.goodsMap}
            customerId={id}
            list={dataList}
            onConfirm={this.getData}
            onClose={() => this.setState({ showLinkUser: false })}
          />
        )}
      </>
    );
  }
}
