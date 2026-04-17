/**
 * Created by huangling on 24/2/2018.
 */
import { Icon, Table, Layout, Badge, message, Spin, Popover, Modal } from '@convertlab/c-design';
import { GroupMenu, service, ShareButton, computeUtil as Util } from '@convertlab/ui-common';
var ResourceService = require('@convertlab/ui-common').service.content.resource;
import listService from '../services/list';
import moment from 'moment';
import React, { Component } from 'react';
import { getTargetOrigin } from '../utils';
import { PAGE } from '../constants/index';
import CheckingIcon from './CheckingIcon';
import GroupEditor from './dialogs/GroupEditor';
import NewCdpGroup from './NewCdpGroup';
import './List.less';
const ListService = service.meta.list;
const MoveButton = GroupMenu.MoveButton;
const FolderService = service.content.folder;
export default class ListView extends Component {
  constructor(props) {
    super(props);

    const {
      router: {
        location: { query = {} },
      },
      rights,
    } = props;
    const {
      page = 1,
      sidx = 'dateCreated',
      sord = 'desc',
      create,
      campaignUuid,
      campaignId,
      campaignGroup,
    } = query;

    this.state = {
      rows: [],
      filter: { isSystem: false },

      pagination: {
        pageSize: 15,
        showTotal: (total, range) => `${range[0]} - ${range[1]}条记录，共${total}条`,
        current: parseInt(page) || 1,
      },
      disableSelection: false,
      selectedRows: [],
      syncSelectedData: false,
      quota: 5, // 还可以查询多少个群组
      searchKey: '',
      selectedRowKeys: [],
      selectedLeftItem: 'ALL',
      leftMenuItems: [],
      dialog: create && {
        campaignData: { campaignId, eventCampaignUuid: campaignUuid, groupId: campaignGroup },
      },
      sidx,
      sord,
      isNewCdp: false,
      segmentId: '',
      id: '',
      newCdpType: '',
      signInfo: {} // cdp需要的sign等信息
    };

    this.writable = rights('list.write');
    this.creatable = rights('list.create');
    this.removable = rights('list.delete');
    this.disableQueryOptimization = rights('feature.disable_query_optimization');
    this.groupPriorityEnabled = rights('feature.group_priority');
  }

  componentDidMount() {
    let targetOrigin = getTargetOrigin();
    this.getData();
    this.beforeunload = (e) => {
      if (e.origin !== targetOrigin) {
        return;
      }
      const data = e.data;
      if (data.content) {
        const { type, content: { name, description, segmentId } } = data;
        if (type === 'newCdpGroup' || type === 'copyCdpGroup') {
          this.setState({ isNewCdp: false });
          if (this.validateEditGroup(name, description) && segmentId) {
            const createCdpGroupParams = {
              name: name,
              description: description,
              segmentId: segmentId
            }
            listService.createCdpGroup(createCdpGroupParams)
              .then((res) => {
                if (res.errcode === 0) {
                  if (type === 'copyCdpGroup') {
                    message.success('cdp群组复制成功');
                  } else {
                    message.success('cdp群组创建成功');
                  }
                  this.getData();
                } else {
                  if (type === 'copyCdpGroup') {
                    message.error(`cdp群组复制失败 ${res.errmsg}`);
                  } else {
                    message.error(`cdp群组创建失败 ${res.errmsg}`);
                  }
                }
              });
          }
        }
        if (type === 'editCdpGroup') {
          this.setState({ isNewCdp: false });
          this.onEditCdpGroup(name, description);
        }
        if (type === 'cancel') {
          this.setState({ isNewCdp: false });
        }
      }
    };
    window.addEventListener('message', this.beforeunload);
  }

  componentWillUnmount() {
    window.removeEventListener('message', this.beforeunload);
  }

