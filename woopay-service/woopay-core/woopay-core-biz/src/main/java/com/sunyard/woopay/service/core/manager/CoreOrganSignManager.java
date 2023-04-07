package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.ResultCode;
import com.kuye.chydan.service.core.dto.req.SignReqDto;
import com.kuye.chydan.service.core.dto.req.ValidateSignReqDto;
import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.BizException;
import com.sunyard.woopay.common.core.util.AnnotationUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SecurityService;
import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.data.entity.CoreOrganKeyConf;
import com.sunyard.woopay.service.core.enums.EncryptType;
import com.sunyard.woopay.service.core.enums.OrganKeyBizError;
import com.sunyard.woopay.service.core.enums.SignRule;
import com.sunyard.woopay.service.core.service.CoreOrganKeyConfService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Description:机构加签/验签
 * User: li.xiang
 * Date:2023/1/4 15:16
 */
@Slf4j
@Service
public class CoreOrganSignManager {

	@Autowired
	private CoreOrganKeyConfService coreOrganKeyConfService;

	/**
	 * 加签
	 * @param signReqDto
	 * @return
	 */
	public Rresult<String> apiSign(SignReqDto signReqDto){
		try {
			//根据调用方，机构号，查询机构密钥信息表，获取加签，加密配置信息
			CoreOrganKeyConf coreOrganKeyConf = coreOrganKeyConfService.getOne(Wrappers.lambdaQuery(CoreOrganKeyConf.class)
					.eq(CoreOrganKeyConf::getOrganId,signReqDto.getOrganId())
					.eq(CoreOrganKeyConf::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode()));
			if(null==coreOrganKeyConf){
				return Rresult.failed(OrganKeyBizError.NOT_FIND_KEY_CONF.getCode(),OrganKeyBizError.NOT_FIND_KEY_CONF.getMsg());
			}
			//加密
			String context = encryptReqParam(coreOrganKeyConf,signReqDto.getContent());
			//加签
			context = sign(coreOrganKeyConf,context);
			//返回加签后的参数及密钥信息
			return Rresult.ok(context);
		} catch (Exception e) {
			log.error("加签失败:!",e);
			if (e instanceof BizException) {
				return Rresult.failed(((BizException) e).getCode(),e.getMessage());
			}
			return Rresult.failed(ResultCode.UNKNOWN_ERROR.getCode(),e.getMessage());
		}

	}

	/**
	 * 验签
	 * @param reqDto
	 * @return
	 */
	public Rresult<String> apiValidateSign(ValidateSignReqDto reqDto){
		try {
			//根据调用方，机构号，查询机构密钥信息表，获取加签，加密配置信息
			CoreOrganKeyConf coreOrganKeyConf = coreOrganKeyConfService.getOne(Wrappers.lambdaQuery(CoreOrganKeyConf.class)
					.eq(CoreOrganKeyConf::getOrganId,reqDto.getOrganId())
					.eq(CoreOrganKeyConf::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode()));
			if(null==coreOrganKeyConf){
				return Rresult.failed(OrganKeyBizError.NOT_FIND_KEY_CONF.getCode(),OrganKeyBizError.NOT_FIND_KEY_CONF.getMsg());
			}
			//验签
			boolean signResult = validateSign(coreOrganKeyConf,reqDto.getContent());
			if (!signResult) {
				return Rresult.failed(OrganKeyBizError.VALIDATESIGN_FAIL.getCode(),OrganKeyBizError.VALIDATESIGN_FAIL.getMsg());
			}
			//解密
			String result = decryptRespParam(coreOrganKeyConf,reqDto.getContent());
			return Rresult.ok(result);
		} catch (Exception e) {
			log.error("验签失败:!",e);
			if (e instanceof BizException) {
				return Rresult.failed(((BizException) e).getCode(),e.getMessage());
			}
			return Rresult.failed(ResultCode.UNKNOWN_ERROR.getCode(),e.getMessage());
		}
	}

	/**
	 * 加签
	 * @param coreOrganKeyConf
	 * @param content
	 * @return
	 */
	public String sign(CoreOrganKeyConf coreOrganKeyConf, String content) {
		if(SignRule.RESPONSE.getCode().equals(coreOrganKeyConf.getSignRule())){
			//无需签名或只对响应结果进行签名
			return content;
		}
		if(coreOrganKeyConf.getOrganKey() == null){
			throw new BizException(OrganKeyBizError.SIGNRULE_NO_ERROR.getCode(),OrganKeyBizError.SIGNRULE_NO_ERROR.getMsg());
		}
		if(StringUtils.isEmpty(content) || !JSONUtil.isJson(content)){
			throw new BizException(OrganKeyBizError.CONTENT_ERROR.getCode(),OrganKeyBizError.CONTENT_ERROR.getMsg());
		}
		//获取对应签名实现类
		SignService signService = SpringContextHolder.getBean("signService" + StringUtils.upperCase(coreOrganKeyConf.getSignType()));
		//json字符串转化为map
		Map<String,String> contentMap = JSON.parseObject(content,Map.class);
		// 签名
		String sign = signService.sign(JSON.parseObject(content,Map.class),readKeys(coreOrganKeyConf));
		//将签名放入签名字段
		contentMap.put("sign",sign);
		log.info("签名密文为:{}", sign);
		content = JSONUtil.toJsonStr(contentMap);
		return content;

	}

