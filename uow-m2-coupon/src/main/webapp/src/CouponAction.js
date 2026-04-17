/**
 * Created by haikui on 9/8/2022.
 */
import React from 'react';
import { Input, InputNumber, Select } from 'antd';
import Base from './Base';
import './Action.less';
import { LabelRow } from '@convertlab/uilib';
import { APP_TYPE } from './constants';
import MmsService from "./services/mms";
import CampaignService from "./services/campaign";
import './css/CouponAction.less';
var MarketService = require('@convertlab/ui-common').service.market.index;

export default class CouponAction extends Base {
  constructor() {
    super();
    this.state = {

    };
  }

  componentWillMount() {
    this.state = {
      couponLists: [],
      selectMms: {},
      campaignList: [],
      selectCampaign: {},
      loadingMms: true,
      loadingCampaign: true,
      quota: 0,
      couponNum: 1,
      sourceList: [
        {
          label: '官方商城',
          value: 'emall'
        },
        {
          label: '会员联盟',
          value: 'member_alliance'
        }
      ],
      typeList: [
        {
          label: '代金券',
          value: 'cash_coupon'
        },
        {
          label: '抵用券',
          value: 'voucher'
        },
        {
          label: '活动券',
          value: 'sports_voucher'
        },
        {
          label: '折扣券',
          value: 'coupon'
        },
        {
          label: '商品券',
          value: 'goods_voucher'
        }
      ],
      selectSource: {
        label: '官方商城',
        value: 'emall'
      },
      selectType: {},
      showContent: '',
      originCouponLists: [],
      consitionsList: {
        cash_purchase: '现金购',
        free_collar: '免费领',
        point_exchange: '积分兑换'
      }
    };
  }

  onInit = (actionBody) => {
    if (Object.keys(actionBody).length === 0) {
      console.log('no actionBody')
      this.setState({
        defaultMms: '',
        defaultSource: '官方商城',
        defaultType: '',
        defaultCampaignId: '',
        channelId: '',
        subChannelId: '',
        cbuNo: ''
      }, () => {
        this.initData();
      });
    } else {
      console.log('have actionBody')
      console.log(actionBody)
      this.setState({
        defaultMms: actionBody.selectMms.label,
        defaultSource: actionBody.selectSource.label,
        defaultType: actionBody.selectType.label,
        couponNum: actionBody.voucherNum,
        defaultCampaignId: actionBody.campaignId,
        channelId: actionBody.channelId,
        subChannelId: actionBody.subChannelId,
        cbuNo: actionBody.cbuNo
        // defaultCampaignId: actionBody.selectCampaign.label
      }, () => {
        this.initData(actionBody);
      });
    }
  };

  onConfirm = () => {
    const { selectMms, couponNum, selectSource, selectType, showContent, subChannelId, defaultCampaignId, cbuNo, channelId } = this.state;
    console.log(selectMms)
    if (Object.keys(selectMms).length === 0) {
      return {
        error: {
          type: 'error',
          message: '请选择卡券'
        }
      };
    }

    if (!defaultCampaignId) {
      return {
        error: {
          type: 'error',
          message: '请输入CampaignId'
        }
      };
    }

    if (!subChannelId) {
      return {
        error: {
          type: 'error',
          message: '请输入SubChannelId'
        }
      };
    }

    if (!couponNum) {
      return {
        error: {
          type: 'error',
          message: '请填写发送数量'
        }
      };
    }
    return {
      actionBody: {
        customerId: "${id!\"\"}",
        cdmId: "${attr.attr1!\"\"}",
        flowId: "${flowId!\"\"}",
        copId: "${attr.attr20!\"\"}",
        attrtest1: "${event.c_membercoupon_send.attr6!\"\"}",
        attrtest2: "${event.c_m2_couopn_vin.attr2!\"\"}",
        mobilePhone: "${mobile!\"\"}",
        voucherNum: couponNum,
        selectMms: selectMms,
        selectSource: selectSource,
        selectType: selectType,
        campaignId: defaultCampaignId,
        channelId: channelId,
        subChannelId: subChannelId,
        cbuNo: cbuNo,
        showContent: showContent,
        voucherId: showContent.voucherId,
        voucherCode: showContent.voucherCode,
        voucherName: showContent.voucherName,
        voucherSource: showContent.voucherSource,
        voucherType: showContent.voucherType,
        condition: showContent.condition,
        applyBrandType: showContent.applyBrandType,
        voucherTypeContent: showContent.voucherTypeContent,
        useTerms: showContent.useTerms,
        needBookDealer: showContent.needBookDealer,
        startDate: showContent.startDate,
        endDate: showContent.endDate,
        description: showContent.description,
        satisfyAmount: showContent.satisfyAmount,
        createDate: showContent.createDate
      }
    };
  };

