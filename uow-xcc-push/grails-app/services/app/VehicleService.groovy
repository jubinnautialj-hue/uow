package app

import com.convertlab.rest.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

/**
 * Created by look on 2021/01/17.
 */
class VehicleService {

    @Value('${kafkaServer.massSendBatch.topic}')
    String topic
    @Value('${dataExtractor.serverUrl}')
    String serverUrl

    /**
     *
     * @param template
     * @return totalVins
     */
    def totals(CampaignTemplate template) {
        log.info("vins totals ${template.vinsListName} taskId: ${template.taskId}")
        def totals
        if (template.taskId) {
            def res = HttpClient.getForObject(serverUrl + "/dataExtractTasks/${template.taskId}?x_tenant_id=${template.tenantId}")
            totals = res.totalRecords
            log.info("vins totals ${template.vinsListName} taskId: ${template.taskId}, resp: ${res}")
        }
        return totals
    }

    /**
     *
     * @param template
     * @return taskId
     */
    def createExtractTask(CampaignTemplate template,String fr) {
        def payload = [
                tenantId   : template.tenantId,
                pageSize   : 2000,
                dataTopic  : topic,
                taskType   : "mass_batch_plugin_send",
                trackStatus: true,
                transData:["templateId":template.id],
                taskDef    : [segment: [type: "goods", listId: template.vinsListId],
                              fields : [goods   : ["productId", "id", "uuid", "category", "brand", "c_carage", "dateCreate"],
                                        customer: ["id"]
                              ],
                              constrains:[:]
                ]
        ]

        log.info("createExtractTask ${template.vinsListName} payload: ${payload as JSON},  from:${fr}")
        def res = HttpClient.post(serverUrl + "/dataExtractTasks", payload)
        log.info("createExtractTask ${template.vinsListName} resp: ${res}")
        String taskId=res ? res.taskId : null;
        return taskId;
    }


}
