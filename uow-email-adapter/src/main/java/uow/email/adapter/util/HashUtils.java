package uow.email.adapter.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @Author jitao
 * @create 2021/12/23 17:03
 */
public final class HashUtils {

    private HashUtils() {
    }

    public static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if (hex.length() < 2) {
                sb.append(0);
            }
            sb.append(hex);
        }

        return sb.toString().toLowerCase();
    }

    public static String md5(String src) {
        return digest("MD5", src);
    }

    public static String digest(String algorithm, String src) {
        if (StringUtils.isNullOrEmpty(src)) {
            return "";
        }

        final MessageDigest md;
        try {
            md = MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            return "";
        }

        md.update(src.getBytes(StandardCharsets.UTF_8));

        return bytesToHex(md.digest());
    }
}
