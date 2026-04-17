package common
/**
 * Created by zdg on 2019/7/31 下午5:23.
 */
class RedisKeyUtil {

    static def getBannerNextIdKey() {
        return "dmhub::banner::nextId::key" as String
    }

    static def getBatchCountKey() {
        return "banner::send_banner_log::key" as String
    }

    static def getSingleCountKey() {
        return "banner::flow_send_banner_log::key" as String
    }

}