  validateEditGroup = (name, description) => {
    if (!name) {
      message.error('缺少群组名称');
      return;
    }
    // todo 这里的校验规则是否需要和cdp保持一致
    if (Util.getCharLength(name) > 60) {
      message.error('群组名称超过60个字符！');
      return;
    }
    if (Util.getCharLength(description) > 300) {
      message.error('群组描述超过300个字符！');
      return;
    }
    // todo 群组名称重复如何处理
    // if (!id || name !== props.name) {
    //   const { success } = await ListService.checkName(name);
    //   if (!success) {
    //     message.error('该群组名称已存在');
    //     return;
    //   }
    // }
    return true;
  };
  onEditCdpGroup = async (name, description) => {

    if (this.validateEditGroup(name, description)) {
      await this.createSystemGroup(name, description);
    }
  };

  createSystemGroup = async (name, description) => {
    // 这里使用的是用户群组修改接口, 接口参数除name和description外由罗登辉提供,都是固定值
    const data = {
      name: name,
      description: description,
      isStatic: true,
      intervalType: 'manual',
      intervalDescription: '手动',
      filters: {
        "version": 2,
        "logicalOperator": "",
        "subFilters": []
      }
    };
    const { id } = this.state;
    let typeDesc = '';
    let result, successMsg;
    try {
      // result = await ListService.update(id, data);
      result = await listService.upDateGroupDetail(data, id);
      typeDesc = '修改';
      successMsg = '成功。群组的变更可能需要一段时间才能在界面显示出来,请耐心等待...';

      if (result.error) {
        message.error(typeDesc + '失败,' + result.error.message);
        return;
      }
    } catch (e) {
      message.error('Sorry, 保存失败,请联系管理员。');
      return;
    }

    this.afterSave([result.id], typeDesc + successMsg);
  }

  onSave = async (ids) => {
    const { selectedLeftItem } = this.state;
    await FolderService.moveTo(selectedLeftItem, ids, 'list');
    const items = await FolderService.list('list');
    this.refresh('move', { folderId: selectedLeftItem, items });
    this.getData();
  };

  afterSave = async (ids, successMsg) => {
    this.onSave(ids);

    // const promiseList = ids.map((id) => campaignSelector.current.saveCampaign(id));
    // const campaignSaved = await Promise.all(promiseList);
    // if (campaignSaved.every((saved) => saved)) {
    //   message.success('成功创建群组并且成功关联营销活动...');
    // } else {
    message.success(successMsg);
    // }
  }
  getData = (search) => {
    const {
      filter,
      searchKey,
      sidx,
      sord,
      pagination,
      selectedLeftItem,
      leftMenuItems,
    } = this.state;

    filter.q = search || searchKey;
    let query = listService.getGroupList;
    if (selectedLeftItem && selectedLeftItem != 'ALL') {
      if (selectedLeftItem == 'NONE') {
        filter.ids = leftMenuItems.reduce((pre, current) => pre.concat(current.contents), []);
        if (filter.ids.length !== 0) {
          // it will be the same as selected all
          filter.op = 'NOT_IN';
          query = listService.getGroupListByFolder;
        }
      } else {
        filter.ids = leftMenuItems.find((item) => item.id == selectedLeftItem).contents;
        filter.op = 'IN';
        query = listService.getGroupListByFolder;
      }
    } else {
      delete filter.ids;
      delete filter.op;
    }

    this.setState({ loading: true });
    query(filter, pagination.current, pagination.pageSize, sidx, sord)
      .then((data) => {
        if (data.error) {
          message.error(data.error.message);
          return;
        }

        const ids = [];
        const rowMap = {};
        data.rows.map((row) => {
          ids.push(row.id);
          rowMap[row.id] = row;
          row.key = row.id;
          // 对于cdp群组来说,预估状态群组的total取segmentCount字段的值,已启用状态和普通群组一样的取值逻辑
          if (row.groupStatus === 'ESTIMATE') {
            row.total = row.segmentCount || 'loading';
          } else {
            row.total = row.total || 'loading';
          }
        });
        this.setState({
          pagination: {
            ...pagination,
            total: data.records,
          },
          rows: data.rows,
          loading: false,
        });

        return { ids, rowMap, rows: data.rows };
      })
      .then(data => {
        // data is just passed on to next .then
        ResourceService.checkAccess(ShareButton.SHARE_TYPES.LIST, data.rows.map(data => data.idStr))
          .then(data => {
            this.setState({ dataAccess: data });
          });
        return data;
      })
      .then((data) => {
        if (data) {
          const { rows, rowMap } = data;
          const typedGroup = { static: [], dynamic: [] };
          rows.map((group) => {
            const type = group.isStatic ? 'static' : 'dynamic';
            typedGroup[type].push(group.id);
          });
          const estimateGroupIds = rows.filter(row => row.groupStatus === 'ESTIMATE').map(item => item.idStr);
          Object.keys(typedGroup).map((type) => {
            ListService.getCounts(typedGroup[type], type).then((result) => {
              if (!result.error) {
                result.forEach((el) => {
                  // 预估状态的群组的total就不需要重新赋值了
                  if (estimateGroupIds.includes(el.listId)) {
                    return;
                  } else {
                    rowMap[el.listId].total = el.count || 0;
                  }
                });

                typedGroup[type].map((id) => {
                  if (rowMap[id].total === 'loading') {
                    rowMap[id].total = 0;
                  }
                });
              } else {
                console.error('查询群组人数失败');
                typedGroup[type].map((id) => {
                  if (rowMap[id].total === 'loading') {
                    rowMap[id].total = '--';
                  }
                });
              }
              this.setState({
                rows: Object.values(rowMap)
              });
            });
          });
        }

        this.setState({
          selectedRowKeys: [],
          loading: false,
        });
      });
  };

