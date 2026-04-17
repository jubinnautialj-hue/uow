import React from 'react';
import ReactDOM from 'react-dom';
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhTW from 'antd/es/locale-provider/zh_TW';
import zhCN from 'antd/es/locale-provider/zh_CN';
import Root from './router/index';
var { checkPermission, fetchGoodsDisplay } = require('@convertlab/ui-common').util;

import './common.less';

Promise.all([checkPermission(), fetchGoodsDisplay()]).then(([rights, goodsDisplay]) => {
  ReactDOM.render(
    <LocaleProvider locale={localStorage.locale == 'en-US' ? enUS : localStorage.locale == 'zh-TW' ? zhTW : zhCN}>
      <Root rights={rights} />
    </LocaleProvider>,
    document.getElementById('content')
  );
});
