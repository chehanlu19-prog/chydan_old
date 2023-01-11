package com.sunyard.woopay.common.sign.aspect;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.sunyard.woopay.common.core.annotation.IgnoreScan;
import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.AnnotationUtils;
import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SecurityService;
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
import java.util.HashMap;
import java.util.Map;

/**
 * @Description 操作日志切面
 * @Author zhangxin
 * @Date 2019/1/16 23:10
 * @Version 1.0
 */
@IgnoreScan
@Aspect
@Component
@Slf4j
public class ApiSignAspect {

    @Pointcut("@annotation(com.sunyard.woopay.common.sign.annotation.ApiSign)")
    public void takeNotes() {

    }

    @Around("takeNotes()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        // 获取注解参数
        ApiSign apiSecurity = ((MethodSignature) point.getSignature()).getMethod().getAnnotation(ApiSign.class);
        // 读取请求参数
        ApiReqDto apiReqDto = (ApiReqDto) point.getArgs()[0];
        log.info("Received request, transCode=[{}], parameters=[{}]", apiReqDto.getTransCode(), JSONUtil.toJsonStr(apiReqDto));
        log.info("Start to verify the common parameters, transCode=[{}]", apiReqDto.getTransCode());
        apiReqDto.validateParam();
        // 读取content类型
        Type[] types = ((MethodSignature) point.getSignature()).getMethod().getGenericParameterTypes();
        Type realContentType = ((ParameterizedType) types[0]).getActualTypeArguments()[0];
        SignService signService = SpringContextHolder.getBean("signService" + StringUtils.upperCase(apiReqDto.getSignType()));
        ApiRespDto response = null;
        // 验签
        if (apiSecurity.sign()) {
            Map<String, String> validateData = AnnotationUtils.read(apiReqDto, SignField.class);
            switch (StringUtils.upperCase(apiReqDto.getSignType())) {
                case "NA":
                    convertContent(apiReqDto, realContentType);
                    response = (ApiRespDto) point.proceed();
                    log.error("response:{}",response);
					//若 response为空 则直接返回---xiangli
					if(response == null){
						return response;
					}
					convertContent(response);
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
                    response = (ApiRespDto) point.proceed();
					//若 response为空 则直接返回---xiangli
                    if(response == null){
						return response;
					}
					convertContent(response);
                    return response;
                default:
                    // 读取数据密钥配置
                    String keyConf = queryKeyConf(apiReqDto);
                    boolean vaidateResult = signService.validateSign(validateData, apiReqDto.getSign(), readKeys(keyConf));
                    if (!vaidateResult) {
                        throw new AuthValidateException("sign error", "The signature verification failed.");
                    }
                    SecurityService securityService = SpringContextHolder.getBean("securityService" + readEncryptType(keyConf));
                    // 验签通过后解密
                    String bizContent = securityService.decrypt(apiReqDto.getBizContent(), null);
                    // 转换实体
                    if (StringUtils.isNotEmpty(bizContent)) {
                        apiReqDto.setContent(JSONUtil.toBean(bizContent, realContentType, true));
                    }
                    response = (ApiRespDto) point.proceed();
                    //若 response为空 则直接返回---xiangli
					if(response == null){
						return response;
					}
                    // 返回content为null, 跳过加密
                    if (response.getContent() != null) {
                        // 转换格式
                        String plaintext = JSONUtil.toJsonStr(response.getContent());
                        // 得到密文
                        String ciphertext = securityService.encrypt(plaintext, null);
                        response.setBizContent(ciphertext);
                        // 置空context
                        response.setContent(null);
                    }
                    // 执行签名
                    String sign = signService.sign(AnnotationUtils.read(response, SignField.class), readKeys(keyConf));
                    response.setSign(sign);
                    return response;
            }
        }
        return point.proceed();
    }

