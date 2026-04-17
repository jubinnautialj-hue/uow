import React, { Component } from 'react';
import Settings from './Settings';
import './MainContent.less';

class MainContent extends Component {
    render() {
        return (
            <div className="sidebar-panel">
                <Settings />
            </div>
        );
    }
}

export default MainContent;
