import React from 'react';
import $ from 'jquery';
import ReactEcharts from 'echarts-for-react';
import {LineChartOption} from '../resouce/LineChart';

// interface IProps {
// 	option: any,
// 	// series: Array<any>
// };

// interface IState {
// 	option: any
// };

export default class MultiLinechart extends React.Component {
    state = {
        option: {}
    };

    componentDidMount() {
        this.generateOptions();
    };

    generateOptions = () =
> {
    let
    option = $.extend(true, {}, LineChartOption, this.props.option);
    // option.series = this.props.series;
    this
.

    setState({option});
};

shouldComponentUpdate()
{
    this.generateOptions();
    return true;
}
;

render()
{
    return (
        < ReactEcharts
    option = {this.state.option
}
    style = {
    {
        width: '100%', height
    :
        '100%'
    }
}
    />
)
    ;
}
}
;