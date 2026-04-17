import React from 'react';
import { Radio } from 'antd';
import ReactEcharts from 'echarts-for-react'
import './MultiLineChart.less';

const Opt_in = {
    title: 'Opt-in Trend Status',
    legendData: ['Wechat', 'My BMW', 'SMS/MMS'],
    seriesData: [
        {
            name: 'Wechat',
            type: 'line',
            symbol: 'none',
            data: [10, 25, 40, 60, 35, 60, 80, 100, 80, 70, 60, 50]
        },
        {
            name: 'My BMW',
            type: 'line',
            symbol: 'none',
            data: [30, 30, 35, 80, 60, 30, 50, 60, 60, 100, 85, 70]
        },
        {
            name: 'SMS/MMS',
            type: 'line',
            symbol: 'none',
            data: [60, 10, 70, 90, 80, 70, 60, 90, 70, 80, 60, 90]
        }
    ]
}

const YTD_Customer = {
    title: 'YTD Customer Addressability Status (by Channel)',
    legendData: ['Wechat', 'My BMW', 'SMS/MMS'],
    seriesData: [
        {
            name: 'Wechat',
            type: 'line',
            symbol: 'none',
            data: [10, 25, 40, 60, 35, 60, 80, 100, 80, 70, 60, 50]
        },
        {
            name: 'My BMW',
            type: 'line',
            symbol: 'none',
            data: [30, 30, 35, 80, 60, 30, 50, 60, 60, 100, 85, 70]
        },
        {
            name: 'SMS/MMS',
            symbol: 'none',
            type: 'line',
            data: [60, 10, 70, 90, 80, 70, 60, 90, 70, 80, 60, 90]
        }
    ]
}

const YTD_Prospect = {
    title: 'YTD Prospect Addressability Status (by Channel)',
    legendData: ['Wechat', 'My BMW', 'SMS/MMS'],
    seriesData: [
        {
            name: 'Wechat',
            type: 'line',
            symbol: 'none',
            data: [10, 25, 40, 60, 35, 60, 80, 100, 80, 70, 60, 50]
        },
        {
            name: 'My BMW',
            type: 'line',
            symbol: 'none',
            data: [30, 30, 35, 80, 60, 30, 50, 60, 60, 100, 85, 70]
        },
        {
            name: 'SMS/MMS',
            type: 'line',
            symbol: 'none',
            data: [60, 10, 70, 90, 80, 70, 60, 90, 70, 80, 60, 90]
        }
    ]
}


class MultiLineChart extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            chartdata: 'Opt_in',
            data: {
                Opt_in: Opt_in,
                YTD_Customer: YTD_Customer,
                YTD_Prospect: YTD_Prospect
            },
            currentBtn: 'Opt-in',
            option: {}
        }
    }

    componentDidMount() {
        this.setState({
            chartdata: this.props.location.query['chartdata'] || 'Opt_in'
        }, () => {
            const { chartdata, data } = this.state;
            // this.initEchart(data[chartdata]);
        })
    }

    initEchart = (data) => {
        let option = {
            title: {
                text: data.title
            },
            tooltip: {
                trigger: 'axis',
                axisPointer: {
                    lineStyle: {
                        color: '#3C95FF'
                    }
                }
            },
            legend: {
                data: data.legendData,
                bottom: 10,
                itemGap: 20,
                inactiveColor: '#ccc'
            },
            grid: {
                left: '3%',
                right: '4%',
                bottom: '15%',
                containLabel: true
            },
            toolbox: {
                feature: {
                    saveAsImage: {
                        show: false
                    }
                }
            },
            xAxis: {
                type: 'category',
                boundaryGap: false,
                data: [
                    'Jan',
                    'Feb',
                    'Mar',
                    'Apr',
                    'May',
                    'Jun',
                    'Jul',
                    'Aug',
                    'Sept',
                    'Oct',
                    'Nov',
                    'Dec',
                ],
                axisLine: {
                    lineStyle: {
                        color: '#AAAAAA'
                    }
                }
            },
            yAxis: {
                type: 'value',
                splitLine: {    //网格线
                    lineStyle: {
                        type: 'dashed'    //设置网格线类型 dotted：虚线   solid:实线
                    },
                    interval: 0,
                    show: true //隐藏或显示
                },
                splitNumber: 10,
                axisLine: {       //y轴
                    "show": false,
                    lineStyle: {
                        color: '#AAAAAA'
                    }
                },
                axisTick: {
                    show: false
                },
                axisLabel: {
                    show: true,
                    interval: 1,
                    formatter: '{value} %'
                }
            },
            series: data.seriesData,
            color: ['#52C41A', '#3C95FF', '#F7B500']
        };
        this.setState({
            option: option
        });
    }

    handleSizeChange = (e) => {
        this.setState({
            currentBtn: e.target.value
        })
    }

    render() {
        const { currentBtn, chartdata, option,data } = this.state;
        return <div className="MultiLineChartBox">
            {<div className="MultiLineChart">
            <h3>{data[chartdata].title}</h3>
                <p>开发中</p>    
            </div>}
            {false&&<div className="MultiLineChart">
            <ReactEcharts option={option} style={{ width: '100%', height: '100%' }}/>
                {chartdata == "Opt_in" && <Radio.Group value={currentBtn} onChange={this.handleSizeChange} className="MultiLineChartTopBtn">
                <Radio.Button value="Opt-in">Opt-in</Radio.Button>
                <Radio.Button value="Opt-out">Opt-out</Radio.Button>
                <Radio.Button value="Opt-other">Opt-other</Radio.Button>
    </Radio.Group>}</div>}</div>
    }
}


export default MultiLineChart;
