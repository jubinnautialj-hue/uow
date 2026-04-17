import React, { Component } from 'react';
import { Button, Icon } from 'antd';
import './CollapsibleBoard.less';

export default class CollapsibleBoard extends Component {
  componentWillMount() {
    const { collapsed } = this.props;

    this.state = {
      collapsed: collapsed || false,
    };
  }

  toggleCollapsed = () => {
    const collapsed = !this.state.collapsed;
    this.setState({ collapsed });

    if (this.props.onCollapsed) {
      this.props.onCollapsed(collapsed);
    }
  };

  render() {
    const { children } = this.props;
    const { collapsed } = this.state;

    const classes = ['collapsible-board'];
    classes.push(collapsed ? 'collapsed' : '');

    return (
      <div className={classes.join(' ')}>
        <div className="main-list">
          <div className="toggle-btn">
            <Button
              icon={collapsed ? 'menu-unfold' : 'menu-fold'}
              type="primary"
              onClick={this.toggleCollapsed}
            >
              {collapsed ? '' : '收起侧栏'}
            </Button>
          </div>
          {!collapsed && children}
        </div>
      </div>
    );
  }
}
