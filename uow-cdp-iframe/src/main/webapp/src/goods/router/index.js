import React from 'react';
import { Provider } from 'react-redux';
import { Router, Route, hashHistory, IndexRedirect } from 'react-router';

var { redirect403 } = require('@convertlab/ui-common').util;
import getStore from '../store/index';
import Landing from '../containers/Landing';
import ListContainer from '../containers/ListContainer';
import Groups from '../containers/Groups';
import GroupDetails from '../containers/GroupDetails';
import SettingProps from '../containers/SettingProps';
import SettingEvents from '../containers/SettingEvents';
import SettingRelate from '../containers/SettingRelate';
import Rename from '../containers/Rename';

const To403 = (props) => {
  redirect403();
  return <span />;
};

export default function Root(props) {
  const { rights } = props;

  let defaultPath = rights('goods.goods.read')
    ? 'list'
    : rights('goods.group.read')
      ? 'groups'
      : rights('goods.setting')
        ? 'setting'
        : '';

  if (!rights('feature.goods') || !defaultPath) {
    redirect403();
    return;
  }
  return (
    <Provider store={getStore({ rights })}>
      <Router history={hashHistory}>
        {rights('goods.group.read') ? (
          <Route path="groupdetail(/:id)" component={GroupDetails} />
        ) : null}
        <Route path="/" component={Landing}>
          <IndexRedirect to={defaultPath} />
          {rights('goods.goods.read') ? (
            <Route
              path="list(/id=:id)"
              component={(props) => <ListContainer {...props} rights={rights} />}
            />
          ) : null}
          {rights('goods.group.read') ? <Route path="groups" component={Groups} /> : null}
          {rights('goods.setting') ? (
            <Route path="setting">
              <IndexRedirect to="props" />
              <Route path="props" component={SettingProps}></Route>
              <Route path="events" component={SettingEvents}></Route>
              <Route path="relations" component={SettingRelate}></Route>
              <Route path="rename" component={Rename}></Route>
            </Route>
          ) : null}
          {/* <Route path='*' component={To403} /> */}
        </Route>
      </Router>
    </Provider>
  );
}
