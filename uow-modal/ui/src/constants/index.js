const MENUS = [{
  key: 'models',
  text: '资源位列表',
  icon: 'cl:fenxileixing'
}];

const MODAL_STATUS = {
  D: 'D', // 未发布
  P: 'P', // 已发布
  O: 'O' // 撤回已下线
}

const UPLOAD_IMG_MAX_SIZE = 3; // 新建/编辑弹窗上传图片最大为3M

const ONLINE_TYPES = [{
  name: '全部',
  value: '0'
}, {
  name: '草稿',
  value: '1'
},
{
  name: '尚未开始',
  value: '2'
},
{
  name: '目前在线',
  value: '3'
},
{
  name: '已下线',
  value: '4'
}]

const GROUPTYPES = [{
  name: '全部',
  value: 'all'
}, {
  name: '所有访客',
  value: 'all-customer'
},
{
  name: '所有注册用户',
  value: 'all-register'
},
{
  name: '群组可见',
  value: 'in'
}];

const DIALOG_TYPE = {
  SET_DIALOG: 'SET_DIALOG',
  TRACKING: 'TrackingDialog',
  CUSTOMER_PROPS: 'InsertVariableDialog',
  SENDING: 'SendingDialog',
  DEFAULT_DIALOG: 'DEFAULT_DIALOG',
  EQUITY: 'EquityDialog',
  CONSUME_DIALOG: 'ConsumeDialog',
  DOWNLOAD_DIALOG: 'DownloadDialog',
  EXPORT_DIALOG: 'ExportDialog',
  SEND_TABLE_DIALOG: 'SendTableDialog',
  SCHEDULE_TABLE_DIALOG: 'ScheduleTableDialog',
  APPROVAL_TABLE_DIALOG: 'ApprovalTableDialog',
  SHARE_DIALOG: 'ShareDialog',
  RULE_TEXT_DIALOG: 'RuleTextDialog',
};

export {
  MENUS,
  MODAL_STATUS,
  UPLOAD_IMG_MAX_SIZE,
  ONLINE_TYPES,
  GROUPTYPES,
  DIALOG_TYPE
};
