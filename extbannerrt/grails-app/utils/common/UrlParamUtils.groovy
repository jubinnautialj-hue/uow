package common;

import org.apache.commons.lang3.StringUtils;

class UrlParamUtils {
    static replaceUrlParam(url, paramName, paramValue) {
        if (StringUtils.isNotBlank(url) && StringUtils.isNotBlank(paramValue)) {
            int index = url.indexOf(paramName + "=");
            if (index != -1) {
                StringBuilder sb = new StringBuilder();
                sb.append(url.substring(0, index)).append(paramName).append("=").append(paramValue);
                int idx = url.indexOf("&", index);
                if (idx != -1) {
                    sb.append(url.substring(idx));
                }
                url = sb.toString();
            }
        }
        return url;
    }
}