package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.enums.RequestMethodEnum;
import com.sunyard.woopay.service.core.dto.req.AccessTokenReqDto;
import com.sunyard.woopay.service.core.dto.req.UrlLinkReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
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

	@Value("${sendMsg.path}")
	private String path;

	//读取配置文件
	@Autowired
	private Environment env;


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

	/**
	 * 请求微信小程序，获取跳转链接,用于用户首次购买成功发送短信通知
	 */

	public String getUrlLink() {
		//定义返回结果
		String urlLink = null;
		AccessTokenReqDto tokenReqDto = new AccessTokenReqDto();
		String grant_type = "client_credential";
		String appid = env.getProperty("sendMsg.appId");
		String secret = env.getProperty("sendMsg.appSecret");
		String accessTokenUrl = env.getProperty("sendMsg.accessTokenUrl");
		tokenReqDto.setAccessTokenUrl(accessTokenUrl);
		tokenReqDto.setAppid(appid);
		tokenReqDto.setSecret(secret);
		tokenReqDto.setGrant_type(grant_type);


		log.info("获取accessToken,请求参数:{}", tokenReqDto);
		String accessToken = getAccessToken(tokenReqDto);
		log.info("获取accessToken,返回结果:{}", accessToken);
		if (accessToken != null) {
			UrlLinkReqDto urlLinkReqDto = new UrlLinkReqDto();
			urlLinkReqDto.setAccess_token(accessToken);
			urlLinkReqDto.setPath(path);
			urlLinkReqDto.setEnv_version(env.getProperty("sendMsg.envVersion"));
			urlLinkReqDto.setExpire_type(1);
			urlLinkReqDto.setExpire_interval("30");
			//获取链接地址
			log.info("获取urlLink,请求参数:{}", urlLinkReqDto);
			urlLink = getUrlLink(urlLinkReqDto);
			log.info("获取urlLink,返回类型:{}", urlLinkReqDto);
		}
		return urlLink;

	}
}
