package com.sunyard.woopay.api.util;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5Utils {
	protected static char hexDigits[] = { '0', '1', '2', '3', '4', '5', '6',
			'7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f' };
	protected static MessageDigest messagedigest = null;
	static {
		try {
			messagedigest = MessageDigest.getInstance("MD5");
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		}
	}

	public static String md5Hex(String data) {
		try {
			StringBuffer sb = new StringBuffer();
			messagedigest.update(data.getBytes());
			byte b[] = messagedigest.digest();
			int i;
			for (int offset = 0; offset < b.length; offset++) {
				i = b[offset];
				if (i < 0)
					i += 256;
				if (i < 16)
					sb.append("0");
				sb.append(Integer.toHexString(i));
			}
			return sb.toString();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public static String MD5(String data) {
		try {
			byte[] btInput = data.getBytes();
			messagedigest.update(btInput);
			byte[] md = messagedigest.digest();
			int j = md.length;
			char str[] = new char[j * 2];
			int k = 0;
			for (int i = 0; i < j; i++) {
				byte byte0 = md[i];
				str[k++] = hexDigits[byte0 >>> 4 & 0xf];
				str[k++] = hexDigits[byte0 & 0xf];
			}
			return new String(str);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 对象HashCode
	 *
	 * @param object
	 * @return
	 * @throws
	 */
	public static String getHashCode(Object object) throws IOException {
		if (object == null)
			return "";

		String ss = null;
		ObjectOutputStream s = null;
		ByteArrayOutputStream bo = new ByteArrayOutputStream();
		try {
			s = new ObjectOutputStream(bo);
			s.writeObject(object);
			s.flush();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (s != null) {
				s.close();
				s = null;
			}
		}
		ss = md5Hex(bo.toString());
		return ss;
	}

	private static String bufferToHex(byte bytes[]) {
		return bufferToHex(bytes, 0, bytes.length);
	}

	private static String bufferToHex(byte bytes[], int m, int n) {
		StringBuffer stringbuffer = new StringBuffer(2 * n);
		int k = m + n;
		for (int l = m; l < k; l++) {
			appendHexPair(bytes[l], stringbuffer);
		}
		return stringbuffer.toString();
	}

	private static void appendHexPair(byte bt, StringBuffer stringbuffer) {
		char c0 = hexDigits[(bt & 0xf0) >> 4];
		char c1 = hexDigits[bt & 0xf];
		stringbuffer.append(c0);
		stringbuffer.append(c1);
	}

	public static void main(String[] args) {
		String msg = "bizContent={\"outOrderId\":\"000000000000\",\"bizChannel\":\"00\",\"bizScenes\":\"01\",\"devcInfo\":null,\"returnUrl\":\"www.baidu.com\",\"quitUrl\":\"www.baidu.com\",\"notifyUrl\":\"www.baidu.com\",\"overTime\":\"3\",\"customerId\":null,\"orderInfo\":{\"subject\":\"test\",\"merchantId\":\"00000\",\"inAcctNo\":null,\"sumAmt\":\"100.09\",\"disableStg\":\"0\"},\"goodInfoList\":[{\"mrchntName\":null,\"goodName\":\"test\",\"goodImage\":null,\"goodDesc\":null,\"GoodPrice\":null},{\"mrchntName\":null,\"goodName\":\"test1\",\"goodImage\":null,\"goodDesc\":null,\"GoodPrice\":null},{\"mrchntName\":null,\"goodName\":\"test2\",\"goodImage\":null,\"goodDesc\":null,\"GoodPrice\":null}],\"MerchantRemark\":{\"custHstCspInfo\":null,\"isExistHisTrans\":\"0\",\"lastCspTime\":null,\"lastCspMode\":null,\"annCspCnt\":0},\"ScenesInfo\":{\"storeId\":\"9999\",\"storeName\":\"小鱼小鱼\"}}&key=cdd96f8a413c1b95de56f81d4af351a5&reqDate=20211215&reqTime=200330&signType=MD5&sourceId=9999&sourceType=M&transCode=2001&version=1.0";
		System.out.println(MD5(msg));
	}
}
