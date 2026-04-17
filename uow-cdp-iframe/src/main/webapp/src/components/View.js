import { filter, service, FilterDeptsAlert } from '@convertlab/ui-common';
import { Filter, IconButton } from '@convertlab/uilib';
import groupService from '../services/list';
import {
  Card,
  Form,
  Button,
  Divider,
  Layout,
  Alert,
  Badge,
  message,
  Modal,
  Row,
  Spin,
  Tooltip,
} from '@convertlab/c-design';
import moment from 'moment';
import React, { Component } from 'react';
import BatchDelete from '../customer/components/BatchDelete';
import { PAGE } from '../constants/index';
import CheckingIcon from './CheckingIcon';
import CustomerDetail from './CustomerDetail';
import GroupEditor from './dialogs/GroupEditor';
import {
  AddCustomerDialog,
  DIALOG,
  EditDescriptionDialog,
  EditNameDialog,
  ExportDialog,
  MoveDialog,
  TargetGroupEditor,
} from './dialogs/index';
import ViewRightPanel from './ViewRightPanel';
const ListService = service.meta.list;
const { getMetas } = filter.waitData;
const FilterShowBoard = Filter.FilterShowBoard;
const EventLineFilterBoard = Filter.EventLineFilterBoard;
const Sider = Layout.Sider;
const Content = Layout.Content;
const format = 'YYYY-MM-DD HH:mm:ss';
export default class View extends Component {
  componentWillMount() {
    this.state = {
      showDialog: false,
      group: null,
      editMode: false,
      lastUpdated: '',
      groups: null,
    };
    const { rights } = this.props;
    this.writable = rights('list.write');
    this.deletable = rights('list.delete');
    this.hasCustomerEditRights = rights('customer.write');
    this.exportable = rights('customerOperation.export');
    this.disableQueryOptimization = rights('feature.disable_query_optimization');
  }

  componentDidMount() {
    this.getGroup();
  }

  getGroup = () => {
    const {
      params: { id },
      location: { query }
    } = this.props;
    const getGroupDetail = query.segmentId ? groupService.getGroupDetail(id) : ListService.get(id);
    getGroupDetail.then((data) => {
      if (!data || data.error) {
        message.error('无法找到该群组, 返回群组列表', 2, () => this.props.router.push(PAGE.LIST));
      } else {
        delete data.total;
        this.setState({ group: { ...this.state.group, ...data } });

        if (data.isStatic) {
          ListService.getCounts([id]).then((data) => {
            const { group } = this.state;
            this.setState({ group: { ...group, total: data[0] ? data[0].count : 0 } });
          });
        }
      }
    });

    getMetas().then((metas) => this.setState({ metas }));
    ListService.query({ isSystem: false }, 1, 999, 'dateCreated', 'desc').then((data) => {
      this.setState({ groups: data.rows });
    });
  };

  removeGroup = () => {
    Modal.confirm({
      title: '确定要删除该群组吗?',
      content: '',
      onOk: () => {
        ListService.remove(this.state.group.id).then(() => {
          this.props.router.push(PAGE.LIST);
        });
      },
      onCancel() {},
    });
  };

  showDialog = (dialog, args) => this.setState({ showDialog: dialog, dialogArguments: args });

  closeDialog = () => this.setState({ showDialog: null });

