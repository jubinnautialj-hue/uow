// cdp车辆群组列表
import React, { Component } from 'react';
import moment from 'moment';
import { Table, Spin, Layout, message, Badge } from '@convertlab/c-design';
import { GroupMenu, computeUtil as Util } from '@convertlab/ui-common';
import { connectComponent } from '../store/reduxUtility';
import { getTargetOrigin } from '../../utils';
import StaticGroupEditorDialog from '../components/StaticGroupEditorDialog';
import SmartGroupEditorDialog from '../components/SmartGroupEditorDialog';
import CheckingIcon from '../components/CheckingIcon';
import NewCdpGroup from '../components/NewVehicleCdpGroup';
import vehicleService from '../../services/vehicle';
import listService from '../../services/list';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;
import './Groups.less';

const TableButton = Table.TableButton;
const MoveButton = GroupMenu.MoveButton;
var GoodsService = require('@convertlab/ui-common').service.goods.goods;

class Groups extends Component {
  constructor(props) {
    super(props);

    this.state = {
      loading: false,
      page: 1,
      total: 0,
      query: '',
      dialogType: null,
      dialogVisible: false,
      dialogArgs: {},
      dataList: [],
      dialogLoading: false,
      selectedFolder: {
        id: 'ALL',
      },
      folders: [],
      isNewCdp: false,
      segmentId: '',
      groupId: '',
      signInfo: {},
      newCdpType: '' // 打开cdp iframe页面的类型 默认为新建、编辑 值为copy时是复制
    };

    this.dialogs = {
      StaticGroupEditorDialog: StaticGroupEditorDialog,
      SmartGroupEditorDialog: SmartGroupEditorDialog,
    };
  }

  componentDidMount() {
    const {
      fetchFilterData,
      filter: { metas },
    } = this.props;
    if (!metas) fetchFilterData();
    let targetOrigin = getTargetOrigin();
    this.renderMainMenu();
    this.updateData();
    this.beforeunload = (e) => {
      if (e.origin !== targetOrigin) {
        return;
      }
      const data = e.data;
      const { groupId } = this.state;
      if (data.content) {
        const { type, content: { name, description, segmentId } } = data;
        if (type === 'newCdpVehicle' || type === 'copyCdpVehicle') {
          this.setState({ isNewCdp: false });
          if (this.validateEditGroup(name, description) && segmentId) {
            const createCdpGroupParams = {
              name: name,
              description: description,
              segmentId: segmentId
            }
            vehicleService.createCdpGroup(createCdpGroupParams)
              .then((res) => {
                if (res.errcode === 0) {
                  if (type === 'copyCdpVehicle') {
                    message.success('车辆群组复制成功');
                  } else {
                    message.success('车辆群组创建成功');
                  }
                  this.updateData();
                } else {
                  if (type === 'copyCdpVehicle') {
                    message.error(`车辆群组复制失败 ${res.errmsg}`);
                  } else {
                    message.error(`车辆群组创建失败 ${res.errmsg}`);
                  }
                }
              });
          }
        }
        if (type === 'editCdpVehicle') {
          this.setState({ isNewCdp: false });
          // todo 调用uow修改群组接口 成功之后刷新列表
          this.onEditCdpGroup(name, groupId);
        }
        if (type === 'cancel') {
          this.setState({ isNewCdp: false });
        }
      }
    };
    window.addEventListener('message', this.beforeunload);
  }

  componentWillUnmount() {
    this.props.setMainMenu({
      title: null,
      rightBtns: [],
    });
    window.removeEventListener('message', this.beforeunload);
  }

  validateEditGroup = (name, description) => {
    if (!name) {
      message.error('缺少车辆群组名称');
      return;
    }
    // todo 这里的校验规则暂时和cdp保持一致
    if (Util.getCharLength(name) > 60) {
      message.error('车辆群组名称超过60个字符！');
      return;
    }
    if (Util.getCharLength(description) > 300) {
      message.error('车辆群组描述超过300个字符！');
      return;
    }
    // todo 群组名称重复如何处理
    // if (!id || name !== props.name) {
    //   const { success } = await vehicleService.checkName(name);
    //   if (!success) {
    //     message.error('该群组名称已存在');
    //     return;
    //   }
    // }
    return true;
  };