  initData = actionBody => {
    this.getCampaignList();
    MmsService.templateList({ pageSize: 300 }).then(v1 => {
      if (v1.msgCode === '000000') {
        const couponLists = v1.data.list.map(item => {
          return {
            label: item.voucherName,
            value: item.voucherId,
            campaignUuid: item.voucherCode
          };
        })
        this.setState({
          couponLists,
          originCouponLists: v1.data.list,
          loadingMms: false
        });
        if (actionBody) {
          this.setState({
            selectMms: actionBody.selectMms,
            selectSource: actionBody.selectSource,
            selectType: actionBody.selectType,
            showContent: actionBody.showContent
          });
        }
      }
    });
  }

  // onSearch = (value,type) => {
  //   if (this.timeout) {
  //     clearTimeout(this.timeout);
  //     this.timeout = null;
  //   }
  //   console.log(value)
  //   this.timeout = setTimeout(() => {
  //     if(type === 'mms'){
  //       this.searchMms(value);
  //     }else {
  //       this.searchCampaign(encodeURI(value));
  //     }
  //     // this.searchTag(value);
  //   }, 300);
  // };

  searchMms = name => {
    const { originCouponLists, couponLists } = this.state;
    console.log(name)
    let newArr = [];
    let originArr = originCouponLists.map(item => {
      return {
        label: item.voucherName,
        value: item.voucherId,
        campaignUuid: item.voucherCode
      };
    })
    originArr.forEach((item) => {
      if (item.label.indexOf(name) > -1 || item.value.indexOf(name) > -1) {
        newArr.push(item)
      }
    })
    this.setState({
      couponLists: newArr,
      loadingMms: false
    });
  };

  selectSearch = () => {
    const { selectSource, selectType } = this.state
    this.setState({
      couponLists: [],
      defaultMms: '',
      showContent: '',
      selectMms: ''
    }, () => {
      let params = {
        voucherSource: selectSource.value,
        voucherType: selectType.value,
        pageSize: 300
      }
      MmsService.templateList(params).then(res => {
        const couponLists = res.data.list.map(item => {
          return {
            label: item.voucherName,
            value: item.voucherId,
            campaignUuid: item.voucherCode
          };
        })
        this.setState({
          couponLists: couponLists,
          originCouponLists: res.data.list,
          loadingMms: false
        });
      })
    })
  }
  searchCampaign = name => {
    CampaignService.list(name).then(res => {
      const lists = res.rows.map(item => {
        return {
          label: item.title,
          value: item.id,
          campaignCode: item.uuid
        };
      })
      this.setState({
        campaignList: lists
      });
    });
  }

  changeCoupon = value => {
    let { selectMms, couponLists, originCouponLists } = this.state;
    if (value == selectMms.value) {
      return;
    }
    let mms = couponLists.find(item => item.value == value)
    let showContent = originCouponLists.find(item => item.voucherId == value)
    let originArr = originCouponLists.map(item => {
      return {
        label: item.voucherName,
        value: item.voucherId,
        campaignUuid: item.voucherCode
      };
    })
    this.setState({
      selectMms: mms,
      defaultMms: value,
      showContent: showContent,
      couponLists: originArr
    });
  }

  changeSource = value => {
    console.log(value)
    let { selectSource, sourceList } = this.state;
    if (value == selectSource.value) {
      return;
    }
    let data = sourceList.find(item => item.value == value)
    this.setState({
      selectSource: data,
    }, () => {
      this.selectSearch()
    });
  }

  changeType = value => {
    let { selectType, typeList } = this.state;
    if (value == selectType.value) {
      return;
    }
    let data = typeList.find(item => item.value == value)
    this.setState({
      selectType: data,
    }, () => {
      this.selectSearch()
    });
  }
  changeCampaign = value => {
    let { selectCampaign, campaignList } = this.state;
    if (value == selectCampaign.value) {
      return;
    }
    let campaign = campaignList.find(item => item.value == value)
    this.setState({
      selectCampaign: campaign
    });
  }

  updateCampaignId = e => {
    this.setState({ defaultCampaignId: e.target.value });
  }

  updateChannelId = e => {
    this.setState({ channelId: e.target.value });
  }

  updateSubChannelId = e => {
    this.setState({ subChannelId: e.target.value });
  }

  updateCbuNo = e => {
    this.setState({ cbuNo: e.target.value });
  }