  renderDialog(dialog) {
    const {
      params: { id },
      depts,
    } = this.props;
    const { group, dialogArguments, metas, groups } = this.state;
    const { name, total, description } = group;
    switch (dialog) {
      case DIALOG.RENAME:
        return (
          <EditNameDialog
            id={id}
            name={name}
            onConfirm={(name) => this.setState({ group: { ...group, name } })}
            onClose={this.closeDialog}
          />
        );
      case DIALOG.REDESCRIPTION:
        return (
          <EditDescriptionDialog
            id={id}
            description={description}
            onConfirm={(description) => this.setState({ group: { ...group, description } })}
            onClose={this.closeDialog}
          />
        );
      case DIALOG.GROUP_EDITOR:
        return (
          <TargetGroupEditor
            metas={metas}
            onClose={this.closeDialog}
            group={group}
            groups={groups}
            total={total}
            hasCustomerEditRights={this.hasCustomerEditRights}
            hasListEditRights={this.writable}
          />
        );
      case DIALOG.EXPORT_CSV:
        const fields = metas.customer.props.filter((x) => x.exportable);
        return (
          <ExportDialog
            type={1}
            id={id}
            total={total}
            onClose={this.closeDialog}
            fields={fields}
            origin="list"
            rights={this.props.rights}
          />
        );
      case DIALOG.BATCH_DEL_CUSTOMER:
        return <BatchDelete onClose={this.closeDialog} group={group} total={total} />;
      case DIALOG.MOVE_OUT:
        return (
          <MoveDialog
            type="move_to"
            onClose={this.closeDialog}
            {...dialogArguments}
            groups={groups}
          />
        );
      case DIALOG.COPY_LIST:
        return (
          <MoveDialog
            type="copy_to"
            onClose={this.closeDialog}
            {...dialogArguments}
            groups={groups}
          />
        );
      case DIALOG.ADD_CUSTOMER:
        return <AddCustomerDialog type="copy_to" onClose={this.closeDialog} id={group.id} />;
    }
  }

  renderFilterDescription = () => {
    const { metas, group } = this.state;
    if (!metas) {
      return;
    }
    const { subFilters = [], description } = group.filters || {};
    let error = '';
    if (subFilters.length === 0 || subFilters[0].conditions.length === 0) {
      return <Alert message="未设置条件" type="info" />;
    } else if (!subFilters[0].conditions[0].description) {
      error = '需要重新保存该群组条件';
    }

    if (error) {
      return <Alert message={error} type="error" />;
    } else {

      return (
        <Card className={'cl-section-card ant-card-no-head'} title={'群组规则'}>
          <FilterDeptsAlert
            resourceType={'list'}
            resourceCode={group.id}
          />
          <FilterShowBoard filters={group.filters} />
          <EventLineFilterBoard filters={group.filters}/>
        </Card>
      );
    }
  };

  onSave = (filters) => {
    const group = this.state.group;
    if (filters.subFilters) {
      group.filters = filters;
    }
    this.setState({ editMode: null });
  };

  closeEditDialog = () => this.setState({ editMode: null });

