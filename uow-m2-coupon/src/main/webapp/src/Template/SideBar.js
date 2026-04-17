import React, { Component } from 'react';
import { Row } from 'antd';
import { IconButton } from '@convertlab/uilib';
import
    Settings from './Settings';
import './Sidebar.less';

const pageMenu = [{
    text: '设置',
    type: "setting"
}];

const SideItem = ({ text, menus, onClickMenu, activeType }) => {
    let menuClassName = 'sidebar-item-title ';
    menus.find(menu => {
        if (menu.type === activeType) {
            menu.className = 'active';
            menuClassName += 'active';
        } else {
            menu.className = '';
        }
    });

    return <div>
        <IconButton icon="file-text" text={text} both className={menuClassName} />
        {
            menus.map(({ type, text, className }, index) => (
                <div
                    className={'sidebar-item ' + className}
                    key={index} onClick={() => onClickMenu(type)}
                >
                    {text}
                </div>
            ))
        }
    </div>;
};

class SideBar extends Component {
    constructor(props) {
        super(props);
        this.state = {
            editorType: "setting"
        };
    }

    changeType = type => {
        this.setState({ editorType: type });
    };

    render() {
        return <Row type="flex">
            <div className="sidebar">
                <div className="sidebar-icon-back">
                    <IconButton text="返回彩信列表" href="#" icon="left-circle-o" />
                </div>
                <SideItem
                    text="彩信编辑"
                    menus={pageMenu}
                    onClickMenu={this.changeType}
                    activeType={this.state.editorType}
                />
            </div>
            <div className="sidebar-panel">
                {this.state.editorType == 'setting' ? <Settings channel={this.props.channel} state={this.props.state} /> : undefined}
            </div>
        </Row>;
    }
}

export default SideBar;