  changeCouponNum = (value) => {
    let num = '';
    if (typeof value === 'string') {
      num = !isNaN(Number(value))
        ? value.replace(/^(\-)*(\d+)\.(\d).*$/, '$1$2')
        : '';
    } else if (typeof value === 'number') {
      num = !isNaN(value)
        ? String(value).replace(/^(\-)*(\d+)\.(\d).*$/, '$1$2')
        : '';
    } else {
      num = '';
    }
    if (num >= 12) {
      num = 12
    }
    if (num <= 1) {
      num = 1
    }
    this.setState({
      couponNum: num
    })
  }

  randerOptions = (optionsList) => {
    return optionsList.map((item, index) => {
      return <Select.Option value={item.value} key={index}>{item.label}</Select.Option>
    })
  }

  getCampaignList = async () => {
    this.setState({ loadingCampaign: true });
    try {
      var res = await MarketService.getList({ rows: 9999 });
      if (res.rows.length) {
        this.setState({ campaignList: res.rows });
      }
    } finally {
      this.setState({ loadingCampaign: false });
    }
  }

  onChangeCampaign = (value, option) => {
    const { props: { data = {} } } = (option || { props: {} });
    // const title = this.state.campaignList.filter(item => item.uuid === value)[0].title;
    this.state.defaultCampaignId = value;
    this.setState(this.state);
  }

  render() {
    const { defaultMms, couponNum, couponLists, showContent, sourceList, loadingMms, typeList, consitionsList,
      defaultSource, defaultType, defaultCampaignId, channelId, subChannelId, cbuNo, loadingCampaign, campaignList } = this.state;
    const campaignListOptions = Array.isArray(campaignList) && campaignList.map(item => <Option key={item.uuid}>{item.title}</Option>);
    return (
      <div className="plugin_action">
        <LabelRow title="Voucher Source">
          {
            defaultSource != undefined && <Select
              defaultValue={defaultSource}
              showSearch
              loading={false}
              optionFilterProp="children"
              notFoundContent="没有找到"
              onChange={this.changeSource}
              optionValueKey="value"
            >
              {this.randerOptions(sourceList)}
            </Select>
          }
        </LabelRow>
        <LabelRow title="Voucher Type">
          {
            defaultType != undefined && <Select
              defaultValue={defaultType}
              showSearch
              loading={false}
              optionFilterProp="children"
              notFoundContent="没有找到"
              onChange={this.changeType}
              optionValueKey="value"
            >
              {this.randerOptions(typeList)}
            </Select>
          }
        </LabelRow>
        <LabelRow title="Voucher">
          {
            defaultMms !== undefined &&
            <Select
              loading={loadingMms}
              // onSearch={value => this.onSearch(value,'mms')}
              showSearch
              optionFilterProp="children"
              notFoundContent="没有找到"
              onChange={this.changeCoupon}
              optionValueKey="value"
              value={defaultMms}
            >
              {this.randerOptions(couponLists)}
            </Select>
          }
        </LabelRow>
        {showContent && <div className="showContent">
          <div>
            <span>Service Content：{showContent.serviceContent}</span>
            <span>Gain Condition：{consitionsList[showContent.conditions]}</span>
          </div>
          <div>
            <span>Start Date：{showContent.startDate}</span>
            <span>End Date：{showContent.endDate}</span>
          </div>
        </div>}
        {showContent.applyBrandType && <div>可应用APP: {APP_TYPE[showContent.applyBrandType]}</div>}
        <LabelRow title="CampaignId">
          {
            // defaultCampaignId !== undefined &&
            <Select
              placeholder="Please select campaign"
              allowClear
              loading={loadingCampaign}
              value={defaultCampaignId}
              showSearch
              notFoundContent="Not Found"
              filterOption={(input, option) => {
                return option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
              }
              }
              onChange={this.onChangeCampaign}
            >
              {campaignListOptions}
            </Select>
          }
        </LabelRow>
        <LabelRow title="ChannelId">
          {
            channelId !== undefined &&
            <Input value={channelId}
              onChange={this.updateChannelId}
              placeholder="请输入ChannelId" />
          }
        </LabelRow>
        <LabelRow title="subChannelId">
          {
            subChannelId !== undefined &&
            <Input value={subChannelId}
              onChange={this.updateSubChannelId}
              placeholder="请输入subChannelId" />
          }
        </LabelRow>
        <LabelRow title="cbuNo">
          {
            cbuNo !== undefined &&
            <Input value={cbuNo}
              onChange={this.updateCbuNo}
              placeholder="请输入cbuNo" />
          }
        </LabelRow>
        <LabelRow title="Voucher Qty">
          <InputNumber value={couponNum} onChange={this.changeCouponNum} />
        </LabelRow>
      </div>
    );
  }
}
