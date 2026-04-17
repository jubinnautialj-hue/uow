package common

import org.apache.commons.codec.binary.Base64
import org.springframework.beans.factory.annotation.Value

import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.security.MessageDigest

/*
 *@ClassName AesService
 *@Author  ZDG
 *@Date  2019/8/5 19:03
 * AES/CBC/PKCS5Padding 对称加密
 */

class AesService {

    @Value('${aes.algorithm}')
    String ALGORITHM

    @Value('${aes.key}')
    String key

    @Value('${aes.iv}')
    String iv

    /**
     * 加密
     * @param srcData
     * @param keydef
     * @param iv
     * @return
     */
    def encrypt(String srcData) {
        /** ALGORITHM = "AES/CBC/PKCS5Padding"
         *  key = "ADDSryVpK2nQ1fCS4YExjUHOadA0CLoJ"
         *  iv = "2JUU84TLLJ9d3vbV"
         */
        SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES")
        Cipher cipher
        String encodeBase64String = null
        try {
            cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new IvParameterSpec(iv.getBytes()))
            byte[] encData = cipher.doFinal(srcData.getBytes())
            encodeBase64String = Base64.encodeBase64String(encData)
        } catch (
                Exception e
                ) {
            //e.printStackTrace()
            log.info("failed to encrypt ${srcData} with algorithm ${ALGORITHM}, key ${key}, iv ${iv}", e)
        }
        return encodeBase64String
    }

/**
 * 解密
 * @param encDataStr
 * @param key
 * @param iv
 * @return
 */
    def decrypt(String encDataStr) {
        byte[] encData = Base64.decodeBase64(encDataStr)
        SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES")
        Cipher cipher
        byte[] decbbdt = null
        try {
            cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, new IvParameterSpec(iv.getBytes()))
            decbbdt = cipher.doFinal(encData)
        } catch (Exception e) {
            e.printStackTrace()
        }
        return new String(decbbdt)

    }

    final static def calculateMd5(String s) {
        return (MessageDigest.getInstance("MD5").digest(s.bytes)).encodeHex().toString()
    }
}