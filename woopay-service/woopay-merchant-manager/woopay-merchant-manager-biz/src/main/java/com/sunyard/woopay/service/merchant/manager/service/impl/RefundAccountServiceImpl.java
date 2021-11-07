package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundQueryProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.RefundAccountService;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.Refund;
import com.unionpay.upyzt.resp.RefundResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/10 0010 13:46
 * @Description: 退款下账
 */
@Slf4j
@Service
public class RefundAccountServiceImpl implements RefundAccountService {

    @Override
    public ResponseDto create(RefundProvideReqDto reqDto) {
        // 封装请求参数
        Map<String, Object> params = packCreateParam(reqDto);
        log.info("退款请求体【{}】", JSONObject.toJSON(params));
        RefundResp resp = null;
        try {
            // 调用接口
            resp = Refund.create(params);
            log.info("退款响应体【{}】", JSONObject.toJSON(resp));
        } catch (UpyztException e) {
            log.error("调用云直通-退款接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());
        } catch (Exception e) {
            log.error("调用云直通-退款接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildRespData(resp, reqDto);
    }

    /**
     * 封装响应
     * @param refundResp
     * @param reqDto
     * @return
     */
    private ResponseDto buildRespData(RefundResp refundResp, RefundProvideReqDto reqDto) {
        RefundProvideRespDto provideRespDto = BeanUtils.copyProperties(refundResp, RefundProvideRespDto.class);
        provideRespDto.setRefundId(reqDto.getRefundId());
        provideRespDto.setRefBackId(reqDto.getRefBackId());
        provideRespDto.setAmount(reqDto.getAmount());
        provideRespDto.setBackRefundId(refundResp.getRefundId());
        if (StringUtils.equals(refundResp.getStatus(), "succeeded")) {
            // 成功
            provideRespDto.setRefPayBalanceAcctId(refundResp.getOrigPayBalanceAcctId());
            provideRespDto.setRefRecvBalanceAcctId(refundResp.getOrigRecvBalanceAcctId());
            provideRespDto.setStatus(UserApplyEnum.APPLY_SUCCESS.getCode());
        } else if (StringUtils.equals(refundResp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setFailReason(JSONObject.toJSONString(provideRespDto.getFailReason()));
            provideRespDto.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
        } else {
            // 处理中
            provideRespDto.setStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
        }
        provideRespDto.setOutbackData(JSONObject.toJSON(refundResp));
        return ResponseDto.successResp(provideRespDto);
    }

    /**
     * 封装请求参数
     * @param reqDto
     * @return
     */
    public Map<String, Object> packCreateParam(RefundProvideReqDto reqDto){
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("out_order_no", reqDto.getRefundId());
            params.put("sent_at", OffsetDateTime.now().toString());
            params.put("amount", NumberUtils.yuanToCentString(reqDto.getAmount()));
            params.put("orig_trade_id", reqDto.getRefBackId());
            params.put("remark", reqDto.getRemark());
        } catch (Exception e){
            log.error("组装退款下账请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "退款下账请求参数组装失败");
        }
        return params;
    }


    @Override
    public ResponseDto query(RefundQueryProvideReqDto reqDto) {
        log.info("退款查询，请求体【{}】", JSONObject.toJSON(reqDto));
        RefundResp resp = null;
        try {
            if(StringUtils.isNotEmpty(reqDto.getBackRefundId())){
                resp = Refund.retrieveById(reqDto.getBackRefundId());
            } else {
                resp = Refund.retrieveByOutOrderNo(reqDto.getBackRefundId());
            }
            log.info("退款查询，响应体【{}】", JSONObject.toJSON(resp));
        } catch (UpyztException e) {
            log.error("调用云直通-退款查询接口，数据处理失败！！！", e);
            log.error(e.getCode());
            log.error(e.getField());
            log.error(e.getIssue());
            log.error(e.toString());
            log.error(e.getMessage());
            log.error(e.getLocalizedMessage());
            String failReason = e.getIssue() != null ? "，"+e.getIssue() : "";
            return ResponseDto.failureResp(e.getCode(), e.getMessage()+failReason);
        } catch (Exception e) {
            log.error("调用云直通-退款查询接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildQueryRespData(resp, reqDto);
    }

    /**
     * 封装响应
     * @param refundResp
     * @param reqDto
     * @return
     */
    private ResponseDto buildQueryRespData(RefundResp refundResp, RefundQueryProvideReqDto reqDto) {
        RefundQueryProvideRespDto provideRespDto = BeanUtils.copyProperties(refundResp, RefundQueryProvideRespDto.class);
        provideRespDto.setRefundId(reqDto.getRefundId());
        if (StringUtils.equals(refundResp.getStatus(), "succeeded")) {
            // 成功
            provideRespDto.setRefPayBalanceAcctId(refundResp.getOrigPayBalanceAcctId());
            provideRespDto.setRefRecvBalanceAcctId(refundResp.getOrigRecvBalanceAcctId());
            provideRespDto.setBackRefundId(refundResp.getRefundId());
            provideRespDto.setAmount(NumberUtils.centToYuan(refundResp.getAmount()));
            provideRespDto.setRefBackId(refundResp.getOrigTradeId());
            provideRespDto.setStatus(UserApplyEnum.APPLY_SUCCESS.getCode());
        } else if (StringUtils.equals(refundResp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setFailReason(JSONObject.toJSONString(provideRespDto.getFailReason()));
            provideRespDto.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
        } else {
            // 处理中
            provideRespDto.setStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
        }
        provideRespDto.setOutbackData(JSONObject.toJSON(refundResp));
        return ResponseDto.successResp(provideRespDto);
    }
}
