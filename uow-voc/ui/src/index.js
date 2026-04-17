import React from 'react';
import ReactDOM from 'react-dom';
// import Header from './Header';
// import Model from './Model';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';
// import BannerService from './services/banner';
import SscAction from './SscAction';
import './index.less';

import { Router, hashHistory, IndexRedirect, Route } from 'react-router';

ReactDOM.render((
    <LocaleProvider locale={localStorage.locale ? enUS : zhCN}>
      <Router history={hashHistory}>
        <Route path="/">
          <IndexRedirect to="/sscAction" />
          <Route path="/sscAction" component={SscAction} />
        </Route>
      </Router>
    </LocaleProvider>
  ), document.getElementById('content'));

