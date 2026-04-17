import $ from 'jquery';

// const bastUrl = "/dynamic/uow-mms/mms"
const bastUrl = "/dynamic/xcc";
const MmsService = {
  // 模板消息列表
  templateList:(keyWord="",page=1,groupId=-1,rows=10, sendType="", status="") => {
    let data = {
      groupId: groupId,
      rows: rows,
      page: page,
      keyWord: keyWord,
      sendType: sendType,
      status: status
    };
    return $.ajax({
      url:`${bastUrl}/campaign/templates`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  // 获取模板消息详情
  getTemplate:(id) => {
    return $.ajax({
      url:`${bastUrl}/campaign/template/${id}`,
      type: 'GET'
    });
  },
  // 创建模板消息
  createTemplate:(data,channelType) => {
    // data.channelType = channelType
    return $.ajax({
      url:`${bastUrl}/campaign/template`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  updateTemplate:(data,id) => {
    // data.id = channelType
    return $.ajax({
      url:`${bastUrl}/campaign/template/${id}`,
      type: 'PUT',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  // 删除模板
  deleteTemplate:(id) => {
    return $.ajax({
      url:`${bastUrl}/campaign/template/${id}`,
      type: 'DELETE',
      contentType: 'application/json;charset=UTF-8'
    });
  },
  // 获取channelId
  getChannels: () => {
    return $.ajax({
      url:`${bastUrl}/channels`,
      type: 'GET'
    });
  },
  // 模板列表提交模板
  submitTemplate:(data, id) => {
    return $.ajax({
      url:`${bastUrl}/campaign/template/submit/${id}`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  // 模板列表撤回模板
  withDrawTemplate:(id) => {
    return $.ajax({
      url:`${bastUrl}/campaign/template/withdraw/${id}`,
      type: 'POST',
      data: JSON.stringify(id),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  // 获取模板消息列表项群发记录
  massSendList:(page=1, rows=10) => {
    return $.ajax({
      url:`${bastUrl}/campaign/statistics?page=${page}&rows=${rows}`,
      type: 'GET',
    });
  },
  // 群发商品群组
  getGoodList:(rows=9999, page=1) => {
    return $.ajax({
      url:`/goods/list?rows=${rows}&page=${page}`,
      type: 'GET',
    });
  },
  sendSingle:(type,data) => {
    return $.ajax({
      url:`${bastUrl}/template/singleSend?type=${type}`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  cancelScheduled:(id) => {
    return $.ajax({
      url:`${bastUrl}/massSend/cancel/${id}`,
      type: 'PUT',
      contentType: 'application/json;charset=UTF-8'
    });
  },
  remainMount:() => {
    return $.ajax({
      url:`${bastUrl}/recharge/mount`,
      type: 'GET',
    });
  },
  rechargeList:() => {
    return $.ajax({
      url:`${bastUrl}/recharge/list`,
      type: 'GET',
    });
  },
  monthSendList:() => {
    return $.ajax({
      url:`${bastUrl}/massSend/monthList`,
      type: 'GET',
    });
  },
  changeGroup:(data) => {
    return $.ajax({
      url:`${bastUrl}/campaign/template/changeGroup`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  getChannle:() => {
    return $.ajax({
      url:`${bastUrl}/channel/getChannelByTenant`,
      type: 'GET'
    });
  },
  createTask:(data) => {
    return $.ajax({
      url:`${bastUrl}/report/task`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  getTask:(id) => {
    return $.ajax({
      url:`${bastUrl}/report/task?id=${id}`,
      type: 'GET',
    });
  },
  taskList:(page=1,row=10,status="") => {
    return $.ajax({
      url:`${bastUrl}/report/task/list?page=${page}&&row=${row}&&status=${status}`,
      type: 'GET',
    });
  }
}

export default MmsService;
