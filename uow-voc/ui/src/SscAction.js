import React from 'react';
import { Select, Input, message } from 'antd';
import _ from 'lodash';
import { LabelRow } from '@convertlab/uilib';
import Base from './Base';
import KeyValue from './Keyvalue';
import Service from './services/service';
import './action.less';
import { getJsonFromArr } from './util';
import {
  EXPIRE_TIME_TYPE,
  BRAND_TYPES
} from './constants';

const MarketService = require('@convertlab/ui-common').service.market.index;
const { Option } = Select;

export default class SscAction extends Base {
  constructor() {
    super();
  }
  componentWillMount() {
    this.state = {
      loadingCampaign: false,
      validTime: '',
      timeType: '',
      campaignList: [],
      campaignId: '',
      insertParam: [['businessId', '']],
      typeList: [],
      activeListTypes: [],
      availableList: [],
      listType: '',
      activeListType: '',
      currentVoc: {},
      currentBrand: '',
      isOldData: false
    };
    this.getCampaignList();
    this.getListTypes();
    this.getActiveListTypes();
  }

  // 获取营销活动列表
  getCampaignList = async () => {
    this.setState({ loadingCampaign: true });
    try {
      // params is refer to dmhub-ui sms
      const params = {
        rows: 9999,
        folderId: -1,
        select: 'id,uuid,title',
        order: 'desc'
      };
      var res = await MarketService.getList(params);
      if (res.rows.length) {
        this.setState({ campaignList: res.rows });
      }
    } finally {
      this.setState({ loadingCampaign: false });
    }
  }

  getListTypes = async () => {
    try {
      var res = await Service.getListTypes();
      if (res.data) {
        this.setState({ typeList: res.data });
      }
    } finally {
    }
  }

  getActiveListTypes = async () => {
    try {
      var res = await Service.getActiveListTypes();
      if (res.data) {
        this.setState({ activeListTypes: res.data });
      }
    } finally {
      this.setState({ loadingCampaign: false });
    }
  }

  getAvailibleList = async (type, name, activeType, brand) => {
    try {
      var res = await Service.getAvailibleList(type, name, activeType, brand);
      if (res.code == 200) {
        this.setState({ availableList: res.data.data.items });
      }
    } finally {
      this.setState({ loadingCampaign: false });
    }
  }

  onSearchList = (value) => {
    const { listType, activeListType, currentBrand } = this.state;
    this.getAvailibleList(listType, value, activeListType, currentBrand);
  }

  onChangeCampaign = (value, option) => {
    this.setState({ campaignId: value });
  }

  onChangeTimeType = (value) => {
    this.setState({ timeType: value });
  }


  onChangeVoc = (value) => {
    let insertParam = this.state.insertParam;
    const hasSurveyId = insertParam.filter(item => {
      return item[0] == 'surveyId'
    });
    if (value === undefined && hasSurveyId.length) {
      const index = insertParam.findIndex(item => item[0] === 'surveyId');
      insertParam.splice(index, 1);
      this.setState({ currentVoc: {}, insertParam: insertParam });
      return;
    }
    const currentVoc = this.state.availableList.filter(item => item.surveyId === value);
    if (!hasSurveyId.length) {
      insertParam.push(['surveyId', value]);
    } else {
      const index = insertParam.findIndex(item => item[0] === 'surveyId');
      insertParam.splice(index, 1, ['surveyId', value])
    }
    this.setState({ currentVoc: currentVoc[0] }, () => { this.setState({ insertParam: insertParam }) });
  }

  onChangevalidTime = (e) => {
    this.setState({ validTime: e.target.value });
  }

  onChangeActiveListType = (value) => {
    const { currentBrand, listType } = this.state;
    this.setState({ activeListType: value, currentVoc: {} });
    this.getAvailibleList(listType, '', value, currentBrand);
  }

  onChangeBrand = (value) => {
    const { activeListType, listType } = this.state;
    this.setState({ currentBrand: value, currentVoc: {} });
    this.getAvailibleList(listType, '', activeListType, value);
  }

  onChangeListType = (value) => {
    const { activeListType, currentBrand } = this.state;
    this.setState({ listType: value, currentVoc: {} }, () => {
      this.getAvailibleList(value, '', activeListType, currentBrand);
    });
  }

  onInit = (actionBody) => {
    if (Object.keys(actionBody).length === 0) {
      this.initData();
    } else {
      this.setState({
      }, () => {
        this.initData(actionBody);
      });
    }
  };

