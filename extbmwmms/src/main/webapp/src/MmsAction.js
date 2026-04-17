/**
 * Created by huangling on 15/2/2017.
 */
import React from 'react';
import { Input, Row } from 'antd';
import Base from './Base';
import './Action.less';
import { LabelRow, Select } from '@convertlab/uilib';
import MmsService from "./services/mms";
import CampaignService from "./services/campaign";

export default class MmsAction extends Base {
  constructor() {
    super();
    this.state = {

    };
  }

  componentWillMount(){
    this.state = {
      mmsLists:[],
      selectMms:{},
      campaignList:[],
      selectCampaign:{},
      loadingMms:true,
      loadingCampaign:true,
      quota:0
    };
  }

  // componentDidMount(){
  //   this.onInit({})
  // }



  onInit = (actionBody) => {
    if(Object.keys(actionBody).length === 0){
      console.log('no actionBody')
      this.setState({
        defaultMms:"",
        // defaultCampaign:""
      },() => {
        this.initData();
      });
    }else{
      console.log('have actionBody')
      console.log(actionBody)
      this.setState({
        defaultMms:actionBody.selectMms.label,
        // defaultCampaign:actionBody.selectCampaign.label ? actionBody.selectCampaign.label:""
      },() => {
        this.initData(actionBody);
      });
    }
  };

  onConfirm = () => {
    const { selectMms,selectCampaign,quota } = this.state;
    if(Object.keys(selectMms).length === 0){
      return {
        error: {
          type: 'error',
          message: '请选择彩信'
        }
      };
    }
    if(quota <= 0){
      return {
        error: {
          type: 'error',
          message: '配额不足'
        }
      };
    }
    return {
      actionBody: {
        customerId:"${id!\"\"}",
        customerPhone:"${mobile!\"\"}",
        flowId: "${flowId!\"\"}",
        selectMms:selectMms,
        // selectCampaign:selectCampaign,
      }
    };
  };

  initData = actionBody => {
    let apis = [MmsService.templateList("",1,-1,10,"pass"),CampaignService.list(),MmsService.remainMount()]
    Promise.all(apis).then(([v1,v2,v3]) => {
      const campaignList = v2.rows.map(item => {
        return {
          label:item.title,
          value:item.id,
          campaignCode:item.uuid
        };
      })
      const mmsLists = v1.rows.map(item => {
        return {
          label:item.name,
          value:item.id,
          campaignUuid:item.campaignUuid
        };
      })
      this.setState({
        mmsLists,
        campaignList,
        loadingCampaign:false,
        loadingMms:false });
      if(actionBody){
        this.setState({
          // sendTime:actionBody.sendTime,
          selectMms:actionBody.selectMms,
          selectCampaign:actionBody.selectCampaign
        });
      }
      if (v3.code == "success") {
        this.setState({ quota: v3.number });
      }
    });
  }

  onSearch = (value,type) => {
    if (this.timeout) {
      clearTimeout(this.timeout);
      this.timeout = null;
    }

    this.timeout = setTimeout(() => {
      if(type === 'mms'){
        this.searchMms(encodeURI(value));
      }else {
        this.searchCampaign(encodeURI(value));
      }
      // this.searchTag(value);
    }, 300);
  };

  searchMms = name => {
    MmsService.templateList(name).then(res => {
      const mmsLists = res.rows.map(item => {
        return {
          label:item.name,
          value:item.id,
          campaignUuid:item.campaignUuid
        };
      });
      this.setState({
        mmsLists:mmsLists
      });
    })
  };

  searchCampaign = name => {
    CampaignService.list(name).then(res => {
      const lists = res.rows.map(item => {
        return {
          label:item.title,
          value:item.id,
          campaignCode:item.uuid
        };
      })
      this.setState({
        campaignList:lists
      });
    });
  }

  changeMms = value => {
    let { selectMms,mmsLists } = this.state;
    if(value == selectMms.value){
      return;
    }
    let mms = mmsLists.find(item => item.value == value)
    this.setState({
      selectMms:mms,
    });
  }

  changeCampaign = value => {
    let { selectCampaign,campaignList } = this.state;
    if(value == selectCampaign.value){
      return;
    }
    let campaign = campaignList.find(item => item.value == value)
    this.setState({
      selectCampaign:campaign
    });
  }


  render() {
    const { defaultMms,defaultCampaign,mmsLists,campaignList,loadingMms,loadingCampaign } = this.state;

    return (
        <div className="plugin_action">
          <LabelRow title="彩信">
            {
              defaultMms != undefined &&
              <Select
                defaultValue = {defaultMms}
                options={mmsLists}
                loading={loadingMms}
                onSearch={value => this.onSearch(value,'mms')}
                showSearch
                optionFilterProp="children"
                notFoundContent="没有找到"
                onChange={this.changeMms}
                optionValueKey="value"
              />
            }
          </LabelRow>
          {/*<LabelRow title="营销活动">*/}
            {/*{*/}
              {/*defaultCampaign != undefined &&*/}
              {/*<Select*/}
                {/*defaultValue={defaultCampaign}*/}
                {/*options={campaignList}*/}
                {/*loading={loadingCampaign}*/}
                {/*onSearch={value => this.onSearch(value,'campaign')}*/}
                {/*showSearch*/}
                {/*optionFilterProp="children"*/}
                {/*notFoundContent="没有找到"*/}
                {/*onChange={this.changeCampaign}*/}
                {/*optionValueKey="value"*/}
              {/*/>*/}
            {/*}*/}
          {/*</LabelRow>*/}

        </div>
    );
  }
}
