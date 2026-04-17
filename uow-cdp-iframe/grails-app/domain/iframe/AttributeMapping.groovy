package iframe

class AttributeMapping {
    Integer tenantId
    String cdpAttrName
    String uowAttrName
    Integer type
    Date dateCreated
    Date lastUpdated
    static constraints = {
    }
    static mapping = {
        table 'cdp_attribute_mapping'
    }
}