  handleChange = (pagination, filters, sorter) => {
    const { filterType = [], listType = [], groupStatus = [] } = filters;
    const filter = { isSystem: false, filterType: filterType.join(','), listType: listType.join(','), groupStatus: groupStatus.join(',') };

    this.setState(
      {
        sidx: sorter.columnKey,
        sord: sorter.order && (sorter.order.includes('desc') ? 'desc' : 'asc'),
        pagination: { ...this.state.pagination, current: pagination.current },
        filter,
      },
      this.getData
    );
  };

  updateStatus = (id, status) => {
    const { rows } = this.state;

    const news = rows.map((row) => {
      if (row.id == id) {
        row.status = status;
      }
      return row;
    });
    this.setState({ rows: news });
  };

  getColumns() {
    const { sidx, filter, sord: sortOrder } = this.state;
    const sord = sortOrder && (sortOrder.startsWith('desc') ? 'descend' : 'ascend');
    return [
      {
        title: '名称',
        dataIndex: 'name',
        width: '18%',
        sorter: (a, b) => (String(a.name) > String(b.name) ? 1 : 0),
        render: (text, record) => {
          if (record.groupStatus === 'ESTIMATE') {
            return (
              <span>{text}</span>
            )
          }
          if (record.segmentId) {
            return <a href={`index.html#/${PAGE.VIEW}/${record.id}?segmentId=${record.segmentId}`}>{text}</a>;
          }
          return <a href={`index.html#/${PAGE.VIEW}/${record.id}`}>{text}</a>
        },
        sortOrder: sidx === 'name' && sord,
      },
      {
        title: '描述',
        dataIndex: 'description',
        key: 'description',
        width: '18%',
        render: (text, record) => {
          return (
            <Popover content={record.description} arrowPointAtCenter
              overlayStyle={{ maxWidth: record.description?.length > 1000 ? '100%' : '50%', wordBreak: 'break-all' }}>
              <div className="cdp-list-description">
                {record.description}
              </div>
            </Popover>
          )
        }
      },
      {
        title: '群组类别',
        dataIndex: 'listType',
        key: 'listType',
        filters: [
          { text: 'UOW群组', value: 'UOW' },
          { text: 'CDP群组', value: 'CDP' }
        ],
        width: '10%',
        render: (listType, record) => {
          if (record.segmentId) {
            return 'CDP群组';
          }
          else {
            return 'UOW群组';
          }
        },
      },
      {
        title: '群组状态',
        dataIndex: 'groupStatus',
        key: 'groupStatus',
        width: '10%',
        filters: [
          { text: '预估状态', value: 'ESTIMATE' },
          { text: '已启用', value: 'RUNNING' }
        ],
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
        title: '圈选状态',
        dataIndex: 'status',
        key: 'status',
        width: '10%',
        render: (status, record) => {
          const reason = {};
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
          return <Badge {...reason} />;
        },
      },
      {
        title: '客户人数',
        width: '8%',
        dataIndex: 'total',
        render: (total, record) => {
          const value = total === 'loading' ? <Spin size="small" /> : total;
          let render = null;

          if (record.isStatic || record.segmentId) {
            const content = <div className="content">
              <span className="">
                CDP数据库量/UOW数据库量
              </span>
              <br />
              <span className="">
                {record.segmentCount}/{record.total}
              </span>
            </div>
            render = (
              <div className="width10em">
                <span>{value}</span>
                {record.segmentId && (record.total !== record.segmentCount) && <Popover content={content} arrowPointAtCenter><span className="cdp-list-warning">!</span></Popover>}
              </div>
            );
          } else {
            render = (
              <CheckingIcon
                render={(btn, total, data = {}) => (
                  <div className="width10em">
                    <span>{total || value}</span>&nbsp;&nbsp;
                    <span>{btn}</span>
                  </div>
                )}
                defaultChecking={record.status === 'processing'}
                total={total}
                id={record.id}
                onStart={() => {
                  this.updateStatus(record.id, 'processing');
                }}
                onFinish={(total, data) => {
                  this.updateStatus(record.id, 'processed');
                  record.total = total;
                  record.lastUpdated = data.lastUpdated;
                  this.setState({});
                }}
                autoCheck={false}
              />
            );
          }

          return render;
        },
      },
      {
        title: '最后更新时间',
        width: '16%',
        dataIndex: 'lastUpdateTime',
        render: (lastUpdateTime, record) => (
          <>
            <div>更新于：{moment(record.lastUpdated).format('YYYY-MM-DD HH:mm:ss')}</div>
          </>
        ),
      },
      {
        title: '操作/计算时间',
        width: '16%',
        // filters: [
        //   { text: 'ASC', value: 'ASC' },
        //   { text: 'DESC', value: 'DESC' }
        // ],
        sorter: (a, b) => (moment(a.startTimeOfConsumption) > moment(b.startTimeOfConsumption) ? 1 : 0),
        dataIndex: 'calculateTime',
        render: (lastUpdateTime, record) => {
          if (record.segmentId) {
            return (
              <>
                {record.calculateTime && <div>操作于：{moment(record.calculateTime).format('YYYY-MM-DD HH:mm:ss')}</div>}
                {record.startTimeOfConsumption && <div>计算于：{moment(record.startTimeOfConsumption).format('YYYY-MM-DD HH:mm:ss')}</div>}
              </>
            )
          }
        },
        sortOrder: sidx === 'calculateTime' && sord,
      },
      {
        title: '操作',
        width: '14%',
        dataIndex: 'operation',
        render: (value, record) => {
          const { isStatic } = record;
          const buttons = [];
          if (record.segmentId) {
            buttons.push({
              text: '复制',
              key: 'copy',
              icon: 'copy',
              disabled: record.segmentStatus === 'processing',
              onClick: () => this.copyCdpItem(record),
            });

            buttons.push({
              text: '编辑',
              key: 'edit',
              icon: 'edit',
              disabled: record.segmentStatus === 'processing',
              onClick: () => this.editCdpItem(record),
            });

            if (record.groupStatus === 'RUNNING') {
              buttons.push({
                text: '停止',
                icon: 'cl:tingzhi2',
                style: { color: record.segmentStatus === 'processing' ? '' : '#f16b6f' },
                key: 'pause',
                disabled: record.segmentStatus === 'processing',
                onClick: () => this.handleExecuteCdpItem(record),
              });
            } else {
              buttons.push({
                text: '启用',
                icon: 'cl:zhixing',
                style: { color: record.segmentStatus === 'processing' ? '' : '#6fd028' },
                key: 'execute',
                disabled: record.segmentStatus === 'processing',
                onClick: () => this.handleExecuteCdpItem(record),
              });
            }

            buttons.push({
              text: 'Delete',
              key: 'delete',
              icon: 'delete',
              danger: true,
              // disabled: !this.removable || this.state.dataAccess?.[record.idStr] == 'read',
              popUp: {
                title: `确定要删除此群组吗？`,
                onConfirm: () => this.deleteCdpItem(record),
              },
            });

            buttons.push({
              text: '群组ID',
              key: 'warn',
              icon: 'cl:jinggao',
              onClick: () => this.showId(record),
            });

          } else {
            buttons.push({
              text: '复制',
              key: 'copy',
              icon: 'copy',
              disabled: isStatic || !this.creatable,
              onClick: () => this.copyItem(record),
            });

            buttons.push({
              text: '编辑',
              key: 'edit',
              icon: 'edit',
              disabled: !this.writable || this.state.dataAccess?.[record.idStr] == 'read',
              onClick: () => this.editItem(record),
            });

            if (ShareButton.checkShare(this.props.rights, ShareButton.SHARE_TYPES.LIST)) {
              buttons.push({
                ...ShareButton.BAST_DATA,
                onClick: () => {
                  const resourceType = ShareButton.SHARE_TYPES.LIST;
                  const resourceCode = record[ShareButton.SHARE_TYPE_DATA[resourceType].id];
                  this.setState({ share: true, shareData: { resourceType, resourceCode } });
                },
              });
            }

            buttons.push({
              key: 'delete',
              icon: 'delete',
              text: 'Delete',
              danger: true,
              disabled: !this.removable || this.state.dataAccess?.[record.idStr] == 'read',
              popUp: {
                title: `确定要删除此群组吗？`,
                onConfirm: () => this.deleteItem(record),
              },
            });

            buttons.push({
              text: '群组ID',
              key: 'warn',
              icon: 'cl:guize',
              onClick: () => this.showId(record),
            });
          }
          return <Table.TableButton buttons={buttons} />;
        },
      },
    ];
  }

