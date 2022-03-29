package com.sunyard.woopay.service.order.bestSign;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.JsonUtil;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.service.order.dto.req.CustEsealRegDto;
import com.sunyard.woopay.service.order.utils.HttpClientSender;
import com.sunyard.woopay.service.order.utils.RSAUtils;
import lombok.extern.slf4j.Slf4j;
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

	@Value("${bestSign.userRegUrl}")
	private String userRegUrl;


	/**
	 * 注册个人用户并申请证书
	 * @return
	 */
	public String custEsealCreate(CoreCustomerInf customerInf){
		try{
			CustEsealRegDto custEsealRegDto = new CustEsealRegDto();
			custEsealRegDto.setAccount(customerInf.getCustomerId());//用户账号
			custEsealRegDto.setName(customerInf.getCustomerName());//用户名称
			custEsealRegDto.setUserType("1");//个人
			custEsealRegDto.setApplyCert("1");//是否申请证书-申请
			custEsealRegDto.setMobile(customerInf.getPhoneNumber());

			CustEsealRegDto.Credential credential = new CustEsealRegDto.Credential();
			credential.setIdentity(customerInf.getIdNo());
			custEsealRegDto.setCredential(credential);

			log.info("注册个人用户并申请证书入参：{}",custEsealRegDto);
			// 生成一个时间戳参数
			String rtick = RSAUtils.getRtick();
			// 计算参数签名
			String paramsSign = RSAUtils.calcRsaSign(developerId, privateKey, serverHost, userRegUrl, rtick, null,
					JsonUtil.beanToJsonAsStr(custEsealRegDto));
			// 签名参数追加为url参数
			String urlParams = String.format(urlSignParams, developerId,
					rtick, paramsSign);
			// 发送请求
			String responseBody = HttpClientSender.sendHttpPost(serverHost, userRegUrl, urlParams, JsonUtil.beanToJsonAsStr(custEsealRegDto));
			// 返回结果解析
			JSONObject userObj = JSON.parseObject(responseBody);
			//TODO 新增接口调用日志
			//返回errno为0，表示成功，其他表示失败
			if (userObj.getIntValue("errno") == 0) {
				JSONObject data = userObj.getJSONObject("data");
				if (data != null) {
					return data.getString("taskId");
				}
			}
			return null;
		}catch (Exception e){
			log.info("注册个人用户并申请证书异常",e);
			return null;
		}
	}



}