  renderMainMenu = () => {
    const {
      setMainMenu,
      rights } = this.props;
    let title = `${GOODS_DISPLAY.name}群组`;
    let rightBtns = [];

    // rights('goods.group.create') &&
    // rightBtns.push({
    //   text: '智能群组',
    //   icon: 'plus-circle-o',
    //   disabled: false,
    //   onClick: () =>
    //     this.setState({
    //       dialogType: 'SmartGroupEditorDialog',
    //       dialogVisible: true,
    //       dialogArgs: {
    //         onConfirm: this.onAddGroup,
    //         filter: this.props.filter,
    //       },
    //     }),
    // });

    // rights('goods.group.create') &&
    // rightBtns.push({
    //   text: '静态群组',
    //   icon: 'plus-circle-o',
    //   disabled: false,
    //   onClick: () =>
    //     this.setState({
    //       dialogType: 'StaticGroupEditorDialog',
    //       dialogVisible: true,
    //       dialogArgs: {
    //         onConfirm: this.onAddGroup,
    //       },
    //     }),
    // });

    rights('goods.group.create') &&
      rightBtns.push({
        text: '新建CDP群组',
        icon: 'plus-circle-o',
        disabled: false,
        onClick: () => {
          this.getCdpSign()
            .then((res) => {
              this.setState({ isNewCdp: true, segmentId: '', signInfo: res, newCdpType: '' });
            })
            .catch(err => message.error('获取签名信息失败'));
        }
      });

    this.setState({
      rightBtns,
    });
    setMainMenu({
      title,
    });
  };

  updateData = async (page = this.state.page, pageSize = 10, q = this.state.query) => {
    const { selectedFolder, folders } = this.state;

    const listData = {
      rows: pageSize,
      page,
      q,
      needTotal: true,
    };
    let listRes;
    if (selectedFolder && selectedFolder.id) {
      const params = {};
      if (selectedFolder.id === 'NONE') {
        params.ids = folders.reduce((pre, f) => pre.concat(f.contents), []);
        params.op = 'NOT_IN';
      } else if (selectedFolder.contents && selectedFolder.contents.length > 0) {
        params.ids = selectedFolder.contents;
        params.op = 'IN';
      } else if (selectedFolder.contents && selectedFolder.contents.length === 0) {
        this.setState({
          dataList: [],
          total: 0,
        });
        return false;
      }
      this.setState({ page, loading: true });
      listRes = await vehicleService.getListByFolder(listData, params);
    } else {
      this.setState({ page, loading: true });
      listRes = await GoodsService.group.getList(listData);
    }
    this.setState({ loading: false, query: q });
    if (listRes.error) return;
    let dataList = listRes.rows.map((item) => {
      item.total = 'loading';
      return item;
    });
    this.setState({
      dataList: dataList,
      total: listRes.records,
    });

    const countData = { listIds: listRes.rows.map((item) => item.id) };
    const countRes = await GoodsService.group.getGoodsCount(countData);
    if (countRes.error) return;
    dataList = dataList.map((item) => {
      let countItem;
      // cdp群组预估状态车辆数直接取segmentCount的值
      if (item.groupStatus === 'ESTIMATE') {
        countItem = { count: item.segmentCount };
      } else {
        countItem = countRes.find((c) => c.listId == item.id) || { count: 0 };
      }
      item.total = countItem.count;
      return item;
    });
    this.setState({
      dataList,
    });
  };

  onAddGroup = (data) => {
    this.setState({ dialogLoading: true });
    GoodsService.group.create(data).then((res) => {
      if (!res.error) {
        message.success('创建群组成功');
        this.updateData();
        this.onCloseDialog();
      } else if (res.error.code === '414011') {
        message.error('群组名已存在');
      } else {
        message.error('创建失败');
      }

      this.setState({ dialogLoading: false });
    });
  };

