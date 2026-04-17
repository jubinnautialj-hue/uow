import React from "react";
import { Col, message, Row, DatePicker, Table,Icon,Progress,Button,Radio } from "antd";
import { MainMenu, TitleBar } from "@convertlab/ui-common";
import LeftMenu from "./components/LeftMenu";
import MassSendList from './MassSendList'
import UploadList from './UploadList'
// import {CustomForm } from '@convertlab/uilib';

const menuArray = [{
  status: "massRecord",
  desc: "群发记录"
}, {
  status: "upload",
  desc: "下载发送明细"
}];

const meta = [
  {
    name: 'quota',
    label: '剩余配额',
    type: 'number',
    value: 1000,
    disabled:true
  },
  {
    name: 'quotaChange',
    label: '配额增减值',
    type: 'number',
    value: 0,
    description: '正数为增加，负数为扣减',
  },
  {
    name: 'reason',
    label: '配额增减说明',
    type: 'string',
    value: '',
  },
  {
    name: 'channelName',
    label: '通道名称',
    type: 'string',
    value: '',
    required: true
  },
  {
    name: 'provider',
    label: '通道供应商',
    type: 'string',
    required: true
  },
  {
    name: 'channelType',
    label: '通道类型',
    type: 'string',
    displayType: 'dropdown',
    value: 'shared',
    required: true,
    options: [
      { key: 'shared', label: '共享通道' },
      { key: 'vip', label: 'VIP通道' },
    ]
  },
  {
    name: 'sign',
    label: '通道签名',
    type: 'string',
    value: '',
    required: true,
    dependsOn: [
      { key: 'channelType', value: 'vip' },
    ],
  },
  {
    name: 'token',
    label: 'Token',
    type: 'string',
    value: '',
    required: true
  },
  {
    name: 'isDefaultChannel',
    label: '是否设置为默认通道',
    type: 'bool',
    value: false,
    dependsOn: [
      { key: 'channelType', value: 'shared' },
    ],
  },
];

const formItemLayout = { labelCol: { span: 6 }, wrapperCol: { span: 18 } };

const RadioButton = Radio.Button;
const RadioGroup = Radio.Group;

export default class Report extends React.Component {

  componentWillMount() {
    this.state = {
      menuKey:"massRecord"
    };
  }

  render(){
    const { router } = this.props;
    const { menuKey } = this.state
    return (
      <div className="cl-layout">
        <MainMenu/>
        <TitleBar title={{ txt: "彩信 - 群发记录" }}/>
        <div className="cl-layout-content">
          <LeftMenu router={router} selectedKey="sendRecords"/>
          <div className="cl-layout-page">
            <RadioGroup
              onChange={e => this.setState({ menuKey: e.target.value })}
              value={menuKey}
              className="mms-data-menu">
              {
                menuArray.map(item => (
                  <RadioButton
                    value={item.status}>{item.desc}</RadioButton>
                ))
              }
            </RadioGroup>
            {
              menuKey == "massRecord" &&
              <MassSendList/>
            }
            {
              menuKey == 'upload' &&
              <UploadList />
            }
            {/*<CustomForm*/}
              {/*formItemLayout={formItemLayout}*/}
              {/*meta={meta}*/}
              {/*onChange={(pluginMetaData) => {*/}
                {/*console.log("pluginMetaData is",pluginMetaData)*/}
                {/*this.setState({ pluginMetaData });*/}
              {/*}}*/}
            {/*/>*/}
          </div>
        </div>
      </div>
    );
  }

}
