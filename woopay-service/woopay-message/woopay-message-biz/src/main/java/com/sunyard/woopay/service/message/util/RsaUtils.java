package com.sunyard.woopay.service.message.util;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.bouncycastle.asn1.ASN1Sequence;
import org.bouncycastle.asn1.pkcs.RSAPrivateKeyStructure;
import org.bouncycastle.util.io.pem.PemObject;
import org.bouncycastle.util.io.pem.PemWriter;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.crypto.Cipher;
import java.io.StringWriter;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPrivateKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * @Description RSA密钥生成及加解密验签等工具
 * @Author zhangxin
 * @Date 2018/8/20 10:15
 * @Version 1.0
 */
@Slf4j
public class RsaUtils {

    /**
     * 指定加密算法为RSA
     */
    private static final String ALGORITHM = "RSA";

    /**
     * SHA加密算法
     */
    private static final String SHA_256_ALGORITHM = "SHA-256";

    /**
     * 签名算法
     */
    public static final String SIGN_ALGORITHM = "SHA1WithRSA";

    /**
     * 密钥长度，用来初始化
     */
    private static final int KEY_SIZE = 2048;

    /**
     * 公钥key
     */
    private static final String PUBLIC_KEY = "RSAPublicKey";

    /**
     * 私钥key
     */
    private static final String PRIVATE_KEY = "RSAPrivateKey";


    /**
     * 通过密钥对获得公钥
     *
     * @param keyMap 通过generateKeyPair方法得到的密钥对
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/20 13:47
     */
    public static String getPublicKey(Map<String, Object> keyMap) throws Exception {
        //获得map中的公钥对象 转为key对象
        Key key = (Key) keyMap.get(PUBLIC_KEY);
        //编码返回字符串
        String publicKeyStr = encryptBASE64(key.getEncoded());
        return publicKeyStr.replaceAll(System.lineSeparator(), "");
    }

    /**
     * 通过密钥对获得私钥
     *
     * @param keyMap 通过generateKeyPair方法得到的密钥对
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/20 13:47
     */
    public static String getPrivateKey(Map<String, Object> keyMap) throws Exception {
        //获得map中的私钥对象 转为key对象
        Key key = (Key) keyMap.get(PRIVATE_KEY);
        PemObject pemObject = new PemObject("RSA PRIVATE KEY", key.getEncoded());
        StringWriter stringWriter = new StringWriter();
        PemWriter pemWriter = new PemWriter(stringWriter);
        pemWriter.writeObject(pemObject);
        pemWriter.close();
        String pemString = stringWriter.toString();
        String result = "";
        int addSize = 0;
        if (System.getProperties().getProperty("os.name").toLowerCase().contains("win")) {
            addSize = 2;
        }
        result = pemString.substring(pemString.indexOf(System.lineSeparator()) + addSize, pemString.lastIndexOf(System.lineSeparator()));
        result = result.substring(0, result.lastIndexOf(System.lineSeparator()));
        // 编码返回字符串
        return result.replaceAll(System.lineSeparator(), "");
    }

