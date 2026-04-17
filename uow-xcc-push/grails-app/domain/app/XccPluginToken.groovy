package app

class XccPluginToken {
    Integer tenantId
    Date lastUpdated
    Date dateCreated
    String refreshToken

    static mapping = {
        table 'xcc_plugin_token'
    }
}
