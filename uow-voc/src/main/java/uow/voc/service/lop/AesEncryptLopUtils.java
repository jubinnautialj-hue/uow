package uow.voc.service.lop;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Arrays;
import java.util.Base64;

public class AesEncryptLopUtils {
    private static final String AES_ALG = "AES";
    /**
     * 参数分别代表 算法名称/加密模式/数据填充方式
     */
    private static final String AES_CBC_PCK_ALG = "AES/CBC/PKCS7Padding";

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    /**
     * 加密
     * <p>
     * Page 13
     * 领悦数字信息技术有限公司 of 17
     * UOW对接问卷中台JoyIndex_接口文档v1.5.docx 15.03.2022
     *
     * @param content    加密的字符串
     * @param encryptKey key值
     * @return
     * @throws Exception
     */
    public static String encrypt(String content, String encryptKey) throws Exception {
        return encrypt(content.getBytes(StandardCharsets.UTF_8), encryptKey);
    }

    public static String encrypt(byte[] content, String encryptKey) throws Exception {
        Cipher cipher = Cipher.getInstance(AES_CBC_PCK_ALG);
        int ivBlockSize = cipher.getBlockSize();
        byte[] ivBytes = generateIv(ivBlockSize);
        IvParameterSpec iv = new IvParameterSpec(ivBytes);
        SecretKeySpec spec = new SecretKeySpec(init(encryptKey), AES_ALG);
        cipher.init(Cipher.ENCRYPT_MODE, spec, iv);
        byte[] encryptBytes = cipher.doFinal(content);
        byte[] encryptNew = new byte[ivBlockSize + encryptBytes.length];
        System.arraycopy(ivBytes, 0, encryptNew, 0, ivBlockSize);
        System.arraycopy(encryptBytes, 0, encryptNew, ivBlockSize, encryptBytes.length);
        return new String(Base64.getMimeEncoder().encode(encryptNew));
    }

    /**
     * 解密
     *
     * @param cipherText 解密的字符串
     * @param decryptKey 解密的key值
     * @return
     * @throws Exception
     */
    public static String decrypt(String cipherText, String decryptKey) throws Exception {
        return new String(decryptByte(cipherText, decryptKey), StandardCharsets.UTF_8);
    }

    public static byte[] decryptByte(String cipherText, String decryptKey) throws Exception {
        Cipher cipher = Cipher.getInstance(AES_CBC_PCK_ALG);
        int ivBlockSize = cipher.getBlockSize();
        SecretKeySpec spec = new SecretKeySpec(init(decryptKey), AES_ALG);
        byte[] decode = Base64.getMimeDecoder().decode(cipherText);
        byte[] ivByte = new byte[ivBlockSize];
        System.arraycopy(decode, 0, ivByte, 0, ivBlockSize);
        IvParameterSpec iv = new IvParameterSpec(ivByte);
        cipher.init(Cipher.DECRYPT_MODE, spec, iv);
        byte[] cipherByte = new byte[decode.length - ivBlockSize];
        System.arraycopy(decode, ivBlockSize, cipherByte, 0, decode.length - ivBlockSize);
        return cipher.doFinal(cipherByte);
    }

    private static byte[] generateIv(int ivBlockSize) {
        SecureRandom random = new SecureRandom();
        byte[] iv = new byte[ivBlockSize];
        random.nextBytes(iv);

        return iv;
    }

    /**
     * 补密码长度
     *
     * @param key
     * @return
     */
    public static byte[] init(String key) {
        byte[] keyBytes = key.getBytes();
        // 如果密钥不足16位，那么就补足. 这个if 中的内容很重要
        int base = 16;
        if (keyBytes.length % base != 0) {
            int groups = keyBytes.length / base + (keyBytes.length % base != 0 ? 1 : 0);
            byte[] temp = new byte[groups * base];
            Arrays.fill(temp, (byte) 0);
            System.arraycopy(keyBytes, 0, temp, 0, keyBytes.length);
            keyBytes = temp;
        }
        return keyBytes;
    }

    public static void main(String[] args) throws Exception {
        String str = "[{\"cmcCampiagnId\":\"1\",\"surveyId\":\"21\",\"pushTimes\":\"12\",\"gender\":0,\"transferTime\":\"2022-01-03 12:05:00\",\"dealerId\":\"12\",\"businessId\":\"1\",\"modelName\":\"hah\",\"mobilePhone\":\"12212\",\"series\":\"i12\",\"name\":\"test\",\"brand\":\"bmw\",\"carLastVisit\":\"2022-01-03 12:05:00\"}]";

//        String encodeStr = encrypt(str,"1qaz2wsx!@#");

        /*JSONObject jsonObject = new JSONObject();
        jsonObject.putOpt("data",encodeStr);
        System.out.println("加密后的字符:"+jsonObject);

        String decodeStr = decrypt(encodeStr,"1qaz2wsx!@#");

        System.out.println("解密后的字符"+decodeStr);*/
        System.out.println("==========================");
        String ttxt = "MDAwMDAwMDAwMDAwMDAwMBnARRblRkc/bGmI5JJFWouUwG4cULyRxXf3sHDv/Xoj0SdBhKdXz9wj\\r\\nASdpfSDTM3TaO5nsX40kj92TWaGojSnAZz9qwZDD/Xii7rBB/M9u7HxCq7M7AtduUrEqsbfTP3jw\\r\\noVgBNoe45rbuKKB0ccKzoXgCcE6IR/tZeAjZCO7+E3Wh/lk1fvC9FypnVHyo06+NHKJLTw4acKMA\\r\\n1ri8wL83qOSMpH4PgAiLsHPTxxfO/vJaCJH8SJlmAtzu/L8WthbFeE4SL8K45mRjXFYIwfUMLF4W\\r\\nlPETKwwIHSixEKcuUkMUdmXmzgbiy2yEACY8Dxo+NfC9v11GHrNYugq+KbhRQcxKOFiQ9TOxb3sH\\r\\nFvyb";
        System.out.println(decrypt(ttxt, ""));
    }
}
