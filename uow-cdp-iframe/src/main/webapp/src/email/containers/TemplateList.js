/**
 * Created by huangling on 3/7/2017.
 */

import {
  Alert,
  Button,
  Card,
  Col,
  Dropdown,
  Icon,
  Layout,
  message,
  Progress,
  Row,
  Table,
  Tooltip,
} from '@convertlab/c-design';
import { GroupMenu, service, ShareButton, StatisticCard } from '@convertlab/ui-common';
var ResourceService = require('@convertlab/ui-common').service.content.resource;
import { Menu } from 'antd';
import React, { Component } from 'react';
import { connect } from 'react-redux';
import DetailModal from '../components/DetailModal';
import * as EmailActions from '../actions/email';
import Threshold from '../components/Threshold';
import { sendStatus, templateColumns, templateSendColumns } from '../constants/columns';
import { CHANNELS_MAP, DIALOG_TYPE, SET_QUOTA } from '../constants/index';
import './TemplateList.less';

const { createTemplate, getQuotaInfo, mailHref, queryTemplates, removeTemplate } = EmailActions;

const MoveButton = GroupMenu.MoveButton;
const TagService = service.user.tag;
const EmailService = service.content.email;
const { requestVerify } = EmailService;
const FolderService = service.content.folder;

const Block = (props) => {
  const {
    icon,
    title,
    tooltip,
    titleIcon,
    number,
    children,
    trigger,
    titleText,
    percentage,
    color,
  } = props;
  return (
    <Col span="8">
      <StatisticCard
        bordered={false}
        icon={icon}
        color={color}
        title={
          <Row gutter={8} type="flex" align="middle">
            <Col>{title}</Col>
            <Col>
              <Tooltip title={tooltip} mouseLeaveDelay={0.5} trigger={trigger || 'hover'}>
                {titleIcon && <Icon type={titleIcon} />}
                {titleText && <a href="javascript:;">{titleText}</a>}
              </Tooltip>
            </Col>
          </Row>
        }
        percentage={percentage}
        value={number}
        desc={children}
      />
    </Col>
  );
};

class TemplateList extends Component {
  constructor(props) {
    super(props);
    this.state = {
      list: [],
      records: 0,
      loading: false,
      page: 1,
      pageSize: 20,
      folders: [],
      selectedFolder: { id: 'ALL' },
      selectedRowKeys: [],
      dialog: {},
    };
    this.groupMap = {};
  }

  componentDidMount() {
    this.updateData();
    getQuotaInfo().then((data) => {
      this.props.setQuotaInfo(data);
    });
  }

  updateData = (page, pageSize, search = this.state.searchText) => {
    if (typeof page != 'number') {
      page = this.state.page;
    }

    if (typeof pageSize != 'number') {
      pageSize = this.state.pageSize;
    }
    this.setState({ loading: true, page, pageSize, searchText: search });

    const { selectedFolder, folders, searchText } = this.state;
    const query = {
      status: '!deleted',
      q: search || searchText,
    };
    if (selectedFolder) {
      if (selectedFolder.id == 'NONE') {
        query.ids = folders.reduce((pre, f) => pre.concat(f.contents), []);
        query.not_in_ids = true;
      } else {
        query.ids = selectedFolder.contents;
      }
    }

    queryTemplates(page, pageSize, 'lastUpdated', 'desc', null, query)
      .then((data) => {
        data.rows.forEach((r) => {
          const channel = CHANNELS_MAP[r.channelId];
          if (channel) {
            r.domain = channel.domainName;
          }
          r.templateId = r.id;
        });
        this.setState({ list: data.rows, records: data.records, selectedRowKeys: [] });
        ResourceService.checkAccess(
          ShareButton.SHARE_TYPES.EMAIL_TEMPLATE,
          data.rows.map((row) => row.id)
        ).then((data) => {
          this.setState({ dataAccess: data });
        });
      })
      .always(() => this.setState({ loading: false, selectedRowKeys: [] }));
  };

