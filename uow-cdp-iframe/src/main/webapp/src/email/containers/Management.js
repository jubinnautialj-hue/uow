/**
 * Created by huangling on 18/8/2017.
 */

import {
  Alert,
  Layout,
  message,
  Table,
  Tabs,
  Typography,
  Row,
  Col,
  Card,
} from '@convertlab/c-design';
import { dialog } from '@convertlab/ui-common';
import React, { Component } from 'react';
import {
  addToList,
  checkIncorrect,
  cleanIncorrect,
  getIncorrect,
  getNotExisting,
  getReportSpam,
  getUnsubscribed,
} from '../actions/email';
const { Paragraph } = Typography;

import * as Columns from '../constants/columns';

const TabPane = Tabs.TabPane;
const AddToGroup = dialog.AddToGroup;

const EMAIL_TYPE = {
  Incorrect: '格式非法', // 格式非法
  Unsubscribed: '退订', //退订
  ReportSpam: '垃圾举报', // 垃圾举报
  NotExisting: '地址不存在', // 地址不存在
};

export default class Management extends Component {
  constructor(props) {
    super(props);
    this.state = {
      tab: 'Incorrect',
      UnsubscribedList: [],
      ReportSpamList: [],
      NotExistingList: [],
      IncorrectList: [],
      pagination: {
        page: 1,
      },
      loading: true,
      showAddGroupDialog: false,
      status: '', //loading Incorrect email status
    };
  }

  componentDidMount() {
    this.getData(this.state.tab);
  }

  onChangeTab = (tab) => this.getData(tab);

  onAddToGroup = () => this.setState({ showAddGroupDialog: true });

  getData = (type) => {
    let promise;
    switch (type) {
      case 'Unsubscribed':
        promise = getUnsubscribed();
        break;
      case 'ReportSpam':
        promise = getReportSpam();
        break;
      case 'NotExisting':
        promise = getNotExisting();
        break;
      case 'Incorrect':
        this.onChangePage(1, type);
    }

    if (promise) {
      this.setState({ loading: true });
      return promise
        .then((list) => {
          this.setState({ [`${type}List`]: list, tab: type, pagination: { page: 1 } });
        })
        .always(() => {
          this.setState({ loading: false });
        });
    }
  };

  onChangePage = (page, tab = this.state.tab) => {
    if (tab === 'Incorrect') {
      this.setState({ loading: true });
      getIncorrect(page)
        .then((result) => {
          if (result.status === 'done') {
            this.setState({
              IncorrectList: result.rows,
              pagination: {
                page,
                total: result.records,
              },
            });
          }
          this.setState({ tab, status: result.status });
        })
        .always(() => {
          this.setState({ loading: false });
        });
    } else {
      this.setState({
        tab,
        pagination: {
          page,
          total: this.state[`${tab}List`].length,
        },
      });
    }
  };

  syncIncorrectEmail = () => {
    this.setState({ loading: true });
    checkIncorrect()
      .then((checking) => {
        this.setState({ status: checking.status });
        return getIncorrect(1);
      })
      .then((result) => {
        if (result.status == 'done') {
          this.setState({
            IncorrectList: result.rows,
            pagination: {
              page: 1,
              total: result.records,
            },
          });
        }
        this.setState({ status: result.status });
      })
      .always(() => {
        this.setState({ loading: false });
      });
  };

  cleanIncorrectEmail = () => {
    this.setState({ loading: true });
    cleanIncorrect()
      .then(() => {
        message.info('删除完毕！');
      })
      .always(() => {
        this.setState({ loading: false });
      });
  };

  render() {
    const { router, rights } = this.props;
    const {
      loading,
      showAddGroupDialog,
      tab,
      status,
      pagination: { page, total },
    } = this.state;

    return (
      <Layout.Content>
        <Row gutter={[20, 20]}>
          <Col>
            <Alert
              showIcon
              message="为了将您的信誉度维护在一个良好的水平，群发时将自动过滤掉所有的问题邮箱"
              type="info"
            />
          </Col>
          <Col>
            <Card>
              <Tabs activeKey={tab} type="card" onChange={this.onChangeTab}>
                {Object.keys(EMAIL_TYPE).map((key) => {
                  const list = this.state[`${key}List`];

                  const tableActions = rights.editable && [
                    tab == 'Incorrect' && {
                      icon: 'sync',
                      text: '检测格式非法的邮箱',
                      disabled: status == 'processing',
                      onClick: this.syncIncorrectEmail,
                    },
                    {
                      icon: 'usergroup-add',
                      text: '将相关客户加入群组',
                      disabled: list.length == 0,
                      onClick: this.onAddToGroup,
                    },
                    tab == 'Incorrect' && {
                      icon: 'delete',
                      text: '删除邮箱地址',
                      disabled: list.length == 0,
                      popUp: {
                        title: '确定删除当前所有客户的非法邮箱吗？',
                        onConfirm: this.cleanIncorrectEmail,
                      },
                    },
                  ];
                  return (
                    <TabPane tab={EMAIL_TYPE[key]} key={key}>
                      <Table
                        rowKey="id"
                        loading={loading}
                        columns={Columns[`${key}Columns`]}
                        pagination={{
                          current: page,
                          total,
                          pageSize: 20,
                          onChange: (page) => this.onChangePage(page),
                        }}
                        dataSource={list}
                        tableActions={tableActions?.filter((b) => b)}
                      />
                    </TabPane>
                  );
                })}
              </Tabs>
            </Card>
          </Col>
        </Row>

        {showAddGroupDialog && (
          <AddToGroup
            onSave={(listId) => addToList(tab, listId)}
            onClose={() => this.setState({ showAddGroupDialog: false })}
          />
        )}
      </Layout.Content>
    );
  }
}
