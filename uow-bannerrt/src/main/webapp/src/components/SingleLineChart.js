import React from 'react';
import ReactECharts from 'echarts-for-react';
import echarts from 'echarts';
import {hexToRgba} from '../util/MathHelper';

export default class SingleLineChart extends React.Component {
    getOption = () =
> {
    let
    data = [];
    let
    label = [];

    for(let

    i = 0;

    i < 24;

    i
++) {
    data
.

    push(parseInt

((
    Math
.

    random()

    * 100000

).

    toString()

))
    ;
    label
.

    push(i

.

    toString()

)
    ;
}
const color = ['#3a94fe'];
let option = {
    grid: {
        top: '0%',
        bottm: '0%',
        left: '0%',
        right: '0%',
        containLabel: false
    },
    legend: {
        show: false
    },
    tooltip: {
        show: false
    },
    xAxis: [{
        show: false,
        type: "category",
        boundaryGap: false,
        axisLabel: {
            show: false
        },
        axisLine: {
            show: false
        },
        data: label
    }],
    yAxis: [
        {
            type: "value",
            axisLabel: {
                show: false
            },
            splitLine: {
                show: false
            },
            axisLine: {
                show: false
            },
            axisTick: {
                show: false
            }
        }
    ],
    series: [
        {
            name: "2020",
            type: "line",
            smooth: false,
            symbolSize: 0,
            zlevel: 3,
            lineStyle: {
                normal: {
                    color: "#3a94fe"
                    // shadowBlur: 3,
                    // shadowColor: hexToRgba(color[0], 0.5),
                    // shadowOffsetY: 2
                }
            },
            data: data
        }
    ]
};
return option;
}
;

render()
{
    return (
        < ReactECharts
    option = {this.getOption()
}
    style = {
    {
        width: '100%', height
    :
        '100%', transform
    :
        'translate(0, 16px)'
    }
}
    />
)
    ;
}
;
}
;