	/**
	 * 从配置信息中读取密钥信息
	 * @param keyConf
	 * @return
	 */
	private SignKeys readKeys(CoreOrganKeyConf keyConf) {
		JSONObject organKey = JSONUtil.parseObj(keyConf.getOrganKey());
		JSONObject sysKey = JSONUtil.parseObj(keyConf.getSysKey());
		SignKeys signKeys = new SignKeys();
		signKeys.setKey((String) organKey.get("key"));
		signKeys.setOrganPrivateKey((String) organKey.get("organ_pri_key"));
		signKeys.setOrganPublicKey((String) organKey.get("organ_pub_key"));
		signKeys.setSysPrivateKey((String) sysKey.get("sys_pri_key"));
		signKeys.setSysPublicKey((String) sysKey.get("sys_pub_key"));
		return signKeys;
	}
	/**
	 * 验签
	 * @param keyConf
	 * @param content
	 * @return
	 */
	public boolean validateSign(CoreOrganKeyConf keyConf,String content){
		if(SignRule.REQUEST.getCode().equals(keyConf.getSignRule())){
			//无需签名或只对响应结果进行签名
			return true;
		}
		if(keyConf.getOrganKey() == null){
			throw new BizException(OrganKeyBizError.SIGNRULE_NO_ERROR.getCode(),OrganKeyBizError.SIGNRULE_NO_ERROR.getMsg());
		}
		if(StringUtils.isEmpty(content) || !JSONUtil.isJson(content)){
			throw new BizException(OrganKeyBizError.CONTENT_ERROR.getCode(),OrganKeyBizError.CONTENT_ERROR.getMsg());
		}
		//获取对应签名实现类
		SignService signService = SpringContextHolder.getBean("signService" + StringUtils.upperCase(keyConf.getSignType()));
		//组装密钥参数
		SignKeys signKeys = readKeys(keyConf);
		//将响应结果转化为json对象
		JSONObject resultObj = JSONUtil.parseObj(content);
		ApiRespDto response = JSONUtil.toBean(resultObj, ApiRespDto.class);
		// 验签结果
		return signService.validateSign(AnnotationUtils.read(response, SignField.class),resultObj.get("sign").toString(), signKeys);
	}


	/**
	 * 加密
	 * @param keyConf
	 * @param context
	 * @return
	 */
	public String encryptReqParam(CoreOrganKeyConf keyConf, String context) throws Exception {
		if (StringUtils.isEmpty(keyConf.getEncryptType())) {
			throw new BizException(OrganKeyBizError.ENCRYPTRULE_NO_ERROR.getCode(), OrganKeyBizError.ENCRYPTRULE_NO_ERROR.getMsg());
		}
		//无需加密
		if (EncryptType.NO_EN.getCode().equals(keyConf.getEncryptType())) {
			return context;
		}
		//将报文内容转化为json对象
		JSONObject jsonObject = JSONUtil.parseObj(context);
		//获取需要加密的字段值
		String encryptData = JSONUtil.toJsonStr(jsonObject.get("bizContent"));
		if(StringUtils.isEmpty(encryptData)){
			throw new BizException(OrganKeyBizError.ENCRYPTCOLUMN_NO_ERROR.getCode(), OrganKeyBizError.ENCRYPTCOLUMN_NO_ERROR.getMsg());
		}
		//对加密字段值进行加密
		SecurityService securityService = SpringContextHolder.getBean("securityService" + keyConf.getEncryptType());
		String encryptValue = securityService.encrypt(encryptData, null);
		//将加密字段值放回原json对象中
		jsonObject.set("bizContent", encryptValue);
		return JSONUtil.toJsonStr(jsonObject);
	}


	/**
	 * 解密
	 * @param keyConf
	 * @param context
	 * @return
	 */
	public String decryptRespParam(CoreOrganKeyConf keyConf,String context){
		if (StringUtils.isEmpty(keyConf.getEncryptType())) {
			throw new BizException(OrganKeyBizError.ENCRYPTRULE_NO_ERROR.getCode(), OrganKeyBizError.ENCRYPTRULE_NO_ERROR.getMsg());
		}
		if (EncryptType.NO_EN.getCode().equals(keyConf.getEncryptType())) {
			//无需加密
			return context;
		}
		//将报文内容转化为json对象
		JSONObject jsonObject = JSONUtil.parseObj(context);
		//获取需要加密的字段值
		String encryptData = JSONUtil.toJsonStr(jsonObject.get("bizContent"));
		if(StringUtils.isEmpty(encryptData)){
			throw new BizException(OrganKeyBizError.ENCRYPTCOLUMN_NO_ERROR.getCode(), OrganKeyBizError.ENCRYPTCOLUMN_NO_ERROR.getMsg());
		}
		SecurityService securityService = SpringContextHolder.getBean("securityService" + keyConf.getEncryptType());
		// 验签通过后解密
		String encryptValue = securityService.decrypt(encryptData, null);
		//将加密字段值放回原json对象中
		jsonObject.set("bizContent", encryptValue);
		log.info("解密后：{}",jsonObject);
		return JSONUtil.toJsonStr(jsonObject);
	}

}
