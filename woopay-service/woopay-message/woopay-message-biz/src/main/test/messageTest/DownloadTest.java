import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.HttpTools;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2022-03-22 16:29:51
 * @Version 1.0
 */
public class DownloadTest {
	public static void main(String[] args) {
		String apiUrl = "http://localhost:9005/reconciliation/billFile/getDownloadUrl";

		Map<String, Object> request = new HashMap<>();
		//支付结果通知测试
		request.put("organId","523578740114980864");
		request.put("fileType","01");
		request.put("billDate","20220313");
		System.out.println("请求参数:" + JSON.toJSONString(request));
		String respMsg = HttpTools.doPost(apiUrl, JSONUtil.toJsonStr(request));
		System.out.println("响应结果:" + respMsg);
	}
}
