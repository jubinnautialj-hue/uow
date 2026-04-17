import { util } from '@convertlab/ui-common';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';
import zhTW from 'antd/es/locale-provider/zh_TW';
import React from 'react';
import ReactDOM from 'react-dom';
import PropsSetting from './props/PropsSetting';
const { checkPermission } = util;

checkPermission().then((rights) => {
  ReactDOM.render(
    <LocaleProvider
      locale={localStorage.locale == 'en-US' ? enUS : localStorage.locale == 'zh-TW' ? zhTW : zhCN}
    >
      <PropsSetting
        editable={rights('settingCenter.customerSetting.write')}
        isMember={rights('member')}
        udoEnable={rights('feature.udo')}
      />
    </LocaleProvider>,
    document.getElementById('content')
  );
});
