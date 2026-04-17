package common;

import sun.misc.BASE64Decoder;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.util.Base64;


/**
 * cdp  kafka 对接DES加密 解密算法
 *
 * @author lifq
 * @date 2015-3-17 上午10:12:11
 */
public class EncryptUtil {

    private final static String AES = "AES";
    private final static String ENCODE = "utf-8";
    private final static String defaultKey = "1234567812345678";

    public static void main(String[] args) throws Exception {
        String  a = encrypt("aaa","lingyue1lingyue1");
        System.out.println(a);
        String b = decrypt(a, "lingyue1lingyue1");
        System.out.println(b);
    }

    /**
     * Description 根据键值进行加密
     *
     * @param plainText
     * @param key
     *            加密键byte数组
     * @return
     * @throws Exception
     */
    public static String encrypt(String plainText, String key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        IvParameterSpec ivParameterSpec = new IvParameterSpec(defaultKey.getBytes());
        byte raw[] = key.getBytes();
        SecretKeySpec skeySpec = new SecretKeySpec(raw, AES);
        cipher.init(1, skeySpec, ivParameterSpec);
        byte encrypted[] = cipher.doFinal(plainText.getBytes(ENCODE));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * Description 根据键值进行解密
     *
     * @param encryptedIvTextBytes
     * @param key
     *            加密键byte数组
     * @return
     * @throws IOException
     * @throws Exception
     */
    public static String decrypt(String encryptedIvTextBytes, String key) {
        try {
            byte raw[] = key.getBytes(ENCODE);
            SecretKeySpec secretKeySpec = new SecretKeySpec(raw, AES);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            IvParameterSpec iv = new IvParameterSpec(defaultKey.getBytes());
            cipher.init(2, secretKeySpec, iv);
            byte encrypted1[] = (new BASE64Decoder()).decodeBuffer(encryptedIvTextBytes);
            byte original[] = cipher.doFinal(encrypted1);
            String originalString = new String(original, ENCODE);
            return originalString;
        } catch (Exception ex) {
            return null;
        }
    }
}