package messageTest;

import com.sunyard.woopay.service.message.util.MD5Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author wd
 * @program: woopay
 * @description: 提供接口签名算法
 * @date 2022-01-17 11:12:07
 * @Version 1.0
 */
public class ChaiDanSignUtils {
	public static  <T> Map<String, Object> createParams(String appKey, String data, String timestamp) {
		Map<String, Object> params = new TreeMap<>();
		params.put("appKey", appKey);
		params.put("timestamp", timestamp);
		if (data != null) {
			params.put("bizData", data);
		}

		//生成签名
		return params;
	}

	public static String getSign(Map<String, Object> params, String secret) {
		List<String> l = new ArrayList<>();
		params.forEach((k, v) -> {
			l.add(String.format("%s%s", k, String.valueOf(v)));
		});

		return MD5Util.crypt(String.join("", l) + secret);
	}


	public static void main(String[] args) {
		System.out.println(System.currentTimeMillis());
		String bizData = "{\"orderId\":\"123\",\"customerId\":\"343434\"}";
		Map<String, Object> stringObjectMap = ChaiDanSignUtils.createParams("YUNLIN_XINYADA", bizData,String.valueOf("1641522658019"));
		System.out.println(stringObjectMap);
		System.out.println(getSign(stringObjectMap,"FF4F61C9F3AC6EFC59CBDFA73B739A0E"));
	}
}
