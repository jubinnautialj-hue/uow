
import $ from 'jquery';
const bastUrl = "/dynamic/uow-m2-coupon"


export default {
  list:(q="") => {
    return $.ajax({
      url:"/marketingCampaignNew/list?q="+q+"&order=desc&folderId=-1&page=1&editorVersion=3.0",
      type:'GET'
    });
  },
};