  render() {
    const { group, showDialog, editMode, metas, lastUpdated, groups } = this.state;
    if (!group || !group.id) {
      return <Spin />;
    }

    const {
      router,
      params: { customerId },
    } = this.props;
    const { isStatic, total, dateCreated, id, segmentId } = group;
    // segmentId存在则为cdp群组
    const isCdpGroup = segmentId;
    const hideClass = customerId ? 'hide' : 'show';

    let status = 'success',
      statusText = '圈选完成';
    if ((group.segmentStatus || group.status) === 'processing') {
      status = 'warning';
      statusText = '圈选中';
    } else if ((group.segmentStatus || group.status) === 'failed') {
      status = 'error';
      statusText = '圈选失败';
    }
    return (
      <>
        <Layout className={`${hideClass}`}>
          <Sider width={300} triggerTop={16}>
            <Card className={'cl-section-card'} title={'群组详情'}>
              <Form
                className={`cl-form-readonly cl-form-property-list`}
                layout="horizontal"
                wrapperCol={{ span: 16 }}
                labelCol={{ span: 8 }}
              >
                <Form.Item label="群组名称">
                  <p className="ant-form-text">
                    {group.name}
                    {this.writable && !isCdpGroup && (
                      <Button
                        size="small"
                        icon={'edit'}
                        type={'link'}
                        onClick={() => this.showDialog(DIALOG.RENAME)}
                      />
                    )}
                  </p>
                </Form.Item>
                <Form.Item label="群组描述">
                  <p className="ant-form-text">
                    <Tooltip title={group.description} overlayStyle={{ maxWidth: '400px' }}>
                      <span>{group.description}</span>
                    </Tooltip>
                    {this.writable && !isCdpGroup && (
                      <Button
                        size="small"
                        icon={'edit'}
                        type={'link'}
                        onClick={() => this.showDialog(DIALOG.REDESCRIPTION)}
                      />
                    )}
                  </p>
                </Form.Item>
                <Form.Item label="类型">
                  <p className="ant-form-text">
                    {
                      (() => {
                        return isStatic ? '静态群组' : '智能群组';
                      })()
                    }
                  </p>
                </Form.Item>
                {!isStatic && (
                  <Form.Item label="计算周期">
                    <p className="ant-form-text">
                      {(group.intervalDescription || '每天') + '重算'}
                    </p>
                  </Form.Item>
                )}
                <Form.Item label="状态">
                  <p className="ant-form-text">
                    <Badge status={status} text={statusText} />
                  </p>
                </Form.Item>
                <Form.Item label="客户人数">
                  <p className="ant-form-text">
                    {isStatic ? (
                      total
                    ) : (
                      <CheckingIcon
                        total={total}
                        render={(btn, total, data, iconButtonArgs) => (
                          <Row type="flex" align="middle">
                            <span className="font-size16">{total}&nbsp;</span>
                            {!isCdpGroup && <IconButton {...iconButtonArgs} both />}
                          </Row>
                        )}
                        id={id}
                        onFinish={(total, data) => {
                          group.total = total;
                          this.setState({ lastUpdated: data.lastUpdated });
                        }}
                      />
                    )}
                  </p>
                </Form.Item>
                <Form.Item label="最后更新时间">
                  <p className="ant-form-text">
                    {moment(lastUpdated || group.lastUpdated).format(format)}
                  </p>
                </Form.Item>
                <Form.Item label="创建日期">
                  <p className="ant-form-text"> {moment(dateCreated).format(format)}</p>
                </Form.Item>
              </Form>
            </Card>
            {!isStatic && this.renderFilterDescription()}
          </Sider>
          <Content>
            {!isCdpGroup &&
              <Alert
                className={'target-group-view-alert'}
                message={
                  <div className="title-button-group">
                    <Button
                      type={'link'}
                      icon="edit"
                      disabled={!metas || !metas.customer}
                      onClick={() => this.showDialog(DIALOG.GROUP_EDITOR)}
                    >
                      批量操作
                  </Button>
                    <Divider type="vertical" />
                    {this.writable && group.isStatic && (
                      <Button
                        type={'link'}
                        icon="plus-circle"
                        disabled={!metas || !metas.customer}
                        onClick={() => this.showDialog(DIALOG.ADD_CUSTOMER)}
                      >
                        添加客户
                      </Button>
                    )}
                    {this.writable && group.isStatic && <Divider type="vertical" />}
                    {this.writable && !group.isStatic && (
                      <Button
                        type={'link'}
                        icon="edit"
                        onClick={() => this.setState({ editMode: true })}
                      >
                        编辑
                      </Button>
                    )}
                    {this.writable && !group.isStatic && <Divider type="vertical" />}
                    {this.exportable && (
                      <Button
                        type={'link'}
                        icon="export"
                        onClick={() => this.showDialog(DIALOG.EXPORT_CSV)}
                        disabled={!metas || !metas.customer}
                      >
                        导出
                      </Button>
                    )}
                    {this.exportable && <Divider type="vertical" />}
                    {this.deletable && (
                      <Button type={'link'} icon="delete" onClick={this.removeGroup} danger>
                        删除群组
                      </Button>
                    )}
                  </div>
                }
              />
            }
            <ViewRightPanel
              groups={
                groups && groups.length > 0
                  ? groups.filter((item) => item.isStatic == true)
                  : groups
              }
              metas={metas}
              router={router}
              group={group}
              id={id}
              writable={this.writable}
              disableQueryOptimization={this.disableQueryOptimization}
              showDialog={this.showDialog}
              DIALOG={DIALOG}
            />
          </Content>
        </Layout>
        {editMode && <GroupEditor {...group} onSave={this.onSave} onClose={this.closeEditDialog} />}
        {customerId && (
          <CustomerDetail {...this.props} params={{ id: customerId }} groupName={group.name} />
        )}
        {showDialog && this.renderDialog(showDialog)}
      </>
    );
  }
}
