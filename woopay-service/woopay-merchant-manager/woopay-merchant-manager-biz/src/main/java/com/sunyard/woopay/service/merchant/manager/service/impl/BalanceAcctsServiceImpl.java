package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.*;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.*;
import com.sunyard.woopay.service.merchant.manager.service.BalanceAcctsService;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.BalanceAcct;
import com.unionpay.upyzt.model.BalanceAcctFreeze;
import com.unionpay.upyzt.resp.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author hongfu
 * @version 1.0
 * @Description: TODO
 */
@Slf4j
@Service
public class BalanceAcctsServiceImpl implements BalanceAcctsService {

    @Override
    public ResponseDto create(BalanceAcctsProvideReqDto reqDto) {
        // 封装请求参数
        Map<String, Object> params = packCreateParam(reqDto);
        log.info("创建电子账簿请求体【{}】", JSONObject.toJSON(params));
		BalanceAcctStoreResp resp = null;
        try {
            // 调用接口
            resp = BalanceAcct.create(params);
            log.info("创建电子账簿响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-创建电子账簿接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-创建电子账簿接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildRespData(resp);
    }

    /**
     * 封装响应
     * @param balanceAcctStoreResp
     * @return
     */
    private ResponseDto buildRespData(BalanceAcctStoreResp balanceAcctStoreResp) {
		BalanceAcctsProvideResDto provideRespDto = BeanUtils.copyProperties(balanceAcctStoreResp, BalanceAcctsProvideResDto.class);
        return ResponseDto.successResp(provideRespDto);
    }

    /**
     * 封装请求参数
     * @param reqDto
     * @return
     */
    public Map<String, Object> packCreateParam(BalanceAcctsProvideReqDto reqDto){
        Map<String, Object> params;
        try {
			params = BeanUtils.toMap(reqDto);
        } catch (Exception e){
            log.error("组装创建创建电子账簿请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "创建电子账簿请求参数组装失败");
        }
        return params;
    }

    @Override
    public ResponseDto balanceAcctsSysQuery(BalanceAcctsQuerySysProvideReqDto reqDto) {
        // 封装请求参数
        log.info("电子账簿系统查询请求体【{}】", JSONObject.toJSON(reqDto.getBalanceAcctId()));
		BalanceAcctResp resp = null;
        try {
        	resp = BalanceAcct.retrieveById(reqDto.getBalanceAcctId());
            log.info("电子账簿系统查询响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-电子账簿系统查询接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-电子账簿系统查询接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildCombinedRespData(resp);
    }


    /**
     * 封装响应
     * @param balanceAcctResp
     * @return
     */
    private ResponseDto buildCombinedRespData(BalanceAcctResp balanceAcctResp) {
		BalanceAcctRespDto balanceAcctRespDto = BeanUtils.copyProperties(balanceAcctResp, BalanceAcctRespDto.class);
        return ResponseDto.successResp(balanceAcctRespDto);
    }


    @Override
    public ResponseDto balanceAcctsOutQuery(BalanceAcctsQueryUserProvideReqDto reqDto) {

        log.info("电子账簿用户查询，请求体【{}】", JSONObject.toJSON(reqDto));
		BalanceAcctListResp resp = null;
        try {
			resp = BalanceAcct.retrieveByUserId(BeanUtils.toMap(reqDto));
            log.info("电子账簿用户查询，响应体【{}】", JSONObject.toJSON(resp));
        } catch (UpyztException e) {
            log.error("调用云直通-合并电子账簿查询接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-电子账簿用户查询接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildQueryRespData(resp);
    }

	/**
	 * 封装响应
	 * @param resp
	 * @return
	 */
	private ResponseDto buildQueryRespData(BalanceAcctListResp resp) {
		BalanceAcctListRespDto balanceAcctListRespDto = BeanUtils.copyProperties(resp, BalanceAcctListRespDto.class);
		return ResponseDto.successResp(balanceAcctListRespDto);
	}


	@Override
	public ResponseDto<BalanceAcctFreezeRespDto> freeze(FreezeProvideReqDto reqDto) {
		log.info("电子账簿冻结解冻，请求体【{}】", JSONObject.toJSON(reqDto));
		BalanceAcctFreezeResp res = null;
		try {
			res= BalanceAcctFreeze.create(BeanUtils.toMap(reqDto));
			log.info("电子账簿冻结解冻，响应体【{}】", JSONObject.toJSON(res));
		} catch (UpyztException e) {
			log.error("调用云直通-合并电子账簿查询接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());

		} catch (Exception e) {
			log.error("调用云直通-电子账簿冻结解冻接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
		// 封装返回
		return buildFreezeRespData(res);
	}

	@Override
	public ResponseDto<BalanceAcctFreezeRespDto> freezeSysQuery(FreezeQueryProvideReqDto reqDto) {
		log.info("电子账簿冻结解冻查询，请求体【{}】", JSONObject.toJSON(reqDto));
		BalanceAcctFreezeResp res = null;
		try {
			if(StringUtils.isEmpty(reqDto.getBalanceAcctFreezeId())){
				 res = BalanceAcctFreeze.retrieveById(reqDto.getBalanceAcctFreezeId());
			}else{
				 res = BalanceAcctFreeze.retrieveByOutRequestNo(reqDto.getOutRequestNo());
			}
			log.info("电子账簿冻结解冻查询，响应体【{}】", JSONObject.toJSON(res));
		} catch (UpyztException e) {
			log.error("调用云直通-合并电子账簿查询接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-电子账簿冻结解冻查询接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}

		// 封装返回
		return buildFreezeRespData(res);
	}

	@Override
	public ResponseDto<BalanceAcctDeleteRespDto> balanceAcctsCancel(BalanceAcctsCancelPrivideReqDto reqDto) {

		log.info("电子账簿注销，请求体【{}】", JSONObject.toJSON(reqDto));
		BalanceAcctDeleteResp res = null;
		try {
			 res = BalanceAcct.removeById(reqDto.getBalanceAcctId());
			log.info("电子账簿注销，响应体【{}】", JSONObject.toJSON(res));
		} catch (UpyztException e) {
			log.error("调用云直通-合并电子账簿查询接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-电子账簿注销接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}

		// 封装返回
		return buildBalanceAcctsCancelRespData(res);
	}

	/**
	 * 封装响应
	 * @param resp
	 * @return
	 */
	private ResponseDto buildFreezeRespData(BalanceAcctFreezeResp resp) {
		BalanceAcctFreezeRespDto balanceAcctFreezeRespDto = BeanUtils.copyProperties(resp, BalanceAcctFreezeRespDto.class);
		return ResponseDto.successResp(balanceAcctFreezeRespDto);
	}

	/**
	 * 封装响应
	 * @param resp
	 * @return
	 */
	private ResponseDto buildBalanceAcctsCancelRespData(BalanceAcctDeleteResp resp) {
		BalanceAcctDeleteRespDto balanceAcctFreezeRespDto = BeanUtils.copyProperties(resp, BalanceAcctDeleteRespDto.class);
		return ResponseDto.successResp(balanceAcctFreezeRespDto);
	}

}
