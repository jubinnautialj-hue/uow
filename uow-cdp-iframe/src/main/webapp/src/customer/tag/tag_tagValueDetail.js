import ReactDOM from 'react-dom';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhTW from 'antd/es/locale-provider/zh_TW';
import zhCN from 'antd/es/locale-provider/zh_CN';
import { Provider } from 'react-redux';
import store from './reducers/store';
import React from 'react';
import TagValueDetail from './components/TagValueDetail';
var { checkPermission } = require('@convertlab/ui-common').util;

checkPermission().then((rights) => {
  ReactDOM.render(
    <LocaleProvider locale={localStorage.locale == 'en-US' ? enUS : localStorage.locale == 'zh-TW' ? zhTW : zhCN}>
      <Provider store={store}>
        <TagValueDetail rights={rights} />
      </Provider>
    </LocaleProvider>,
    document.getElementById('content')
  );
});