  editItem = (record) => this.setState({ dialog: record });

  editCdpItem = (record) => {
    this.getCdpSign()
      .then((res) => {
        this.setState({ isNewCdp: true, segmentId: record.segmentId, id: record.id, signInfo: res, newCdpType: '' });
      })
      .catch(err => message.error('获取签名信息失败'));
  };

  copyItem = (record) =>
    this.setState({
      dialog: {
        ...record,
        id: null,
        name: `复制_${record.name}`,
        description: record.description,
      },
    });
  
  showId = (record) => {
    Modal.info({
      title: '',
      content: (
        <div>
          {record.segmentId && <p>CDP群组ID: {record.segmentId}</p>}
          <p>UOW群组ID: {record.idStr}</p>
        </div>
      ),
      onOk() {},
    });
  }

  OpenItemIdModal = (record) =>
    this.setState({
      dialog: {
        ...record,
        id: null,
        name: `id信息`,
        description: record.description,
      },
    });

  copyCdpItem = (record) => {
    this.getCdpSign()
      .then((res) => {
        this.setState({ isNewCdp: true, segmentId: record.segmentId, id: record.id, signInfo: res, newCdpType: 'copy' });
      })
      .catch(err => message.error('获取签名信息失败'));
  };

  deleteItem = (record) => {
    this.setState({ loading: true });
    ListService.remove(record.id).then(() => {
      message.success('操作成功');
      this.setState({
        rows: this.state.rows.filter((item) => item.id !== record.id),
        loading: false,
      });
    });
  };

