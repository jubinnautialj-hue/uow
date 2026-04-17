import React from 'react';
import {getZeroNumber} from '../util/MathHelper';

export default class DateTime extends React.Component {
    state = {
        today: new Date()
    }

    componentDidMount() {
        setInterval(() = > {
            this.setState({today: new Date()});
    },
        1000
    )
        ;
    };

    render() {
        const {today} = this.state;

        const year = today.getFullYear().toString();
        const month = getZeroNumber(today.getMonth() + 1);
        const date = getZeroNumber(today.getDate());
        const hour = getZeroNumber(today.getHours());
        const minute = getZeroNumber(today.getMinutes());
        const second = getZeroNumber(today.getSeconds());

        return (
            < div
        className = "datetime" >
            < div
        className = "num" > {year[0]} < /div>
            < div
        className = "num" > {year[1]} < /div>
            < div
        className = "num" > {year[2]} < /div>
            < div
        className = "num" > {year[3]} < /div>
            < div
        className = "splitter" > 年 < /div>
            < div
        className = "num" > {month[0]} < /div>
            < div
        className = "num" > {month[1]} < /div>
            < div
        className = "splitter" > 月 < /div>
            < div
        className = "num" > {date[0]} < /div>
            < div
        className = "num" > {date[1]} < /div>
            < div
        className = "splitter" > 日 < /div>
            < div
        className = "num" > {hour[0]} < /div>
            < div
        className = "num" > {hour[1]} < /div>
            < div
        className = "colon" >
    :<
        /div>
        < div
        className = "num" > {minute[0]} < /div>
            < div
        className = "num" > {minute[1]} < /div>
            < div
        className = "colon" >
    :<
        /div>
        < div
        className = "num" > {second[0]} < /div>
            < div
        className = "num" > {second[1]} < /div>
            < /div>
    )
        ;
    }
};