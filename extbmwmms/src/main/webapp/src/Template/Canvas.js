import React, { Component } from 'react';
import Preview from './Preview';
import './Canvas.less';

class Canvas extends Component {

    render() {
        return (
            <div className="canvas">
                <Preview channel={this.props.channel}/>
            </div>
        );
    }
}

export default Canvas;
