package banner

import com.convertlab.errors.CommonErrors
import common.CheckUtils
import grails.converters.JSON

class BannerServiceController {

    def bannerService

    def index() {
        def requiredParams = ["banner"]
        def lackParams = CheckUtils.checkRequiredParams(requiredParams, params)
        if (lackParams) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params ${lackParams}.") as JSON)
        }

        log.info("get banner params: ${params}")

        params["user_id"] = request.getHeader("user_id")
        if(!params["user_id"]){
            params["user_id"] = request.getHeader("user-id")
        }
        params["access_token"] = request.getHeader("access_token")
        if(!params["access_token"]){
            params["access_token"] = request.getHeader("access-token")
        }

        def resp = bannerService.get(params)

        if (params.appversion && resp?.result) {
            resp = filterVersion(params.appversion, resp.result)
        }

        if (params.touch_type && resp?.result) {
            resp = filterTouchType(params.touch_type, resp.result)
        }

        render resp as JSON
    }

    /**
     * filter touchType
     * @param touchType
     * @param data
     * @return
     */
    def filterTouchType(touchType, data) {
        log.info("before filter touchType Result ${touchType} ${data as JSON}")

        def filterResult = []
        data.each { banner ->
            def operator = banner.touchType
            if (touchType == "0" || touchType == null) {
                filterResult << banner
            }
            if (touchType == "1") {
                if (operator == 0) {
                    filterResult << banner
                }
            }
        }
        log.info("filterTouchTypeResult ${filterResult as JSON}")

        return [totalCount: filterResult.size(), result: filterResult]
    }

    /**
     * filter app version
     * @param appVersion
     * @param data
     * @return
     */
    def filterVersion(appVersion, data) {
        def filterResult = []
        data.each { banner ->
            def operator = banner.customProperty?.AppVersionRequired
            def compareVersion = banner.customProperty?.AppVersion
            banner.customProperty.remove("AppVersion")
            banner.customProperty.remove("AppVersionRequired")
            if (operator) {
                switch (operator) {
                    case ">=":
                        if (compareAppVersion(appVersion, compareVersion) >= 0)
                            filterResult << banner
                        break;
                    case "=":
                        if (compareAppVersion(appVersion, compareVersion) == 0)
                            filterResult << banner
                        break
                    case "<":
                        if (compareAppVersion(appVersion, compareVersion) < 0)
                            filterResult << banner
                        break;
                    default:
                        filterResult << banner
                }
            } else {
                filterResult << banner
            }
        }
        log.info("filterResult ${filterResult as JSON}")

        return [totalCount: filterResult.size(), result: filterResult]
    }

    def compareAppVersion(String version1, String version2) {
        def v1 = version1.tokenize('.')
        def v2 = version2.tokenize('.')

        def commonIndices = Math.min(v1.size(), v2.size())

        def idx = 0, diff = 0
        while (idx < commonIndices
                && (diff = v1[idx].length() - v2[idx].length()) == 0
                && (diff = v1[idx].compareTo(v2[idx])) == 0) {
            ++idx;
        }

        diff = (diff != 0) ? diff : v1.size() - v2.size()

        return diff
    }
}
