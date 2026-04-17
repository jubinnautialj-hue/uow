import React from 'react';
import ReactDOM from 'react-dom';
import Header from './Header';
import Dashboard from './Dashboard';
import MultiLineChart from './MultiLineChart';
// import Report from './Report';
// import MmsAction from './MmsAction';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';
// import MmsService from "./services/mms";
import './style1.css';
import './style2.css';
import './index.less';
import { message } from '@convertlab/c-design';
import { service, util } from '@convertlab/ui-common';
var { redirect403, checkPermission } = util;

import { Router, hashHistory, IndexRedirect, Route } from 'react-router';

const Page403 = () => {
  redirect403();
  return null;
};
// MmsService.getChannle().then(channel => {
//   if(channel.error){
//     message.error("请联系管理员配置通道！")
//   }
  // const channel = {"id":1,"dateCreated":"2020-08-05T16:22:05Z","sign":"宝马中国","lastUpdated":"2020-08-05T16:22:08Z","name":"联通","isDefault":true,"type":"shared","token":"038c8190a7611937e37a1e7b27b9b889","provider":"联通"};
  checkPermission().then(rights => {
    ReactDOM.render((
      <LocaleProvider locale={localStorage.locale ? enUS : zhCN}>
        <Router history={hashHistory}>
          <Route path="/">
            <IndexRedirect to="/dashboard" />
            <Route path="/dashboard" component={(props) => <Header title="首页" {...props}><Dashboard {...props} /></Header>} />
            <Route path="/multiLineChart" component={(props) => <Header title="首页" {...props}><MultiLineChart {...props} /></Header>} />
            {/* <Route path="/sendRecords" component={(props) => <Header title="群发记录" {...props} menus={MENUS}><Report  {...props} /></Header>} /> */}
            {/* <Route path="/template/:id" component={(props) => <Template isMember={rights("member")} {...props} />} />
            <Route path="/template/" component={(props) => <Template {...props} />} /> */}
            {/* <Route path="/mmsAction" component={MmsAction} /> */}
            <Route path="*" component={Page403} />
          </Route>
        </Router>
      </LocaleProvider>
    ), document.getElementById('content'));
  })
// })