  getColumns = () => {
    const sendCount = templateColumns.find((c) => c.key == 'sendCount');
    sendCount.render = (count, { massSendCount, scheduleCount, status, id }) => {
      if (status == 'verified' && (massSendCount || scheduleCount)) {
        return (
          <>
            {!!scheduleCount && (
              <Table.TableButton
                buttons={[
                  {
                    text: `定时中 ${scheduleCount} 次`,
                    onClick: () =>
                      this.setState({
                        dialog: { type: 'detail', args: { type: 'schedule', id } },
                      }),
                  },
                ]}
              />
            )}
            {!!massSendCount && (
              <Table.TableButton
                buttons={[
                  {
                    text: `已群发 ${massSendCount} 次`,
                    primary: true,
                    onClick: () =>
                      this.setState({
                        dialog: { type: 'detail', args: { type: 'send', id } },
                      }),
                  },
                ]}
              />
            )}
          </>
        );
      } else {
        return '--';
      }
    };

    const { available, router, setQuotaInfo, quota, rights } = this.props;

    if (rights.editable || rights.creatable || rights.sendable || rights.removable) {
      return templateColumns.concat({
        title: '操作',
        key: 'action',
        className: 'width10em',
        render: (_, record) => {
          const buttons = [];

          if (rights.creatable)
            buttons.push({
              icon: 'copy',
              disabled: record.loading,
              onClick: () => this.onClone(record),
              text: '复制',
            });
          if (rights.editable)
            buttons.push({
              icon: 'edit',
              disabled: !available || this.state.dataAccess?.[record.id] == 'read', //record.status == 'verifying' || record.status == 'verified' ||
              onClick: () => router.push(`template/id=${record.id}`),
              text: '编辑',
            });
          if (rights.sendable || rights.editable) {
            buttons.push({
              icon: 'cl:th_fasong', //
              // disabled: record.status != 'verified',
              onClick: () =>
                this.props.showDialog(DIALOG_TYPE.SENDING, {
                  channelId: record.channelId,
                  templateId: record.id,
                  isMember: rights.isMember,
                  sendable: rights.sendable,
                  setQuota: setQuotaInfo,
                  quota: quota.leftQuota,
                  type: record.type,
                  callback: this.updateData,
                }),
              text: '发送邮件',
            });
          }

          if (ShareButton.checkShare(rights.checkRight, ShareButton.SHARE_TYPES.EMAIL_TEMPLATE)) {
            buttons.push({
              ...ShareButton.BAST_DATA,
              onClick: () => {
                const resourceType = ShareButton.SHARE_TYPES.EMAIL_TEMPLATE;
                const resourceCode = record[ShareButton.SHARE_TYPE_DATA[resourceType].id];
                this.setState({ share: true, shareData: { resourceType, resourceCode } });
              },
            });
          }

          if (rights.removable) {
            buttons.push({
              icon: 'delete',
              danger: true,
              text: '删除',
              disabled: record.scheduleCount > 0 || this.state.dataAccess?.[record.id] == 'read',
              popUp: {
                title: '您确定删除该邮件吗?',
                onConfirm: () => {
                  removeTemplate(record.id).then(() => this.updateData());
                  TagService.saveContentTagMaps({
                    //清空内容标签
                    type: 'email_opened',
                    contentId: record.id,
                    contentName: record.name,
                    tags: [],
                  });
                },
              },
            });
          }

          return <Table.TableButton buttons={buttons} />;
        },
      });
    } else {
      return templateColumns;
    }
  };

  onChangeSelectedRowKeys = (selectedRowKeys) => this.setState({ selectedRowKeys });

  onClone = (email) => {
    let promise1 = createTemplate({
      ...email,
      ownerName: this.props.user.name,
      name: `复制_${email.name.substr(0, 26)}`,
      status: 'draft',
      externalId: new Date().valueOf().toString(),
    });
    let data = {
      type: 'email_opened',
      contentId: email.id,
    };
    let promise2 = TagService.getContentTagByContent(data);
    email.loading = true;
    this.setState({
      list: this.state.list,
    });
    Promise.all([promise1, promise2]).then(async (res) => {
      res[0] = res[0] || {};
      const dataTag = {
        type: 'email_opened',
        contentId: res[0].id,
        contentName: res[0].name,
        tags: res[1] || [],
      };
      const groupId = Number(this.state.selectedFolder.id);
      if (groupId) {
        await FolderService.moveTo(this.state.selectedFolder.id, [res[0].id], 'mail');
        const items = await FolderService.list('mail');
        this.refresh('move', { folderId: this.state.selectedFolder.id, items });
      }
      TagService.saveContentTagMaps(dataTag).then(() => {
        requestVerify(res[0].id)
          .then((reqV) => {
            email.loading = false;
            this.setState({
              list: this.state.list,
            });
            if (reqV.statusCode) {
              message.error(reqV.message, 4);
            } else {
              //页面重排
              this.setState({ page: 1, selectedFolder: { id: 'ALL' } });

              $('body').scrollTop(0);
              this.updateData();
            }
          })
          .fail((e) => {
            console.log('e', e);
          });
      });
    });
  };

  refresh = (type, data) => {
    if (type == 'move') {
      const selectedFolder =
        data.items.find((item) => item.id == data.folderId) || this.state.selectedFolder;
      this.setState(
        {
          selectedFolder,
          folders: data.items,
          page: 1,
        },
        this.updateData
      );
    } else if (type == 'click') {
      this.setState(
        {
          selectedFolder: data.item,
          page: 1,
        },
        this.updateData
      );
    } else {
      this.setState({ folders: data.items });
    }
  };

  setReminder = () =>
    this.props.showDialog(DIALOG_TYPE.SET_REMINDER_DIALOG, {
      onConfirm: (quota, mobile) => {
        // todo save quota
      },
    });

  closeDialog = () => this.setState({ dialog: {} });

