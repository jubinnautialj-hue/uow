package constants

class Constants {
	static final def CLTOKEN = "clAccessToken"
	static final def CLTOKENV2 = "clAccessTokenV2"

	static final def MESSAGE_STATUS_SENDING = "sending"
	static final def MESSAGE_STATUS_FAILED = "failed"
	static final def MESSAGE_STATUS_SUCCESS = "success"

	static final def SMSTYPE_VERIFYCODE = "verifyCode"
	static final def SMSTYPE_NOTIFICATION = "notification"
	static final def SMSTYPE_MARKETING = "marketing"

	static def smsStatusMapping = [:]
	static {
		smsStatusMapping.put("0", "发送短信成功")
		smsStatusMapping.put("1", "提交参数不能为空")
		smsStatusMapping.put("2", "账号无效或未开户")
		smsStatusMapping.put("3", "账号密码错误")
		smsStatusMapping.put("4", "预约发送时间无效")
		smsStatusMapping.put("5", "IP不合法")
		smsStatusMapping.put("6", "号码中含有无效号码或不在规定的号段")
		smsStatusMapping.put("7", "内容中含有非法关键字")
		smsStatusMapping.put("8", "内容长度超过上限，最大402字符")
		smsStatusMapping.put("9", "接受号码过多，最大1000")
		smsStatusMapping.put("10", "黑名单用户")
		smsStatusMapping.put("11", "提交速度太快")
		smsStatusMapping.put("12", "您尚未订购[普通短信业务]，暂不能发送该类信息")
		smsStatusMapping.put("13", "您的[普通短信业务]剩余数量发送不足，暂不能发送该类信息")
		smsStatusMapping.put("14", "流水号格式不正确")
		smsStatusMapping.put("15", "流水号重复")
		smsStatusMapping.put("16", "超出发送上限（操作员帐户当日发送上限）")
		smsStatusMapping.put("17", "余额不足")
		smsStatusMapping.put("18", "扣费不成功")
		smsStatusMapping.put("20", "系统错误")
		smsStatusMapping.put("21", "密码错误超过5次，账号锁定，请联系客服解锁")
		smsStatusMapping.put("24", "账户状态不正常")
		smsStatusMapping.put("25", "账户权限不足")
		smsStatusMapping.put("26", "需要人工审核")
		smsStatusMapping.put("28", "发送内容与模板不符")
		smsStatusMapping.put("29", "扩展号太长或不是数字")
		smsStatusMapping.put("33", "同一号码相同内容发送次数太多")
	}

}