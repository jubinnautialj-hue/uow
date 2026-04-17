import React, { Component } from 'react';
// import { Row, Input, Radio,Col,Icon,Button,Tooltip } from 'antd';
// import { Select as CL_Select,IconButton } from '@convertlab/uilib';
import { Row, Input, Radio,Col,Button,Icon, Select } from '@convertlab/c-design';
import { Select as CL_Select,IconButton } from '@convertlab/uilib';
import Context from './Context';
import MmsService from '../services/mms';
import './Settings.less';
var MarketService = require('@convertlab/ui-common').service.market.index;
var InsertVariableDialog = require('@convertlab/ui-common').dialog.InsertVariableDialog;

const { Search } = Input;

const insertText = (text, inputDOM, onChangeValue) => {
    const selectionStart = inputDOM.selectionStart;
    const inputValue = inputDOM.value;
    const prefixStr = inputValue.slice(0, selectionStart);
    const suffixStr = inputValue.slice(selectionStart);
    const newValue = prefixStr + text + suffixStr;
    onChangeValue(newValue);
  };
class Settings extends Component {
    static contextType = Context;

    constructor(props) {
        super(props);
        this.state = {
            campaignList: [],
            signList: [],
            loadingCustomerProp: false,
            customerPropList: [],
            paramsList: [],
            showPropsSettingDialog: false,
            currentIndex: '',
            dialog: null
        };
    }

    componentDidMount() {
        this.getCampaignList();
        this.getSignList();
        const { channel } = this.props
        // this.context.state.data.signature = channel.sign;
        setTimeout(() => {
            this.setState({
                paramsList: this.context.state.data.template || []
            })
        },1000) 
    }

    getCampaignList = async () => {
        const params = {
            rows: 9999,
            folderId: -1,
            select: 'id,uuid,title',
            order: 'desc',
        };
        this.setState({ loadingCampaign: true });
        try {
            var res = await MarketService.getList(params);
            if (res.error) throw new Error();
            this.setState({ campaignList: res.rows });
        } finally {
            this.setState({ loadingCampaign: false });
        }
    }

    getSignList = async (mmsType) => {
        const type = mmsType || 'marketing';
        this.setState({ loadingSign: true });
        try {
            var res = await MmsService.getSignatureList(type);
            if (res.error) throw new Error();
            this.setState({ signList: res.rows });
        } finally {
            this.setState({ loadingSign: false });
        }
    }

    onChangeCampaign = (value, option) => {
        const { props: { data = {} } } = (option || { props: {} });

        this.context.state.data.campaignUuid = value;
        this.context.setState(this.context.state);
    }

    onChangeSign = (value, option) => {
        const { props: { data = {} } } = (option || { props: {} });

        this.context.state.data.signature = value;
        this.context.setState(this.context.state);
    }

    renderSize(size) {
        return size ?
            size < 1024 ?
                "不到1K" :
                `${Math.floor(size / 1024)}K` :
            "0";
    }

    onEditParams = (key) => {
        const { currentIndex,paramsList } = this.state;
        let newKey = key.slice(2,key.length-1)
        let _DATA = paramsList;
        _DATA[currentIndex].mmsKey = newKey;
        this.setState({
            paramsList: _DATA
        })
        this.context.state.data.template = _DATA
        this.context.setState(this.context.state)
    }
    setShowPropsSettingDialog = status => {
        this.setState({
            showPropsSettingDialog: status
        })
    }
    // e => { this.context.state.data.url = e.target.value; this.context.setState(this.context.state); }
    onChangeValue = (value) => {
        this.context.state.data.url = encodeURIComponent(value); 
        this.context.setState(this.context.state);
    }

    closeDialog = () => this.setState({ dialog: null });
            
    randerParams = () => {
        const { paramsList } = this.state;
        return paramsList.map((item,index) => {
            return <div className="mmsParams">
        <Row style={{ color:'#1C69D4',fontSize: '14px' }}>参数{index + 1}</Row>
        <Row>
            <Col span={8}>联通字段</Col><Col span={14}><Input value={item.label} onChange={(e) => this.changeKey(e,'label',index)}/></Col>
        </Row>
        <Row>
        <Col span={8}>客户属性</Col><Col span={14}><Search value={item.mmsKey} onSearch={() => this.triggerDialog(index)} onChange={(e) => this.changeKey(e,'mmsKey',index)}/></Col><Col span={2} onClick={() => this.removeParams(index)}>
        <Icon type="close" /></Col>
        </Row>
        <Row>
            <Col span={8}>默认值</Col><Col span={14}><Input value={item.defaultValue} onChange={(e) => this.changeKey(e,'defaultValue',index)}/></Col>
        </Row>
        </div>
        })
    }

    triggerDialog = (index) => {
        this.setState({
            showPropsSettingDialog: true,
            currentIndex: index
        })
    }

    changeKey = (e,key,index) => {
        const { paramsList } = this.state;
        let _DATA = paramsList;
        _DATA[index][key] = e.target.value
        this.setState({
            paramsList: _DATA
        })
        this.context.state.data.template = _DATA
        this.context.setState(this.context.state)
    } 

