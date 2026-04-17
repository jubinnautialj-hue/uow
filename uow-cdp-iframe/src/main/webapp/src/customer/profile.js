import React from 'react';
import ReactDOM from 'react-dom';
import Detail from './components/detail/index';
var { checkPermission, getUrlParam, redirect403 } = require('@convertlab/ui-common').util;
import './profile.less';

const id = getUrlParam('id') || 'invalid';

// this is a single page XP-19213 匿名登录DMHub查看客户画像时需要隐藏菜单XP-19241
checkPermission().then((rights) => {
  ReactDOM.render(
    <Detail to="/list" rights={rights} id={id} />,
    document.getElementById('content')
  );
});
