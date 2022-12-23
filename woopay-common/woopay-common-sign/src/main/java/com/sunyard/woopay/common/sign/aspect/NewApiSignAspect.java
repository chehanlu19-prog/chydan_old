package com.sunyard.woopay.common.sign.aspect;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.sunyard.woopay.common.core.annotation.IgnoreScan;
import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.NewBizException;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.AnnotationUtils;
import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.common.sign.service.impl.SignServiceMD5Impl;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 操作日志切面
 * @Author li.xiang
 * @Date 2022/7/14 14:10
 * @Version 1.0
 */
@IgnoreScan
@Aspect
@Component
@Slf4j
public class NewApiSignAspect {

    @Pointcut("@annotation(com.sunyard.woopay.common.sign.annotation.NewApiSign)")
    public void takeNotes() {

    }

    @Around("takeNotes()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
    	try {
			// 获取注解参数
			NewApiSign apiSecurity = ((MethodSignature) point.getSignature()).getMethod().getAnnotation(NewApiSign.class);
			// 读取请求参数
			NewApiReqDto apiReqDto = (NewApiReqDto) point.getArgs()[0];
			log.info("接收外部请求入参,  parameters=【{}】", JSONUtil.toJsonStr(apiReqDto));
			apiReqDto.validateParam();
			// 读取content类型
			Type[] types = ((MethodSignature) point.getSignature()).getMethod().getGenericParameterTypes();
			Type realContentType = ((ParameterizedType) types[0]).getActualTypeArguments()[0];
			SignService signService = SpringContextHolder.getBean("signService" + StringUtils.upperCase(apiReqDto.getSignType()));
			NewApiRespDto response = null;
			// 验签
			if (apiSecurity.sign()) {
				Map<String, String> validateData = AnnotationUtils.read(apiReqDto, SignField.class);
				switch (StringUtils.upperCase(apiReqDto.getSignType())) {
					case "NA":
						convertContent(apiReqDto, realContentType);
						response = (NewApiRespDto) point.proceed();
						log.error("response:{}",response);
						//若 response为空 则直接返回---xiangli
				/*		if(response == null){
							return response;
						}
						convertContent(response);*/
						return response;
					case "TOKEN":
						// token通过请求头获取
						HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
						String token = request.getHeader("token");
						apiReqDto.setSign(token);
						// token方式bizContent为明文 提前转换
						ApiReqContentDto contentDto = JSONUtil.toBean(apiReqDto.getBizContent(), realContentType, true);
						Map<String, String> tokenValidateData = AnnotationUtils.read(contentDto, SignField.class);
						validateData.putAll(tokenValidateData);
						boolean result = signService.validateSign(validateData, apiReqDto.getSign(), null);
						if (!result) {
							throw new AuthValidateException("sign error", "无效的token");
						}
						convertContent(apiReqDto, realContentType);
						response = (NewApiRespDto) point.proceed();
						//若 response为空 则直接返回---xiangli
					/*	if(response == null){
							return response;
						}
						convertContent(response);*/
						return response;
					default:
						// 读取数据密钥配置
						String keyConf = queryKeyConf(apiReqDto);
						boolean vaidateResult = signService.validateSign(validateData, apiReqDto.getSign(), readKeys(keyConf));
						if (!vaidateResult) {
							throw new AuthValidateException("sign error", "The signature verification failed.");
						}
						//SecurityService securityService = SpringContextHolder.getBean("securityService" + readEncryptType(keyConf));
						/*// 验签通过后解密
						String bizContent = securityService.decrypt(apiReqDto.getBizContent(), null);*/
						// 转换实体
						if (StringUtils.isNotEmpty(apiReqDto.getBizContent())) {
							apiReqDto.setContent(JSONUtil.toBean(apiReqDto.getBizContent(), realContentType, true));
						}
						response = (NewApiRespDto) point.proceed();
						//若 response为空 则直接返回---xiangli
						if(response == null){
							return response;
						}
						// 返回content为null, 跳过加密
					/*	if (response.getData() != null) {
							// 转换格式
							String plaintext = JSONUtil.toJsonStr(response.getContent());
							// 得到密文
							String ciphertext = securityService.encrypt(plaintext, null);
							response.setData(JSONUtil.toJsonStr(response.getData()));
							// 置空context
							response.setContent(null);
						}*/
						// 执行签名
						if(response.getData() != null){
							response.setBizContent(JSONUtil.toJsonStr(response.getData()));
						}
						String sign = signService.sign(AnnotationUtils.read(response, SignField.class), readKeys(keyConf));
						response.setSign(sign);
						return response;
				}
			}
			return point.proceed();
		}catch (Exception e){
    		String errorCode;
    		String errorMsg;
    		log.error("解密处理失败!",e);
			if (e instanceof NewBizException) {
				errorCode = ((NewBizException) e).getCode();
				errorMsg=((NewBizException) e).getMsg();
			}else if(e instanceof ParamValidateMissException) {
				errorCode = ((ParamValidateMissException) e).getErrCode();
				errorMsg=((ParamValidateMissException) e).getMessage();
			}else if(e instanceof ParamValidateIllegalException) {
				errorCode = ((ParamValidateIllegalException) e).getErrCode();
				errorMsg=((ParamValidateIllegalException) e).getMessage();
			}else if(e instanceof AuthValidateException) {
				errorCode = ((AuthValidateException) e).getErrCode();
				errorMsg=((AuthValidateException) e).getMessage();
			}else{
				errorCode = "system error";
				errorMsg=e.getMessage();
			}
			throw new NewBizException(errorCode, errorMsg);
		}
    }

