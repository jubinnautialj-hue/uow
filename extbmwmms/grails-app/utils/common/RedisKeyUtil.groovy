package common
/**
 * Created by zdg on 2019/7/31 下午5:23.
 */
class RedisKeyUtil {

    static def getMmsNextIdKey() {
        return "dmhub::mms::nextId::key" as String
    }

    static def getBatchCountKey() {
        return "sms::send_sms_log::key" as String
    }

    static def getSingleCountKey() {
        return "sms::flow_send_sms_log::key" as String
    }

}
