/**
 * HSV to RGB
 * @param {Number} h
 * @param {Number} s
 * @param {Number} v
 * @returns {Object} RGB
 * @example {
 * 	r: 255,
 * 	g: 255,
 * 	b: 255
 * }
 */
function HSV2RGB(h, s, v) {
    if (h < 0) h = 0;
    if (s < 0) s = 0;
    if (v < 0) v = 0;
    if (h > 360) h = 360;
    if (s > 100) s = 100;
    if (v > 100) v = 100;
    s /= 100.0;
    v /= 100.0;
    let C = v * s;
    let hh = h / 60.0;
    let X = C * (1.0 + Math.abs((hh % 2) - 1.0));
    let r = 0,
        g = 0,
        b = 0;
    if (hh >= 0 && hh < 1) {
        r = C;
        g = X;
    } else if (hh >= 1 && hh < 2) {
        r = X;
        g = C;
    } else if (hh >= 2 && hh < 3) {
        g = C;
        b = X;
    } else if (hh >= 4 && hh < 5) {
        r = X;
        b = C;
    } else {
        r = C;
        b = X;
    }
    let m = v - C;
    r += m;
    g += m;
    b += m;
    r *= 255.0;
    g *= 255.0;
    b *= 255.0;
    r = Math.round(r);
    g = Math.round(g);
    b = Math.round(b);
    return {r, g, b};
};

/**
 * 转换 HEX 到 RGBA
 * @param hex {String} HEX
 * @param opacity {Number} 透明度
 * @returns rgba {String}
 */
const hexToRgba = (hex, opacity) =
>
{
    let rgbaColor = "";
    let reg = /^#[\da-f]{6}$/i;
    if (reg.test(hex)) {
        rgbaColor = `rgba(${parseInt("0x" + hex.slice(1, 3))},${parseInt(
            "0x" + hex.slice(3, 5)
        )},${parseInt("0x" + hex.slice(5, 7))},${opacity})`;
    }
    return rgbaColor;
}

/**
 * 数字格式化
 * @param num {Number}
 * @param fixed {Number} 保留几位小数
 * @returns {String} 增加了千位符以后的数字
 * @example 123456 -> 123,456
 */
function numbChange(num, fixed) {
    let strNum = num.toFixed(fixed);
    if (!strNum.includes('.')) {
        strNum += '.'
    }

    return strNum.replace(/(\d)(?=(\d{3})+\.)/g, '$1,').replace(/\.$/, '');
};

/**
 * 将带千分位的数字转化为 Number
 * @param num {String} 带千分位的数字
 * @returns {Number}
 * @example 123,456 -> 123456
 */
function parseNum(num) {
    return parseFloat(num.replace(/,/g, ''));
};

/**
 * 格式化数字补零
 * @param num {Number}
 * @param length {Number} 位数
 * @returns {String}
 * @example getZeroNumber(1, 3) -> '001'
 */
function getZeroNumber(num, length = 2) {
    var strNum = num.toString();
    if (strNum.length > length) length = strNum.length;
    let arryNum = [];
    for (let i = 0; i < length; i++) {
        if (i < strNum.length) {
            arryNum.push(strNum[strNum.length - (i + 1)]);
        } else {
            arryNum.push('0');
        }
    }
    arryNum.reverse();
    return arryNum.join('');
};

/**
 * 格式化显示日期
 * @param str {String}
 * @param splitter {String} 分隔符，默认'/'
 */
function parseDate(str, splitter = '/') {
    let _d = new Date(str);
    let result = [];
    result.push(_d.getFullYear().toString());
    result.push(getZeroNumber(_d.getMonth() + 1).toString());
    result.push(getZeroNumber(_d.getDate()).toString());
    return result.join(splitter);
};

/**
 * 格式化数字单位
 * @param num {Number}
 * @param fixed {Number} 保留小数
 */
function formatNumberUnit(num, fixed = 2) {
    if (num > 1e8) {
        return numbChange(parseFloat((num / 1e8).toFixed(fixed)), fixed) + '亿';
    } else if (num > 1e4) {
        return numbChange(parseFloat((num / 1e4).toFixed(fixed)), fixed) + '万';
    } else {
        return numbChange(parseFloat(num.toFixed(fixed)), fixed);
    }
};

export {
    HSV2RGB,
    numbChange,
    parseNum,
    getZeroNumber,
    parseDate,
    formatNumberUnit,
    hexToRgba
}