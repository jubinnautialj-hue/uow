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

const EXPIRE_TIME_TYPE = [{ name: '小时', value: 'h' }, { name: '天', value: 'd' }, { name: '周', value: 'w' }];

const USER_ATTR = [
  // 'businessId',
  // 'surveyId',
  'lastName',
  'title',
  'dealerName',
  'dealerCode',
  'cdmId',
  'copId',
  'telephone',
  'pushTimes',
  'groupId',
  'segment'
];

const BRAND_TYPES = [
  'BMW',
  'MINI'
]

export {
  USER_ATTR,
  BRAND_TYPES,
  DIALOG_TYPE,
  EXPIRE_TIME_TYPE
};
