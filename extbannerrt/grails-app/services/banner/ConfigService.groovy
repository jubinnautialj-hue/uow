package banner

import com.fasterxml.jackson.databind.ObjectMapper

class ConfigService {

    def objectMapper = new ObjectMapper()

    def list(tenantId) {
        List<Config> list = Config.findAllByTenantId(tenantId as Integer)
        return list
    }

    def getCustomPropertyMap(tenantId, channelId, name){
        Map<String, String > confMap = new HashMap<>()
        Config conf = Config.findByTenantIdAndChannelIdAndName(tenantId, channelId, name)
        if(conf&&conf.value) {
            List propertyList = objectMapper.readValue(conf.value as String, List.class)
            propertyList.each { prop ->
                confMap.put(prop.id, prop.label)
            }
        }
        return confMap
    }
}
