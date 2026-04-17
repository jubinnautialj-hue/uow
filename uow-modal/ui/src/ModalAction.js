/**
 * Created by huangling on 15/2/2017.
 */
 import React from 'react';
 import { Select, Input } from 'antd';
 import { Form } from '@convertlab/c-design';
 import Base from './Base';
 import Preview from './Preview';
 import './action.less';
 import BannerService from "./services/banner";
 
 const { Option } = Select;
 const formItemLayout = {
   labelCol: { span: 4 },
   wrapperCol: { span: 20 },
 };
 
 export default class MmsAction extends Base {
   constructor() {
     super();
     this.state = {
 
     };
   }
   componentWillMount() {
     this.state = {
       appType: '',
       channels: [],
       resource: '',
       resourceLists: [],
       resourceModalLists: [],
       resourceModel: {},
       // channelId: null,
       validTime: '',
       resourceExtra: {}
     };
     this.getChannelLists();
   }
 
   getChannelLists = () => {
     BannerService.channelList().then(channels => {
       this.setState({ channels: channels.rows });
     })
   }
 
   onChangeApp = (value) => {
     this.setState({ appType: Number(value), resource: '', resourceModel: {} });
     console.log(value, 'value');
     // todo 这里的分页逻辑要改 增加type: flow
     BannerService.modelList({ keyWord: '', page: 1, groupId: -1, channelId: value, row: 9999, type: 'flow' }).then(data => {
       console.log(data, 'data');
       // 赵松为了解决安全部门提出的安全扫描问题，临时加了接口返回异常的数据格式(不论什么错误，都返回400，不合理，后续再优化)
       if (data.errcode === '400') {
         message.error(data.errmessage);
       } else {
         let lists = data.rows;
         this.setState({ resourceLists: lists });
       }
     });
   }
 
   onChangeResource = (isInitData, value ) => {
     console.log(isInitData, value, 'int data')
     if (isInitData) {
       this.setState({ resource: value });
     } else {
       this.setState({ resource: value, resourceModel: {} });
     }
     console.log(value, 'change value');
     console.log(this.state.resourceLists);
     const currentResource = this.state.resourceLists.filter(item => item.id === value);
     console.log(currentResource, 'currentResource');
 
     BannerService.resourceList({ popupKey: currentResource[0].bannerKey, page: 1, rows: 9999, publishType: 5 })
       .then(response => {
         if (response.rows) {
           this.setState({ resourceModalLists: response.rows },);
         }
       })
 
   };
 
   onChangeResourceModal = (value) => {
     const currentResourceModel = this.state.resourceModalLists.filter(item => item.id === value);
     this.setState({
       resourceModel: currentResourceModel[0],
       resourceExtra: currentResourceModel[0].extra ? JSON.parse(currentResourceModel[0].extra) : {}
     }, () => {
       if (currentResourceModel[0].extra) {
         this.setContext(currentResourceModel[0].extra);
       } else {
         this.setContext('');
       }
     })
   }
 
   onInit = (actionBody) => {
 
     if (Object.keys(actionBody).length === 0) {
       console.log('no actionBody')
       this.setState({
         // defaultMms: "",
         // defaultCampaign:""
       }, () => {
         this.initData();
       });
     } else {
       console.log('have actionBody', actionBody)
       this.setState({
         // defaultMms: actionBody.selectMms.label,
       }, () => {
         this.initData(actionBody);
       });
     }
   };
 
   onConfirm = () => {
     const { appType, resourceModel, resource, validTime, resourceExtra, campaign } = this.state;
     console.log(resourceModel, 'resourcemodal')
     console.log(this.state, 'stateee')
     if (!appType) {
       return {
         error: {
           type: 'error',
           message: '请选择APP'
         }
       };
     }
 
     if (!resource) {
       return {
         error: {
           type: 'error',
           message: '请选择资源位'
         }
       };
     }
     if (!resourceModel.id) {
       return {
         error: {
           type: 'error',
           message: '请选择弹窗名称'
         }
       };
     }
     if (validTime && !validTime.match(/^\d+[a-zA-Z]$/)) {
       return {
         error: {
           type: 'error',
           message: '无效的工作持续时间'
         }
       };
     }
     if (validTime && !validTime.includes('w') && !validTime.includes('d') && !validTime.includes('h')) {
       return {
         error: {
           type: 'error',
           message: '无效的工作持续时间'
         }
       };
     }
     if (validTime.startsWith(0) || validTime.length > 7) {
       return {
         error: {
           type: 'error',
           message: '无效的工作持续时间'
         }
       };
     }
     const { id, actions, bannerFileTitle, content, fileUrl, actionLayout, startTime, endTime, status } = resourceModel;
     const tempResourceModel = { id, actions, bannerFileTitle, content, fileUrl, actionLayout, startTime, endTime, status };
     return {
       actionBody: {
         tenantId: "${tenantId!\"\"}",
         customerId: "${id!\"\"}",
         flowId: "${flowId!\"\"}",
         channelId: appType,
         modellId: resource,
         resourceId: resourceModel.id,
         resourceExtra: resourceExtra,
         validTime: validTime,
         campaign:  resourceModel.clCp || campaign || "${campaign!\"\"}",
         resourceModel: tempResourceModel
       }
     };
   }
 
   initData = actionBody => {
     if (actionBody) {
       BannerService.modelList({ keyWord: '', page: 1, groupId: -1, channelId: actionBody.channelId, row: 9999, type: 'flow' }).then(data => {
         console.log(data, 'data');
         // 赵松为了解决安全部门提出的安全扫描问题，临时加了接口返回异常的数据格式(不论什么错误，都返回400，不合理，后续再优化)
         if (data.errcode === '400') {
           message.error(data.errmessage);
         } else {
           let lists = data.rows;
           this.setState({ resourceLists: lists }, () => { this.onChangeResource(true, actionBody.modellId) });
         }
       })
       // const modelId = actionBody.resourceId;
       // const temResourceModel = { id: modelId };
       this.setState({
         tenantId: actionBody.tenantId,
         customerId: actionBody.customerId,
         flowId: actionBody.flowId,
         appType: actionBody.channelId,
         modellId: actionBody.modellId,
         resourceId: actionBody.resourceId,
         resourceExtra: actionBody.resourceExtra,
         validTime: actionBody.validTime,
         campaign: actionBody.campaign,
         resourceModel: actionBody.resourceModel
       })
     }
   }
 
   render() {
     const { appType, channels, resource, resourceModel, resourceLists, resourceModalLists, validTime } = this.state;
     const { id, actions, bannerFileTitle, content, fileUrl, actionLayout, startTime, endTime, status } = resourceModel;
     const { origin, pathname, search } = location;
     const appListOptions = channels.map(item => <Option value={item.id} key={item.id}>{item.name}</Option>);
     const resourceListOptions = resourceLists.map(item => <Option value={item.id} key={item.id}>{item.name}</Option>);
     const resourceModalListOptions = resourceModalLists.map(item => <Option value={item.id} key={item.id}>{item.popupName}</Option>);
     return (
       <div className="plugin_action">
         <Form layout="horizontal">
           <Form.Item label="APP" className="" {...formItemLayout} required>
             <Select
               placeholder=""
               allowClear={true}
               value={appType}
               notFoundContent="Not Found"
               onChange={this.onChangeApp}
             >
               {appListOptions}
             </Select>
           </Form.Item>
 
           <Form.Item label="资源位" {...formItemLayout} required>
             <Select
               placeholder=""
               allowClear={true}
               value={resource}
               notFoundContent="Not Found"
               onChange={this.onChangeResource.bind(this, false)}
             >
               {resourceListOptions}
             </Select>
 
           </Form.Item>
           {/* </Row> */}
           <Form.Item label="弹窗名称" className="" {...formItemLayout} required>
             <Select
               placeholder=""
               allowClear={true}
               value={id}
               notFoundContent="Not Found"
               onChange={this.onChangeResourceModal}
             >
               {resourceModalListOptions}
             </Select>
           </Form.Item>
           <Form.Item label="弹窗有效期" {...formItemLayout} required>
             {(() => {
               const timeRange = `(${moment(startTime).format("YYYY-MM-DD HH:mm")} ~ ${moment(endTime).format("YYYY-MM-DD HH:mm")})`;
               const publishClass = moment() < moment(startTime) ? 'resource-status-draft' : 'resource-status-publish';
               switch (status) {
                 case 'D': return <span className="resource-status-draft">草稿</span>;
                 case 'O': return <span className="resource-status-offline">已下线{timeRange}</span>;
                 case 'P': return <span className={publishClass}>已发布{timeRange}</span>;
               }
             })()}
           </Form.Item>
           <Form.Item label="客户的弹窗生效期" {...formItemLayout}>
             <Input value={validTime} onChange={e => {
               this.setState({ validTime: e.target.value });
             }}>
             </Input>
           </Form.Item>
         </Form>
         {
           actions && (
             <a href={`${origin}${pathname}${search}/#/channel/${appType}/model/${resource}`} target="_blank">
               <Preview actions={actions} bannerFileTitle={bannerFileTitle} bannerFileContent={content}
                 fileUrl={fileUrl} actionLayout={actionLayout} /></a>
           )
         }
       </div>
     );
   }
 }
 