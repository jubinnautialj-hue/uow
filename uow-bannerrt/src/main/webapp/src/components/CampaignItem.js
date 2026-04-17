// campaign排行榜列表项组件
import React from 'react';

export default class CampaignItem extends React.Component {
    constructor(props) {
        super(props);
    }

    state = {};

    render() {
        const {rank, campaignData} = this.props;
        return (
            < div
        className = "campaign-item" >
            < div
        className = "campaign-item-left" >
            < div
        className = "campaign-item-rank" > {rank} < /div>
            < div
        className = "campaign-item-name" > {campaignData.c0
    }<
        /div>
        < /div>
        < div
        className = "campaign-item-score" > {campaignData.customer_customer_sum
    }<
        /div>
        < /div>
    )
        ;
    }
};