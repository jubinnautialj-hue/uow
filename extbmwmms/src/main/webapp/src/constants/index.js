
const MENUS = [
  {
    key: 'templates',
    text: '彩信列表',
    icon: ' clicon icon-fasongliebiao'
  }
];

var subject = "申请充值短信配额";
var body = "你好，我是XXXXX公司的DM Hub用户，我的登陆用户名是：xxxxxxxx，在使用的时候发现短信配额不足，现申请充值短信100000条，谢谢。";
const mailHref = `mailto:success@convertlab.com?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;

export {
  MENUS,
  mailHref
};
