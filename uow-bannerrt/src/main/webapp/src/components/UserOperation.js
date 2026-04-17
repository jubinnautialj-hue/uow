import React from 'react';
import $ from 'jquery';
import {Row, Col, Select} from 'antd';
// import { GlobalOutlined, MessageOutlined, MobileOutlined, WechatOutlined } from '@ant-design/icons';
import SingleLineChart from './SingleLineChart';
import TickNumber from '../util/TickNumber';
import CityData from '../mock/userAnalysisCity';
import DashboardService from '../services/DashboardService';
import './Block.less';
import './UserOperation.less';
import overAllIcon from '../image/overall.svg';
import bmwIcon from '../image/bmw.svg';
// import pathOneIcon from '../image/path1.svg';
// import pathTwoIcon from '../image/path2.svg';
// import pathThreeIcon from '../image/path3.svg';
import smsIcon from '../image/sms.svg';
import wechatIcon from '../image/wechat.svg';

// const Option = Select.Option;

export default class UserOperation extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            userOverall: 0,
            userWechat: 0,
            userBmw: 0,
            userSms: 0,
            currentCity: 'all',
            customer: {
                overall: {
                    overall_num: 0,
                    overall_addressable_pt: 0,
                    overall_channel_pt: "NA"
                },
                wechat: {
                    wechat_num: 0,
                    wechat_addressable_pt: 0,
                    wechat_channel_pt: 0
                },
                mybmw: {
                    mybmw_num: 0,
                    mybmw_addressable_pt: 0,
                    mybmw_channel_pt: 0
                },
                sms_mms: {
                    sms_mms_num: 0,
                    sms_mms_addressable_pt: 0,
                    sms_mms_channel_pt: 0
                }
            },
            prospect: {
                overall: {
                    overall_num: 0,
                    overall_addressable_pt: 0,
                    overall_channel_pt: "NA"
                },
                wechat: {
                    wechat_num: 0,
                    wechat_addressable_pt: 0,
                    wechat_channel_pt: 0
                },
                mybmw: {
                    mybmw_num: 0,
                    mybmw_addressable_pt: 0,
                    mybmw_channel_pt: 0
                },
                sms_mms: {
                    sms_mms_num: 0,
                    sms_mms_addressable_pt: 0,
                    sms_mms_channel_pt: 0
                }

            }
        };
    }

    componentDidMount() {
        DashboardService.getUser().then((res) = > {
            if(res.errcode == 0
    )
        {
            const {overall, wechat, mybmw, sms_mms} = res.data;
            this.setState({userOverall: overall, userWechat: wechat, userBmw: mybmw, userSms: sms_mms});
        }
    })
        DashboardService.getCustomer().then((res) = > {
            if(res.errcode == 0
    )
        {
            this.setState({customer: res.data});
        }
    })
        DashboardService.getProspect().then((res) = > {
            if(res.errcode == 0
    )
        {
            this.setState({prospect: res.data});
            // this.setState({ prospect: this.state.prospect });
        }
    })
        // this.setState({currentCity: 'all', ...CityData['all']});
    };

    onCityChanged = (value) =
> {
    this
.

    setState({
                 currentCity: value,

...(
    CityData
)
    [value]
}
)
}
;

handleUserSelectChange = () =
>
{

}

handleClickMore = (type) =
>
{
    const router = this.props.router;
    switch (type) {
        case 'opt':
            router.push('/multiLineChart?chartdata=Opt_in');
            break;
        case 'customer':
            router.push('/multiLineChart?chartdata=YTD_Customer');
            break;
        case 'prospect':
            router.push('/multiLineChart?chartdata=YTD_Prospect');
            break;
    }
}

