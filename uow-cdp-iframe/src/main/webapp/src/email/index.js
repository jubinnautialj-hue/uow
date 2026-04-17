import { util, service } from '@convertlab/ui-common';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhTW from 'antd/es/locale-provider/zh_TW';
import zhCN from 'antd/es/locale-provider/zh_CN';
import React from 'react';
import ReactDOM from 'react-dom';
import { Provider } from 'react-redux';
import { hashHistory, IndexRedirect, Route, Router } from 'react-router';
import { MENUS } from './constants/index';
import Container from './containers/Container';
import Management from './containers/Management';
import SendPreview from './containers/SendPreview';
import Preview from './containers/Preview';
import ScheduleList from './containers/ScheduleList';
import SendList from './containers/SendList';
import Settings from './containers/Settings';
import Template from './containers/Template';
import TemplateList from './containers/TemplateList';
import './index.less';
import store from './reducers/index';
const UserService = service.user.user;
const { checkPermission, fetchGoodsDisplay, redirect403 } = util;

async function start() {
  const checkRight = await checkPermission();

  const rights = {
    readable: checkRight('edm.read'),
    editable: checkRight('edm.write'),
    sendable: checkRight('edm.send'),
    creatable: checkRight('edm.create'),
    removable: checkRight('edm.delete'),
    isMember: checkRight('member'),
    goods: checkRight('feature.goods'),
    configurable: checkRight('settingCenter.edmSetting'),
    checkRight,
  };

  if (
    !rights.readable ||
    (!rights.configurable && location.hash.indexOf('/settings') !== -1) ||
    (!rights.editable && location.hash.indexOf('/template') !== -1)
  ) {
    redirect403();
    return null;
  }

  if (!rights.configurable) {
    MENUS.splice(3, 1);
  }

  const user = await UserService.userInfo();
  await fetchGoodsDisplay();

  ReactDOM.render(
    <LocaleProvider
      locale={localStorage.locale == 'en-US' ? enUS : localStorage.locale == 'zh-TW' ? zhTW : zhCN}
    >
      <Provider store={store}>
        <Router history={hashHistory}>
          <Route
            path="/"
            component={(props) => <Container {...props} rights={rights} user={user} />}
          >
            <IndexRedirect to="/list" />
            <Route
              path="list"
              component={(props) => <TemplateList {...props} rights={rights} user={user} />}
            />
            <Route
              path="template(/id=:id)(/type=:type)"
              component={(props) => <Template {...props} rights={rights} />}
            />
            <Route
              path="preview/id=:id"
              component={(props) => <Preview {...props} rights={rights} />}
            />
            <Route
              path="sendRecords"
              component={(props) => <SendList {...props} rights={rights} />}
            />
            <Route
              path="schedule"
              component={(props) => <ScheduleList {...props} rights={rights} />}
            />
            <Route path="settings" component={(props) => <Settings {...props} rights={rights} />} />
            <Route
              path="management"
              component={(props) => <Management {...props} rights={rights} />}
            />
            <Route
              path="sendPreview(/sendId=:sendId)(/btnType=:btnType)(/rangeType=:rangeType)(/startDate=:startDate)(/endDate=:endDate)"
              component={(props) => <SendPreview {...props} rights={rights} />}
            />
          </Route>
        </Router>
      </Provider>
    </LocaleProvider>,
    document.getElementById('content')
  );
}

start();