    /**
     * 生成密钥对
     *
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author zhangxin
     * @date 2018/8/20 13:46
     */
    public static Map<String, Object> generateKeyPair() throws Exception {
        // RSA算法要求有一个可信任的随机数源
        SecureRandom secureRandom = new SecureRandom();
        // 为RSA算法创建一个KeyPairGenerator对象
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM);
        // 利用上面的随机数据源初始化这个KeyPairGenerator对象
        keyPairGenerator.initialize(KEY_SIZE, secureRandom);
        // 生成密匙对
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        // 得到公钥
        Key publicKey = keyPair.getPublic();
        // 得到私钥
        Key privateKey = keyPair.getPrivate();
        //公私钥对象存入map中
        Map<String, Object> keyMap = new HashMap<String, Object>(2);
        keyMap.put(PUBLIC_KEY, publicKey);
        keyMap.put(PRIVATE_KEY, privateKey);
        return keyMap;
    }


    /**
     * 编码返回字符串
     *
     * @param key 密钥字节数组
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/20 13:46
     */
    public static String encryptBASE64(byte[] key) throws Exception {
        return (new BASE64Encoder()).encodeBuffer(key);
    }

    /**
     * 解码返回byte
     *
     * @param key 密钥字符串
     * @return byte[]
     * @author zhangxin
     * @date 2018/8/20 13:46
     */
    public static byte[] decryptBASE64(String key) throws Exception {
        return (new BASE64Decoder()).decodeBuffer(key);
    }

    /**
     * 通过公钥byte[]将公钥还原，适用于RSA算法
     *
     * @param keyBytes 公钥字节数组
     * @return java.security.PublicKey
     * @author zhangxin
     * @date 2018/8/20 13:59
     */
    public static RSAPublicKey getPublicKey(byte[] keyBytes) throws Exception {
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
        return (RSAPublicKey) keyFactory.generatePublic(keySpec);
    }

    /**
     * 通过公钥字符串将公钥还原，适用于RSA算法
     *
     * @param key 公钥字符串
     * @return java.security.PublicKey
     * @author zhangxin
     * @date 2018/8/20 14:35
     */
    public static RSAPublicKey getPublicKey(String key) throws Exception {
        byte[] keyBytes = decryptBASE64(key);
        return getPublicKey(keyBytes);
    }

    /**
     * 通过私钥byte[]将公钥还原，适用于RSA算法
     *
     * @param keyBytes 私钥字节数组
     * @return java.security.PrivateKey
     * @author zhangxin
     * @date 2018/8/20 13:59
     */
    public static RSAPrivateKey getPrivateKey(byte[] keyBytes) throws Exception {
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
        return (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
    }

    public static RSAPrivateKey getPrivateKeyByPkcs1(byte[] keyBytes) throws Exception {
        RSAPrivateKeyStructure asn1PrivKey = new RSAPrivateKeyStructure((ASN1Sequence) ASN1Sequence.fromByteArray(keyBytes));
        RSAPrivateKeySpec rsaPrivKeySpec = new RSAPrivateKeySpec(asn1PrivKey.getModulus(), asn1PrivKey.getPrivateExponent());
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
        PrivateKey priKey = keyFactory.generatePrivate(rsaPrivKeySpec);
        return (RSAPrivateKey) priKey;
    }

    /**
     * 通过私钥字符串将公钥还原，适用于RSA算法
     *
     * @param key 私钥字符串
     * @return java.security.PrivateKey
     * @author zhangxin
     * @date 2018/8/20 14:36
     */
    public static RSAPrivateKey getPrivateKey(String key) throws Exception {
        byte[] keyBytes = decryptBASE64(key);
        return getPrivateKey(keyBytes);
    }


    /**
     * 公钥加密
     *
     * @param data      加密数据
     * @param publicKey 公钥实例
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/20 14:17
     */
    public static String encryptByPublicKey(String data, RSAPublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        // 模长
        int key_len = publicKey.getModulus().bitLength() / 8;
        // 加密数据长度 <= 模长-11
        String[] dataArr = splitString(data, key_len - 11);
        String mi = "";
        // 如果明文长度大于模长-11则要分组加密
        for (String s : dataArr) {
            mi += bcd2Str(cipher.doFinal(s.getBytes()));
        }
        return mi;
    }

    /**
     * 私钥解密
     *
     * @param data       加密后的数据
     * @param privateKey 私钥
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/20 14:25
     */
    public static String decryptByPrivateKey(String data, RSAPrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        // 模长
        int key_len = privateKey.getModulus().bitLength() / 8;
        byte[] bytes = data.getBytes();
        byte[] bcd = ascToBcd(bytes, bytes.length);
        // 如果密文长度大于模长则要分组解密
        String ming = "";
        byte[][] arrays = splitArray(bcd, key_len);
        for (byte[] arr : arrays) {
            ming += new String(cipher.doFinal(arr));
        }
        return ming;
    }

    private static byte[][] splitArray(byte[] data, int len) {
        int x = data.length / len;
        int y = data.length % len;
        int z = 0;
        if (y != 0) {
            z = 1;
        }
        byte[][] arrays = new byte[x + z][];
        byte[] arr;
        for (int i = 0; i < x + z; i++) {
            arr = new byte[len];
            if (i == x + z - 1 && y != 0) {
                System.arraycopy(data, i * len, arr, 0, y);
            } else {
                System.arraycopy(data, i * len, arr, 0, len);
            }
            arrays[i] = arr;
        }
        return arrays;
    }

    private static byte[] ascToBcd(byte[] ascii, int asc_len) {
        byte[] bcd = new byte[asc_len / 2];
        int j = 0;
        for (int i = 0; i < (asc_len + 1) / 2; i++) {
            bcd[i] = ascToBcd(ascii[j++]);
            bcd[i] = (byte) (((j >= asc_len) ? 0x00 : ascToBcd(ascii[j++])) + (bcd[i] << 4));
        }
        return bcd;
    }

    private static byte ascToBcd(byte asc) {
        if ((asc >= '0') && (asc <= '9')) {
            return (byte) (asc - '0');
        } else if ((asc >= 'A') && (asc <= 'F')) {
            return (byte) (asc - 'A' + 10);
        } else if ((asc >= 'a') && (asc <= 'f')) {
            return (byte) (asc - 'a' + 10);
        } else {
            return (byte) (asc - 48);
        }
    }


    /**
     * BCD转字符串
     *
     * @param bytes
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/20 14:05
     */
    public static String bcd2Str(byte[] bytes) {
        char[] temp = new char[bytes.length * 2];
        char val;
        for (int i = 0; i < bytes.length; i++) {
            val = (char) (((bytes[i] & 0xf0) >> 4) & 0x0f);
            temp[i * 2] = (char) (val > 9 ? val + 'A' - 10 : val + '0');

            val = (char) (bytes[i] & 0x0f);
            temp[i * 2 + 1] = (char) (val > 9 ? val + 'A' - 10 : val + '0');
        }
        return new String(temp);
    }


    /**
     * 拆分字符串
     *
     * @param string 加密数据
     * @param len    加密数据长度
     * @return java.lang.String[]
     * @author zhangxin
     * @date 2018/8/20 14:02
     */
    public static String[] splitString(String string, int len) {
        int x = string.length() / len;
        int y = string.length() % len;
        int z = 0;
        if (y != 0) {
            z = 1;
        }
        String[] strings = new String[x + z];
        String str = "";
        for (int i = 0; i < x + z; i++) {
            if (i == x + z - 1 && y != 0) {
                str = string.substring(i * len, i * len + y);
            } else {
                str = string.substring(i * len, i * len + len);
            }
            strings[i] = str;
        }
        return strings;
    }

    /**
     * 生成签名
     *
     * @param content
     * @param privateKeyStr
     * @return
     */
    public static String sign(String content, String privateKeyStr) {
        String str = null;
        try {
            RSAPrivateKey privateKey = getPrivateKey(privateKeyStr);
            // sha256
            MessageDigest md = MessageDigest.getInstance(SHA_256_ALGORITHM);
            byte[] sha256Digest = md.digest(content.getBytes());
            // sha1
            Signature signature = Signature.getInstance(SIGN_ALGORITHM);
            signature.initSign(privateKey);
            signature.update(sha256Digest);
            // sign to 16进制字符串
            str = Hex.encodeHexString(signature.sign());
        } catch (Exception e) {
            throw new RuntimeException("sign error:", e);
        }
        return str;
    }

    /**
     * 公钥验证签名
     *
     * @param content      签名字符串
     * @param sign         签名
     * @param publicKeyStr 公钥
     * @return boolean
     * @author zhangxin
     * @date 2018/8/20 17:22
     */
    public static boolean verify(String content, String sign, String publicKeyStr) {
        try {
            RSAPublicKey publicKey = getPublicKey(publicKeyStr);
            // 对数据进行SHA-256签名
            MessageDigest md = MessageDigest.getInstance(SHA_256_ALGORITHM);
            byte[] sha256Digest = md.digest(content.getBytes());
            // 对数据进行SHA1签名
            Signature signature = Signature.getInstance(SIGN_ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(sha256Digest);
            return signature.verify(Hex.decodeHex(sign.toCharArray()));
        } catch (Exception e) {
            throw new RuntimeException("verify sign error:", e);
        }
    }

    /**
     * 生成签名
     *
     * @param signArr
     * @param privateKeyStr
     * @return
     */
    public static String sign(Map<String, String> signArr, String privateKeyStr) {
        return sign(rankParams(signArr), privateKeyStr);
    }

    /**
     * 公钥验证签名
     *
     * @param signArr      签名字符串
     * @param sign         签名
     * @param publicKeyStr 公钥
     * @return boolean
     * @author zhangxin
     * @date 2018/8/20 17:22
     */
    public static boolean verify(Map<String, String> signArr, String sign, String publicKeyStr) {
        return verify(RsaUtils.rankParams(signArr), sign, publicKeyStr);
    }

    /**
     * 参数按key排序后拼接成字符串
     *
     * @param params
     * @return
     */
    public static String rankParams(Map<String, String> params) {
        TreeMap map = new TreeMap(params);
        return JSONUtil.toJsonStr(map);
    }

//    public static void main(String[] args) throws Exception {
//        String publicKey = null;
//        String privateKey = null;
//        try {
//            Map<String, Object> keyPair = RsaUtils.generateKeyPair();
//            publicKey = RsaUtils.getPublicKey(keyPair);
//            privateKey = RsaUtils.getPrivateKey(keyPair);
//            System.out.println("publicKey:" + publicKey);
//            System.out.println("privateKey:" + privateKey);
//        } catch (Exception e) {
//            log.error("异常原因:{}", e);
//        }
//        new RsaUtils().test(publicKey, privateKey);
//    }

    /**
     * RSA使用Demo
     *
     * @param
     * @return void
     * @author zhangxin
     * @date 2018/8/21 9:09
     */
    private void test(String publicKeyStr, String privateKeyStr) throws Exception {
//        String publicKeyStr = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAuSqCqpBHwzILjbE9gOREj9bKXoE0+1dzLjKC0xn4yxgs+3S/DJgG2l/JmKr7T0NpsfIt7WysoKrbJrSZwotJe/mlw5KklOARl+gbTMmkYB44YUKXzmg6ahj6WIa9EGURVsx1h/k8NwtxZ1VAzHvdGevod7JaDolxJ4CLDI+xbDfycTKMgVZN95vPpVTCdN1B3PQKqSU1DoNCpx2EQYdZNsHoQ2OD9K2dGl1u7t+uPa11M01LpTnqUPyba8DrfzHzFpnYwef7h3JXcJx+vrHmTo0h5FE9UvrDzqsJswbZBcThjSZWTuWYMXyfkTfGd+n9Av/CEhAKG74C6WMI95uxOQIDAQAB";
//        String privateKeyStr = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQCbxH+a1lcTwyBywsAz9LSgrxLW/Y+lWu5d6T0bO550OmLCFOXRiNnZXBSQr7c3iGuyu/G0Fk1+jKxvd58ZXPxwmVRh2kucFz5CZ096cmvvHIHu/o1/JP/jIiCsel3DZX+/bG1zX8M4jsUibBefSkipftLWVSb2bBDONpZScFooPO6XP4shc/xX7kOQDM6I+5jwqAFt7jzGPBGGwjU67IKfyvhdNErgeUzeKDejcP/FeoGC3Li4wbSpZETKJ03kobOHWEow6hSebvp0sAjEUtVVIZHTalaZfoq0M8dppocZz3zOeWA1ZfI9kqTqIQg9xsMt3mHrkCasFhP7ToTc6+/7AgMBAAECggEAH36sml8KPjmu3uVXvWmV+ANOGOAt4i4vkhdtvorgb/m6LCnTiflUquk+Uz7kGbtgo0PzDAmSY6sH1oXmSleNxyqJcDuWHBprATwoSsbF4hPuhac8bt/JSWCGILmhKbflC4xd2P0c2NutKleWsyNu665z7NhMx3h0MW3CGSsUX5wZjw26SumhQpNBn+0d4h2Ub00WCjW6x38iLKuzzin4CqHosOjxphW/0QHpTjXRCv92ufL9HiDALnfsHxYW1RxtdDg/+uKCs6m7ojIwTJ3LsTDjqWK4hSR/Ehz5KYAGFXl6F0DDM1bQxFIrflFURyFWjcG0DARIfffZhWiosGSP4QKBgQDMkVS6N8Nwbi9sozvSVtmKrYYQdbUo1zqjAEz4T5jkT14IzPhTEXwAtnoi67424/ZH/qlF1NBgpTYZCOXkzDGimwH4GfdvMc0LCmeusEljrlFlPn22vA5czWZ9fFBtyajMGNtstfgwk4i/fmFhTzZn6Ok5lprouzlg9Pjp0BurEQKBgQDC7jnsAWVaPTvGCVYtEbTQU63dRwzWPiOdKnFJokjkaYqkgu4ojPLKKP+8z/r52+KCF024xBtmTrZSaaNwLoi05JOY/SWoOOgKCd0K/SRFwih3V5QCOOBI+bbzSkwUiBbHkcNiGUmM0sPUI9h8NUK350/if34g8BA71sk/w++ySwKBgB0R1el0fShf8AtPEvQr9VP4nqF+KJU6KJH7O/TZUs+225UCk5MyW926EJcfyvL/6AKJFMLgoA/rykk6c3jU74S85EW+YuQBPrL/8oXndTZeEiECBVlPVfcoFRVl8gP38S23po7HORKmFHup2Oq8F+4iMepGFZNW76twhGKteRERAoGAOJKC5OeSzpmu206iX/ofi8Z9UxbnttXZ6CcFMeWTWhb3Ub9d9w7Q97LmZZnGsPULy82PlOv1N7/oUgqukEQxEK6111TAtQ2u6hrqt+G3wTcUH26fWfW/we4XFoydf+fvFIRNPA8ytVgF1W+ByKp8bnsHSCjQJicFzxgK2CK5UfkCgYBojuX+SK6Mv2EbZFryaY8VN4Jk8Mc8QuYae+jNi+entjumv0sArJB1iZTgf0rHWyGCv/ueL1Ry3piOpSrb2UHz4nq/SvAwfNnoyEyCMRFgPC8lHTuhAJyxMikCyDwkFX1oi47Wp/i3AsQb12oYAFH71toM2PJHwnfncFH5tAVCYA==";
        RSAPublicKey publicKey = getPublicKey(publicKeyStr);
        RSAPrivateKey privateKey = getPrivateKey(privateKeyStr);
        String data = "123414中";
        // 公钥加密
        String encryptData = encryptByPublicKey(data, publicKey);
        System.out.println(encryptData);
        String decryptData = decryptByPrivateKey(encryptData, privateKey);
        System.out.println(decryptData);
        String sign = sign(data, privateKeyStr);
        boolean result = verify(data, sign, publicKeyStr);
        System.out.println(result);
    }
}
