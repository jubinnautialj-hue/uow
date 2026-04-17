import { Layout, message, Spin, Typography } from '@convertlab/c-design';
import { service } from '@convertlab/ui-common';
import moment from 'moment';
import React, { Component } from 'react';
import { SYSTEM_STAT_LIST } from '../../../setting/stats/constant';
import CustomerInfo from './CustomerInfo';
import CustomerTab from './CustomerTab';
import './index.less';
import KeyLabels from './KeyLabels';
import NoCustomer from './NoCustomer';

const { Paragraph } = Typography;
const CustomerService = service.user.customer;
const CampaignService = service.app.campaign;
const WechatService = service.content.wechat;
const ChannelService = service.user.channel;
const UserService = service.user.user;
const MetaService = service.meta.meta;
const CustomerStatService = service.setting.customerStat;
var UdoService = require('@convertlab/ui-common').service.udo.list;

const loyalty_fields = [
  'create_membership',
  'membershipNo',
  'membershipScore',
  'dateMemberReg',
  'hasMemberRight',
  'isMember',
];

export default class CustomerDetail extends Component {
  componentWillMount() {
    this.state = {
      customer: null,
      loading: true,
      member: {},
      eventMeta: {},
      campaign: [],
      pubAccountList: [],
      touchPoints: [],
      channelsArray: [],
      systemStatistics: {},
      statistics: [],
      eventSetting: [],
      recordType: 'point',
      allMetas: [],
      memberMetas: [],
      memberMore: [],
      stages: [],
      udoWidgets: [],
    };

    const { rights } = this.props;

    this.hasMemberRight = rights('member');
    this.editable = rights('customer.write');
    this.deletable = rights('customer.delete');
    this.readable = rights('customer.read');
    this.udo = rights('feature.udo');
  }

  componentDidMount() {
    const { id, params = {} } = this.props;
    if (this.readable) {
      this.loadCustomer(id || params.id);
    }
    if (this.udo) {
      UdoService.getList().then((res) => {
        this.getRelatedFields(res.rows);
      });
    }
  }
  getRelatedFields = (udoList) => {
    const { id, params = {} } = this.props;
    UdoService.getRelatedFields('customer').then((res) => {
      const relatedFields = res.rows;
      const request = [];
      const udoWidgets = [];
      relatedFields.map((field) => {
        const { objId, fieldId } = field;
        const query = {
          masterObjId: 'customer',
          secondaryObjId: objId,
          refFieldId: fieldId,
          masterBk: id || params.id,
        };
        udoWidgets.push(field);
        request.push(UdoService.getSecondData(query));
      });
      Promise.all(request).then((res) => {
        udoWidgets.forEach((widget, index) => {
          widget.udoInfo = udoList.find((l) => l.objId === widget.objId);
          widget.data = res.find((r, i) => i === index);
        });
        this.setState({ udoWidgets });
      });
    });
  };
  loadCustomer = (id) => {
    if (!id) {
      return;
    }

    this.setState({ loading: true });
    CustomerService.get(id)
      .then((result) => {
        if (result.error) {
          this.setState({
            loading: false,
          });
        } else if (result.merged) {
          this.setState({
            loading: false,
            toCustomerId: result.toCustomerIdStr,
          });
        } else {
          this.state.id = id;
          this.loadData(result);
        }
      })
      .catch((result) => {
        this.setState({
          loading: false,
        });

        if (result.status !== 404) {
          message.error('未知错误，请联系管理员');
        }
      });
  };

  loadData = (customer) => {
    Promise.all([
      MetaService.customer.get(),
      CampaignService.campaign.list(),
      CustomerService.stages(),
    ]).then(([metaData, campaign, stageResult]) => {
      this.state.campaign = campaign;
      const eventMeta = Object.values(metaData.events).filter((d) => d.isManual);

      const allMetas = metaData.props
        .filter((m) => {
          if (m.inDetailView && ['displayName', 'stage'].indexOf(m.name) == -1) {
            if (this.hasMemberRight || !loyalty_fields.includes(m.name)) {
              this.setCustomerData(m, customer);
              return true;
            }
          }
        })
        .sort((a1, a2) => a1.order - a2.order);

      if (customer.ownerId) {
        UserService.findByIds(customer.ownerId).then((ownerMap) => {
          const updateMeta = allMetas.find((meta) => {
            if (meta.name === 'ownerId') {
              meta.value = ownerMap[customer.ownerId];
              return true;
            }
          });

          if (updateMeta) {
            this.setState({ allMetas: [...allMetas], ownerMap });
          }
        });
      }

      this.setState({
        campaign,
        customer,
        eventMeta,
        allMetas,
        loading: false,
        stages: stageResult.map((x) => ({ label: x.name, value: x.key, stage: x.stage })),
      });

      this.loadStatistics(customer);
    });

    this.getChannelInfo();
  };

