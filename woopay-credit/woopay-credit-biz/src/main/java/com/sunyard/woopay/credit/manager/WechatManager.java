package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.enums.RequestMethodEnum;
import com.sunyard.woopay.credit.dto.req.AccessTokenReqDto;
import com.sunyard.woopay.credit.dto.req.UrlLinkReqDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @description:微信相关
 * @author: ali.lv
 * @create: 2022/4/15 3:34 下午
 **/
@Slf4j
@Service
public class WechatManager {

	@Value("${sendMsg.addressUrl}")
	private String addressUrl;

	/**
	 * 获取微信Api access_token
	 */
	public String getAccessToken(AccessTokenReqDto reqDto){
		try {
			log.info("获取小程序接口调用凭证入参{}",reqDto);
			String access_token = "";
			String param = "grant_type="+reqDto.getGrant_type()+"&appid="+reqDto.getAppid()+"&secret="+reqDto.getSecret();
			log.info("向微信获取access_token的请求参数为：【{}】", param);
			String getTokenResult = HttpTools.httpsRequest(reqDto.getAccessTokenUrl(), RequestMethodEnum.GET.getCode(),param);
			log.info("收到微信获取access_token接口的返回的响应结果为：【{}】", getTokenResult);
			if(JSONUtil.isJson(getTokenResult)){
				cn.hutool.json.JSONObject obj = JSONUtil.parseObj(getTokenResult);
				if(obj.containsKey("access_token")){
					access_token = JSONUtil.parseObj(getTokenResult).get("access_token").toString();
				}else{
					log.error("向微信获取access_token失败！错误码：{}，错误信息：{}",obj.get("errcode").toString(),obj.get("errmsg").toString());
					return null;
				}
			}else{
				log.error("向微信获取access_token出现未知异常！");
				return null;
			}
			return access_token;
		}catch (Exception e){
			log.error("获取微信Api_tokenAccess异常{}",e);
			return null;
		}
	}

	/**
	 * 获取URL Link
	 */
	public String getUrlLink(UrlLinkReqDto urlLinkReqDto){
		try{
			log.info("获取微信url_link入参{}",urlLinkReqDto);
			String url_link = "";
			String address = addressUrl+"?access_token="+urlLinkReqDto.getAccess_token();
			Map<String,Object> reqObj = new HashMap<>();
			reqObj.put("path",urlLinkReqDto.getPath());
			reqObj.put("query",urlLinkReqDto.getQuery());
			reqObj.put("env_version",urlLinkReqDto.getEnv_version());
			reqObj.put("expire_type",urlLinkReqDto.getExpire_type());
			reqObj.put("expire_time",urlLinkReqDto.getExpire_time());
			reqObj.put("expire_interval",urlLinkReqDto.getExpire_interval());

			JSONObject cloud_base = null;
			UrlLinkReqDto.CloudBase cloudBase = urlLinkReqDto.getCloud_base();
			cloud_base = ( JSONObject ) JSON.toJSON(cloudBase);
			reqObj.put("cloud_base",cloud_base);

			String respMsg = HttpTools.doPost(address, JSONUtil.toJsonStr(reqObj));
			log.info("获取Url_link出参{}",respMsg);
			if(JSONUtil.isJson(respMsg)){
				cn.hutool.json.JSONObject obj = JSONUtil.parseObj(respMsg);
				if(obj.containsKey("url_link")){
					url_link = JSONUtil.parseObj(respMsg).get("url_link").toString();
				}else{
					log.error("向微信获取url_link失败！错误码：{}，错误信息：{}",obj.get("errcode").toString(),obj.get("errmsg").toString());
					return null;
				}
			}else{
				log.error("向微信获取url_link出现未知异常！");
				return null;
			}
			return url_link;
		}catch (Exception e){
			log.error("获取微信Url_Link异常{}",e);
			return null;
		}
	}
}
