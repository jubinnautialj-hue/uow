package common

import com.convertlab.common.crypto.client.CryptoClient
import grails.converters.JSON
import groovy.util.logging.Slf4j
import org.springframework.beans.factory.annotation.Value

@Slf4j
class DataKeyAdapterService {

    @Value('${dataKeyAdapter.serverUrl}')
    String dataKeyAdapterUrl

    @Value('${aliyun.kms.keyName}')
    String kmsKeyName

    def currentTenant

    CryptoClient cryptoClient

    def init() {
        log.info("dataKeyAdapterUrl: ${dataKeyAdapterUrl}")
        cryptoClient = CryptoClient.getInstance()
        cryptoClient.setUrl(dataKeyAdapterUrl)
    }

    /**
     * 设置密钥
     * @return
     */
    def setKey() {
        def currentTenantId = currentTenant.get()
        cryptoClient.setKey(keyOwnerId: currentTenantId, keyName: kmsKeyName, keyType: 3, keyValue: "keyValue", algorithm: "ecb")
    }

    /**
     * 获取密钥
     * @return
     */
    def getKey() {
        def currentTenantId = currentTenant.get()
        cryptoClient.getKey(keyOwnerId: currentTenantId, keyName: kmsKeyName)
    }

    /**
     * 带版本号加密
     * @param content 待加密内容
     * @return 加密后的内容
     */
    def simpleEncryptWithVer(content) {
        def currentTenantId = currentTenant.get()
        log.info("simpleEncryptWithVer keyOwnerId: ${currentTenantId} , keyName: ${kmsKeyName}");
        def ver = cryptoClient.simpleEncryptWithVer(currentTenantId, kmsKeyName, content)
        return ver
    }

    /**
     * 不带版本号加密
     * @param content 待加密内容
     * @return 加密后的内容
     */
    def simpleEncryptNoVer(content) {
        def currentTenantId = currentTenant.get()
        log.info("simpleEncryptNoVer keyOwnerId: ${currentTenantId} , keyName: ${kmsKeyName}");
        def ver = cryptoClient.simpleEncryptNoVer(currentTenantId, kmsKeyName, content);
        return ver
    }

    /**
     * 不带版本号批量加密
     * @param contents 待加密内容列表
     * @return 加密后的内容map，map中key为加密前明文，value为加密后密文
     */
    def batchEncryptNoVer(contents) {
        def currentTenantId = currentTenant.get()
        log.info("batchEncryptNoVer keyOwnerId: ${currentTenantId} , keyName: ${kmsKeyName}, contents:${contents as JSON}");
        def ver = cryptoClient.batchEncryptNoVer(currentTenantId, kmsKeyName, contents)
        return ver
    }

    /**
     * 带版本号批量加密
     * @param contents 待加密内容列表
     * @return 加密后的内容map，map中key为加密前明文，value为加密后密文
     */
    def batchEncryptWithVer(contents) {
        def currentTenantId = currentTenant.get()
        log.info("batchEncryptWithVer keyOwnerId: ${currentTenantId} , keyName: ${kmsKeyName}, contents:${contents as JSON}");
        def ver = cryptoClient.batchEncryptWithVer(currentTenantId, kmsKeyName, contents)
        return ver
    }

    /**
     * 单个解密
     * @param content 待解密内容
     * @return 解密后的内容
     */
    def simpleDecrypt(content) {
        def currentTenantId = currentTenant.get()
        log.info("simpleDecrypt keyOwnerId: ${currentTenantId} , keyName: ${kmsKeyName}");
        def ver = cryptoClient.simpleDecrypt(currentTenantId, kmsKeyName, content)
        return ver
    }

    /**
     * 批量解密
     * @param contents 待加密内容列表
     * @return 加密后的内容map，map中key为加密前明文，value为加密后密文
     */
    def batchDecrypt(contents) {
        def currentTenantId = currentTenant.get()
        def ver = cryptoClient.batchDecrypt(currentTenantId, kmsKeyName, contents)
        return ver
    }
}
