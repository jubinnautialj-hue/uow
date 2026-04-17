import $ from 'jquery';

const baseUrl = '/dynamic/dashboard';
const DashboardService = {
        getUser: (data) = > {
        return $.ajax({
            url: `${baseUrl}/user/all`,
            type: 'POST',
            data: JSON.stringify(data),
            contentType: 'application/json;charset=UTF-8'
        })
    },

    getCustomer
:
(data) =
>
{
    return $.ajax({
        url: `${baseUrl}/customer/all`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}
,

getProspect: (data) =
>
{
    return $.ajax({
        url: `${baseUrl}/prospect/all`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}
,

getCampaignTop: (data) =
>
{
    return $.ajax({
        url: `${baseUrl}/campaign/top10`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}
,

getMktCmpList: () =
>
{
    return $.ajax({
        url: `/mktcmp/list`,
        type: 'GET',
        contentType: 'application/json;charset=UTF-8'
    })
}
,

getCampaignMap: (data) =
>
{
    return $.ajax({
        url: `${baseUrl}/campaign/map`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}
,

getCampaignRtcp: (data) =
>
{
    return $.ajax({
        url: `${baseUrl}/campaign/rtcp`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}
,

getCampaignOverview: (data) =
>
{
    return $.ajax({
        url: `${baseUrl}/campaign/overview`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}
,

getCampaignSector: (data) =
>
{
    return $.ajax({
        url: `${baseUrl}/campaign/sector`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}
,

getCampaignFunnel: (data) =
>
{
    return $.ajax({
        url: `${baseUrl}/campaign/funnel`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}
,

// "type": ""  //day week month  year
getCampaignChannel: (data) =
>
{
    return $.ajax({
        url: `${baseUrl}/campaign/channel`,
        type: 'POST',
        data: JSON.stringify(data),
        contentType: 'application/json;charset=UTF-8'
    })
}

}

export default DashboardService;
