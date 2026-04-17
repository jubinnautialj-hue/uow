// 配置路由
import React from 'react';
import PropTypes from 'prop-types';
import { Provider } from 'react-redux';
import { Router, Route, hashHistory, IndexRedirect } from 'react-router';
import CustomerValueSetting from '../containers/CustomerValueSetting';

export default class Root extends React.Component {
  static propTypes = {
    store: PropTypes.object.isRequired,
  };

  render() {
    return (
      <Provider store={this.props.store}>
        <Router history={hashHistory}>
          <Route path="/">
            <IndexRedirect to="customerValueSetting" />
            <Route path="customerValueSetting" component={CustomerValueSetting} />
          </Route>
        </Router>
      </Provider>
    );
  }
}
