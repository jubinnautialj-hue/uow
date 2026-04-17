package banner

import com.convertlab.errors.CommonErrors
import common.CheckUtils
import grails.converters.JSON

class StartupServiceController {

    def bannerService
    def userService

    def index() {
        def requiredParams = ["banner"]
        def lackParams = CheckUtils.checkRequiredParams(requiredParams, params)
        if (lackParams) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params ${lackParams}.") as JSON)
        }

        def userAgent = request.getHeader("x-user-agent")
        if (!userAgent) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing header x-user-agent.") as JSON)
        }

        log.info("get banner params: ${params}, x-user-agent: ${userAgent}")

        /*
        params["user_id"] = request.getHeader("user_id")
        if(!params["user_id"]){
            params["user_id"] = request.getHeader("user-id")
        }
        params["access_token"] = request.getHeader("access_token")
        if(!params["access_token"]){
            params["access_token"] = request.getHeader("access-token")
        }
         */

        def gcid = request.getHeader("GCID")
        if (gcid) {
            params["user_id"] = gcid
            params["user_type"] = "c_gcid"
        } else {
            def apiToken = request.getHeader("apiToken")
            if(apiToken) {
                def userInfo = userService.getUserInfo(apiToken)
                if (!userInfo.error) {
                    params["user_id"] = userInfo.data.gcid
                    params["user_type"] = "c_gcid"
                }
                log.info("Get userinfo as ${userInfo as JSON}")
            }
        }

        def resp = bannerService.startup(params)
        log.info("Get startup results as ${resp as JSON}")

        if(resp.error){
            render resp as JSON
        }

        def resUser = parseUserAgent(userAgent)
        def interval = resp.interval

        if (resUser) {
            if (resUser.appversion && resp?.result) {
                resp = filterVersion(resUser.appversion, resp.result)
            }

            if (resUser.brand && resp?.result) {
                resp = filterBrand(resUser.brand, resp.result)
            }

            if (resUser.phoneOS && resp?.result) {
                resp = filterPhoneOS(resUser.phoneOS, resp.result)
            }

            resp = resp << [interval:interval]
        }

        log.info("starup service finally returns:${resp}")

    render resp as JSON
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
            def operator = banner.extra?.AppVersionRequired
            def compareVersion = banner.extra?.AppVersion
            //banner.extra.remove("AppVersion")
            //banner.extra.remove("AppVersionRequired")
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
                    case ">":
                        if (compareAppVersion(appVersion, compareVersion) > 0)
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

    /**
     * filter brand
     * @param appVersion
     * @param data
     * @return
     */
    def filterBrand(brand, data) {
        def filterResult = []
        data.each { banner ->
            def bannerBrand = banner.extra?.brand
            if(bannerBrand){
                brand = brand.toLowerCase()
                bannerBrand = (bannerBrand as String).toLowerCase()
                if(bannerBrand.contains(brand)){
                    filterResult << banner
                }
            }
            else {
                filterResult << banner
            }
        }
        log.info("filterResult ${filterResult as JSON}")

        return [totalCount: filterResult.size(), result: filterResult]
    }

    /**
     * filter phone type
     * @param appVersion
     * @param data
     * @return
     */
    def filterPhoneOS(phoneOS, data) {
        def filterResult = []
        data.each { banner ->
            def bannerPhoneOS = banner.extra?.phoneOS
            if(bannerPhoneOS){
                phoneOS = phoneOS.toLowerCase()
                bannerPhoneOS = (bannerPhoneOS as String).toLowerCase()
                if(bannerPhoneOS.contains(phoneOS)){
                    banner.extra.remove("phoneOS")
                    filterResult << banner
                }
            }
            else {
                filterResult << banner
            }
        }
        log.info("filterResult ${filterResult as JSON}")

        return [totalCount: filterResult.size(), result: filterResult]
    }

    def compareAppVersion(String version1, String version2) {
        def v1 = version1.tokenize('.()')
        def v2 = version2.tokenize('.()')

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

    def parseUserAgent(userAgent){
        def parts = userAgent.split(';')
        def os
        if(parts.size() == 4){
            os = parts[0].tokenize("()")
            return [phoneOS:os[0], brand:parts[1], appversion:parts[2], region:parts[3]]
        }
        if(parts.size() == 3){
            os = parts[0].tokenize("()")
            return [phoneOS:os[0], brand:parts[1], appversion:parts[2]]
        }

        return false
    }

}
