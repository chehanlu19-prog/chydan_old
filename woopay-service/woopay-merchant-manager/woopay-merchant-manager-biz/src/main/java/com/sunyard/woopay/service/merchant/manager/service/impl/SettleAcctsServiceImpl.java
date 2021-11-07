package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsDeleteProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsQueryUserProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res.SettleAcctDeleteRes;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res.SettleAcctListRes;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res.SettleAcctRes;
import com.sunyard.woopay.service.merchant.manager.service.SettleAcctsService;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.SettleAcct;
import com.unionpay.upyzt.resp.SettleAcctDeleteResp;
import com.unionpay.upyzt.resp.SettleAcctListResp;
import com.unionpay.upyzt.resp.SettleAcctResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 16:00
 */
@Slf4j
@Service
public class SettleAcctsServiceImpl implements SettleAcctsService {

	@Override
	public ResponseDto<SettleAcctRes> settleAccts(SettleAcctsProvideReqDto req) {
		// 封装请求参数
		Map<String, Object> params = packParamSettleAccts(req);
		log.info("新增绑定账户请求体【{}】", JSONObject.toJSON(params));
		SettleAcctResp resp = null;
		try {
			// 调用接口
			resp = SettleAcct.create(params);
			log.info("新增绑定账户响应体【{}】", JSONObject.toJSON(resp));

		} catch (UpyztException e) {
			log.error("调用云直通-新增绑定账户接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-新增绑定账户接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
		// 封装返回
		return buildRespDataSettleAccts(resp);
	}

	private Map<String, Object> packParamSettleAccts(SettleAcctsProvideReqDto req) {
		Map<String, Object> params;
		try {
			params = BeanUtils.toMap(req);
		} catch (Exception e) {
			log.error("组装创建新增绑定账户请求参数，处理异常错误", e);
			throw new ParamValidateMissException("request params error", "新增绑定账户请求参数组装失败");
		}
		return params;
	}
	/**
	 * 封装响应
	 * @param resp
	 * @return
	 */
	private ResponseDto buildRespDataSettleAccts(SettleAcctResp resp) {
		SettleAcctRes res = BeanUtils.copyProperties(resp, SettleAcctRes.class);
		return ResponseDto.successResp(res);
	}

	@Override
	public ResponseDto<SettleAcctResp> settleAcctsSysQuery(SettleAcctsQueryProvideReqDto req) {
		// 封装请求参数
		log.info("绑定账户查询请求体【{}】", JSONObject.toJSON(req));
		SettleAcctResp resp = null;
		try {
			// 调用接口
			if(!StringUtils.isEmpty(req.getSettleAcctId())){
				 resp = SettleAcct.retrieveById(req.getSettleAcctId());
			}else {
				 resp = SettleAcct.retrieveByOutRequestNo(req.getOutRequestNo());
			}
			log.info("绑定账户查询响应体【{}】", JSONObject.toJSON(resp));

		} catch (UpyztException e) {
			log.error("调用云直通-绑定账户查询接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());

		} catch (Exception e) {
			log.error("调用云直通-绑定账户查询接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
		// 封装返回
		return buildRespDataSettleAccts(resp);
	}

//	@Override
//	public ResponseDto<SettleAcctResp> settleAcctsOutQuery(SettleAcctsQueryReq req) {
//		return null;
//	}

	@Override
	public ResponseDto<SettleAcctListResp> settleAcctsUserIdQuery(SettleAcctsQueryUserProvideReqDto req) {
		// 封装请求参数
		Map<String, Object> params = packParamSettleAcctsUserIdQuery(req);
		log.info("绑定账户查询（用户 ID）请求体【{}】", JSONObject.toJSON(params));
		SettleAcctListResp resp = null;
		try {
			// 调用接口
			resp = SettleAcct.retrieveByUserId(params);
			log.info("绑定账户查询（用户 ID）响应体【{}】", JSONObject.toJSON(resp));

		} catch (UpyztException e) {
			log.error("调用云直通-绑定账户查询（用户 ID）接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-绑定账户查询（用户 ID）接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
		// 封装返回
		return buildRespDataSettleAcctsUserIdQuery(resp);
	}
	private Map<String, Object> packParamSettleAcctsUserIdQuery(SettleAcctsQueryUserProvideReqDto req) {
		Map<String, Object> params;
		try {
			params = BeanUtils.toMap(req);
		} catch (Exception e) {
			log.error("组装创建绑定账户查询（用户 ID）请求参数，处理异常错误", e);
			throw new ParamValidateMissException("request params error", "绑定账户查询（用户 ID）请求参数组装失败");
		}
		return params;
	}
	/**
	 * 封装响应
	 * @param resp
	 * @return
	 */
	private ResponseDto buildRespDataSettleAcctsUserIdQuery(SettleAcctListResp resp) {
		SettleAcctListRes res = BeanUtils.copyProperties(resp, SettleAcctListRes.class);
		return ResponseDto.successResp(res);
	}

	@Override
	public ResponseDto<SettleAcctDeleteResp> settleAcctsDelete(SettleAcctsDeleteProvideReqDto req) {

		log.info("绑定账户查询（用户 ID）请求体【{}】", JSONObject.toJSON(req));
		SettleAcctDeleteResp resp = null;
		try {
			// 调用接口
			resp = SettleAcct.removeById(req.getSettleAcctId());
			log.info("绑定账户查询（用户 ID）响应体【{}】", JSONObject.toJSON(resp));

		} catch (UpyztException e) {
			log.error("调用云直通-绑定账户查询（用户 ID）接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-绑定账户查询（用户 ID）接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
		// 封装返回
		return buildRespDataSettleAcctsDelete(resp);
	}
	/**
	 * 封装响应
	 * @param resp
	 * @return
	 */
	private ResponseDto buildRespDataSettleAcctsDelete(SettleAcctDeleteResp resp) {
		SettleAcctDeleteRes res = BeanUtils.copyProperties(resp, SettleAcctDeleteRes.class);
		return ResponseDto.successResp(res);
	}
}
