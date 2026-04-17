package banner

class Model {

    String bannerKey
    Integer tenantId
    Long channelId
    String cmcChannelId
    String type
    String name
    String status
    String size

    static mapping = {
        table 'extbanner_model'
    }

}
