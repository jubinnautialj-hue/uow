import React from 'react';
import DateTime from './DateTime';
import {numbChange} from '../util/MathHelper';
import TickNumber from '../util/TickNumber';
import DashboardService from '../services/DashboardService';
import './ActivityData.less';

export default class ActivityData extends React.Component {
    state = {
        delivered: 'NA',
        sent: 'NA',
        response: 'NA',
        totalCampaign: 'NA',
        ongoingCampaign: 'NA'
    };

    componentDidMount() {
        // setInterval(() => {
        DashboardService.getCampaignRtcp().then((res) = > {
            if(res.errcode == 0
    )
        {
            const {delivered, sent, response, totalCampaign, ongoingCampaign} = res.data;
            // let delivered = this.state.delivered + (Math.random() * 100);
            // let sent = this.state.sent + (Math.random() * 100);
            // let response = this.state.response + (Math.random() * 100);
            // let totalCampaign = this.state.dayLive + (Math.random() * 100);
            // let ongoingCampaign = this.state.dayLive + (Math.random() * 100);
            this.setState({delivered, sent, response, totalCampaign, ongoingCampaign});
        }
    })
        // }, 3000);
    };

    render() {
        return (
            < div
        className = "block activity-data" >
            < div
        className = "title" > Real
        Time
        Campaign
        Data < /div>
        < div
        className = "content" >
            < div
        className = "block-1" >
            < DateTime / >
            < div
        className = "total-count" >
            < div
        className = "item" >
            < div
        className = "item-title" > Sent < /div>
            < div
        className = "item-content" >
            {
                /* <TickNumber
                                                        value={this.state.delivered}
                                                    /> */
            }
        {
            this.state.delivered
        }
    <
        /div>
        < /div>
        < div
        className = "item" >
            < div
        className = "item-title" > Delivered < /div>
            < div
        className = "item-content" >
            {
                /* <TickNumber
                                                        value={this.state.sent}
                                                    /> */
            }
        {
            this.state.sent
        }
    <
        /div>
        < /div>
        < div
        className = "item" >
            < div
        className = "item-title" > Response < /div>
            < div
        className = "item-content" >
            {
                /* <TickNumber
                                                        value={this.state.response}
                                                    /> */
            }
        {
            this.state.response
        }
    <
        /div>
        < /div>
        < div
        className = "item" >
            < div
        className = "item-title" > Total
        Campaign < /div>
        < div
        className = "item-content" >
            {
                /* <TickNumber
                                                        value={this.state.totalCampaign}
                                                    /> */
            }
        {
            this.state.totalCampaign
        }
    <
        /div>
        < /div>
        < div
        className = "item" >
            < div
        className = "item-title" > Ongoing
        Campaign < /div>
        < div
        className = "item-content" >
            {
                /* <TickNumber
                                                        value={this.state.ongoingCampaign}
                                                    /> */
            }
        {
            this.state.ongoingCampaign
        }
    <
        /div>
        < /div>
        < /div>
        < /div>
        < /div>
        < /div>
    )
        ;
    };

};