const MENUS = [{
  key: 'models',
  text: '资源位列表',
  icon: 'cl:fenxileixing'
}];

const TOUCH_TYPES = [{
  name: 'normal',
  value: 0
},
{
  name: 'marketing personalized',
  value: 1
}]

const CHANNEL_TYPES = [{
  name: 'banner',
  value: 1
}, {
  name: '开屏',
  value: 2
}]


const UPLOAD_IMG_MAX_SIZE = 3; // 新建/编辑banner上传图片最大为3M

const ONLINE_TYPES = [{
  name: '全部',
  value: '0'
},
{
  name: '尚未开始',
  value: '1'
},
{
  name: '目前在线',
  value: '2'
},
{
  name: '已经离线',
  value: '3'
}]

const GROUPTYPES = [{
  name: '全部',
  value: 'total'
}, {
  name: '所有人可见',
  value: 'all'
},
{
  name: '所有客户可见',
  value: 'all-customer'
},
{
  name: '群组可见',
  value: 'in'
},
{
  name: '群组不可见',
  value: 'not-in'
}]

export {
  MENUS,
  TOUCH_TYPES,
  UPLOAD_IMG_MAX_SIZE,
  CHANNEL_TYPES,
  ONLINE_TYPES,
  GROUPTYPES
};