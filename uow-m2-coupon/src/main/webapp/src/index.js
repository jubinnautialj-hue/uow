import React from 'react';
import ReactDOM from 'react-dom';
import Template from './Template/Template';
import TemplateList from './TemplateList';
import Report from './Report';
import CouponAction from './CouponAction'
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';
import MmsService from "./services/mms";
import './index.less'
import { message } from 'antd'
var { redirect403 } = require('@convertlab/ui-common').util;

import { Router, hashHistory, IndexRedirect, Route } from 'react-router';

  ReactDOM.render((
    <LocaleProvider locale={localStorage.locale ? enUS : zhCN}>
      <Router history={hashHistory}>
        <Route path="/">
          <IndexRedirect to="/Coupon" />
          <Route path="/Coupon" component={CouponAction} />
        </Route>
      </Router>
    </LocaleProvider>
  ), document.getElementById('content'));