  onConfirm = () => {
    const { validTime, timeType, campaignId, insertParam, listType, activeListType, currentBrand, currentVoc } = this.state;
    let targetInsertValue = {};
    if (!listType) {
      return {
        error: {
          type: 'error',
          message: '请选择业务类型'
        }
      }
    }
    if (Array.isArray(insertParam)) {
      targetInsertValue = getJsonFromArr(insertParam);
      const businessOrsureyIdList = insertParam.filter((item, index) => {
        return item[0] === 'businessId' || item[0] === 'surveyId';
      });
      if (businessOrsureyIdList.length === 0) {
        return {
          error: {
            type: 'error',
            message: 'businessId未配置，请重新配置'
          }
        }
      }
      if (businessOrsureyIdList.length === 1) {
        const businessOrsureyItem = businessOrsureyIdList[0];
        if (businessOrsureyItem[0]) {
          if (businessOrsureyItem[0] === 'businessId') {
            return {
              error: {
                type: 'error',
                message: 'surveyId未配置，请重新配置'
              }
            }
          } else {
            return {
              error: {
                type: 'error',
                message: 'businessId未配置，请重新配置'
              }
            }
          }
        } else {
          return {
            error: {
              type: 'error',
              message: 'businessId未配置，请重新配置'
            }
          }
        }
      }
      else {
        for (let index = 0; index < businessOrsureyIdList.length; index++) {
          const element = businessOrsureyIdList[index];
          if (element.length === 2 && !element[1]) {
            message.error(`${element[0]}未配置，请重新配置`);
            return;
          }
          if (element.length === 3 && element[0] && !element[1] && !element[2]) {
            message.error(`${element[0]}未配置，请重新配置`);
            return;
          }
        }
      }
      for (let index = 0; index < insertParam.length; index++) {
        const element = insertParam[index];
        if (element.length === 2 && !(element[0] && element[1])) {
          message.error(`客户信息配置有误，请重新配置。`);
          return;
        }
        if (element.length === 3) {
          const isNotBlankElement = element.filter(item => {
            return !!item;
          });

          if (isNotBlankElement.length === 1) {
            message.error(`客户信息配置有误，请重新配置。`);
            return;
          }
        }
      }

    } else {
      targetInsertValue = insertParam;
    }
    if (!currentVoc.surveyId) {
      return {
        error: {
          type: 'error',
          message: 'surveyId未配置，请重新配置'
        }
      }
    }
    if (validTime && !validTime.match(/^[0-9]*[1-9][0-9]*$/)) {
      return {
        error: {
          type: 'error',
          message: '问卷有效期设置有误，请重新设置问卷有效期'
        }
      };
    }

    if (validTime > 999) {
      return {
        error: {
          type: 'error',
          message: '问卷有效期设置有误，请重新设置问卷有效期'
        }
      };
    }
    if ((validTime && !timeType) || (!validTime && timeType)) {
      return {
        error: {
          type: 'error',
          message: '问卷有效期设置有误，请重新配置'
        }
      };
    }
    return {
      actionBody: {
        tenantId: "${tenantId!\"\"}",
        customerId: "${id!\"\"}",
        flowId: "${flowId!\"\"}",
        validTime: validTime ? validTime + timeType : "",
        campaignOfFlow: "${campaign!\"\"}",
        campaignOfAction: campaignId,
        insertParam: JSON.parse(targetInsertValue),
        listType: listType,
        activeListType: activeListType,
        currentBrand: currentBrand,
        currentVoc: currentVoc
      }
    };
  }

  initData = actionBody => {
    if (actionBody) {
      const { tenantId, customerId, flowId, validTime, campaignOfAction, insertParam, listType,
        activeListType, currentBrand, currentVoc } = actionBody;
      if (!listType) {
        this.setState({ isOldData: true });
      }
      let extras_arr = [];
      let tempTimeType = '';
      let tempValidTime = '';
      if (listType) {
        this.getAvailibleList(listType, '', activeListType, currentBrand);
      }
      if (insertParam) {
        const _extras = (typeof insertParam === 'string') ? JSON.parse(insertParam) : insertParam;

        for (let key in _extras) {
          extras_arr.push([key, _extras[key]]);
        }
      }
      if (validTime && (validTime.endsWith('w') || validTime.endsWith('d') || validTime.endsWith('h'))) {
        tempValidTime = validTime.slice(0, -1);
        tempTimeType = validTime.slice(-1);
      }
      // listType是新ssc的代表
      if (listType) {
        this.setState({
          tenantId: tenantId,
          customerId: customerId,
          flowId: flowId,
          campaignId: campaignOfAction,
          insertParam: extras_arr,
          validTime: tempValidTime,
          timeType: tempTimeType,
          listType: listType,
          activeListType: activeListType,
          currentBrand: currentBrand,
          currentVoc: currentVoc
        })
      } else {
        this.setState({
          tenantId: tenantId,
          customerId: customerId,
          flowId: flowId,
          campaignId: campaignOfAction,
          insertParam: extras_arr,
          validTime: tempValidTime,
          timeType: tempTimeType
        })
      }
    }
  }

