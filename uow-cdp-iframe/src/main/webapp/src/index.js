import React from 'react';
import ReactDOM from 'react-dom';
import Header from './Header';
import { Provider } from 'react-redux';
import { Layout } from '@convertlab/c-design';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';
import { MENUS } from './constants/index';
import './index.less';
import { MainMenu, util } from '@convertlab/ui-common';
import getStore from './goods/store/index';
import List from './components/List';
import View from './components/View';
import PrioritySetting from './components/PrioritySetting';
import Groups from './goods/containers/Groups';
import GroupDetails from './goods/containers/GroupDetails';
import './less/index.less';
const { checkPermission, redirect403 } = util;

import { Router, hashHistory, IndexRedirect, Route } from 'react-router';

const Page403 = () => {
  redirect403();
  return null;
};

const App = (props) => (
  <Layout>
    <Layout.Header>
      <MainMenu />
    </Layout.Header>
    {props.children}
  </Layout>
);

checkPermission().then(rights => {

  const groupPriorityEnabled = rights('feature.group_priority');
  if (!groupPriorityEnabled && location.hash.indexOf('prioritySetting') > -1) {
    redirect403();
  }

  ReactDOM.render((
    <Provider locale={localStorage.locale ? enUS : zhCN} store={getStore({ rights })}>
      <Router history={hashHistory}>
        <Route path="/">
          <IndexRedirect to="/grouplist" />
          <Route
            path="/grouplist"
            component={(props) => <Header title="CDP群组列表"  {...props} menus={MENUS}><List {...props} rights={rights} /></Header>}
            key="list"
          />
          {groupPriorityEnabled && (
            <Route path="/prioritySetting" component={PrioritySetting} key="list" />
          )}
          <Route
            path="/view/:id(/:customerId)"
            component={(props) => <View {...props} rights={rights} />}
            key="view"
          />
          <Route path="vehiclegrouplist" component={(props) => <Header title="CDP车辆群组列表"  {...props} menus={MENUS}><Groups {...props} rights={rights} /></Header>} />
          <Route path="groupdetail(/:id)" component={GroupDetails} />
          <Route path="*" component={Page403} />
        </Route>
      </Router>
    </Provider>
  ), document.getElementById('content'));
})
// })

