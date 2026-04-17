package banner

import grails.converters.JSON
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value

class ApprovalServiceController {

    @Value('${bannerPluginId}')
    def pluginId

    def currentTenant

    def dmhubInternalService

    def getSettingsByContentType() {
        def res = dmhubInternalService.getApprovalSettingsByContentType(currentTenant.get(), pluginId)
        render res as JSON
    }

    def initiateApprovalProcess() {
        def userId = params.x_user_id
        def userName = params.x_user_name
        def res = dmhubInternalService.initiateApprovalProcess(request, currentTenant.get(), userId, userName)
        renderResponse(res)
    }

    private def renderResponse(res) {
        if (res.getBody()) {
            response.setStatus(res.statusCode.value)

            if (res.statusCode.value == 200 || res.statusCode.value == 201) {
                def json = new JsonSlurper().parseText(res.getBody())
                render json as JSON
            } else {
                render res.getBody()
            }
        } else {
            render ""
        }
    }

}
