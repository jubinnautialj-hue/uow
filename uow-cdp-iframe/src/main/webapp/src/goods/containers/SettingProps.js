import React, { Component } from 'react';
import { Table, Card, Layout, message } from '@convertlab/c-design';

import { connectComponent } from '../store/reduxUtility';
import { TYPE_TITLE, getGoodsPropsFilters } from '../constants';
import UdfForm from '../components/UdfForm';
import DeletePropsDialog from '../components/DeletePropsDialog';
import { urls } from '@convertlab/ui-common';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

var GoodsService = require('@convertlab/ui-common').service.goods.goods;

const propertyDuplicate = (data, record, key) => data.find((item) => item[key] === record[key]);

const TableButton = Table.TableButton;

class SettingProps extends Component {
  constructor(props) {
    super(props);

    this.state = {
      loading: false,
      comfirmLoading: false,
      dialogType: null,
      dialogVisible: false,
      dialogArgs: {
        udf: undefined,
        forUpdate: false,
      },
      maximum: 200,
      dataList: [],
      rightBtns: [],
    };

    this.Dialog = {
      editor: UdfForm,
      delete: DeletePropsDialog,
    };
  }

  componentDidMount() {
    this.renderMainMenu();
    this.updateList();
  }

  componentWillUnmount() {
    this.props.setMainMenu({
      title: null,
      rightBtns: [],
    });
  }

