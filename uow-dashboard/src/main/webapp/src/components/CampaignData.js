import React from 'react';
import { Row, Col, Select, Input, Form, Checkbox } from 'antd';
import ReactECharts from 'echarts-for-react';
import { numbChange } from '../util/MathHelper';
import DashboardService from '../services/DashboardService';
import './CampaignData.less';
import WrappedAdvancedSearchForm from './CampaignForm';
import vsIcon from '../image/vs.svg';

const Option = Select.Option;
// const FormItem = Form.Item;
// const formItemLayout = { labelCol: { span: 2 }, wrapperCol: { span: 6 } };

export default class AreaData extends React.Component {
    state = {
        chartData: [],
        leftOptions: {},
        rightOptions: {}
    };

    componentDidMount() {
        const { chartData } = this.state;
        DashboardService.getCampaignFunnel().then((res) => {
            if (res.errcode == 0) {
                const data = res.data;
                for (let i in data) {
                    chartData.push({ name: i, value: +data[i] });
                }
                const sortData = chartData.sort((a, b) => {
                    return b.value - a.value;
                });
                this.setState({leftOptions: this.getLeftFunnelOption(sortData), rightOptions: this.getRightFunnelOption(sortData)});
            }
        })
    }

    getLeftFunnelOption = (data) => {
        let option = {
            series: [
                {
                    type: 'funnel',
                    left: '10%',
                    top: 0,
                    bottom: 0,
                    width: '80%',
                    min: 0,
                    max: 10,
                    minSize: '0%',
                    maxSize: '100%',
                    sort: 'descending',
                    gap: 2,
                    label: {
                        show: true,
                        position: 'inside',
                        formatter: function (params) {
                            var str = `${params.name}\n${params.value}`;
                            return str;
                        },
                        fontSize: 16  
                    },
                    itemStyle: {
                        normal: {
                          color: function(params) {
                            var colorList = [
                                '#3c95ff', 'rgba(60, 149, 255, 0.85)', 'rgba(60, 149, 255, 0.7)'
                            ];
                            return colorList[params.dataIndex];
                          }
                        }
                      },
                    labelLine: {
                        length: 20,
                        lineStyle: {
                            width: 1,
                            type: 'dotted'
                        }
                    },
                    emphasis: {
                        label: {
                            fontSize: 16
                        }
                    },
                    data: data
                }
            ]
        };

        return option;
    };

    getRightFunnelOption = (data) => {
        let option = {
            itemStyle: {
                borderWidth: 0,
                // shadowBlur: 4,
                // shadowColor: '#94c5ff'
            },
            series: [
                {
                    type: 'funnel',
                    left: '10%',
                    top: 0,
                    bottom: 0,
                    width: '80%',
                    min: 0,
                    max: 10,
                    minSize: '0%',
                    maxSize: '100%',
                    sort: 'descending',
                    gap: 2,
                    label: {
                        show: true,
                        position: 'inside',
                        formatter: function (params) {
                            var str = `${params.name}\n${params.value}`;
                            return str;
                        },
                        fontSize: 16
                        // normal: {
                        //     formatter: '{b}'
                        // },    
                    },
                    itemStyle: {
                        normal: {
                          color: function(params) {
                            var colorList = [
                                '#3c95ff', 'rgba(60, 149, 255, 0.85)', 'rgba(60, 149, 255, 0.7)'
                            ];
                            return colorList[params.dataIndex];
                          }
                        }
                      },
                    labelLine: {
                        length: 20,
                        lineStyle: {
                            width: 1,
                            type: 'dotted'
                        }
                    },
                    emphasis: {
                        label: {
                            fontSize: 16
                        }
                    },
                    data: data
                }
            ]
        };

        return option;
    };

    onFilterChange = () => {

    }

    render() {
        const { chartData, leftOptions, rightOptions } = this.state;
        const options = this.getLeftFunnelOption();
        return (
            <div className="block campaign-data">
                {/* <div className="campaign-data-header"> */}
                <div className="title">Real time Campaign data</div>
                {/* <div className="filter">
                        <Checkbox onChange={this.onFilterChange}>Synchronization filter</Checkbox>
                    </div> */}
                {/* </div> */}
                <div className="content">
                    <div className="content-form">
                        <WrappedAdvancedSearchForm className="content-form-left"/>
                        <WrappedAdvancedSearchForm className="content-form-right"/>
                    </div>
                    <div className="chart-container">
                        <div className="left">
                            <div className="chart">
                                {
                                    <ReactECharts
                                        option={leftOptions}
                                        style={{ width: '100%', height: '100%' }}
                                    />
                                }
                            </div>
                        </div>
                        <div className="vs">
                            <div className="developing">
                                开发中
                            </div>
                            <img src={vsIcon} />
                        </div>
                        <div className="right">
                            <div className="chart">
                                <ReactECharts
                                    option={rightOptions}
                                    style={{ width: '100%', height: '100%' }}
                                />
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        );
    }
};