  onEditCdpGroup = (name, groupId) => {
    // 腾飞&登辉给的参数
    const data = {
      name: name,
      isStatic: true,
      filter: {
        filters: {
          version: 2,
          logicalOperator: "and",
          subFilters: []
        },
        props: []
      }
    };
    GoodsService.group.update(groupId, data).then((res) => {
      if (!res.error) {
        const groupItem = this.state.dataList.find((item) => item.id === groupId);
        const total = groupItem.total;
        // groupItem.name = data.name;
        Object.assign(groupItem, res);
        groupItem.total = total;
        this.updateData();
        message.success('修改成功');
      } else if (res.error.code === '414011') {
        message.error('群组名已存在');
      } else {
        message.error('修改失败');
      }
    });
  };

  updateGroup = (groupId, data) => {
    this.setState({
      dialogLoading: true,
    });
    GoodsService.group.update(groupId, data).then((res) => {
      if (!res.error) {
        const groupItem = this.state.dataList.find((item) => item.id === groupId);
        const total = groupItem.total;
        // groupItem.name = data.name;
        Object.assign(groupItem, res);
        groupItem.total = total;

        this.onCloseDialog();
        message.success('修改成功');
      } else if (res.error.code === '414011') {
        message.error('群组名已存在');
      } else {
        message.error('修改失败');
      }
      this.setState({ dialogLoading: false });
    });
  };

  onCloseDialog = () => {
    this.setState({
      dialogVisible: false,
    });
  };

  deleteGroup = async (record) => {
    // todo cdp群组删除调用腾飞提供接口
    this.setState({ loading: true });
    if (record.segmentId) {
      const requests = [GoodsService.group.delete(record.id), listService.deleteCdpGroup({ segmentId: record.segmentId })];
      const delRes = await Promise.all(requests);
      if (delRes[0].error || delRes[1].code !== '0') {
        message.error('删除群组失败');
        this.setState({ loading: false });
        return;
      }
    } else {
      const delRes = await GoodsService.group.delete(record.id);
      if (delRes.error) {
        message.error('删除群组失败');
        this.setState({ loading: false });
        return;
      }
    }

    clearInterval(this.timer);
    this.timer = setInterval(async () => {
      const detailRes = await GoodsService.group.getDetail(record.id);
      if (detailRes.error) {
        clearInterval(this.timer);
        message.success('成功删除群组');
        this.groupMenu.refreshMenu();
        this.updateData();
      }
    }, 500);
  }

  handleExecuteCdpItem = (record) => {
    const { groupStatus, segmentId } = record;
    // groupStatus和executeStatus做下转换 RUNNING停止0 ESTIMATE启用1
    let executeStatus = groupStatus === 'RUNNING' ? '0' : '1';
    listService.updateCdpGroupExecuteStatus({ executeStatus: executeStatus, segmentId: segmentId }).then((res) => {
      if (res.errcode === '0') {
        message.success('操作成功');
        this.updateData();
      } else {
        message.error(res.errmsg);
      }
    })
  }

  copyCdpItem = (record) => {
    this.getCdpSign()
      .then((res) => {
        this.setState({ isNewCdp: true, segmentId: record.segmentId, id: record.id, signInfo: res, newCdpType: 'copy' });
      })
      .catch(err => message.error('获取签名信息失败'));
  }

