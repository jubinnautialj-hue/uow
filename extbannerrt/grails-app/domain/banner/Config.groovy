package banner

class Config {

    Integer tenantId
    Long channelId
    String name
    String value

    static constraints = {
        table 'extbanner_config'
    }
}
