import { util } from '@convertlab/ui-common';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';
import zhTW from 'antd/es/locale-provider/zh_TW';
import React from 'react';
import ReactDOM from 'react-dom';
import OrderSetting from './order/OrderSetting';

const { checkPermission, redirect403 } = util;

checkPermission().then((rights) => {
  if (!rights('settingCenter.customerSetting.read')) {
    redirect403();
    return;
  }

  ReactDOM.render(
    <LocaleProvider
      locale={localStorage.locale == 'en-US' ? enUS : localStorage.locale == 'zh-TW' ? zhTW : zhCN}
    >
      <OrderSetting editable={rights('settingCenter.customerSetting.write')} isShow={rights('feature.udo')}/>
    </LocaleProvider>,
    document.getElementById('content')
  );
});