  getColumns = () => {
    const { rights } = this.props;
    let columns = [
      {
        title: '名称',
        dataIndex: 'name',
        render: (name, record) => {
          const { router } = this.props;
          if (record.groupStatus === 'ESTIMATE') {
            return (
              <span>{name}</span>
            )
          }
          return (
            <a
              onClick={() =>
                router.push(`/groupdetail/${record.id}?groupName=${name}&total=${record.total}`)
              }
              className="font-size16"
            >
              {name}
            </a>
          );
        },
      },
      {
        title: '群组状态',
        dataIndex: 'groupStatus',
        key: 'groupStatus',
        width: '10%',
        render: (groupStatus, record) => {
          if (record.segmentId) {
            switch (groupStatus) {
              case 'ESTIMATE':
                return '预估状态';
              case 'RUNNING':
                return '已启用'
              default:
                return '预估状态';
            }
          } else {
            return '已启用';
          }
        },
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: '10%',
        render: (status, record) => {
          const reason = {};
          // if (record.segmentStatus) {
          //   switch (record.segmentStatus) {
          //     case GROUP_STATUS.processing:
          //       reason.status = 'processing';
          //       reason.text = '圈选中';
          //       break;
          //     // case 'failed':
          //     //   reason.status = 'error';
          //     //   reason.text = '圈选失败';
          //     //   break;
          //     default:
          //       reason.status = 'success';
          //       reason.text = '圈选完成';
          //       break;
          //   }
          // } else {
          switch (record.segmentStatus || status) {
            case 'processing':
              reason.status = 'processing';
              reason.text = '圈选中';
              break;
            case 'failed':
              reason.status = 'error';
              reason.text = '圈选失败';
              break;
            default:
              reason.status = 'success';
              reason.text = '圈选完成';
              break;
          }
          // }
          return <Badge {...reason} />;
        },
      },
      {
        title: '车辆数',
        dataIndex: 'total',
        render: (value, record) => {
          if (value === 'loading') return <Spin size="small" />;
          let render = null;
          // 非cdp类型的静态群组 直接返回数字
          if (record.isStatic && !record.segmentId) {
            render = value;
          } else {
            render = (
              <CheckingIcon
                segmentId={record.segmentId}
                status={record.segmentStatus || record.status}
                render={(btn, total, data = {}) => (
                  <>
                    <span>{total}</span>
                    {btn}
                  </>
                )}
                total={value}
                id={record.id}
                onFinish={(total, data) => {
                  record.total = total;
                  record.lastUpdated = data.lastUpdated;
                  this.setState({});
                }}
              />
            );
          }
          return render;
        },
      },
      {
        title: '最后更新时间',
        dataIndex: 'dateCreated',
        render: (time, record) => {
          return (
            <>
              {/* <div>创建于：{moment(record.dateCreated).format('YYYY-MM-DD HH:mm:ss')}</div> */}
              <div>更新于：{moment(record.lastUpdated).format('YYYY-MM-DD HH:mm:ss')}</div>
            </>
          );
        },
      },
      {
        title: '操作',
        dataIndex: 'operation',
        render: (value, record) => {
          const buttons = [];
          // cdp车辆群组才有复制功能
          if (record.segmentId) {
            buttons.push({
              text: '复制',
              key: 'copy',
              icon: 'copy',
              disabled: record.segmentStatus === 'processing',
              onClick: () => this.copyCdpItem(record),
            });
          }
          if (rights('goods.group.write')) {
            buttons.push({
              icon: 'edit',
              text: '编辑',
              disabled: record.segmentStatus === 'processing',
              onClick: () => {
                if (record.segmentId) {
                  this.getCdpSign()
                    .then((res) => {
                      this.setState({ isNewCdp: true, segmentId: record.segmentId, groupId: record.id, signInfo: res, newCdpType: '' });
                    })
                    .catch(err => {
                      message.error('获取签名信息失败');
                    })
                } else {
                  if (record.isStatic) {
                    this.setState({
                      dialogType: 'StaticGroupEditorDialog',
                      dialogVisible: true,
                      dialogArgs: {
                        onConfirm: (data) => this.updateGroup(record.id, data),
                        name: record.name,
                      },
                    });
                  } else {
                    this.setState({
                      dialogType: 'SmartGroupEditorDialog',
                      dialogVisible: true,
                      dialogArgs: {
                        onConfirm: (data) => this.updateGroup(record.id, data),
                        filter: this.props.filter,
                        groupName: record.name,
                        groupFilter: record.filter,
                      },
                    });
                  }
                }
              },
            });
          }
          if (rights('goods.group.delete') || record.segmentId) {
            buttons.push({
              icon: 'delete',
              text: '删除',
              danger: true,
              popUp: {
                title: '确认要删除该群组吗?',
                onConfirm: () => this.deleteGroup(record),
              },
            });
          }
          if (record.segmentId) {
            if (record.groupStatus === 'RUNNING') {
              buttons.push({
                text: '停止',
                icon: 'cl:tingzhi2',
                key: 'pause',
                style: { color: record.segmentStatus === 'processing' ? '' : '#f16b6f' },
                disabled: record.segmentStatus === 'processing',
                onClick: () => this.handleExecuteCdpItem(record),
              });
            } else {
              buttons.push({
                text: '启用',
                icon: 'cl:zhixing',
                key: 'execute',
                style: { color: record.segmentStatus === 'processing' ? '' : '#6fd028' },
                disabled: record.segmentStatus === 'processing',
                onClick: () => this.handleExecuteCdpItem(record),
              });
            }
          }
          return <TableButton buttons={buttons} />;
        },
      },
    ];
    return columns;
  };