    /**
     * 转换请求
     *
     * @param apiReqDto
     * @param realContentType
     */
    private void convertContent(NewApiReqDto apiReqDto, Type realContentType) {
        // 转换实体
        if (StringUtils.isNotEmpty(apiReqDto.getBizContent())) {
            apiReqDto.setContent(JSONUtil.toBean(apiReqDto.getBizContent(), realContentType, true));
            apiReqDto.getContent().validateParam();
        }
    }

    /**
     * 转换应答
     *
     * @param apiRespDto
     */
/*    private void convertContent(NewApiRespDto apiRespDto) {
        if (apiRespDto.getData() != null) {
            // 转换格式
            String plaintext = JSONUtil.toJsonStr(apiRespDto.getData());
            apiRespDto.setData(plaintext);
            // 置空context
            //apiRespDto.setContent(null);
        }
    }*/

    /**
     * 从配置信息中读取密钥信息
     *
     * @param keyConf
     * @return
     */
    private SignKeys readKeys(String keyConf) {
        JSONObject jsonObject = JSONUtil.parseObj(keyConf);
        JSONObject organKey = JSONUtil.parseObj(jsonObject.get("organKey"));
        JSONObject sysKey = JSONUtil.parseObj(jsonObject.get("sysKey"));
        SignKeys signKeys = new SignKeys();
        signKeys.setKey((String) organKey.get("key"));
        signKeys.setOrganPrivateKey((String) organKey.get("organ_pri_key"));
        signKeys.setOrganPublicKey((String) organKey.get("organ_pub_key"));
        signKeys.setSysPrivateKey((String) sysKey.get("sys_pri_key"));
        signKeys.setSysPublicKey((String) sysKey.get("sys_pub_key"));
        return signKeys;
    }

    /**
     * 从配置信息中获取加密方式
     *
     * @param keyConf
     * @return
     */
    private String readEncryptType(String keyConf) {
        JSONObject jsonObject = JSONUtil.parseObj(keyConf);
        return (String) jsonObject.get("encryptType");
    }

    /**
     * 通过源类型、源编号、签名方式查询配置信息
     *
     * @param apiReqDto
     * @return
     */
    private String queryKeyConf(NewApiReqDto apiReqDto) {
        ChydanCoreFeign coreFeign = SpringContextHolder.getBean(ChydanCoreFeign.class);
        R<String> r = coreFeign.findOneKeyConf(apiReqDto.getSourceType(), apiReqDto.getSourceId(), StringUtils.upperCase(apiReqDto.getSignType()), SecurityConstants.FROM_IN);
        if (r.isFail()) {
            throw new AuthValidateException("sign error", "密钥信息不存在");
        }
        return r.getData();
    }


	public static void main(String[] args) {
		System.out.println("11");
		String apiUrl = "http://localhost:8000/funder/security/deposit/change/notify";
		Map<String, String> request = new HashMap<>();
		//最外层参数
		request.put("reqTime", "2022-07-14 14:22:22");
		request.put("signType", "MD5");
		request.put("version", "0.1");
		request.put("sourceType", "F");
		request.put("sourceId", "523900339468894208");
		//request.put("bizContent", "ewogICAgICAgICJvcmRlcklkIjoiNTE5MTk0MDgyMjk2MjAxMjE2IiwKICAgICAgICAgImFkanVzdExpc3QiOlt7ImFkanVzdFNvdXJjZSI6IjAwIiwiYWRqdXN0TWt0SWQiOiIxMDAwMSIsImFkanVzdE1rdEFtdCI6IjEwIiwiYWRqdXN0QW10IjoiMTAiLCJhZGp1c3REcmN0biI6IjAiLCJvdXRBY2N0Tm8iOiIxMDAxIn0KICAgICx7ImFkanVzdFNvdXJjZSI6IjAwIiwiYWRqdXN0TWt0SWQiOiIxMDAwMiIsImFkanVzdE1rdEFtdCI6IjIiLCJhZGp1c3RBbXQiOiIyIiwiYWRqdXN0RHJjdG4iOiIwIiwib3V0QWNjdE5vIjoiMTAwMiJ9XQogICAgfQ==");

		JSONObject bizContent = new JSONObject();
		List adjustList = new ArrayList();
		Map adjustMap = new HashMap();
		adjustMap.put("adjustMktId","570654438121799681");
		adjustMap.put("adjustMktAmt","2");
		adjustMap.put("adjustAmt","2");
		adjustMap.put("outAcctNo","524246468471554048");
		adjustList.add(adjustMap);
		bizContent.set("orderId","568831458685222912");
		bizContent.set("adjustList",adjustList);
		request.put("bizContent",JSONUtil.toJsonStr(bizContent));

		
		SignKeys signKeys = new SignKeys();
		signKeys.setKey("d008949d84e94e3828e6506163c29ddC");
		SignService signService = new SignServiceMD5Impl();
		// 生成签名
		String sign = signService.sign(request,signKeys);
		request.put("sign", sign);
		System.out.println("SIGN:"+sign);
	}
}
