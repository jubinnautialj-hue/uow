import React from 'react';

// interface IProps {
// 	child: React.Component,
// 	title: string
// };

// interface IState {

// };

export default class Block extends React.Component {
    render() {
        const {child, title} = this.props;
        return (
            < div
        className = "block" >
            < div
        className = "title" > {title} < /div>
        {
            child
        }
    <
        /div>
    )
        ;
    };
}