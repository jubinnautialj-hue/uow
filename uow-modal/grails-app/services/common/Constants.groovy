package common

import java.time.Duration

/**
 * Created by cc on 2020/5/27.
 */
class Constants {

    static final def CLTOKENV2 = "clAccessTokenv2"
    static final String CDP_DECRYPT_KEY = "lingyue1lingyue1";

    static final resp = [code: 'SUCCESS']

    static final ERR_REST_API = [code: [errcode: 400010, errmsg: 'rest api error!']]

    static final String CONSUMER_ENABLE_AUTO_COMMIT = "true";                //是否自动提交（消费者）
    static final String CONSUMER_AUTO_COMMIT_INTERVAL_MS = "1000";
    static final String CONSUMER_SESSION_TIMEOUT_MS = "30000";                //连接超时时间
    static final Duration CONSUMER_POLL_TIME_OUT = Duration.ofMillis(3000);    //拉去数据超时时间

}
