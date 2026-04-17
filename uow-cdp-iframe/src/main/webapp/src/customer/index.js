import React from 'react';
import ReactDOM from 'react-dom';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhTW from 'antd/es/locale-provider/zh_TW';
import zhCN from 'antd/es/locale-provider/zh_CN';
import { Router, hashHistory, IndexRedirect, Route } from 'react-router';
import List from './components/list/index';
import NewList from './components/list/NewList';
import Merge from './components/merge/index';
import MergeHistory from './components/merge/History';
import MergeSetting from './components/merge/Setting';
import { MainMenu, util } from '@convertlab/ui-common';
const { checkPermission, redirect403, fetchGoodsDisplay } = util;
import './index.less';
import { Layout } from '@convertlab/c-design';
import ExtendedAttrs from './components/ExtendedAttrs/list'
Promise.all([checkPermission(), fetchGoodsDisplay()]).then(([rights]) => {
  const routes = [
    <Route
      path="/list(/id=:id)"
      component={(props) => <List {...props} rights={rights} />}
      key="list"
    />,
    <Route
      path="/newlist(/id=:id)"
      component={(props) => <NewList {...props} rights={rights} />}
      key="newlist"
    />,
    <Route
      path="/extended_attrs/:id"
      component={(props) => <ExtendedAttrs {...props}/>}
      key="ExtendedAttrs"
    />,
  ];

  if (rights('customerOperation.merge')) {
    routes.push(
      <Route
        path="/merge"
        component={(props) => <Merge {...props} rights={rights} />}
        key="merge"
      />
    );
    routes.push(<Route path="/mergeHistory" component={MergeHistory} key="mergeHistory" />);
    routes.push(<Route path="/mergeSetting" component={MergeSetting} key="MergeSetting" />);
  } else if (location.hash.indexOf('merge') > 0) {
    redirect403();
    return false;
  }

  ReactDOM.render(
    <LocaleProvider
      locale={localStorage.locale == 'en-US' ? enUS : localStorage.locale == 'zh-TW' ? zhTW : zhCN}
    >
      <Router history={hashHistory}>
        <Route
          path="/"
          component={({ children }) => (
            <Layout>
              <Layout.Header>
                <MainMenu />
              </Layout.Header>
              <Layout>{children}</Layout>
            </Layout>
          )}
        >
          <IndexRedirect to="/list" />
          {routes}
        </Route>
      </Router>
    </LocaleProvider>,
    document.getElementById('content')
  );
});
