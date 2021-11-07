package com.sunyard.woopay.exchange.service;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description RB 请求体的具体业务信息， RS: 返回对象的具体业务信息
 * @Author : diao.w
 * @Date : 2021/1/25 13:40
 * @Version : 1.0
 */
public abstract class AbstractCommonReqService<RB extends ApiReqContentDto> {

	private static Logger log = LoggerFactory.getLogger(AbstractCommonReqService.class);


	/**
	 * 请求参数合法性校验
	 *
	 * @param request
	 */
	public void validateParam(ApiReqDto<RB> request) {
		request.validateParam();
	}

	/**
	 * 业务参数合法性校验
	 *
	 * @param reqContentDto 业务数据实例
	 */
	public void validateParam(RB reqContentDto) {
		reqContentDto.validateParam();
	}

	/**
	 * 执行业务操作
	 *
	 * @param reqContentDto
	 */
	public abstract void bizValidate(ApiReqDto request, RB reqContentDto, Map<String, Object> context);

	/**
	 * 解析数据
	 *
	 * @param request
	 * @param reqContentDto
	 * @param context
	 * @return
	 */
	public abstract ApiRespDto doBiz(ApiReqDto request, RB reqContentDto, Map<String, Object> context);


	/**
	 * 业务主流程
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto service(ApiReqDto<RB> reqDto) {

		ApiRespDto response = new ApiRespDto();
		//  业务校验时查询的数据放入内存，避免重复访问数据库
		Map<String, Object> context = new HashMap<>(16);

		try {
//			log.info("开始-》公共参数合法性校验");
//			validateParam(reqDto);

			log.info("开始-》获取业务数据");
			RB reqContentDto = reqDto.getBizContent();

			// 获取到具体业务数据后，校验业务参数合法性校验
			log.info("开始-》业务参数合法性校验");
			validateParam(reqContentDto);

			// 获取到具体业务数据后，需要校验该业务是否合法
			log.info("开始-》业务合法性校验");
			bizValidate(reqDto, reqContentDto, context);

			// 业务处理模块
			log.info("开始-》具体业务处理");
			response = doBiz(reqDto, reqContentDto, context);
		} catch (Exception e) {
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
			}else{
				log.error("系统错误：", e);
				response.setCode(ApiRespCode.FAIL.code());
				response.setMsg(ApiRespCode.FAIL.msg());
				response.setSubCode("20000999");
				response.setSubMsg(e.getMessage());
			}
		}
		// 执行业务处理
		log.info("核心服务的应答信息：【{}】" , JSONObject.toJSON(response));
		return response;
	}

}