render()
{
    const {customer, prospect} = this.state;
    const {overall, wechat, mybmw, sms_mms} = customer;
    return (
        < div
    className = "block user-analysis" >
        < div
    className = "title" > User
    Operation
    Workspace
    Dashboard < /div>
    < div
    className = "content" >
        < Row
    gutter = {4}
    style = {
    {
        marginBottom: '16px'
    }
}>
<
    Col
    span = {4} >
        < div
    className = "block-a title-block" >
        < div
    className = "main-title" >
        User
    Volume
    < /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-a" >
        < div
    className = "small-title" >
        < img
    src = {overAllIcon}
    className = "icon" / >
        Overall
        < /div>
        < div
    className = "num" >
        < TickNumber
    value = {this.state.userOverall
}
    duration = {1500}
    />
    < /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-a" >
        < div
    className = "small-title" >
        < img
    src = {wechatIcon}
    className = "icon" / >
        Wechat
        < /div>
        < div
    className = "num" >
        < TickNumber
    value = {this.state.userWechat
}
    duration = {1500}
    />
    < /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-a" >
        < div
    className = "small-title" >
        < img
    src = {bmwIcon}
    className = "icon" / >
        My
    BMW
    < /div>
    < div
    className = "num" >
        < TickNumber
    value = {this.state.userBmw
}
    duration = {1500}
    />
    < /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-a" >
        < div
    className = "small-title" >
        < img
    src = {smsIcon}
    className = "icon" / >
        SMS / MMS
        < /div>
        < div
    className = "num" >
        < TickNumber
    value = {this.state.userSms
}
    duration = {1500}
    />
    < /div>
    < /div>
    < /Col>
    < Col
    span = {8} >
        < div
    className = "block-a user-analysis-chart" >
        < div
    className = "user-analysis-header" >
        < div
    className = "select" >
        < Select
    value = "Opt-in Trend Status"
    onChange = {this.handleUserSelectChange
}>
<
    Option
    value = "jack" > Opt - in Trend
    Status < /Option>
    < Option
    value = "lucy" > Opt - in Trend
    Status < /Option>
    < /Select>
    < /div>
    < div
    className = "more"
    onClick = {() =
>
    this.handleClickMore('opt')
}>
    more
    < /div>
    < /div>
    < div
    className = "developing" > 开发中 < /div>
    {/* <SingleLineChart /> */
    }
<
    /div>
    < /Col>
    < /Row>
    < Row
    gutter = {4}
    style = {
    {
        marginBottom: '16px'
    }
}>
<
    Col
    span = {4} >
        < div
    className = "block-b" >
        < div
    className = "big-title" > Addressable
    Customer < /div>
    < div
    className = "big-title" > % of
    Addressable
    Customer < /div>
    < div
    className = "big-title" > % of
    Channel
    User < /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-b" >
        < div
    className = "num" >
        < TickNumber
    value = {overall.overall_num
}
    duration = {1500}
    />
    < /div>
    < div
    className = "num" >
        {overall.overall_addressable_pt
}
<
    /div>
    < div
    className = "num" >
        {overall.overall_channel_pt
}
<
    /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-b" >
        < div
    className = "num" >
        < TickNumber
    value = {wechat.wechat_num
}
    duration = {1500}
    />
    < /div>
    < div
    className = "num up" >
        {wechat.wechat_addressable_pt
}
<
    /div>
    < div
    className = "num up" >
        {wechat.wechat_channel_pt
}
    {/* <span className="up-scale">(+5%)</span> */
    }
<
    /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-b" >
        < div
    className = "num" >
        < TickNumber
    value = {mybmw.mybmw_num
}
    duration = {1500}
    />
    < /div>
    < div
    className = "num up" >
        {mybmw.mybmw_addressable_pt
}
    {/* <span className="up-scale">(+1.3%)</span> */
    }
<
    /div>
    < div
    className = "num up" >
        {mybmw.mybmw_channel_pt
}
    {/* <span className="up-scale">(+5%)</span> */
    }
<
    /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-b" >
        < div
    className = "num" >
        < TickNumber
    value = {sms_mms.sms_mms_num
}
    duration = {1500}
    />
    < /div>
    < div
    className = "num" >
        {sms_mms.sms_mms_addressable_pt
}
<
    /div>
    < div
    className = "num" >
        {sms_mms.sms_mms_channel_pt
}
<
    /div>
    < /div>
    < /Col>
    < Col
    span = {8} >
        < div
    className = "block-b user-analysis-chart" >
        < div
    className = "user-analysis-header" >
        < div
    className = "name" >
        YTD
    Customer
    Addressability
    Status(by
    Channel
)
<
    /div>
    < div
    className = "more"
    onClick = {() =
>
    this.handleClickMore('customer')
}>
    more
    < /div>
    < /div>
    < div
    className = "developing" > 开发中 < /div>
    {/* <SingleLineChart /> */
    }
<
    /div>
    < /Col>
    < /Row>
    < Row
    gutter = {4} >
        < Col
    span = {4} >
        < div
    className = "block-b" >
        < div
    className = "big-title" > Addressable
    Prospect < /div>
    < div
    className = "big-title" > % of
    Addressable
    Prospect < /div>
    < div
    className = "big-title" > % of
    Channel
    User < /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-b" >
        < div
    className = "num" >
        < TickNumber
    value = {prospect.overall.overall_num
}
    duration = {1500}
    />
    < /div>
    < div
    className = "num" >
        {
            /* <TickNumber
                                                    value={prospect.overall.overall_addressable_pt}
                                                    duration={1500}
                                                    isPercent={true}
                                                />% */
        }
    {
        prospect.overall.overall_addressable_pt
    }
<
    /div>
    < div
    className = "num" >
        {prospect.overall.overall_channel_pt
}
<
    /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-b" >
        < div
    className = "num" >
        < TickNumber
    value = {prospect.wechat.wechat_num
}
    duration = {1500}
    />
    < /div>
    < div
    className = "num up" >
        {
            /* <TickNumber
                                                    value={prospect.wechat.wechat_addressable_pt}
                                                    duration={1500}
                                                    isPercent={true}
                                                />% */
        }
    {
        prospect.wechat.wechat_addressable_pt
    }
    {/* <span className="up-scale">(+1.2%)</span> */
    }
<
    /div>
    < div
    className = "num up" >
        {
            /* <TickNumber
                                                    value={this.state.wechat.touchRate}
                                                    duration={1500}
                                                    isPercent={true}
                                                />% */
        }
    {
        prospect.wechat.wechat_channel_pt
    }
    {/* <span className="up-scale">(+5%)</span> */
    }
<
    /div>
    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-b" >
        < div
    className = "num" >
        < TickNumber
    value = {prospect.mybmw.mybmw_num
}
    duration = {1500}
    />
    < /div>
    < div
    className = "num up" >
        {
            /* <TickNumber
                                                    value={this.state.app.touchRate}
                                                    duration={1500}
                                                    isPercent={true}
                                                />% */
        }
    {
        prospect.mybmw.mybmw_addressable_pt
    }
    {/* <span className="up-scale">(+1.2%)</span> */
    }
<
    /div>
    < div
    className = "num up" >
        {
            /* <TickNumber
                                                    value={this.state.app.touchRate}
                                                    duration={1500}
                                                    isPercent={true}
                                                />% */
        }
    {
        prospect.mybmw.mybmw_channel_pt
    }
    {/* <span className="up-scale">(+5%)</span> */
    }
<
    /div>

    < /div>
    < /Col>
    < Col
    span = {3} >
        < div
    className = "block-b" >
        < div
    className = "num" >
        < TickNumber
    value = {prospect.sms_mms.sms_mms_num
}
    duration = {1500}
    />
    < /div>
    < div
    className = "num" >
        {
            /* <TickNumber
                                                    value={this.state.sms.touchRate}
                                                    duration={1500}
                                                    isPercent={true}
                                                />% */
        }
    {
        prospect.sms_mms.sms_mms_addressable_pt
    }
<
    /div>
    < div
    className = "num" >
        {
            /* <TickNumber
                                                    value={this.state.sms.touchRate}
                                                    duration={1500}
                                                    isPercent={true}
                                                />% */
        }
    {
        prospect.sms_mms.sms_mms_channel_pt
    }
<
    /div>
    < /div>
    < /Col>
    < Col
    span = {8} >
        < div
    className = "block-b user-analysis-chart" >
        < div
    className = "user-analysis-header" >
        < div
    className = "name" >
        YTD
    Prospect
    Addressability
    Status(by
    Channel
)
<
    /div>
    < div
    className = "more"
    onClick = {() =
>
    this.handleClickMore('prospect')
}>
    more
    < /div>
    < /div>
    < div
    className = "developing" > 开发中 < /div>
    {/* <SingleLineChart /> */
    }
<
    /div>
    < /Col>
    < /Row>
    < /div>
    < /div>
)
    ;
}
;
}
;