package common

import common.LogUtils
import constants.FileUsage
import grails.converters.JSON
import groovy.util.logging.Slf4j
import org.apache.http.HttpStatus
import org.apache.http.client.methods.HttpPost
import org.apache.http.entity.ContentType
import org.apache.http.entity.mime.MultipartEntityBuilder
import org.apache.http.entity.mime.content.StringBody
import org.apache.http.impl.client.HttpClients
import org.apache.http.util.EntityUtils
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Value

import java.nio.charset.StandardCharsets

/**
 * Created by jianghong on 2017/1/6.
 */
@Slf4j
class FileService {

    @Value('${internalService.serverUrl}')
    def internalUrl
    def currentTenant

    public static String newline = System.getProperty("line.separator")
    private final static byte[] byteOrderMark = [(byte)0xEF, (byte)0xBB, (byte)0xBF]


    def upload(
            def fileName,
            def inputStream,
            def fileContentType,
            def size,
            def usage = FileUsage.IMPORT,
            tenantId
    ){
        def client = HttpClients.createDefault()
        def result
        try{
            log.info("=== begin to upload file to oss, size:$size===")
            def httpPost = new HttpPost("${internalUrl}/file/upload")
            def builder = MultipartEntityBuilder.create()
            builder.setCharset(StandardCharsets.UTF_8)
            builder.addBinaryBody("file",
                    inputStream, ContentType.MULTIPART_FORM_DATA,fileName)
            def contentType= ContentType.create(
                    ContentType.TEXT_PLAIN.getMimeType(), StandardCharsets.UTF_8)
            builder.addPart("name", new StringBody(fileName,contentType))
            builder.addPart("contentType", new StringBody(fileContentType,contentType))
            builder.addPart("size", new StringBody(String.valueOf(size),contentType))
            builder.addPart("usage", new StringBody(String.valueOf(usage),contentType))

            def entity = builder.build()
            httpPost.setEntity(entity)
            httpPost.setHeader(LogUtils.X_TENANT_ID, tenantId.toString())
            httpPost.setHeader(LogUtils.X_REQUEST_ID, MDC.get(LogUtils.X_REQUEST_ID))

//            log.info("X_TENANT_ID is :${tenantId.toString()},X_REQUEST_ID is ${MDC.get(LogConstants.X_REQUEST_ID)}")

            def response = client.execute(httpPost)
            if(response.getStatusLine().getStatusCode()==HttpStatus.SC_OK){
                result = EntityUtils.toString(response.getEntity())
                result = JSON.parse(result)
            }
            log.info("Upload result $result")

            if (result){
                return result
            }else{
                return null
            }

        } catch (IOException e) {
            log.error(e.message,e)
        } catch (Exception e) {
            log.error(e.message,e)
        } finally {
            try {
                client.close()
            } catch (IOException e) {
                log.error(e.message,e)
            }
        }
        return result
    }
}
