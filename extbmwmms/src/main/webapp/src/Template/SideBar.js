import React, { Component } from 'react';
import Settings from './Settings';
import './Sidebar.less';

class SideBar extends Component {
    render() {
        return (
            <div className="sidebar-panel">
                <Settings channel={this.props.channel}/>
            </div>
        );
    }
}

export default SideBar;