  render() {
    const { campaignList, insertParam, campaignId, validTime, timeType, listType, activeListType,
      availableListType, typeList, activeListTypes, availableList, currentBrand, currentVoc, isOldData } = this.state;
    const campaignListOptions = campaignList.map(item => <Option value={item.uuid} key={item.uuid}>{item.title}</Option>);
    const expireTimeTypeListOptions = EXPIRE_TIME_TYPE.map(item => <Option value={item.value} key={item.value}>{item.name}</Option>);
    const typeListOptions = typeList.map(item => <Option value={item.value} key={item.key}>{item.value}</Option>);
    const activeListTypeOptions = activeListTypes.map(item => <Option value={item.value} key={item.key}>{item.value}</Option>);
    const brandOptions = BRAND_TYPES.map(item => <Option value={item} key={item}>{item}</Option>);
    let availableListOptions = [];
    if (!isOldData) {
      availableListOptions = availableList.map(item => <Option value={item.surveyId} key={item.surveyId}>{item.name}</Option>);
      return (
        <div className="plugin_action">
          <LabelRow title="业务类型" className="ssc-select-item">
            <Select
              allowClear={true}
              value={listType}
              className="ssc-select"
              notFoundContent="Not Found"
              onChange={this.onChangeListType}
            >
              {typeListOptions}
            </Select>
          </LabelRow>
          <LabelRow title="活动类型">
            <Select
              allowClear={true}
              value={activeListType}
              className="ssc-select"
              notFoundContent="Not Found"
              onChange={this.onChangeActiveListType}
            >
              {activeListTypeOptions}
            </Select>
          </LabelRow>
          <LabelRow title="品牌">
            <Select
              allowClear={true}
              value={currentBrand}
              className="ssc-select"
              notFoundContent="Not Found"
              onChange={this.onChangeBrand}
            >
              {brandOptions}
            </Select>
          </LabelRow>
          <LabelRow title="问卷名称" className="ssc-select-item">
            <Select
              allowClear={true}
              value={currentVoc.surveyId}
              className="ssc-select"
              showSearch
              notFoundContent="Not Found"
              onSearch={
                _.debounce(this.onSearchList, 500)
              }
              filterOption={(input, option) => {
                return option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
              }
              }
              onChange={this.onChangeVoc}
            >
              {availableListOptions}
            </Select>
          </LabelRow>
          {
            currentVoc.name && (
              <LabelRow title="">
                <div>
                  <div>
                    问卷名称: {currentVoc.name}&nbsp;&nbsp;&nbsp;问卷ID: {currentVoc.surveyId}
                  </div>
                  <div>
                    创建时间: {currentVoc.createTime}&nbsp;&nbsp;&nbsp;问卷状态: {currentVoc.status}
                  </div>
                </div>
              </LabelRow>
            )
          }
          <LabelRow title="问卷有效期">
            <Input
              value={validTime}
              onChange={this.onChangevalidTime}
              style={{ width: '150px', marginRight: '30px' }}
              placeholder="请输入≥1的整数"
            />
            <Select
              style={{ width: '150px' }}
              placeholder="时间单位"
              allowClear={true}
              value={timeType}
              notFoundContent="Not Found"
              onChange={this.onChangeTimeType}
            >
              {expireTimeTypeListOptions}
            </Select>
            <div style={{ marginLeft: '10px' }}>如留空，则默认使用该问卷在问卷中台配置的有效期</div>
          </LabelRow>
          <LabelRow title="营销活动">
            <Select
              placeholder=""
              className="ssc-select"
              allowClear={true}
              showSearch={true}
              value={campaignId}
              notFoundContent="Not Found"
              onChange={this.onChangeCampaign}
            >
              {campaignListOptions}
            </Select>
          </LabelRow>
          <LabelRow title="客户信息">
            <KeyValue value={insertParam}
              onChange={value => {
                const hasSurveyId = insertParam.filter(item => {
                  return item[0] == 'surveyId'
                });
                const surveyId = this.state.currentVoc.surveyId;
                let newValue = [];
                if (!hasSurveyId.length) {
                  newValue = [...value, ['surveyId', surveyId]];
                } else {
                  const index = value.findIndex(item => item[0] === 'surveyId');
                  value.splice(index, 1, ['surveyId', surveyId]);
                  newValue = value;
                }
                if (value.length) {
                  this.setContext(getJsonFromArr(newValue));
                } else {
                  this.setContext('');
                }
                this.setState({ insertParam: newValue });
              }}
            />
          </LabelRow>
        </div>
      );
    } else {
      return (
        <div className="plugin_action">
          <LabelRow title="问卷有效期">
            <Input
              value={validTime}
              onChange={this.onChangevalidTime}
              style={{ width: '150px', marginRight: '30px' }}
              placeholder="请输入≥1的整数"
            />
            <Select
              style={{ width: '150px' }}
              placeholder="时间单位"
              allowClear={true}
              value={timeType}
              notFoundContent="Not Found"
              onChange={this.onChangeTimeType}
            >
              {expireTimeTypeListOptions}
            </Select>
          </LabelRow>
          <LabelRow title="营销活动">
            <Select
              placeholder=""
              className="ssc-select"
              allowClear={true}
              showSearch={true}
              value={campaignId}
              notFoundContent="Not Found"
              onChange={this.onChangeCampaign}
            >
              {campaignListOptions}
            </Select>
          </LabelRow>
          <LabelRow title="客户信息">
            <KeyValue value={insertParam}
              onChange={value => {
                this.setState({ insertParam: value });
              }}
            />
          </LabelRow>
        </div>
      );
    }
  }
}
