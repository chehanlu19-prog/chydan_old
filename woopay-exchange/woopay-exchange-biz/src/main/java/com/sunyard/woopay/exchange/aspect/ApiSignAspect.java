package com.sunyard.woopay.exchange.aspect;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.MapUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.annotation.ApiSign;
import com.sunyard.woopay.common.security.service.Impl.SignServiceNAImpl;
import com.sunyard.woopay.common.security.service.SecurityService;
import com.sunyard.woopay.common.security.service.SignService;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysSecretKeyConf;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/**
 * @Description 操作日志切面
 * @Author zhangxin
 * @Date 2019/1/16 23:10
 * @Version 1.0
 */
@Aspect
@Component
@Slf4j
@Import(SignServiceNAImpl.class)
public class ApiSignAspect {

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private TxnBaseFeign txnBaseFeign;

    @Pointcut("@annotation(com.sunyard.woopay.common.security.annotation.ApiSign)")
    public void takeNotes() {

    }

    @Around("takeNotes()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        // 获取注解参数
        ApiSign apiSecurity = ((MethodSignature) point.getSignature()).getMethod().getAnnotation(ApiSign.class);
        // 读取请求参数
        ApiReqDto apiReqDto = (ApiReqDto) point.getArgs()[0];
        log.debug("Received request, transCode=[{}], parameters=[{}]", apiReqDto.getTransCode(), JSONUtil.toJsonStr(apiReqDto));
        log.debug("Start to verify the common parameters, transCode=[{}]", apiReqDto.getTransCode());
        apiReqDto.validateParam();
        // 读取content类型
        Type[] types = ((MethodSignature) point.getSignature()).getMethod().getGenericParameterTypes();
        Type realContentType = ((ParameterizedType) types[0]).getActualTypeArguments()[0];

        // 其他需要验证
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        request.getHeader("token");

        SignService signService = SpringContextHolder.getBean("signService" + StringUtils.upperCase(apiReqDto.getSignType()));
        SecurityService securityService = SpringContextHolder.getBean("securityService" + StringUtils.upperCase(apiReqDto.getSignType()));
        // 验签
        if (apiSecurity.inSign()) {
            // TODO 待补充秘钥信息, 暂支持NA
            boolean result = signService.validateSign(MapUtils.toMapString(apiReqDto), null);
            if (!result) {
                throw new AuthValidateException("sign error", "The signature verification failed.");
            }
            // 验签通过后解密 TODO 待补充有秘钥的解密
            String bizContent = securityService.decrypt(apiReqDto.getBizContent(), null);
            // 转换实体
            if (StringUtils.isNotEmpty(bizContent)) {
                apiReqDto.setContent(JSONUtil.toBean(bizContent, realContentType, true));
            }
        }
        ApiRespDto response = (ApiRespDto) point.proceed();
        if (apiSecurity.outSign()) {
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
            String sign = signService.sign(MapUtils.toMapString(response), null);
            response.setSign(sign);
        }
        return response;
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
    private BizSysSecretKeyConf readPublicKey(String bizSysId) {
        String redisKey = String.format("%s:%s", "", bizSysId);
        Object bizSysSecretKeyConf = redisTemplate.opsForValue().get(redisKey);
        if (bizSysSecretKeyConf == null) {
            R<BizSysSecretKeyConf> result = txnBaseFeign.findSecretKey(bizSysId, "B");
            if (result.getCode() != 0) {
                throw new RuntimeException("业务系统配置信息查询失败");
            }
            if (result.getData() == null || StringUtils.isEmpty(result.getData().getBizPubKey())) {
                throw new RuntimeException("该业务系统未授权访问");
            }
            bizSysSecretKeyConf = result.getData();
            // 调用交易端基础服务模块
            redisTemplate.opsForValue().set(redisKey, bizSysSecretKeyConf);
        }
        return (BizSysSecretKeyConf) bizSysSecretKeyConf;
    }
}