    /**
     * 转换请求
     *
     * @param apiReqDto
     * @param realContentType
     */
    private void convertContent(ApiReqDto apiReqDto, Type realContentType) {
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
    private void convertContent(ApiRespDto apiRespDto) {
        if (apiRespDto.getContent() != null) {
            // 转换格式
            String plaintext = JSONUtil.toJsonStr(apiRespDto.getContent());
            apiRespDto.setBizContent(plaintext);
            // 置空context
            apiRespDto.setContent(null);
        }
    }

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
    private String queryKeyConf(ApiReqDto apiReqDto) {
        ChydanCoreFeign coreFeign = SpringContextHolder.getBean(ChydanCoreFeign.class);
        R<String> r = coreFeign.findOneKeyConf(apiReqDto.getSourceType(), apiReqDto.getSourceId(), StringUtils.upperCase(apiReqDto.getSignType()), SecurityConstants.FROM_IN);
        if (r.isFail()) {
            throw new AuthValidateException("sign error", "密钥信息不存在");
        }
        return r.getData();
    }

    /**
     * 生成签名
     *
     * @return
     */
    /*private String sign(ApiRespDto resp, String signKey, String ourPriKey) {
        JSONObject response = JSONUtil.parseObj(resp);
        return signService.signResponse(response, signKey, ourPriKey);
    }*/

    /*private void validateSign(ApiReqDto apiReqDto, String signKey, String bizPubKey) {
        // 获取所有业务参数, 去除空值, 排序, 拼接
        JSONObject request = JSONUtil.parseObj(apiReqDto);
        log.info("请求参数:", request == null ? "参数为空" : request.toString());
        // 获取业务系统公钥
        boolean result = signService.validateSign(request, signKey, bizPubKey);
        if (!result) {
            throw new ApiException(ApiError.AUTH_SIGN);
        }
    }*/

	public static void main(String[] args) {
		System.out.println("11");
		String apiUrl = "http://localhost:8000/funder/security/deposit/change/notify";
		Map<String, String> request = new HashMap<>();

		//最外层参数值
		Map<String, Object> bizContent = new HashMap<>();

		/*
		 */
/*bizContent.put("organId", "523578740114980864");//
		bizContent.put("fileType", "01");//
		bizContent.put("billDate", "20220320");//*//*


		bizContent.put("noticeType", "1");
		DepositAmtInfo depositAmtInfo = new DepositAmtInfo();
		depositAmtInfo.setUsableAmt("1");
		depositAmtInfo.setFrozenAmt("12");

		JSONObject depositAmtInfoJson = (JSONObject) JSONObject.toJSON(depositAmtInfo);
		bizContent.put("depositAmtInfo", depositAmtInfoJson);

		DepositAmtChgInfo depositAmtChgInfo = new DepositAmtChgInfo();
		depositAmtChgInfo.setDepositRatio("0.30");
		depositAmtChgInfo.setChangeFrozenAmt("-120");
		depositAmtChgInfo.setChangeUsableAmt("+120");
		JSONObject depositAmtChgInfoJson = (JSONObject) JSONObject.toJSON(depositAmtChgInfo);
		bizContent.put("depositAmtChgInfo", depositAmtChgInfoJson);

		bizContent.put("orderId", "1235845");
		List<String> repayPlanList = new ArrayList<>();
		repayPlanList.add("145632");
		repayPlanList.add("365412");
		repayPlanList.add("985214");
		JSONArray repayPlanListJson = (JSONArray) JSONObject.toJSON(repayPlanList);

		bizContent.put("repayPlanList", repayPlanListJson);
		bizContent.put("changedTime","20220405120524");
		bizContent.put("content","");
		bizContent.put("reserved","");
*/

		//最外层参数
		request.put("reqDate", "20220519");
		request.put("reqTime", "055105");
		request.put("signType", "MD5");
		request.put("version", "0.1");
		request.put("transCode", "4012");
		request.put("sourceType", "F");
		request.put("sourceId", "523900339468894208");
		request.put("bizContent", "eyJkZXBvc2l0QW10SW5mbyI6eyJ1c2FibGVBbXQiOiI1NDU2MS4xOTAwMCIsImZyb3plbkFtdCI6IjU0MzguODEwMDAifSwiZGVwb3NpdEFtdENoZ0luZm8iOnsiY2hhbmdlVXNhYmxlQW10IjoiMTE2Ljg1MDAwIiwiY2hhbmdlRnJvemVuQW10IjoiLTExNi44NTAwMCIsImRlcG9zaXRSYXRpbyI6IjEuMDAwMDAifSwib3JkZXJJZCI6IjU3OTM1OTc5NDM5NDAzODI3MiIsIm5vdGljZVR5cGUiOiI2IiwiY2hhbmdlZFRpbWUiOiIyMDIyMDUxOTAxMDUxMiIsInJlcGF5UGxhbkxpc3QiOltdfQ==");
//		request.put("bizContent", JSONUtil.toJsonStr(bizContent));


		SignKeys signKeys = new SignKeys();
		signKeys.setKey("d008949d84e94e3828e6506163c29ddC");
		SignService signService = new SignServiceMD5Impl();
		// 生成签名

		//log.info("data:{}", AnnotationUtils.read(request, SignField.class));
		String sign = signService.sign(request,signKeys);
		//log.info("sign:{}",sign);
		request.put("sign", sign);
		System.out.println("SIGN:"+sign);
	}
}