  deleteCdpItem = (record) => {
    this.setState({ loading: true });
    const requests = [ListService.remove(record.id), listService.deleteCdpGroup({ segmentId: record.segmentId })];
    Promise.all(requests).then(() => {
      message.success('操作成功');
      this.setState({
        rows: this.state.rows.filter((item) => item.id !== record.id),
        loading: false,
      });
    });
  };

  handleExecuteCdpItem = (record) => {
    const { groupStatus, segmentId } = record;
    // groupStatus和executeStatus做下转换 RUNNING停止0 ESTIMATE启用1
    let executeStatus = groupStatus === 'RUNNING' ? '0' : '1';
    listService.updateCdpGroupExecuteStatus({ executeStatus: executeStatus, segmentId: segmentId }).then((res) => {
      if (res.errcode === '0') {
        message.success('操作成功');
        // 刷新下列表
        this.getData();
      } else {
        message.error(res.errmsg);
      }
    })
  }

  closeDialog = () => this.setState({ dialog: null });

  onSearch = (value) =>
    this.setState(
      {
        pagination: {
          ...this.state.pagination,
          current: 1,
        },
        searchKey: value,
      },
      () => this.getData(value)
    );

  onChangeSelectedRowKeys = (selectedRowKeys) => this.setState({ selectedRowKeys });

