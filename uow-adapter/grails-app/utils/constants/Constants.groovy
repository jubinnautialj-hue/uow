package constants

import java.time.Duration

class Constants {
	public static final def CLTOKEN = "clAccessToken"
	public static final def CLTOKENV2 = "clAccessTokenv2"
	public static final def CDMTOKEN = "cdmToken"
	public static final def IDENTITY_CDMID = "c_cdmid"

	public static final def IDENTITY_UNIONID = "wechat-unionid"

	public static final def IDENTITY_OPENID2 = "c_openid2"
	public static final def IDENTITY_OPENID3 = "c_openid3"
	public static final def IDENTITY_MOBILE = "mobile"

	public static final def IDENTITY_OPENID = "wechat"
	public static final def IDENTITY_COPID = "c_copid"
	public static final def IDENTITY_GCID = "c_gcid"

	public static final def CUSTOMER_DONE = "1"
	public static final def CUSTOMER_SOURCE = "CDP"

	static final String CONSUMER_ENABLE_AUTO_COMMIT = "true";				//是否自动提交（消费者）
	static final String CONSUMER_AUTO_COMMIT_INTERVAL_MS = "1000";
	static final String CONSUMER_SESSION_TIMEOUT_MS = "30000";				//连接超时时间
	static final Duration CONSUMER_POLL_TIME_OUT = Duration.ofMillis(3000);	//拉去数据超时时间


	static final String CDP_KAFKA_END_MARK = "END TRANSFER";
	static final String CDP_DECRYPT_KEY = "lingyue1";

	static final String CUSTOMER_LENGTH_FORMAT_KEY = "43";
	static final String WEL_LENGTH_FORMAT_KEY = "8";
	static final String SEO_LENGTH_FORMAT_KEY = "14";
	static final String WEP_LENGTH_FORMAT_KEY = "13";
	static final String BSI_LENGTH_FORMAT_KEY = "13";
	static final String TES_LENGTH_FORMAT_KEY = "12";
	static final String ANN_LENGTH_FORMAT_KEY = "10";
	static final String REGISTRATION_LENGTH_FORMAT_KEY = "7";
	static final String CAPP_LENGTH_FORMAT_KEY = "9";
	static final String TELE_SERVICE_LENGTH_FORMAT_KEY = "27"
	static final String CUSTOMER_COMMUNICATION_LENGTH_FORMAT_KEY = "10"

}