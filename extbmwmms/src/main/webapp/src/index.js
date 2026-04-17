import React from 'react';
import ReactDOM from 'react-dom';
import Header from './Header';
import Template from './Template/Template';
import TemplateList from './TemplateList';
import Report from './Report';
import MmsAction from './MmsAction';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';
import MmsService from "./services/mms";
import { MENUS } from './constants/index';
import './index.less';
import { message } from '@convertlab/c-design';
import { service, util } from '@convertlab/ui-common';
var { redirect403, checkPermission } = util;
var UserService = service.user.user;

import { Router, hashHistory, IndexRedirect, Route } from 'react-router';

const Page403 = () => {
  redirect403();
  return null;
};
MmsService.getChannle().then(channel => {
  if(channel.error){
    message.error("请联系管理员配置通道！")
  }
  checkPermission().then(rights => {
    ReactDOM.render((
      <LocaleProvider locale={localStorage.locale ? enUS : zhCN}>
        <Router history={hashHistory}>
          <Route path="/">
            <IndexRedirect to="/templates" />
            <Route path="/templates" component={(props) => <Header title="彩信列表"  {...props} menus={MENUS}><TemplateList channel={channel} {...props} /></Header>} />
            <Route path="/template/:id" component={(props) => <Template isMember={rights("member")} channel={channel} {...props} />} />
            <Route path="/template/" component={(props) => <Template channel={channel} {...props} />} />
            <Route path="/mmsAction" component={MmsAction} />
            <Route path="*" component={Page403} />
          </Route>
        </Router>
      </LocaleProvider>
    ), document.getElementById('content'));
  })
})