  refresh = (type, data) => {
    if (type == 'move' || type == 'click') {
      this.setState(
        {
          selectedLeftItem: data.folderId,
          pagination: {
            ...this.state.pagination,
            current: 1,
          },
          leftMenuItems: data.items || this.state.leftMenuItems,
        },
        this.getData
      );
    } else {
      this.setState({ leftMenuItems: data.items });
    }
  };

  getCdpSign = () => {
    // todo 通过接口获取加密的token
    return listService.getCdpSign();
  };

  render() {
    const {
      rows,
      pagination,
      loading,
      syncSelectedData,
      leftMenuItems = [],
      selectedRowKeys,
      selectedLeftItem,
      dialog,
      isNewCdp,
      segmentId,
      signInfo,
      newCdpType
    } = this.state;
    const { router } = this.props;

    return (
      <>
        <Layout>
          <Layout.Sider>
            <GroupMenu
              selectedKey={selectedLeftItem}
              data={leftMenuItems}
              loading={loading}
              type="list"
              refresh={this.refresh}
            />
          </Layout.Sider>
          <Layout.Content>
            {!isNewCdp && (
              <Table
                columns={this.getColumns()}
                rowSelection={{
                  selectedRowKeys: selectedRowKeys,
                  onChange: this.onChangeSelectedRowKeys,
                  rowActions: [
                    <MoveButton
                      moveIds={selectedRowKeys}
                      type="list"
                      refresh={this.refresh}
                      data={leftMenuItems}
                    />,
                  ],
                }}
                dataSource={rows}
                pagination={pagination}
                onChange={this.handleChange}
                loading={loading || syncSelectedData}
                searchOptions={{
                  onSearch: this.onSearch,
                  placeholder: '搜索群组',
                }}
                tableActions={[
                  // this.groupPriorityEnabled && {
                  //   text: '群组优先级',
                  //   icon: 'setting',
                  //   onClick: () => router.push('/prioritySetting'),
                  // },
                  this.creatable && {
                    text: '新建CDP群组',
                    icon: 'plus-circle',
                    onClick: () => {
                      // todo 获取signInfo
                      this.getCdpSign().then((res) => {
                        if (segmentId) {
                          this.setState({ segmentId: '' });
                        }
                        this.setState({ isNewCdp: true, signInfo: res, newCdpType: '' });
                      })
                    }
                  },
                ]}
              />
            )}
            {
              isNewCdp && <NewCdpGroup segmentId={segmentId} signInfo={signInfo} type={newCdpType} />
            }
          </Layout.Content>
        </Layout>
        {dialog && (
          <GroupEditor
            onClose={this.closeDialog}
            {...dialog}
            onSave={async (ids) => {
              await FolderService.moveTo(selectedLeftItem, ids, 'list');
              const items = await FolderService.list('list');
              this.refresh('move', { folderId: selectedLeftItem, items });
              this.getData();
              this.closeDialog();
            }}
          />
        )}
        {this.state.share && (
          <ShareButton.ShareDialog
            {...this.state.shareData}
            onClose={() => this.setState({ share: false, shareData: null })}
          />
        )}
      </>
    );
  }
}