  updateList = () => {
    const {
      goods: { props = [] },
      setGoodsProps,
    } = this.props;
    if (props.length > 0) {
      return this.updateStateList(props);
    }

    this.setState({
      loading: true,
    });
    GoodsService.getGoodsMetas('goods')
      .then((res) => {
        if (!res.error) {
          setGoodsProps(res.rows);
          this.updateStateList(res.rows);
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

  updateStateList = (rows) => {
    let list = rows.map((v) => v).reverse();
    let customPorpNum = list.filter((item) => !item.isSystemMeta).length;
    list = list.filter((item) => item.inDetailView);
    this.setState({
      dataList: list,
      maximum: 200 - customPorpNum,
    });
  };

  renderMainMenu = () => {
    const { setMainMenu } = this.props;
    let title = `${GOODS_DISPLAY.name}属性设置`;
    let rightBtns = [];
    rightBtns.push({
      text: '新建',
      icon: 'plus-circle-o',
      disabled: false,
      onClick: () =>
        this.setState({
          dialogType: 'editor',
          dialogVisible: true,
          dialogArgs: {
            udf: undefined,
            forUpdate: false,
            maximum: this.state.maximum,
            confirmLoading: this.state.confirmLoading,
            onSave: this.onSave,
            modalTitle: `新建${GOODS_DISPLAY.name}属性`,
          },
        }),
    });

    this.setState({
      rightBtns,
    });
    setMainMenu({
      title,
    });
  };

  getColumns = () => {
    const columns = [
      {
        title: '属性名称',
        dataIndex: 'label',
      },
      {
        title: '属性类型',
        dataIndex: 'type',
        key: 'type',
        render: (type) => {
          if (type) {
            return TYPE_TITLE[type] || TYPE_TITLE['Text'];
          }
          return '';
        },
      },
      {
        title: '属性ID',
        dataIndex: 'name',
      },
      {
        title: '操作',
        render: (record) => {
          const buttons = [
            {
              text: '编辑',
              icon: 'edit',
              disabled: record.isSystemMeta,
              onClick: () => this.showEdit(record),
            },
            {
              text: '删除',
              danger: true,
              icon: 'delete',
              disabled: record.isSystemMeta,
              onClick: () => this.showDelete(record),
            },
          ];
          return <TableButton buttons={buttons} />;
        },
      },
    ];
    return columns;
  };

  showEdit = (item) => {
    const { maximum } = this.state;
    this.setState({
      dialogType: 'editor',
      dialogVisible: true,
      dialogArgs: {
        udf: item,
        forUpdate: true,
        maximum: maximum,
        onSave: this.onSave,
        modalTitle: `新建${GOODS_DISPLAY.name}属性`,
      },
    });
  };

  showDelete = (record) => {
    const filters = getGoodsPropsFilters(record.attr || record.name, record.innerType);
    const params = { filters };

    this.setState({
      dialogType: 'delete',
      dialogVisible: true,
      dialogArgs: {
        title: `删除${GOODS_DISPLAY.name}属性`,
        message: null,
        loading: true,
        onConfirm: () => this.onDelete(record),
        onClose: this.closeDialog,
      },
    });

    GoodsService.getList({ page: 1, rows: 1, needTotal: true, columns: 'id' }, params).then(
      (res) => {
        if (res.error) return;
        const { dialogArgs } = this.state;
        dialogArgs.message = res.records
          ? `已有 ${res.records} 个${GOODS_DISPLAY.name}该属性不为空，删除可能存在风险，仍要删除吗？`
          : `所有${GOODS_DISPLAY.name}该属性都是空值，确定要删除吗？`;
        dialogArgs.loading = false;
        this.setState({ dialogArgs });
      }
    );
  };

  onDelete = (record) => {
    this.setState({ confirmLoading: true });
    GoodsService.delGoodsMetas('goods', record).then((res) => {
      this.setState({ confirmLoading: false });
      if (res.error) {
        message.error('操作失败');
        return;
      }

      let { dataList } = this.state;
      dataList = dataList.filter((item) => item !== record);

      const list = dataList.map((v) => v).reverse();
      this.props.setGoodsProps(list);
      this.setState({ dataList });
      this.closeDialog();
      message.success('操作成功');
    });
  };

  onSave = (data) => {
    const { dataList } = this.state;
    if (!data.forUpdate) {
      if (propertyDuplicate(dataList, data, 'label')) {
        message.warning('属性名称和已有属性名称重名');
        return false;
      }
      if (propertyDuplicate(dataList, data, 'name')) {
        message.warning('属性ID和已有的属性ID重名');
        return false;
      }
    } else {
      if (dataList.find((item) => item.label === data.label && item.name !== data.name)) {
        message.warning('属性名称和已有属性名称重名');
        return false;
      }
    }

    let params = {
      name: data.name,
      label: data.label,
      type: data.type,
      showInTimeline: true,
      showInFilter: true,
      showInFlow: true,
      isSystemMeta: false,
    };
    if (params.type === 'Number') {
      params.innerType = 'Integer';
    } else if (params.type === 'Text') {
      params.innerType = 'String';
    } else {
      params.innerType = data.type;
    }

    this.setState({ confirmLoading: true });

    GoodsService.setGoodsMetas('goods', params)
      .then((res) => {
        if (!res.error) {
          this.setState({ dialogVisible: false });
          message.success('保存成功');
          this.updateStateList(res.rows);
          this.props.setGoodsProps(res.rows);
        } else {
          message.error('保存失败');
        }
        this.setState({ confirmLoading: false });
      })
      .catch((err) => {
        message.error('保存失败');
        this.setState({ confirmLoading: false });
      });
  };

  closeDialog = () => {
    this.setState({
      dialogVisible: false,
      dialogType: null,
      dialogArgs: {},
    });
  };

  render() {
    const {
      loading,
      dialogType,
      dialogVisible,
      dialogArgs = {},
      confirmLoading,
      dataList,
      rightBtns,
    } = this.state;
    const Dialog = this.Dialog[dialogType];

    return (
      <Layout.Content>
        {dialogVisible && Dialog && (
          <Dialog {...dialogArgs} onClose={this.closeDialog} confirmLoading={confirmLoading} />
        )}
        <Card className="mb20">
          <p>
            在用商品属性是描述客户正在用使用的这款商品的一些基本信息，
            比如商品的名称、品牌、品类、成交价格、购买时间等等。（点击查看
            <a href={`${urls.help}?helpPath=/hc/kb/article/1285393`} target="_blank">
              详细说明
            </a>
            ）
          </p>
        </Card>
        <Table
          title={`${GOODS_DISPLAY.name}属性列表`}
          rowKey="id"
          loading={loading}
          columns={this.getColumns()}
          dataSource={dataList}
          tableActions={rightBtns}
        />
      </Layout.Content>
    );
  }
}

export default connectComponent({
  component: SettingProps,
  stateProps: ['goods'],
  actionProps: ['setMainMenu', 'setGoodsProps'],
});
