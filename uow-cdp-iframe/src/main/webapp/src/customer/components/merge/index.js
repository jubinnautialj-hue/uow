/**
 * Created by huangling on 2/3/2018.
 */

import {
  Button,
  Card, Col, Divider,
  Icon,
  Layout,
  Popconfirm,
  Progress,
  Result,
  Row,
  Spin,
  Typography,
} from '@convertlab/c-design';
import { service, util } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import moment from 'moment';
import React, { Component } from 'react';
import './index.less';
import MergePage from './MergePage';
import ScanFinish from './ScanFinish';

const CustomerService = service.user.customer;
const MetaService = service.meta.meta;
const WechatService = service.content.wechat;
const getFakeProcess = util.fakeProcess;
const { Title } = Typography;

const MODE = {
  START: 'start',
  DATA_READY: 'data_ready',
  MANUAL_MERGE: 'manual_merge',
};

const MERGE_TYPE = {
  MOBILE: 'mobile',
  EMAIL: 'email',
};

export const MERGE_DESC = {
  mobile: '手机号',
  email: '邮箱',
};

const TASK_STATUS = {
  INIT: 'init',
  SCAN: 'scan',
  MERGE: 'merge',
  FINISH: 'finish',
};

const MergeTypeCard = ({ icon, desc, disabled, value, type, onClick }) => (
  <Card
    selected={type === value}
    onClick={() => onClick(type)}
    className={`cl-merge-type-card cl-card-hoverable ${
      disabled ? `cl-merge-type-card-disabled` : ''
    }`}
  >
    <Icon type={icon} />
    <span>{desc}</span>
  </Card>
);
export default class Merge extends Component {
  componentWillMount() {
    this.state = {
      mergeType: '',
      mergeGroups: [],
      mode: MODE.START,
      scan: {},
      dataSummary: {},
      categoryId: '',
      loading: true,
      pagination: {
        current: 1,
        pageSize: 5,
        total: 0,
      },
      showDialog: false,
      isBatchRunning: false,
    };
  }

  componentDidMount() {
    this.tryGetTask();
    this.fakeProcess = getFakeProcess();
    this.init = true;
  }

  componentWillUnmount() {
    this.fakeProcess.stop();
  }

  tryGetTask = () => {
    this.state.scan = {
      percent: null,
      id: '',
    };

    this.setState({
      loading: true,
      mergeType: '',
    });
    CustomerService.merge.tryGetTask().then((result) => {
      if (result.id) {
        this.state.scan.id = result.id;
        this.state.mode = MODE.START;

        if (this.init) {
          this.state.hasUnfinished = true;
        }

        this.init = false;
        this.state.scan.dateScan = moment(result.dateScan).format('YYYY-MM-DD HH:mm:ss');
        this.setState({
          mergeType: result.type,
          scan: {
            ...this.state.scan,
            percent: 20,
          },
        });
        this.queryTaskStatus({ id: result.id });
      }
      this.setState({ loading: false });
    });
  };

  queryTaskStatus = (task) => {
    if (task) {
      if (!task.status || task.status === TASK_STATUS.SCAN) {
        this.fakeProcess.start({
          getStatus: () => CustomerService.merge.getTaskStatus(task.id),
          isFinished: (task, percent) => {
            this.setState({
              scan: {
                ...this.state.scan,
                percent: percent,
                dateScan: moment(task.dateScan).format('YYYY-MM-DD HH:mm:ss'),
              },
            });

            if (task.status !== TASK_STATUS.SCAN) {
              this.queryTaskCategory(task.id);
              return true;
            }
          },
        });
      } else {
        this.queryTaskCategory(task.id);
      }
    }
  };

  queryTaskCategory = (id = this.state.scan.id) => {
    CustomerService.merge.getTaskCategories(id).then((data) => {
      if (data) {
        let totalGroup = 0,
          totalCustomer = 0,
          isBatchRunning = false;
        const categoryMap = {};
        data.map((d) => {
          totalCustomer += d.customerCount;
          totalGroup += d.groupCount;
          categoryMap[d.id] = d;

          if (d.status === 'autoMerge') {
            isBatchRunning = true;
          }
        });
        const { scan } = this.state;

        this.setState({
          scan: {
            ...scan,
            percent: 100,
          },
          categories: data,
          categoryMap: categoryMap,
          dataSummary: { totalGroup, totalCustomer },
          mode: MODE.DATA_READY,
          isBatchRunning,
        });
      }
    });
  };

