import React, { Component } from 'react';
import ReactDOM from 'react-dom';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhTW from 'antd/es/locale-provider/zh_TW';
import zhCN from 'antd/es/locale-provider/zh_CN';
import App from './app';
import store from './reducers/store';
import { Provider } from 'react-redux';
import './tag_management.less';
var { checkPermission } = require('@convertlab/ui-common').util;

checkPermission().then((rights) => {
  ReactDOM.render(
    <LocaleProvider locale={localStorage.locale == 'en-US' ? enUS : localStorage.locale == 'zh-TW' ? zhTW : zhCN}>
      <Provider store={store}>
        <App editable={rights('settingCenter.customerSetting.write')} rights={rights} />
      </Provider>
    </LocaleProvider>,
    document.getElementById('content')
  );
});
