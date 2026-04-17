import React, { Component } from 'react';
import SideBar from './SideBar';
import Canvas from './Canvas';

class Editor extends Component {//根节点顶层组件
    render() {
        return <div id="editor">
            <SideBar channel={this.props.channel} state={this.props.state}/>
            <Canvas channel={this.props.channel} />
        </div>;
    }
}

export default Editor;
