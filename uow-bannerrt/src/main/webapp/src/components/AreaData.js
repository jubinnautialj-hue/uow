import React from 'react';
import {Select, Popover, Tabs, Spin} from 'antd';
import CampaignItem from './CampaignItem';
import DashboardService from '../services/DashboardService';
import './AreaData.less';

const Option = Select.Option;
const {TabPane} = Tabs;
export default class AreaData extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            conversions: 'NA',
            totalUser: 'NA',
            responseRate: 'NA',
            overviewType: 'week',
            channelType: 'week',
            sectorType: 'week',
            campaignTopType: 'Week',
            channelData: [],
            sectorData: [],
            shortSectorData: [],
            campaignRankData: [],
            currentChannel: null,
            currentConversion: null,
            campaignOverviewLoading: false,
            campaignSectorLoading: false,
            campaignChannelLoading: false,
            campaignRankDataLoading: false,
        };
    }

    componentDidMount() {
        this.setState({
            // totalUser: 0,
            // conversions: 0,
            crmEvents: 1290,
            crmPeople: 12900129,
            onlineEvents: 1290,
            onlinePeople: 1290,
            afsEvents: 1290,
            afsPeople: 12900,
            memberEvents: 1290,
            memberPeople: 12900
        });
        const {overviewType, campaignTopType, channelType, sectorType} = this.state;
        this.getCampaignTop(campaignTopType);
        this.getCampaignOverview(overviewType);
        this.getCampaignChannel(channelType);
        this.getCampaignSector(sectorType);
    }

    getCampaignTop = (campaignTopType) =
> {
    this
.

    setState({campaignRankDataLoading: true});

    DashboardService
.

    getCampaignTop({type: campaignTopType})

.

    then(

(
    res
) => {
    if(res

.
    errcode
==
    0
) {
    const
    campaignRankData = res.data['top'].filter((item) = > {
        return item.c0;
}
)
;
this.setState({campaignRankData, campaignRankDataLoading: false});
}
})
}

getCampaignOverview = (overviewType) =
>
{
    this.setState({campaignOverviewLoading: true});
    DashboardService.getCampaignOverview({type: overviewType}).then((res) = > {
        if(res.errcode == 0
)
    {
        this.setState({campaignOverviewLoading: false});
        const {total, conversions} = res.data;
        const responseRate = total ? Math.round(conversions / total * 10000) / 100 + '%' : 'NA';
        this.setState({totalUser: total, conversions, responseRate});
    }
})
}

getCampaignChannel = (overviewType) =
>
{
    this.setState({campaignChannelLoading: true});
    DashboardService.getCampaignChannel({type: overviewType}).then((res) = > {
        if(res.errcode == 0
)
    {
        const channelData = [];
        const data = res.data;
        for (let i in data) {
            channelData.push({name: i.toUpperCase(), value: data[i]});
        }
        this.setState({channelData, campaignChannelLoading: false});
    }
})
}

getCampaignSector = (overviewType) =
>
{
    this.setState({campaignSectorLoading: true});
    DashboardService.getCampaignSector({type: overviewType}).then((res) = > {
        if(res.errcode == 0
)
    {
        this.setState({
            campaignSectorLoading: false,
            sectorData: res.data,
            shortSectorData: res.data.splice(0, 4)
        });
        // const {total, conversions} = res.data;
        // this.setState({ totalUser: total, conversions, responseRate});
    }
})
}
getFunnelOption = () =
>
{
    let option = {
        xAxis: {
            type: 'category',
            boundaryGap: false,
            data: ['Jan.', 'Feb.', 'Mar.', 'Apr.', 'May', 'Jun.', 'Jul.', 'Aug.', 'Sep.', 'Oct.', 'Nov.', 'Dec.'],
            axisLabel: {
                show: true,
                textStyle: {
                    color: '#aaa',
                    fontSize: '12'
                }
            },
            axisLine: {
                lineStyle: {
                    color: "#eee"
                }
            },
            axisTick: {
                show: false
            }
        },
        yAxis: {
            type: 'value',
            nameTextStyle: {
                color: "#aaa",
            },
            axisLabel: {
                show: true,
                textStyle: {
                    color: '#aaa',
                    fontSize: '12'
                }
            },
            axisLine: {
                lineStyle: {
                    color: "#eee"
                }
            },
            splitLine: {
                show: true,
                lineStyle: {
                    color: '#eee'
                }
            },
        },
        grid: {
            top: "10%",
            bottom: "10%",
            left: "40px",
            right: "0%"
        },
        series: [{
            data: [18, 20, 19, 23, 22, 38, 50, 76, 81, 88, 92, 94, 99],
            type: 'line',
            lineStyle: {
                color: "#3c95ff"
            },
            itemStyle: {
                color: "#3c95ff"
            }
        }]
    };

    return option;
}
;

setCurrentChannel = () =
>
{

}

