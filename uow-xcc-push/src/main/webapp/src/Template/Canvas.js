import React, { Component } from 'react';
import Preview from './Preview';
import Context from './Context';
import './Canvas.less';

class Canvas extends Component {
    static contextType = Context;

    render() {
        const {title, text, imgUrl, callValue, isCall} = this.context.state.data;
        return (
            <div className="canvas">
                <Preview 
                    title={title}  
                    text={text} 
                    imgUrl={imgUrl}
                    isCall={isCall}
                    callValue={callValue}
                    showDetail={true}/>
            </div>
        );
    }
}

export default Canvas;
