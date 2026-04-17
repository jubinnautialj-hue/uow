package popup

class ExtpopupResourceDraft {

    Integer id
    Integer tenantId
    //弹窗配置：
    Boolean userOriented        //false true 是否需要对特定owner（USID列表）显示
    String popupName            //弹窗名称
    String popupExplain         //弹窗说明
    Date startTime		   //弹窗有效期起始时间
    Date endTime		   //弹窗有效结束时间
    String subscribers         //[1]:Guest：访客,[2]:Owner：所有客户,[1,2]:Guest & Owner
    String lists                //显示人群 例如：客户群组ID：["967283396919240704"]
    //弹窗内容：
    Integer fileType            //图片配置：上传类型：图片：1，目前前端可不传，因为暂时只支持图片上传
    String fileUrl              //图片配置：上传图片路径
    String imageScale           //图片配置：图片比例不传图片时默认值是：0，1:1时传1，4:3时传0.75，16:9时传0.52
    //文字配置：
    String bannerFileTitle      //图片配置：标题
    String content              //内容配置：内容
    //按钮配置：
    String actionLayout         //垂直和水平分布 vertical || horizontal，如果这个字段没有值，则默认是单个按钮，如果有值，值为vertical时，为垂直分布即上下排布，值为horizontal时，为水平分布即左右排布
    String actions              ////按钮配置："actions": [{"title": "SKIP","action": "https://www.baidu.com","type": "applink"},{"title": "close","action": "","type": "close"}],, title值为按钮上显示的值，action为跳转的链接，当时关闭按钮时，title有值，action为null,type表示连接类型
    //其他配置：
    String platform             //平台
    String brand                //品牌
    String language             //语言 en||zh
    String applicationVersion   //下拉框选择应用版本
    String versionScrope        //版本范围>=等
    String status		      //弹窗的状态
    String bannerKey            //弹窗ID
    Integer prirotiy            //排序值 该值 可用于 同小类型内的消息优先级 值越小优先程度越高 1 优先级最高 128 优先级最低
    Integer serviceSmallOrderIndex//最小排序：1-128，一般是1
    Integer serviceBigOrderIndex//类型优先级排序8: appoperationreminder; 64:forceupgrade; 64:versionupgradereminder; 64:campaign
    Integer creatorId = 0       //创建人id
    String creatorName = "我"   //创建人
    String layout               //弹窗类型，本期只支持警示类，默认传 "alertDialog"
    String popupPollType        //1：弹窗仅仅会弹一次
    Integer popupTime           //必填项 弹出时间 默认 3
    String serviceId            //EE的接口中需要serviceID字段：为弹窗的活动小类，放在弹窗的信息上用于分析
    String customProperty	   //附加信息
    String extra
    String publishType          //上线时间（on:一直在线,off:一直离线）
    String popupType            //代表我当前填写的弹窗内容选择的是图片/文字或者是图片和文字,['word'] ['image'] ['word', 'image']
    Integer serviceTypeId       //宝马接口servicetype返回的ID
    Integer tempId               //宝马接口messagetemplate返回的ID
    Integer messageId           //宝马接口message返回的消息ID
    String attr1                //备用字段--//当前填写的弹窗内容选择的是图片/文字或者是图片和文字
    String attr2                //备用字段
    Integer serviceType         //当有值时并且为1时，测试每次打开都会弹出弹窗
    Date dateCreated
    Date lastUpdated

    //新增弹窗字段-----
    //CampaignID（非必填）
    String clCp
    //Channel ID
    String mzCm
    //素材ID（非必填）
    String clSource2
    //新增弹窗字段-----


    static constraints = {

    }
}
