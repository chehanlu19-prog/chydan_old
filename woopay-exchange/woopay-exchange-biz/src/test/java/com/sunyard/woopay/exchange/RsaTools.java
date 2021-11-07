package com.sunyard.woopay.exchange;

import org.apache.commons.codec.binary.Hex;
import sun.misc.BASE64Decoder;

import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class RsaTools {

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
}