  startScan = (mergeType) => {
    this.setState({
      scan: {
        ...this.state.scan,
        percent: 5,
      },
    });

    CustomerService.merge.createTask(mergeType).then((task) => {
      if (task) {
        this.state.scan.id = task.id;
        CustomerService.merge.startScan(task.id).then((result) => {
          this.queryTaskStatus(result);
        });
      }
    });
  };

  finishTask = () => {
    this.setState({ loading: true });
    CustomerService.merge.finishTask(this.state.scan.id).then((result) => {
      if (result) {
        this.tryGetTask();
        this.setState({ mode: MODE.START, hasUnfinished: false });
      }
      this.setState({ loading: false });
    });
  };

  onChangeMergeType = (mergeType) => {
    this.setState({ mergeType });
    this.startScan(mergeType);
  };

  startMerge = (record) => {
    const categoryId = record.id;

    this.setState({
      loading: true,
      mode: MODE.MANUAL_MERGE,
      readOnly: record.type === 'forbid',
    });

    const priorityEnable = true;
    const getIdentity = priorityEnable
      ? MetaService.identity.getIdentity
      : MetaService.identity.get;

    Promise.all([
      CustomerService.merge.getCategoryDetail(categoryId, { rows: 6, page: 1 }),
      MetaService.customer.get(),
      WechatService.pubAccount.query(),
      getIdentity(),
    ]).then(([mergeResult, metaData, pubAccounts, identities]) => {
      const mergeGroups = mergeResult.rows;
      if (mergeGroups) {
        const pubAccountMap = {},
          identityDefMap = {};
        pubAccounts.map((p) => (pubAccountMap[p.id] = p));

        if (!identities.error) {
          const identitiesRows = priorityEnable ? identities : identities.rows;
          identitiesRows.map((p) => (identityDefMap[p.name] = p));
        }

        this.setState({
          categoryId,
          pubAccountMap,
          identityDefMap,
          mergeGroups,
          pagination: {
            ...this.state.pagination,
            total: record.leftGroupCount || record.groupCount,
          },
        });
      }

      const metaMap = {};
      metaData.props.map((m) => {
        if (
          m.inDetailView &&
          ['lastUpdated', 'displayName', 'id', 'idStr'].indexOf(m.name) === -1
        ) {
          metaMap[m.name] = m;
        }
      });
      this.setState({ metaMap, loading: false });
    });
  };

  refreshCategory = (id) => {
    this.setState({ loading: true });
    CustomerService.merge.getCategory(id).then((result) => {
      if (result) {
        this.setState({
          categories: this.state.categories.map((category) => {
            if (category.id === id) {
              this.state.categoryMap[id] = result;
              return result;
            } else {
              return category;
            }
          }),
          pagination: {
            ...this.state.pagination,
            total: result.leftGroupCount,
          },
        });
      }
      this.setState({ loading: false });
    });
  };

  getMergeGroups = async ({ current, lazy, query, needTotal }) => {
    const { categoryId, pagination } = this.state;
    if (needTotal) {
      this.setState({
        mergeGroups: [],
        pagination: {
          ...pagination,
          current: 1,
          searchTotal: 0,
        },
      });
    }

    const mergeResult = await CustomerService.merge.getCategoryDetail(categoryId, {
      rows: 5,
      page: current,
      q: query,
      needTotal,
    });

    if (!mergeResult.error) {
      if (mergeResult.rows.length > 0) {
        if (lazy) {
          // this data is not actually displayed, but in the waiting list
          this.state.mergeGroups.push(...mergeResult.rows);
        } else {
          this.setState({
            mergeGroups: mergeResult.rows,
            pagination: {
              ...pagination,
              current,
              searchTotal: needTotal ? mergeResult.records : pagination.searchTotal,
            },
          });
          this.getMergeGroups({ current: current + 1, query, lazy: true });
        }
      } else {
        this.allGroupLoaded = true;
      }
    }
  };