setCurrentConversion = () =
>
{

}

changeCampaignTopType = (key) =
>
{
    this.setState({campaignTopType: key});
    this.getCampaignTop(key);
}

changeOverviewType = (key) =
>
{
    this.setState({overviewType: key});
    this.getCampaignOverview(key);
}

changeChannelType = (key) =
>
{
    this.setState({channelType: key});
    this.getCampaignChannel(key);
}

changeSectorType = (key) =
>
{
    this.setState({sectorType: key});
    this.getCampaignSector(key);
}

render()
{
    const {
        campaignRankData, totalUser, responseRate, conversions, sectorData, channelData, shortSectorData,
        campaignOverviewLoading, campaignSectorLoading, campaignChannelLoading, campaignRankDataLoading
    } = this.state;
    const channelContent = (
        < div
    className = "area-data-main-hover" >
        {channelData
?.
    map((item, index) = > {
        return(
    < div
    className = "area-data-main-hover-item"
    key = {index} >
        < div
    className = "area-data-main-hover-title" >
        {item.name
}
<
    /div>
    < div
    className = "area-data-main-hover-content" >
        {item.value
}
<
    /div>
    < /div>
)
    ;
})
}
<
    /div>
)
    ;

    const sectorContent = (
        < div
    className = "area-data-main-hover" >
        {sectorData
?.
    map((item, index) = > {
        return(
    < div
    className = "area-data-sector-hover-item" >
        < div
    className = "area-data-sector-hover-title" > {item.c0
}<
    /div>
    < div
    className = "area-data-sector-hover-content" >
        < div
    className = "item-content-sector" >
        < span
    className = "tick-number" > {item.events || 'NA'
}<
    /span>
    events
    < /div>
    < div
    className = "item-content-sector" >
        < span
    className = "tick-number" > {item.campaign_statistics_allbound_sum || 'NA'
}<
    /span>
    people
    < /div>
    < /div>
    < /div>
)
    ;
})
}
<
    /div>
)
    ;
    return (
        < div
    className = "block area-data" >
        < div
    className = "area-data-main" >
        < div
    className = "area-data-main-overview" >
        < div
    className = "area-data-main-overview-data" >
        < div
    className = "title" > Campaign
    Data
    Overview < /div>
    < div
    className = "area-data-main-overview-select" >
        < Tabs
    defaultActiveKey = "1"
    onChange = {this.changeOverviewType
}
    tabBarGutter = {0} >
        < TabPane
    tab = "Week"
    key = "week" >
        < /TabPane>
        < TabPane
    tab = "Month"
    key = "month" >
        < /TabPane>
        < TabPane
    tab = "Year"
    key = "year" >
        < /TabPane>
        < /Tabs>
        < /div>
        < div
    className = "area-data-main-overview-box" >
        < div
    className = "total-count" >
        {(() = > {
            if(campaignOverviewLoading) {
                return
            <
                Spin / >;
            }
            return(
        < >
        < div
    className = "item" >
        < div
    className = "item-title" > Total
    Users < /div>
    < div
    className = "item-content" >
        {
            /* <TickNumber
                                                                    value={totalUser}
                                                                    duration={1500}
                                                                /> */
        }
        < span
    className = "number" > {totalUser} < /span>
        < span
    className = "word" >
        人
        < /span>
        < /div>
        < /div>
        < div
    className = "item" >
        < div
    className = "item-title" > Response
    Rate < /div>
    < div
    className = "item-content" >
        {responseRate}
        < /div>
        < /div>
        < div
    className = "item" >
        < div
    className = "item-title" > Conversions < /div>
        < div
    className = "item-content" >
        {
            /* <TickNumber
                                                                    value={conversions}
                                                                /> */
        }
        < span
    className = "number" > {conversions} < /span>
        < span
    className = "word" >
        人
        < /span>
        < /div>
        < /div>
        < />
)
})
    ()
}
<
    /div>
    < /div>
    < /div>
    < div
    className = "area-data-main-overview-statistics" >
        < div
    className = "header" >
        < div
    className = "area-data-main-overview-title" > Campaign
    Statistics
    by
    Sector < /div>
    {
        sectorData.length > 4 && (
        < Popover
        content = {sectorContent}
        title = "" >
            < div
        className = "more" > more < /div>
            < /Popover>
    )
    }
<
    /div>
    < div
    className = "area-data-main-overview-select" >
        < Tabs
    defaultActiveKey = "1"
    onChange = {this.changeSectorType
}
    tabBarGutter = {0} >
        < TabPane
    tab = "Week"
    key = "week" >
        < /TabPane>
        < TabPane
    tab = "Month"
    key = "month" >
        < /TabPane>
        < TabPane
    tab = "Year"
    key = "year" >
        < /TabPane>
        < /Tabs>
        < /div>
        < div
    className = "area-data-main-overview-st" >
        {
        (() = > {
            if(campaignSectorLoading) {
                return
            <
                Spin / >;
            }
            return(
        < div
    className = "total-count" >
        {shortSectorData.map((item, index) = > {
            return(
        < div
    className = "item" >
        < div
    className = "item-title" > {item.c0
}<
    /div>
    < div
    className = "item-content" >
        < div
    className = "item-content-main" >
        {
            /* <TickNumber
                                                                                        value={this.state.crmEvents}
                                                                                    /> */
        }
        < span
    className = "tick-number" > {item.events || 'NA'
}<
    /span>
    events
    < /div>
    < div
    className = "item-content-main" >
        < span
    className = "tick-number" > {item.campaign_statistics_allbound_sum || 'NA'
}<
    /span>
    people
    < /div>
    < /div>
    < /div>
)
})
}
<
    /div>
)
})
    ()
}
<
    /div>
    < /div>
    < div
    className = "area-data-main-overview-channel" >
        < div
    className = "header" >
        < div
    className = "title" > Common
    Channels < /div>
    {
        channelData.length > 4 && (
        < Popover
        content = {channelContent}
        title = "" >
            < div
        className = "more" > more < /div>
            < /Popover>
    )
    }
<
    /div>
    < div
    className = "area-data-main-overview-select" >
        < Tabs
    defaultActiveKey = "1"
    onChange = {this.changeChannelType
}
    tabBarGutter = {0} >
        < TabPane
    tab = "Week"
    key = "week" >
        < /TabPane>
        < TabPane
    tab = "Month"
    key = "month" >
        < /TabPane>
        < TabPane
    tab = "Year"
    key = "year" >
        < /TabPane>
        < /Tabs>
        < /div>
        < div
    className = "area-data-main-overview-ch" >
        {
        (() = > {
            if(campaignChannelLoading) {
                return
            <
                Spin / >;
            }
            return(
        < div
    className = "total-count" >
        {channelData.concat(channelData).map((item, index) = > {
            return(
        < div
    className = "item"
    key = {index} >
        < div
    className = "item-title" > {item.name
}<
    /div>
    < div
    className = "item-content" >
        {item.value
}
<
    /div>
    < /div>
)
})
}
<
    /div>
)
    ;
})
    ()
}
<
    /div>
    < /div>
    < /div>
    < div
    className = "area-data-main-campaign" >
        < div
    className = "title" > Top
    10
    Campaign < /div>
    < div
    className = "area-data-main-campaign-header" >
        < div
    className = "area-data-main-campaign-select" >
        < Tabs
    defaultActiveKey = "week"
    onChange = {this.changeCampaignTopType
}
    tabBarGutter = {0} >
        < TabPane
    tab = "Today"
    key = "today" >
        < /TabPane>
        < TabPane
    tab = "Week"
    key = "week" >
        < /TabPane>
        < TabPane
    tab = "Month"
    key = "month" >
        < /TabPane>
        < TabPane
    tab = "Year"
    key = "year" >
        < /TabPane>
        < TabPane
    tab = "All"
    key = "all" >
        < /TabPane>
        < /Tabs>
        < /div>
        < div
    className = "area-data-main-campaign-conversion" >
        < Select
    placeholder = "Conversions"
    onChange = {this.setCurrentConversion
}
    value = {this.currentConversion
}
>
<
    /Select>
    < /div>
    < /div>
    {
        (() = > {
            if(campaignRankDataLoading) {
                return
            <
                div
                className = "area-data-main-campaign-spin" > < Spin / > < /div>;
            }
            if(campaignRankData.length < 1
    )
        {
            return
        <
            div
            className = "area-data-main-campaign-blank" > No
            data < /div>
        }
        return (
            < div
        className = "area-data-main-campaign-list" >
            {
                campaignRankData.map((item, index) = > {
                // todo 这里暂时用index做key
                return < CampaignItem
        campaignData = {item}
        rank = {index +1}
        key = {index}
        />
    })
    }
    <
        /div>
    )
        ;
    })
        ()
    }
<
    /div>
    < /div>
    < div
    className = "area-data-trend" >
        < div
    className = "area-data-header" >
        < div
    className = "title" > Campaign
    Response
    Rate
    Trend < /div>
    < div
    className = "channel" >
        < Select
    placeholder = "Select channel"
    onChange = {this.setCurrentChannel
}
    value = {this.currentChannel
}
>
<
    /Select>
    < /div>
    < /div>
    < div
    className = "content" >
        < div
    className = "rate-trend" >
        {
            /* <div className="rate-trend-main">
                                            <ReactECharts
                                                option={this.getFunnelOption()}
                                                style={{ width: '100%', height: '100%' }}
                                            />
                                        </div> */
        }
        < div
    className = "developing" > 开发中 < /div>
        < /div>
        < /div>
        < /div>
        < /div>
)
    ;
}
}
;