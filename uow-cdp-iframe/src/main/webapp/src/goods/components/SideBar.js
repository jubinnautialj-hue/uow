import React, { Component } from 'react';
import { NavMenu } from '@convertlab/uilib';
import { withRouter } from 'react-router';

import { connectComponent } from '../store/reduxUtility';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

class SideBar extends Component {
  constructor(props) {
    super(props);
    const { pathname } = this.props.location;
    const menuKey = pathname.slice(1, pathname.length);
    const menus = this.getItems();
    this.state = {
      menuKey,
      menus,
    };
  }

  getItems = () => {
    const { rights } = this.props;
    const menus = [];
    rights('goods.goods.read') &&
      menus.push({
        key: 'list',
        url: '/list',
        icon: GOODS_DISPLAY.icon,
        text: GOODS_DISPLAY.name,
      });
    rights('goods.group.read') &&
      menus.push({
        key: 'groups',
        url: '/groups',
        icon: 'appstore',
        text: '群组',
      });
    rights('goods.setting') &&
      menus.push({
        key: 'setting',
        url: '/setting',
        icon: 'setting',
        text: '设置',
        children: [
          {
            key: 'setting/props',
            text: '属性设置',
            url: '/setting/props',
          },
          { key: 'setting/events', text: '事件设置', url: '/setting/events' },
          { key: 'setting/relations', text: '关联关系', url: '/setting/relations' },
          { key: 'setting/rename', text: '重命名对象', url: '/setting/rename' },
        ],
      });
    return menus;
  };

  onSelectKey = (key) => {
    this.setState({
      menuKey: key,
    });

    this.props.router.push(`/${key}`);
  };

  render() {
    const { menuKey, menus } = this.state;
    return <NavMenu menus={menus} selectedKey={menuKey} onSelectKey={this.onSelectKey} />;
  }
}

export default connectComponent({
  component: withRouter(SideBar),
  stateProps: ['rights'],
  actionProps: [],
});
