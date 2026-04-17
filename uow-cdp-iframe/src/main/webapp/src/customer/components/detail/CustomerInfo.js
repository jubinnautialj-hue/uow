import React, { Component } from 'react';
import { service } from '@convertlab/ui-common';
import { Button, message, Radio, Row, Tag, Form } from '@convertlab/c-design';
import CustomerBasicInfo from './CustomerBasicInfo';
import './CustomerInfo.less';
import MetaItem from './MetaItem';
import TagList from './TagList';
import TargetGroup from './TargetGroup';
import ItemListBlock from './ItemListBlock';

const RadioGroup = Radio.Group;
const ReportService = service.report.report;
const TagService = service.user.tag;
const ListService = service.meta.list;
const CustomerService = service.user.customer;
const DesensitizeSettingService = service.setting.desensitizeSetting;
export default class CustomerInfo extends Component {
  constructor(props) {
    super(props);
    const { rights } = props;
    this.state = {
      showAll: false,
      showOther: false,
      campaign: [],
      contentTags: [],
      staticGroups: [],
      channelsArray: [],
      customerTypes: [],
      groups: [],
      dealRows: [],
      dealRecords: [],
      decryptAttrMap: {},
    };

    if (rights) {
      this.writable = rights('customer.write');
      this.listWritable = rights('list.write');
      this.canShowMember = rights('member.membercenter.read');
    }
  }

  componentDidMount() {
    const id = this.props.id;
    if (id) {
      ReportService.as_campaign(id).then((res) => {
        const { status, data } = res;
        if (status == 200) {
          this.setState({
            campaign: data.filter((c) => c.campaign),
          });
        }
      });

      TagService.getContentTagStats(id).then((contentTags) => {
        this.setState({ contentTags: contentTags || [] });
      });

      ListService.query({ isStatic: true, isSystem: false }, 1, 999).then((data) => {
        this.setState({ staticGroups: data.rows });
      });

      CustomerService.type.query().then((customerTypes) => {
        this.setState({ customerTypes });
      });

      this.getMemberGroups();

      this.getDecryptAttrs();
    }
  }

  componentWillReceiveProps(nextProps) {
    this.setState({ customer: nextProps.customer });
  }

  getMemberGroups = () => {
    const id = this.props.id;
    ListService.memberGroups(id).then((data) => {
      if (data.error) {
        message.error('获取群组数据失败');
      } else {
        this.setState({ groups: data.filter((d) => d.isSystem == false) });
      }
    });
  };

  getDecryptAttrs = () => {
    DesensitizeSettingService.getCustomerSetting().then((customerSetting) => {
      if (!customerSetting.error) {
        if (customerSetting.decryptApi) {
          const decryptAttrMap = {};
          customerSetting.props.map((prop) => {
            decryptAttrMap[prop] = 'true';
          });
          this.setState({ decryptAttrMap });
        }
      }
    });
  };

  decrypt = (encryptValue) => {
    return DesensitizeSettingService.customerDecrypt({ encryptValue }).catch((err) => {});
  };

  showAll = () => this.setState({ showAll: !this.state.showAll });
  showOther = () => this.setState({ showOther: !this.state.showOther });

  onDelete = () => {
    const { id } = this.props;
    CustomerService.delete_customer(id).done(() => {
      message.success('删除成功');
      this.props.onBack();
    });
  };

  render() {
    const {
      customer,
      propsOnly,
      allMetas,
      id,
      memberId,
      channelsArray,
      updateCustomer,
      deletable,
    } = this.props;
    const {
      showAll,
      showOther,
      staticGroups,
      groups,
      campaign,
      contentTags,
      decryptAttrMap,
    } = this.state;

    let hasMore = false;
    return (
      <div className="customer-info">
        <CustomerBasicInfo
          memberId={memberId}
          customer={customer}
          channelsArray={channelsArray}
          updateCustomer={updateCustomer}
          writable={this.writable}
          deletable={deletable}
          canShowMember={this.canShowMember}
          metas={allMetas}
          decryptAttrMap={decryptAttrMap}
          decrypt={this.decrypt}
          onDelete={this.onDelete}
        />
        {!propsOnly && (
          <Row type="flex" justify="center">
            <RadioGroup value={showOther} onChange={this.showOther} buttonStyle="solid">
              <Radio.Button value={false} style={{ borderRadius: 0 }}>
                客户属性
              </Radio.Button>
              <Radio.Button value={true} style={{ borderRadius: 0 }}>
                更多信息
              </Radio.Button>
            </RadioGroup>
          </Row>
        )}
        {showOther ? (
          <>
            <TargetGroup
              id={id}
              groups={groups}
              disabled={!this.listWritable}
              staticGroups={staticGroups}
              refreshGroups={this.getMemberGroups}
            />
            <TagList id={id} writePermission={this.writable} contentTags={contentTags} />
            {campaign.length > 0 && (
              <ItemListBlock title="参加过的营销活动">
                {campaign.map(({ campaign, campaign_name }) => (
                  <Tag key={campaign} className="cl-tag-campaign">
                    {campaign_name || campaign}
                  </Tag>
                ))}
              </ItemListBlock>
            )}
          </>
        ) : (
          <Form
            labelCol={{ span: 8 }}
            wrapperCol={{ span: 16 }}
            className="cl-form-readonly cl-form-property-list"
          >
            {allMetas.map((meta) => {
              hasMore = hasMore || meta.regular;
              if (showAll || meta.regular) {
                return (
                  <MetaItem
                    meta={meta}
                    editable={this.writable}
                    key={meta.name}
                    decrypt={decryptAttrMap[meta.name] ? this.decrypt : null}
                    customer={customer}
                    updateCustomer={updateCustomer}
                  />
                );
              }
            })}
            {hasMore && (
              <Row type="flex" justify="center">
                <Button
                  type="link"
                  onClick={this.showAll}
                  icon={showAll ? 'up-circle' : 'down-circle'}
                >
                  {showAll ? '隐藏详细属性' : '显示全部属性'}
                </Button>
              </Row>
            )}
          </Form>
        )}
      </div>
    );
  }
}
