package banner

import com.fasterxml.jackson.databind.ObjectMapper
import grails.converters.JSON

class ExtbannerConfigController {
    def extbannerConfigService
    def currentTenant
    def objectMapper = new ObjectMapper()

    /**
     * 新建附件信息
     * @return
     */
    def saveCustomProperty() {
        def data = [:]
        data.tenantId = currentTenant.get()
        data.channelId = params.channelId
        data.name = "customProperty"
        data.value = request.JSON
        def userId = request.getHeader("x_user_id")
        def userName = request.getHeader("x_user_name")
        if(!userId){
            userId = 0 //consider as system
        }
        if(!userName){
            userName = "我" //consider as system
        }
        data.creatorId = userId  as Integer
        data.creatorName = URLDecoder.decode(userName, "UTF-8")
        def res = extbannerConfigService.save(data)
        def value = []
        if(res){
            value = res.value? objectMapper.readValue(res.value as String, List.class) : []
        }
        render value as JSON
    }

    /**
     * 查询单个附件信息
     * @return
     */
    def getCustomProperty(){
        def tenantId = currentTenant.get()
        def channelId = params.channelId
        def name = "customProperty"
        def result = extbannerConfigService.getConfigByName(tenantId, channelId, name)
        def value = []
        if(result){
            value = result.value? objectMapper.readValue(result.value as String, List.class) : []
        }
        render value as JSON
    }

    /**
     * 新建附件信息
     * @return
     */
    def save() {
        def data = request.JSON
        data.tenantId = currentTenant.get()
        def userId = request.getHeader("x_user_id")
        def userName = request.getHeader("x_user_name")
        if(!userId){
            userId = 0 //consider as system
        }
        if(!userName){
            userName = "我" //consider as system
        }
        data.creatorId = userId  as Integer
        data.creatorName = URLDecoder.decode(userName, "UTF-8")
        def res = extbannerConfigService.save(data)
        render res as JSON
    }

    /**
     * 查询单个附件信息
     * @return
     */
    def getConfig(){
        def tenantId = currentTenant.get()
        def channelId = params.channelId
        def name = params.name
        def result = extbannerConfigService.getConfigByName(tenantId, channelId, name)
        render result as JSON
    }

    /**
     * 删除附件信息
     * @return
     */
    def delete(){
        def id = params.id
        def res = extbannerConfigService.delete(id)
        render res as JSON
    }

    /**
     * 查询附件信息列表
     * @return
     */
    def list(){
        def tenantId = currentTenant.get()
        def list =  extbannerConfigService.list(tenantId)
        def res = [code: 'success', rows: list]
        render res as JSON
    }
}
