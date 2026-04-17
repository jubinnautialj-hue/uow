package common
/**
 * Created by zdg on 2019/7/31 下午5:23.
 */
class RedisKeyUtil {

    static def getPopupNextIdKey() {
        return "dmhub::popup::nextId::key" as String
    }

    static def getBatchCountKey() {
        return "popup::send_popup_log::key" as String
    }

    static def getSingleCountKey() {
        return "popup::flow_send_popup_log::key" as String
    }

}