    addParams = () => {
        const { paramsList } = this.state;
        let _DATA = paramsList;
        let params = {
            label:"",
            mmsKey:"",
            defaultValue:""
        }
        _DATA.push(params)
        this.setState({
            paramsList: _DATA
        })
    }

    removeParams = (index) => {
        const { paramsList } = this.state;
        let _DATA = paramsList;
        _DATA.splice(index,1)
        this.setState({
            paramsList: _DATA
        })
    }

    showCustomerPropsDialog = (inputDOM, onChangeValue, enabledTypes = this.state.enabledTypes) => {
        this.setState({
          dialog: {
            type: 'CustomerPropsDialog',
            args: {
              insert: (text) => {
                insertText(text, inputDOM, onChangeValue);
              },
              enabledTypes: enabledTypes
            }
          }
        });
      };

      renderDialog = () => {
        const { dialog } = this.state;
        switch (dialog.type) {
          case 'CustomerPropsDialog':
            return <InsertVariableDialog {...dialog.args} onClose={this.closeDialog} />;
        }
      };

    render() {
        const { campaignList, loadingCampaign, dialog, customerPropList, paramsList, showPropsSettingDialog, signList, loadingSign } = this.state;
        const { channel } = this.props
        var size = this.context.getSize();
        return (
            <div>
                <Row className="highlight" type="flex" align="middle">
                    <img src="/img/pagev2/edit.png" />
                    <span>彩信设置</span>
                </Row>
                <Row>
                    <Row>彩信名称</Row>
                    <Input value={this.context.state.data.name} placeholder="系统内部标识，区分彩信" onChange={e => { this.context.state.data.name = e.target.value; this.context.setState(this.context.state); }} />
                </Row>
                <Row>
                    <Row>彩信主题</Row>
                    <Input value={this.context.state.data.subject} placeholder="用户收到的彩信主题" onChange={e => { this.context.state.data.subject = e.target.value; this.context.setState(this.context.state); }} />
                </Row>
                <Row>
                    <Row>关联营销活动</Row>
                    <CL_Select
                        placeholder="请选择营销活动"
                        allowClear
                        loading={loadingCampaign}
                        value={this.context.state.data.campaignUuid}
                        options={campaignList}
                        onChange={this.onChangeCampaign}
                        optionLabelKey="title"
                        optionValueKey="uuid"
                    />
                    <span className="setting-campaign-tip">请准确选择对应的CMC活动名称，如果未选择，可能会对数据统计造成影响。</span>
                </Row>
                <Row>
                    <Row>消息类型</Row>
                    <Radio.Group 
                        value={this.context.state.data.type} 
                        onChange={e => { this.context.state.data.type = e.target.value; this.getSignList(e.target.value); this.context.setState(this.context.state); }}>
                        <Radio value="marketing">营销类</Radio>
                        <Radio value="notification">通知类</Radio>
                    </Radio.Group>
                </Row>
                <Row>
                    <Row>签名</Row>
                    {/* {
                      channel.type == "share" ?
                      <Input value={this.context.state.data.signature} placeholder="请填写已报备名字，仅作页面预览" onChange={e => { this.context.state.data.signature = e.target.value; this.context.setState(this.context.state); }} />  
                        : */}
                        <Select
                            allowClear
                            loading={loadingSign}
                            placeholder="请选择签名" 
                            value={this.context.state.data.signature}
                            onChange={this.onChangeSign}
                        >
                            {
                                signList.map((item, index) => {
                                    return <Option value={item}>{item}</Option>
                                })
                            }
                        </Select>
                    {/* } */}
                </Row>
                <Row>
                    <Row>联通模板ID</Row>
                    <Input value={this.context.state.data.templateId} placeholder="请正确填写联通模板ID" onChange={e => { this.context.state.data.templateId = e.target.value; this.context.setState(this.context.state); }} />
                </Row>
                <Row>
                    <Row>插入链接</Row>
                    <Row className="mmsParamsUrl">
                    <Col span={22}><Input value={this.context.state.data.url?decodeURIComponent(this.context.state.data.url):''} ref={node => (this.websitePath = node)} placeholder="请输入彩信链接" onChange={(e) => this.onChangeValue(e.target.value)} /></Col>
                    <Col span={2}><IconButton
                    onClick={(text) => {
                      this.showCustomerPropsDialog(this.websitePath.input, this.onChangeValue);
                    }}
                    icon="user"
                    text="插入属性"
                  /></Col>
                  </Row>
                </Row>
                {this.randerParams()}
                <Row style={{ paddingTop:'5px' }}><Button ghost icon="plus" onClick={this.addParams} style={{ border:'1px solid #b0cade',color:'#b0cade' }} block></Button></Row>
                <Row style={size > 81920 ? { color: "red" } : {}}>彩信大小：{this.renderSize(size)}</Row>
                {showPropsSettingDialog && (
            <InsertVariableDialog
              enabledTypes={['customer']}
              onClose={() => this.setShowPropsSettingDialog(false)}
              insert={(value,data1,data2) => this.onEditParams(value,data1,data2)}
              showDefaultValue={false}
              wrapper={showPropsSettingDialog.wrapper}
            />
          )}
          {dialog && this.renderDialog()}
            </div>
        );
    }
}

export default Settings;