  allGroupLoaded = false;
  onFinishMerge = (id) => {
    const { mergeGroups, categoryId, pagination } = this.state;
    if (mergeGroups.length > 1) {
      this.setState({
        mergeGroups: mergeGroups.filter((g) => g.id !== id),
      });

      this.refreshCategory(categoryId);

      if (mergeGroups.length <= 5 && !this.allGroupLoaded) {
        this.getMergeGroups({ current: pagination.current + 1, lazy: true });
      }
    } else {
      this.queryTaskCategory();
      this.backToReady();
    }
  };

  backToReady = () => {
    this.setState({
      mode: MODE.DATA_READY,
      mergeGroups: [],
    });
  };

  renderStart = () => {
    const {
      mode,
      categoryId,
      mergeType,
      loading,
      isBatchRunning,
      categories,
      dataSummary,
      scan,
    } = this.state;

    if (loading) {
      return <Spin />;
    }

    const scaning = scan.percent !== null;
    const title = scaning ? '正在扫描客户...' : '请选择合并方式';
    const description = `正在查找相同${MERGE_DESC[mergeType]}的客户...`;

    return (
      <Layout.Content>
        <Card>
          {mode === MODE.START ? (
            <Row type="flex" gutter={[20, 20]} className="cl-customer-merge-content">
              <Col span={6}>
                <Result
                  icon={<Icon type="cl:qunzu" />}
                  title="客户合并"
                  subTitle="支持合并手机号或邮箱属性相同的客户"
                />
              </Col>
              <Col span={1}>
                <Divider type="vertical" style={{ height: '100%' }} />
              </Col>
              <Col span={17}>
                <p className="cl-heading">{title}</p>
                <div className="cl-merge-type-box">
                  <MergeTypeCard
                    onClick={this.onChangeMergeType}
                    type={MERGE_TYPE.MOBILE}
                    value={mergeType}
                    icon="mobile"
                    desc="合并手机号相同的客户"
                  />
                  <MergeTypeCard
                    onClick={this.onChangeMergeType}
                    type={MERGE_TYPE.EMAIL}
                    disabled={scaning}
                    value={mergeType}
                    icon="mail"
                    desc="合并邮箱相同的客户"
                  />
                </div>
                <div hidden={!scaning}>
                  <Progress percent={scan.percent || 0} showInfo={false} status="active" />
                  <h6>{description}</h6>
                </div>
                <div style={{ marginTop: 20 }} hidden={!scaning}>
                  <Popconfirm
                    title="确定要停止扫描吗"
                    onConfirm={this.finishTask}
                    okText="确定"
                    cancelText="取消"
                  >
                    <Button type="danger">停止扫描</Button>
                  </Popconfirm>
                </div>
              </Col>
            </Row>
          ) : (
            <ScanFinish
              categories={categories}
              mergeType={mergeType}
              dataSummary={dataSummary}
              scan={scan}
              loading={loading}
              isBatchRunning={isBatchRunning}
              categoryId={categoryId}
              onFinishTask={this.finishTask}
              onStartMerge={this.startMerge}
              onAddToGroup={this.showAddToGroup}
              onRefresh={this.refreshCategory}
            />
          )}
        </Card>
      </Layout.Content>
    );
  };

  render() {
    const { mode, isBatchRunning, hasUnfinished } = this.state;

    return (
      <Layout>
        {mode === MODE.MANUAL_MERGE ? (
          <MergePage
            {...this.state}
            queryTaskCategory={this.queryTaskCategory}
            onMerge={this.getMergeGroups}
            onFinishMerge={this.onFinishMerge}
            onBack={this.backToReady}
            onFinishTask={this.finishTask}
          />
        ) : (
          this.renderStart()
        )}
        {hasUnfinished && (
          <Modal title="上次合并未结束">
            <Row className="cl-customer-merge-dialog">
              <Row>
                <Title level={4}>
                  {isBatchRunning
                    ? '检测到后台正在处理批量合并，需要强制停止吗?'
                    : '确定要结束本次合并吗?'}
                </Title>
              </Row>
              <Row>
                <Button onClick={() => this.setState({ hasUnfinished: false })} type="primary">
                  继续上次合并
                </Button>
                <Button type={isBatchRunning ? 'danger' : 'primary'} onClick={this.finishTask}>
                  重新开始合并
                </Button>
              </Row>
            </Row>
          </Modal>
        )}
      </Layout>
    );
  }
}
