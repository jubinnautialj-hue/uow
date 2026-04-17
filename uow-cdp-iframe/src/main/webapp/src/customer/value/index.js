import React from 'react';
import ReactDOM from 'react-dom';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhTW from 'antd/es/locale-provider/zh_TW';
import zhCN from 'antd/es/locale-provider/zh_CN';
import Root from './router/Root';
import configureStore from './store/configureStore';
import { util } from '@convertlab/ui-common';
const { checkPermission, redirect403 } = util;

checkPermission().then((rights) => {
  if (rights('settingCenter.customerSetting.read')) {
    const store = configureStore({ rights: rights });

    ReactDOM.render(
      <LocaleProvider
        locale={
          localStorage.locale == 'en-US' ? enUS : localStorage.locale == 'zh-TW' ? zhTW : zhCN
        }
      >
        <Root store={store} />
      </LocaleProvider>,
      document.getElementById('content')
    );
  } else {
    redirect403();
  }
});
