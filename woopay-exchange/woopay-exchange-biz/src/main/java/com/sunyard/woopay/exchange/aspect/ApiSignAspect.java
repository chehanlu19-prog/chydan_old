package com.sunyard.woopay.exchange.aspect;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.CacheConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.ApiException;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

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
		ApiRespDto response = new ApiRespDto();
		try{
			// 获取注解参数
			ApiSign apiSecurity = ((MethodSignature) point.getSignature()).getMethod().getAnnotation(ApiSign.class);
			ApiReqDto apiReqDto = (ApiReqDto) point.getArgs()[0];
			log.debug("Received request, transCode=[{}], parameters=[{}]", apiReqDto.getTransCode(),JSONUtil.toJsonStr(apiReqDto));
			log.debug("Start to verify the common parameters, transCode=[{}]", apiReqDto.getTransCode());
			apiReqDto.validateParam();
			HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
			request.getHeader("token");
			log.info("开始-》公共参数合法性校验");
			BizSysSecretKeyConf bizSysSecretKeyConf = null;

			if (apiSecurity.inSign()) {
				bizSysSecretKeyConf = readPublicKey(apiReqDto.getSourceId());
				// 验签
				validateSign(apiReqDto, apiSecurity.signKey(), bizSysSecretKeyConf.getBizPubKey());
			}
			response = (ApiRespDto) point.proceed();

			if (apiSecurity.outSign()) {
				if (bizSysSecretKeyConf == null) {
					bizSysSecretKeyConf = readPublicKey(apiReqDto.getSourceId());
				}
				// 加签
				String sign = sign(response, apiSecurity.signKey(), bizSysSecretKeyConf.getOurPriKey());
				response.setSign(sign);
			}
		}catch (Exception e) {
			log.error("业务异常：", e);
			if (e instanceof OrderPayDealException) {
				response.setCode(ApiRespCode.DEAL_BIZ_ERROR.code());
				response.setMsg(ApiRespCode.DEAL_BIZ_ERROR.msg());
				response.setSubCode(((OrderPayDealException) e).getErrCode());
				response.setSubMsg(e.getMessage());
			}else if(e instanceof ParamValidateMissException) {
				response.setCode(ApiRespCode.MISS_PARAM.code());
				response.setMsg(ApiRespCode.MISS_PARAM.msg());
				response.setSubCode(((ParamValidateMissException) e).getErrCode());
				response.setSubMsg(e.getMessage());
			}else if(e instanceof ParamValidateIllegalException){
				response.setCode(ApiRespCode.ILLEGAL_PARAM.code());
				response.setMsg(ApiRespCode.ILLEGAL_PARAM.msg());
				response.setSubCode(((ParamValidateIllegalException) e).getErrCode());
				response.setSubMsg(e.getMessage());
			}else if(e instanceof ApiException){
				response.setCode(ApiRespCode.MISS_PARAM.code());
				response.setMsg(ApiRespCode.MISS_PARAM.msg());
				response.setSubCode(((ApiException) e).getErrCode());
				response.setSubMsg(e.getMessage());
			}else{
				log.error("系统错误：", e);
				response.setCode(ApiRespCode.FAIL.code());
				response.setMsg(ApiRespCode.FAIL.msg());
				response.setSubCode("20000999");
				response.setSubMsg(e.getMessage());
			}
		}
        return response;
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
