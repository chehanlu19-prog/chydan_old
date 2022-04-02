package com.sunyard.woopay.common.sign.aspect;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.annotation.IgnoreScan;
import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.AnnotationUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SecurityService;
import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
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
        CoreFeign coreFeign = SpringContextHolder.getBean(CoreFeign.class);
        R<String> r = coreFeign.findOneKeyConf(apiReqDto.getSourceType(), apiReqDto.getSourceId(), StringUtils.upperCase(apiReqDto.getSignType()));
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

}