  renderDialog() {
    const {
      dialog: { args, type },
    } = this.state;

    const onCancel = () => {
      if (args.onClose) {
        args.onClose();
      }
      this.closeDialog();
    };

    if (type === 'detail') {
      const { sendable } = this.props;
      return (
        <DetailModal
          {...args}
          actions={EmailActions}
          onClose={onCancel}
          sendable={sendable}
          updateData={this.updateData}
          groupMap={this.groupMap}
          templateSendColumns={templateSendColumns}
          statusColumnRender={sendStatus.render}
        />
      );
    }
  }

  render() {
    const { router, quota, available, rights } = this.props;
    const {
      records,
      loading,
      list,
      page,
      pageSize,
      selectedFolder,
      selectedRowKeys,
      folders,
    } = this.state;

    const { leftQuota = 0, todayUsedQuota = 0, todayQuota = 0, reputation = 0, error } = quota;

    return (
      <>
        <Layout.Sider>
          <GroupMenu
            selectedKey={selectedFolder.id}
            data={folders}
            loading={loading}
            type="mail"
            refresh={this.refresh}
          />
        </Layout.Sider>
        <Layout.Content>
          {error ? (
            <Alert message={error} type="error" showIcon />
          ) : (
            <Card className="title-row" title="账户信息" extra={<Threshold type="email" />}>
              <Row type="flex" gutter={16}>
                <Block
                  title="剩余配额"
                  icon="cl:yuliang"
                  color="#a1a6fe"
                  tooltip={
                    <div>
                      发邮件至<a href={mailHref}>success@convertlab.com</a>，联系充值
                    </div>
                  }
                  titleText="联系充值"
                  number={leftQuota}
                  trigger="click"
                >
                  <p style={{ height: 24 }}></p>
                </Block>
                <Block
                  title="当天可用额度"
                  color="#e2a45b"
                  titleIcon="question-circle-o"
                  tooltip="用户当天能够发送的邮件数量，信誉度越高，当天可用额度越高"
                  icon="cl:edu"
                  number={[todayQuota - todayUsedQuota, todayQuota]}
                >
                  <Progress
                    percent={(100 * (todayQuota - todayUsedQuota)) / todayQuota}
                    showInfo={false}
                  />
                </Block>
                <Block
                  icon="cl:rongyudu"
                  title="信誉度"
                  color="#58bee1"
                  titleIcon="question-circle-o"
                  tooltip={
                    <div>
                      用户的发信质量评分，良好的送达率、点击率、打开率将促成加分，大量的「无效地址」,「垃圾举报」,「退订」则会促成减分
                      <Alert
                        type="error"
                        showIcon
                        message="注意: 短时间内「无效地址」,「垃圾举报」的激增会直接导致信誉度减为负数 , 用户无法继续请求."
                      />
                    </div>
                  }
                  number={reputation}
                  percentage
                >
                  <Progress percent={reputation} showInfo={false} />
                </Block>
              </Row>
            </Card>
          )}
          <Table
            loading={loading}
            searchOptions={{
              placeholder: '搜索邮件名称或邮件内容',
              onSearch: (q) => this.updateData(1, pageSize, q),
            }}
            tableActions={
              rights.creatable && [
                <Dropdown
                  overlay={
                    <Menu>
                      <Menu.Item>
                        <Button
                          className="editor-type-button"
                          icon="code"
                          onClick={() => router.push('template/type=html')}
                        >
                          HTML编辑
                        </Button>
                      </Menu.Item>
                      <Menu.Item>
                        <Button
                          className="editor-type-button"
                          icon="cl:mubanxinxi"
                          onClick={() => router.push('template/type=module')}
                        >
                          模板编辑
                        </Button>
                      </Menu.Item>
                    </Menu>
                  }
                >
                  <Button icon="plus-circle" disabled={!available} type="link">
                    新建
                  </Button>
                </Dropdown>,
              ]
            }
            rowSelection={{
              selectedRowKeys: selectedRowKeys,
              onChange: this.onChangeSelectedRowKeys,
              rowActions: [
                <MoveButton
                  moveIds={selectedRowKeys}
                  type="mail"
                  refresh={this.refresh}
                  data={folders}
                  ref={(node) => (this.moveButton = node)}
                />,
              ],
            }}
            rowKey="id"
            pagination={{
              current: page,
              pageSize,
              total: records,
              onChange: this.updateData,
            }}
            columns={this.getColumns()}
            dataSource={list}
          />
          {this.renderDialog()}
          {this.state.share && (
            <ShareButton.ShareDialog
              {...this.state.shareData}
              onClose={() => this.setState({ share: false, shareData: null })}
            />
          )}
        </Layout.Content>
      </>
    );
  }
}

const mapStateToProps = (state) => ({
  groups: state.groups,
  available: state.email.available,
  quota: state.email.quota,
});

const mapDispatchProps = (dispatch) => ({
  setQuotaInfo: (quota) => dispatch({ type: SET_QUOTA, quota }),
  showDialog: (type, args) => dispatch({ type: DIALOG_TYPE.SET_DIALOG, dialogType: type, args }),
});

export default connect(mapStateToProps, mapDispatchProps)(TemplateList);
