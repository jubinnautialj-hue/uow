import xss from 'xss';

const JS_EVENTS = [
  'onabort',
  'onblur',
  'onchange',
  'onclick',
  'ondblclick',
  'onerror',
  'onfocus',
  'onkeydown',
  'onkeypress',
  'onkeyup',
  'onload',
  'onmousedown',
  'onmousemove',
  'onmouseout',
  'onmouseover',
  'onmouseup',
  'onreset',
  'onresize',
  'onselect',
  'onsubmit',
  'onunload',
];

export const filterXss = (html) => {
  return xss(html, {
    onIgnoreTagAttr: function (tag, name, value, isWhiteAttr) {
      if (name !== 'onload') {
        return name + '="' + xss.escapeAttrValue(value) + '"';
      }
    },
    onIgnoreTag: function (tag, html, options) {
      if (tag !== 'script') {
        JS_EVENTS.forEach((event) => {
          html = html.replace(eval('/' + event + '/g'), 'onclevent');
        });
        return html;
      }
    },
    whiteList: {
      a: [],
    },
  });
};
