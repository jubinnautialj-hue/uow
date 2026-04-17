import React from 'react';
import {parseNum, formatNumberUnit, numbChange} from './MathHelper';

// interface IProps {
// 	defaultValue?: number,
// 	value: number,
// 	duration?: number,
// 	needFormat?: boolean,
// 	isPercent?: boolean,
// 	fixed?: number,
// 	formatFixed?: number
// };

// interface IState {
// 	intervalId: NodeJS.Timeout,
// 	tick: number,
// 	increaseNum: number,
// 	isIncrease: boolean,
// 	maxTick: number,
// 	nowNum: number,
// 	originalNum: number,
// 	displayNum: string,
// 	value: number
// };

export default class TickNumber extends React.Component {
    static defaultProps = {
        defaultValue: 0,
        duration: 500,
        needFormat: false,
        isPercent: false,
        fixed: false,
        formatFixed: 2
    };

    componentWillMount() {
        let state = {
            tick: 0,
            increaseNum: 0,
            isIncrease: false,
            maxTick: 0,
            nowNum: 0,
            originalNum: 0,
            displayNum: '0',
            value: 0
        };
        this.setState(state);
    };

    componentDidMount() {
        const {defaultValue, value} = this.props;
        this.setState({nowNum: defaultValue || value, value: defaultValue || value});
    };

    componentWillReceiveProps(nextProps) {
        if (nextProps.value != this.props.value) {
            this.setState({value: nextProps.value}, this.startTick);
        }
    };

    startTick = () =
> {
    let {
    intervalId = undefined
,
    nowNum
,
    originalNum
,
    maxTick
,
    increaseNum
,
    tick
,
    isIncrease
,
    value
}
= this.state;
let {duration = 500} = this.props;
if (intervalId) {
    clearInterval(intervalId);
}

if (!nowNum) nowNum = 0;
if (value === nowNum) return;
tick = 0;
maxTick = duration / 10;
increaseNum = (value - nowNum) / maxTick;
isIncrease = value > nowNum;
this.setState({nowNum, originalNum, tick, maxTick, isIncrease, increaseNum}, () = > {
    intervalId = setInterval(this.doTick, 10);
this.setState({intervalId});
})
;
}
;

doTick = () =
>
{
    let {intervalId, nowNum, originalNum, maxTick, increaseNum, tick, isIncrease, displayNum, value} = this.state;
    let {defaultValue = 0, duration = 500, needFormat, formatFixed = 2, fixed = 2, isPercent = false} = this.props;

    nowNum += increaseNum;
    if (needFormat) {
        if (formatFixed && nowNum > 10000) {
            displayNum = formatNumberUnit(nowNum, formatFixed);
        } else {
            displayNum = formatNumberUnit(nowNum, fixed);
        }
    } else {
        displayNum = numbChange(nowNum, isPercent ? 2 : 0);
    }
    tick++;
    if (tick >= maxTick) {
        clearInterval(intervalId);
        if (needFormat) {
            if (formatFixed && nowNum > 10000) {
                displayNum = formatNumberUnit(nowNum, formatFixed);
            } else {
                displayNum = formatNumberUnit(nowNum, fixed);
            }
        } else {
            displayNum = numbChange(nowNum, isPercent ? 2 : 0);
        }
    }

    this.setState({intervalId, nowNum, tick, displayNum});
}
;

render()
{
    const {displayNum} = this.state;
    return (
        < span
    className = "tick-number" > {displayNum} < /span>
)
    ;
}
;
}
;
