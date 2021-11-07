package com.sunyard.woopay.credit.aspect;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.CacheConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.ApiException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import com.sunyard.woopay.common.security.annotation.ApiSign;
import com.sunyard.woopay.common.security.service.Impl.SignServiceImpl;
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

/**
 * @Description 操作日志切面
 * @Author zhangxin
 * @Date 2019/1/16 23:10
 * @Version 1.0
 */
@Aspect
@Component
@Slf4j
@Import(SignServiceImpl.class)
public class ApiSignAspect {

    @Autowired
    private SignService signService;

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
        ApiReqDto apiReqDto = (ApiReqDto) point.getArgs()[0];
        BizSysSecretKeyConf bizSysSecretKeyConf = null;

        if (apiSecurity.inSign()) {
            bizSysSecretKeyConf = readPublicKey(apiReqDto.getBizSysId());
            // 验签
            validateSign(apiReqDto, apiSecurity.signKey(), bizSysSecretKeyConf.getBizPubKey());
        }
        ApiRespDto resp = (ApiRespDto) point.proceed();

        if (apiSecurity.outSign()) {
            if (bizSysSecretKeyConf == null) {
                bizSysSecretKeyConf = readPublicKey(apiReqDto.getBizSysId());
            }
            // 加签
            String sign = sign(resp, apiSecurity.signKey(), bizSysSecretKeyConf.getOurPriKey());
            resp.setSign(sign);
        }
        return resp;
    }

    /**
     * 生成签名
     *
     * @param resp
     * @param signKey
     * @param ourPriKey
     * @return
     */
    private String sign(ApiRespDto resp, String signKey, String ourPriKey) {
        JSONObject response = JSONUtil.parseObj(resp);
        return signService.signResponse(response, signKey, ourPriKey);
    }

    private void validateSign(ApiReqDto apiReqDto, String signKey, String bizPubKey) {
        // 获取所有业务参数, 去除空值, 排序, 拼接
        JSONObject request = JSONUtil.parseObj(apiReqDto);
        log.info("请求参数:", request == null ? "参数为空" : request.toString());
        // 获取业务系统公钥
        boolean result = signService.validateSign(request, signKey, bizPubKey);
        if (!result) {
            throw new ApiException(ApiError.AUTH_SIGN);
        }
    }

    private BizSysSecretKeyConf readPublicKey(String bizSysId) {
        String redisKey = String.format("%s:%s", CacheConstants.BIZ_SYS_PUBLIC_KEY, bizSysId);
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
