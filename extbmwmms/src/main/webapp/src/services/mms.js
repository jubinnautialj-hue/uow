import $ from 'jquery';

const bastUrl = "/dynamic/uow-mms/mms"
const MmsService = {
  templateList:(q="",page=1,groupId=-1,row=10,status="") => {
    return $.ajax({
      url:`${bastUrl}/template/list?groupId=${groupId}&row=${row}&page=${page}&q=${q}&status=${status}`,
      type:'GET'
    });
  },
  getTemplate:(id) => {
    return $.ajax({
      url:`${bastUrl}/template/${id}`,
      type: 'GET'
    });
  },
  createTemplate:(data,channelType) => {
    data.channelType = channelType
    return $.ajax({
      url:`${bastUrl}/template/save`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  updateTemplate:(data,channelType) => {
    data.channelType = channelType
    return $.ajax({
      url:`${bastUrl}/template/update/${data.id}`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  deleteTemplate:(id) => {
    return $.ajax({
      url:`${bastUrl}/template/delete/${id}`,
      type: 'PUT',
      contentType: 'application/json;charset=UTF-8'
    });
  },
  createMassSend:(data) => {
    return $.ajax({
      url:`${bastUrl}/massSend/save`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  getMassSend:(templateIds) => {
    return $.ajax({
      url:`${bastUrl}/template/massSend?templateIds=${templateIds}`,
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
  massSendList:(page) => {
    return $.ajax({
      url:`${bastUrl}/massSend/list?page=${page}&rows=10&status=success`,
      type: 'GET',
    });
  },
  changeGroup:(data) => {
    return $.ajax({
      url:`${bastUrl}/template/changeGroup`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  setQuota:(data) => {
    return $.ajax({
      url:`${bastUrl}/quota/setting`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  getQuota:(data) => {
    return $.ajax({
      url:`${bastUrl}/quota/read`,
      type: 'GET'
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
  },
  getSignatureList:(type="marketing") => {
    return $.ajax({
      url:`${bastUrl}/account/list?type=${type}`,
      type: 'GET'
    })
  },
  // 测试用,低于配额时发送短信
  sendQuota:(data) => {
    return $.ajax({
      url:`${bastUrl}/quota/send`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  //测试用 设置配额
  setJekins:(data) => {
    return $.ajax({
      url:`${bastUrl}/setRedis`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
  //测试用 统计每个月发送的数量，到达的数量
  getMonthData:() => {
    return $.ajax({
      url:`${bastUrl}/monthData?type=delivered`,
      type: 'GET'
    });
  },
  //测试用 获取上传的batch或者month的uploadId
  testUploadId:() => {
    return $.ajax({
      url:`${bastUrl}/file/upload?type=month`,
      type: 'GET'
    });
  },
  //测试用,拉取发送的报告
  getReport:() => {
    return $.ajax({
      url:`${bastUrl}/report`,
      type: 'GET'
    });
  },
  //自动流发送测试
  sendFlow:(data) => {
    return $.ajax({
      url:`/dynamic/uow-mms/mmsFlow/send`,
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8'
    });
  },
}

export default MmsService;
