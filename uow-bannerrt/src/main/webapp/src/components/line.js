import React from 'react';
import GridLayout, {Layout} from 'react-grid-layout';
import './line.less';


export default class Line extends React.Component {
    state = {
        isDragable: true
    };

    // onDragStart = (layout: Array<Layout>, oldItem: Layout, newItem: Layout, placeholder: Layout, e: MouseEvent, element: HTMLElement) => {
    // 	if(!(e.target as Element).classList.contains('title')) {
    // 		return false;
    // 	}

    // };

    // onDrag = (layout: Array<Layout>, oldItem: Layout, newItem: Layout, placeholder: Layout, e: MouseEvent, element: HTMLElement) => {
    // };

    // onDragStop = (layout: Array<Layout>, oldItem: Layout, newItem: Layout, placeholder: Layout, e: MouseEvent, element: HTMLElement) => {
    // };

    // onResizeStart = (layout: Array<Layout>, oldItem: Layout, newItem: Layout, placeholder: Layout, e: MouseEvent, element: HTMLElement) => {
    // };

    render() {
        const {isDragable} = this.state;
        const layout = [
            {i: 'a', x: 0, y: 0, w: 1, h: 2},
            {i: 'b', x: 1, y: 0, w: 3, h: 2, minW: 2, maxW: 4},
            {i: 'c', x: 4, y: 0, w: 1, h: 2}
        ];

        return (
            < GridLayout
        className = "layout"
        layout = {layout}
        isDraggable = {isDragable}
        isResizable = {true}
        cols = {12}
        rowHeight = {30}
        width = {1200}
        onDragStart = {this.onDragStart
    }
        onDragStop = {this.onDragStop
    }>
    <
        div
        key = "a" >
            < /div>
            < div
        key = "b" >
            < /div>
            < div
        key = "c" >
            < /div>
            < /GridLayout>
    )
        ;
    }
}