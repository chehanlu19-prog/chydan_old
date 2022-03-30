package com.sunyard.woopay.service.order.bestSign;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.data.entity.ContractLogInfo;
import com.sunyard.woopay.service.order.manager.ContractLogInfoManager;
import com.sunyard.woopay.service.order.utils.HttpClientSender;
import com.sunyard.woopay.service.order.utils.RSAUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @description:上上签Api管理类
 * @author: ali.lv
 * @create: 2022/3/28 6:48 下午
 **/
@Slf4j
@Service
public class BestSignManager {

	@Value("${bestSign.developerId}")
	private String developerId;

	@Value("${bestSign.privateKey}")
	private String privateKey;

	@Value("${bestSign.serverHost}")
	private String serverHost;

	@Value("${bestSign.urlSignParams}")
	private String urlSignParams;


	@Autowired
	private ContractLogInfoManager contractLogInfoManager;

	/**
	 * 上上签公共入口post
	 */
	public JSONObject bestSign(String requestUrl, JSONObject requestBody, String orderId) {
		try {
			log.info("调上上签接口入参{}", requestBody);
			// 生成一个时间戳参数
			String rtick = RSAUtils.getRtick();
			// 计算参数签名
			String paramsSign = RSAUtils.calcRsaSign(developerId, privateKey, serverHost, requestUrl, rtick, null,
					requestBody.toJSONString());
			// 签名参数追加为url参数
			String urlParams = String.format(urlSignParams, developerId,
					rtick, paramsSign);
			// 发送请求
			String responseBody = HttpClientSender.sendHttpPost(serverHost, requestUrl, urlParams, requestBody.toJSONString());
			// 返回结果解析
			JSONObject userObj = JSON.parseObject(responseBody);

			//新增接口调用日志
			saveLog(requestUrl, JSONObject.toJSONString(requestBody), JSONObject.toJSONString(userObj), orderId);

			//返回errno为0，表示成功，其他表示失败
			if (userObj.getIntValue("errno") == 0) {
				JSONObject data = userObj.getJSONObject("data");
				if (data != null) {
					return data;
				}
			}
			return null;
		} catch (Exception e) {
			log.error("请求上上签接口【{}】失败:{}", requestBody, e);
			return null;
		}
	}

	/**
	 * 保存请求信息。
	 *
	 * @param requestUrl
	 * @param requestBody
	 * @param userObj
	 */
	private void saveLog(String requestUrl, String requestBody, String userObj, String orderId) {
		ContractLogInfo info = new ContractLogInfo();
		info.setReqUrl(requestUrl);
		info.setReqParam(requestBody);
		info.setRspInfo(userObj);
		info.setOrderId(orderId);
		contractLogInfoManager.saveLog(info);
	}


}