  loadStatistics = (customer) => {
    const { rights } = this.props;
    this.setState({ loadingStatistics: true });

    Promise.all([
      CustomerService.statistics.get(customer.id),
      CustomerStatService.getList({ page: 1, rows: 3000 }),
    ]).then(([systemStatistics, listRes]) => {
      if (systemStatistics.error || listRes.error) {
        this.setState({ loadingStatistics: false });
        message.error('获取客户指标失败');
        return;
      }
      let statistics = listRes.rows
        .filter((item) => item.displayOrder > -1)
        .sort((a, b) => a.displayOrder - b.displayOrder);

      if (statistics.length > 0) {
        CustomerService.statistics.getCustomer(customer.id).then((customer) => {
          this.setState({ loadingStatistics: false });
          if (customer.error) return;
          statistics.map((item) => {
            if (item.type === 'custom') {
              item.value = customer[item.storageIndex] || 0;
            } else {
              const systemItem = SYSTEM_STAT_LIST.find((sys) => sys.name === item.name) || {};
              let key = systemItem.key || '';

              if (~key.indexOf('&')) {
                item.value = 0;
                key.split('&').forEach((k) => {
                  item.value += Math.max(systemStatistics[k] || 0, 0);
                });
              } else {
                item.value = Math.max(systemStatistics[key] || 0, 0);
              }
            }

            item.value = item.value || 0;
            return item;
          });

          this.setState({
            statistics,
            systemStatistics,
          });
        });
      } else {
        this.setState({ loadingStatistics: false });
        statistics = SYSTEM_STAT_LIST.map((item, index) => {
          let key = item.key || '';
          if (~key.indexOf('&')) {
            item.value = 0;
            key.split('&').forEach((k) => {
              item.value += Math.max(systemStatistics[k] || 0, 0);
            });
          } else {
            item.value = Math.max(systemStatistics[key] || 0, 0);
          }
          return item;
        });
        this.setState({
          statistics,
          systemStatistics,
        });
      }
    });
  };

  getChannelInfo = () => {
    const id = this.state.id;
    if (id) {
      Promise.all([
        ChannelService.NewQueryChannelAccount(id),
        ChannelService.getTouchPoint(id),
        WechatService.pubAccount.query(),
      ]).then(([newChannel, touchPoints, pubAccountList]) => {
        const channelsArray = [];
        const pubMap = {};
        pubAccountList.map((p) => (pubMap[p.id] = p));
        newChannel.forEach((channel) => {
          if (channel.subscribe && pubMap[channel.accountId]) {
            channelsArray.push(pubMap[channel.accountId]);
          }
        });

        touchPoints.find((touchPoint) => {
          if (touchPoint.type === 'membershipId') {
            this.setState({ memberId: touchPoint.value });
            return true;
          }
        });

        this.setState({
          channelsArray,
          touchPoints,
          pubAccountList,
        });
      });
    }
  };

  setCustomerData = (meta, customerData, force) => {
    if (meta.name == 'campaignId' && customerData[meta.name]) {
      const campaign = this.state.campaign.find((c) => c.uuid == customerData[meta.name]) || {
        title: customerData[meta.name],
      };
      meta.value = campaign.title;
    } else {
      const fields = meta.isAttr ? customerData.attr : customerData;
      if (fields && (force ? fields.hasOwnProperty(meta.name) : fields[meta.name] !== null)) {
        if (meta.type === 'Date') {
          meta.value = moment(fields[meta.name]).format('YYYY-MM-DD');
        } else {
          meta.value = fields[meta.name];
        }
      }
    }
  };

  updateCustomer = async (data) => {
    const { id, allMetas } = this.state;
    const customer = await CustomerService.update(id, data);
    allMetas.map((meta) => this.setCustomerData(meta, data, true));
    this.setState({ customer: { ...customer, ...data } });
    message.success('客户更新成功');
  };

  onBack = () => {
    const { onBack } = this.props;
    if (onBack) {
      const { customer } = this.state;
      onBack(customer);
    }
  };

  render() {
    const {
      loading,
      customer,
      toCustomerId,
      channelsArray,
      pubAccountList,
      touchPoints,
      stages,
      systemStatistics,
      statistics,
      allMetas,
      memberId,
      recentContactTime,
      eventMeta,
      campaign,
      eventSetting,
      id,
      loadingStatistics,
      udoWidgets,
    } = this.state;

    if (loading) {
      return <Spin size="large" />;
    }

    const { rights, router } = this.props;

    return customer ? (
      <>
        <Layout.Sider width="380px" slideable={false} collapsible={false}>
          <CustomerInfo
            memberId={memberId}
            customer={customer}
            rights={rights}
            allMetas={allMetas}
            id={id}
            onBack={this.onBack}
            deletable={this.deletable}
            channelsArray={channelsArray}
            updateCustomer={this.updateCustomer}
          />
        </Layout.Sider>
        <Layout.Content className="customer_detail">
          <KeyLabels
            customer={customer}
            statistics={statistics}
            stages={stages}
            updateCustomer={this.updateCustomer}
            writePermission={this.editable}
            recentContactTime={recentContactTime}
            loading={loadingStatistics}
          />
          <CustomerTab
            allMetas={allMetas}
            eventMeta={eventMeta}
            campaign={campaign}
            pubAccountList={pubAccountList}
            touchPoints={touchPoints}
            systemStatistics={systemStatistics}
            eventSetting={eventSetting}
            rights={rights}
            id={id}
            editable={this.editable}
            stages={stages}
            customer={customer}
            loadingStatistics={loadingStatistics}
            udoWidgets={udoWidgets}
          />
        </Layout.Content>
      </>
    ) : (
        <Layout.Content>
          <NoCustomer
            onShowCustomer={
              toCustomerId
                ? () => {
                  router.push(`/list/id=${toCustomerId}`);
                  this.loadCustomer(toCustomerId);
                }
                : undefined
            }
          />
        </Layout.Content>
      );
  }
}