  onChangeSelectedRowKeys = (selectedRowKeys) => this.setState({ selectedRowKeys });

  refreshGroup = (type, data) => {
    if (type == 'move') {
      const noneItem = {
        children: [],
        deletable: false,
        editable: false,
        id: 'NONE',
        level: 1,
        name: '未分组',
        __parentIds: ['ALL'],
      };
      const selectedFolder = data.items.find((item) => item.id == data.folderId) || noneItem;
      this.setState(
        {
          selectedFolder,
          folders: data.items,
          page: 1,
          selectedRowKeys: [],
        },
        this.updateData
      );
    } else if (type == 'click') {
      this.setState(
        {
          selectedFolder: data.item,
          page: 1,
          selectedRowKeys: [],
        },
        this.updateData
      );
    } else {
      this.setState({ folders: data.items });
    }
  };

  getCdpSign = () => {
    return vehicleService.getCdpSign();
  };


  render() {
    const {
      loading,
      total,
      page,
      dataList,
      dialogType,
      dialogVisible,
      dialogLoading,
      dialogArgs,
      selectedRowKeys,
      selectedFolder = {},
      folders,
      rightBtns,
      isNewCdp,
      segmentId,
      signInfo,
      newCdpType
    } = this.state;
    const Dialog = this.dialogs[dialogType] || null;

    return (
      <>
        <Layout>
          <Layout.Sider>
            <GroupMenu
              searchPlaceholder="搜索分组"
              type="goodsGroup"
              selectedKey={selectedFolder.id}
              data={folders}
              loading={loading}
              refresh={this.refreshGroup}
              ref={(node) => (this.groupMenu = node)}
            />
          </Layout.Sider>
          <Layout.Content>
            {dialogVisible && (
              <Dialog {...dialogArgs} onClose={this.onCloseDialog} confirmLoading={dialogLoading} />
            )}
            {
              !isNewCdp && <Table
                searchOptions={{
                  placeholder: '搜索群组名称',
                  onSearch: (value) => this.updateData(1, 10, value),
                }}
                rowKey="id"
                rowSelection={{
                  selectedRowKeys: selectedRowKeys,
                  onChange: this.onChangeSelectedRowKeys,
                  rowActions: [
                    <MoveButton
                      moveIds={selectedRowKeys}
                      type="goodsGroup"
                      refresh={this.refreshGroup}
                      data={folders}
                      ref={(node) => (this.moveButton = node)}
                    />,
                  ],
                }}
                tableActions={rightBtns}
                loading={loading}
                columns={this.getColumns()}
                dataSource={dataList}
                pagination={{
                  total: total,
                  current: page,
                  pageSize: 10,
                  onChange: this.updateData,
                }}
              />
            }
            {
              isNewCdp && <NewCdpGroup segmentId={segmentId} signInfo={signInfo} type={newCdpType} />
            }
          </Layout.Content>
        </Layout>
      </>
    );
  }
}

export default connectComponent({
  component: Groups,
  stateProps: ['titleBar', 'filter', 'rights'],
  actionProps: ['setMainMenu', 'fetchFilterData'],
});
// export default Groups;
