import $ from 'jquery';

const baseUrl = "/dynamic/extbanner/banner"
const BannerService = {
  getChannel: id => {
    return $.ajax({
      url: `${baseUrl}/channel/${id}`,
      type: 'GET'
    });
  },
  channelList: () => {
    return $.ajax({
      url: `${baseUrl}/channel/list`,
      type: 'GET'
    });
  },
  checkChannelId: channelId => {
    return $.ajax({
      url: `${baseUrl}/channel/checkingChannelId?channelId=${channelId}`,
      type: 'POST'
    });
  },
  createChannel: data => {
    return $.ajax({
      url: `${baseUrl}/channel/save`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: "application/json"
    });
  },
  updateChannel: data => {
    return $.ajax({
      url: `${baseUrl}/channel/update?id=${data.id}`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: "application/json"
    });
  },
  modelList: data => {
    return $.ajax({
      url: `${baseUrl}/model/list`,
      type: 'GET',
      data: data
    });
  },
  resourceList: data => {
    return $.ajax({
      url: `${baseUrl}/resource/list`,
      type: 'GET',
      data: data
    });
  },
  getModel: (id, data) => {
    return $.ajax({
      url: `${baseUrl}/model/${id}`,
      type: 'GET',
      data: data
    });
  },
  deleteModel: id => {
    return $.ajax({
      url: `${baseUrl}/model/delete?id=${id}`,
      type: 'POST'
    });
  },
  createModel: data => {
    return $.ajax({
      url: `${baseUrl}/model/save`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: "application/json"
    });
  },
  updateModel: data => {
    return $.ajax({
      url: `${baseUrl}/model/update?id=${data.id}`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: "application/json"
    });
  },
  updateResource: data => {
    return $.ajax({
      url: `${baseUrl}/resource/update?id=${data.id}`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: "application/json"
    });
  },
  createResource: data => {
    return $.ajax({
      url: `${baseUrl}/resource/save`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: "application/json"
    });
  },
  deleteResource: id => {
    return $.ajax({
      url: `${baseUrl}/resource/delete?id=${id}`,
      type: 'POST'
    });
  },
  changeGroup:(data) => {
    return $.ajax({
      url:`${baseUrl}/model/changeGroup`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  getUploadPath: () => {
    return $.ajax({
      url: `${baseUrl}/uploadPath`,
      type: 'GET'
    });
  },
  getCustomProperty: channelId => {
    return $.ajax({
      url: `${baseUrl}/customProperty?channelId=${channelId}`,
      type: 'GET'
    });
  },
  setCustomProperty: (channelId, data) => {
    return $.ajax({
      url: `${baseUrl}/customProperty?channelId=${channelId}`,
      type: 'PUT',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  checkCustomPropertyUsage: ids => {
    return $.ajax({
      url: `${baseUrl}/checkCustomPropertyUsage?ids=${ids.join(',')}`,
      type: 'GET'
    });
  }
}

export default BannerService;
