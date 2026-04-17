import React, { Component } from 'react';
import { Table, Card, Layout, message } from '@convertlab/c-design';

import { connectComponent } from '../store/reduxUtility';
import { TYPE_TITLE, getGoodsUserFilters } from '../constants';
import UdfForm from '../components/UdfForm';
import DeletePropsDialog from '../components/DeletePropsDialog';
import { urls } from '@convertlab/ui-common';
const TableButton = Table.TableButton;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

var ListService = require('@convertlab/ui-common').service.meta.list;
var GoodsService = require('@convertlab/ui-common').service.goods.goods;
const propertyDuplicate = (data, record, key) => data.find((item) => item[key] === record[key]);

class SettingOthers extends Component {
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
      maximum: 10,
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
    });
  }

  updateList = () => {
    const {
      goods: { relations = [] },
      setGoodsRelations,
    } = this.props;
    if (relations.length > 0) {
      return this.updateStateList(relations);
    }

    this.setState({
      loading: true,
    });
    GoodsService.getGoodsMetas('user')
      .then((res) => {
        if (!res.error) {
          setGoodsRelations(res.rows);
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
      maximum: 10 - customPorpNum,
    });
  };

  renderMainMenu = () => {
    const { setMainMenu } = this.props;
    let title = `${GOODS_DISPLAY.name}关联关系`;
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
            modalTitle: '新建关联关系',
            onSave: this.onSave,
            maximum: this.state.maximum,
            confirmLoading: this.state.confirmLoading,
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
        title: '关联关系',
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
    this.setState({
      dialogType: 'editor',
      dialogVisible: true,
      dialogArgs: {
        udf: item,
        forUpdate: true,
        modalTitle: '编辑关联关系',
        onSave: this.onSave,
        maximum: this.state.maximum,
        confirmLoading: this.state.confirmLoading,
      },
    });
  };

  showDelete = (record) => {
    this.setState({
      dialogType: 'delete',
      dialogVisible: true,
      dialogArgs: {
        title: '删除关联关系',
        message: '已有 3 个客户的属性不为空，删除可能存在风险，仍要删除吗？',
        loading: true,
        onConfirm: () => this.onDelete(record),
        onClose: this.closeDialog,
      },
    });

    const filters = getGoodsUserFilters(record.attr || record.name);
    const params = { filters };
    ListService.previewCount(params).then((count) => {
      if (count.error) return;
      const { dialogArgs } = this.state;
      dialogArgs.message = count
        ? `已有 ${count} 个客户存在该关联关系，删除可能存在风险，仍要删除吗？`
        : '所有客户都不存在该关联关系，确定要删除吗？';
      dialogArgs.loading = false;
      this.setState({ dialogArgs });
    });
  };

  onDelete = (record) => {
    this.setState({ confirmLoading: true });
    GoodsService.delGoodsMetas('user', record).then((res) => {
      this.setState({ confirmLoading: false });
      if (res.error) {
        message.error('操作失败');
        return;
      }

      let { dataList } = this.state;
      dataList = dataList.filter((item) => item !== record);

      const list = dataList.map((v) => v).reverse();
      this.props.setGoodsRelations(list);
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
    GoodsService.setGoodsMetas('user', params)
      .then((res) => {
        if (!res.error) {
          this.setState({ dialogVisible: false });
          message.success('保存成功');
          this.updateStateList(res.rows);
          this.props.setGoodsRelations(res.rows);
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
            关联关系是描述客户与正在用使用的这款商品的关联关系，以汽车为例，关联关系字段可能有【角色】、【状态】、【使用时长】，汽车A关联了2个客户（甲和乙），
            甲与A的关联关系是：角色=车主，状态=有效，使用时长=3年，乙与A的关联关系是：角色=司机，状态=无效，使用时长=1年。（点击查看
            <a href={`${urls.help}?helpPath=/hc/kb/article/1285393`} target="_blank">
              详细说明
            </a>
            ）
          </p>
        </Card>
        <Table
          title="关联关系列表"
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
  component: SettingOthers,
  stateProps: ['goods'],
  actionProps: ['setMainMenu', 'setGoodsRelations'],
});
