package dashboard;

/**
 * 可触达用户 + 可触达车主 + 可触达潜客
 */
public enum BusinessType {
    //user
    overall, wechat, mybmw, sms_mms,
    customer_all, customer_wechat, customer_mybmw, customer_sms,
    pros_all, pros_wechat, pros_mybmw, pros_sms,
    //campaign
    top10, top10_all, map, map_cust, map_pros, rt_cp_sent, rt_cp_delivered, rt_cp_response,
    cp_data_overview_total, cp_data_overview_conversions,
    cp_data_channel_wechat, cp_data_channel_sms, cp_data_channel_mms, cp_data_channel_push,
    funnel_total, funnel_success, funnel_interaction,
    sector_aftersales, sector_crm, sector_mybmw,
    rt_cp_totalCampaign, rt_cp_ongoingCampaign
}