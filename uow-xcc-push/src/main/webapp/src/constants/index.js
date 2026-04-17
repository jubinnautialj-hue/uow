const MENUS = [
  {
    key: 'templates',
    text: 'CAMPAIGNS',
    icon: ' clicon icon-fasongliebiao'
  }
];

// 消息编辑页面上传图标不超过400kb
const UPLOAD_IMG_MAX_SIZE = 400;
// 车技消息列表消息群组类型
const GROUP_TYPE = 'xcc';
// xcc消息状态
const PUSH_STATUS = {
  PLANNED: 'PLANNED',
  ACTIVE: 'ACTIVE',
  DELETED: 'DELETED',
  EXPIRED: 'EXPIRED'
};

const PUSH_TYPES = [
  {
    name: 'One time',
    value: 'onetime'
  },
  {
    name: 'Regular',
    value: 'regular'
  },
  {
    name: 'Flow',
    value: 'flow'
  }
];
const CAMPAIGN_TYPES = [
  {
    name: 'Service',
    value: 'service'
  },
  {
    name: 'Product',
    value: 'product'
  },
  {
    name: 'Contract',
    value: 'contract'
  }
]

export {
  MENUS,
  GROUP_TYPE,
  UPLOAD_IMG_MAX_SIZE,
  PUSH_STATUS,
  PUSH_TYPES,
  CAMPAIGN_TYPES
};
