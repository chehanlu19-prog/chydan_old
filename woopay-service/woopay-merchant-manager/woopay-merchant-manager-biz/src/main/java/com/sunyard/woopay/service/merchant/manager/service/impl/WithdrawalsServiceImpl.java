package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsQueryProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.WithdrawalsService;
import com.unionpay.upyzt.Upyzt;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.Withdrawal;
import com.unionpay.upyzt.resp.WithdrawalResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/25 0025 14:20
 * @Description: TODO
 */
@Slf4j
@Service
public class WithdrawalsServiceImpl implements WithdrawalsService {

    @Override
    public ResponseDto create(WithdrawalsProvideReqDto req) {
        // 封装请求参数
        Map<String, Object> params = packCreateParam(req);
        log.info("提现创建请求体【{}】", JSONObject.toJSON(params));
        WithdrawalResp resp = null;
        try {
            // 调用接口
            System.out.println("------- 提现 -------");
            resp = Withdrawal.create(params);
            log.info("提现创建响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-提现创建接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-提现创建接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildRespData(resp, req);
    }

    /**
     * 封装响应
     * @param resp
     * @param reqDto
     * @return
     */
    private ResponseDto buildRespData(WithdrawalResp resp, WithdrawalsProvideReqDto reqDto) {

        WithdrawalsProvideRespDto provideRespDto = BeanUtils.copyProperties(resp, WithdrawalsProvideRespDto.class);
        provideRespDto.setWithdrawalId(resp.getWithdrawalId());
        provideRespDto.setReqOrderId(reqDto.getReqOrderId());
        provideRespDto.setMetadata(JSONObject.toJSONString(resp.getMetadata()));
        provideRespDto.setBalanceAcctId(reqDto.getBalanceId());

        if (StringUtils.equals(resp.getStatus(), "succeeded")) {
            // 成功
            provideRespDto.setAmount(reqDto.getAmount());
            provideRespDto.setBusinessType(resp.getBusinessType());
            provideRespDto.setBankMemo(reqDto.getBankMemo());
            provideRespDto.setStatus(AcctStatusEnum.SUCCESS.getCode());

        } else if (StringUtils.equals(resp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setReason(JSONObject.toJSONString(resp.getReason()));
            provideRespDto.setStatus(AcctStatusEnum.FAIL.getCode());

        } else {
            // 处理中
            provideRespDto.setStatus(AcctStatusEnum.EXECUTE.getCode());
        }

        provideRespDto.setOutbackData(JSONObject.toJSON(resp));
        return ResponseDto.successResp(provideRespDto);
    }


    /**
     * 封装请求参数
     * @param reqDto
     * @return
     */
    public Map<String, Object> packCreateParam(WithdrawalsProvideReqDto reqDto){
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("out_order_no", reqDto.getReqOrderId());
            params.put("sent_at", OffsetDateTime.now().toString());
            params.put("amount", NumberUtils.yuanToCentString(reqDto.getAmount()));
            params.put("service_fee", NumberUtils.yuanToCentString(reqDto.getFeeAmount()));
            params.put("balance_acct_id", reqDto.getBalanceId());
            params.put("bank_acct_no", Upyzt.encryptField(reqDto.getBankAcctNo()));
            params.put("password", Upyzt.encryptField(reqDto.getPassword()));
            params.put("remark", reqDto.getRemark());
            params.put("bank_memo", reqDto.getBankMemo());

            // 以下参数绑定账户无需填写，提现到非绑定账户时必填
            /*params.put("bank_acct_type", reqDto.getBankAcctType());
            params.put("bank_branch_code", reqDto.getBankBranchCode());
            params.put("bank_code", reqDto.getBankCode());
            params.put("name", Upyzt.encryptField(reqDto.getName()));*/

            // 仅提现到个人非绑定账户时必填
            /*params.put("mobile_number", Upyzt.encryptField(reqDto.getMobileNumber()));
            params.put("service_fee", NumberUtils.yuanToCentString(reqDto.getFeeAmount()));
            params.put("metadata", reqDto.getMetadata());*/

        } catch (Exception e){
            log.error("组装提现创建请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "提现创建请求参数组装失败");
        }
        return params;
    }

    @Override
    public ResponseDto query(WithdrawalsQueryProvideReqDto reqDto) {

        log.info("提现结果查询，请求体【{}】", JSONObject.toJSON(reqDto));
        WithdrawalResp resp = null;
        try {
            if(StringUtils.isNotEmpty(reqDto.getWithdrawalId())){
                resp = Withdrawal.retrieveById(reqDto.getWithdrawalId());
            } else {
                resp = Withdrawal.retrieveByOutOrderNo(reqDto.getReqOrderId());
            }
            log.info("提现结果查询，响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-提现结果查询接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-提现结果查询接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }

        // 封装返回
        return buildQueryRespData(resp, reqDto);
    }

    /**
     * 封装响应
     * @param resp
     * @param reqDto
     * @return
     */
    private ResponseDto buildQueryRespData(WithdrawalResp resp, WithdrawalsQueryProvideReqDto reqDto) {

        WithdrawalsProvideRespDto provideRespDto = BeanUtils.copyProperties(resp, WithdrawalsProvideRespDto.class);
        provideRespDto.setWithdrawalId(resp.getWithdrawalId());
        provideRespDto.setReqOrderId(reqDto.getReqOrderId());
        provideRespDto.setMetadata(JSONObject.toJSONString(resp.getMetadata()));
        provideRespDto.setBalanceAcctId(resp.getBalanceAcctId());

        if (StringUtils.equals(resp.getStatus(), "succeeded")) {
            // 成功
            provideRespDto.setAmount(NumberUtils.centToYuan(resp.getAmount()));
            provideRespDto.setFeeAmount(NumberUtils.centToYuan(resp.getServiceFee()));
            provideRespDto.setBusinessType(resp.getBusinessType());
            provideRespDto.setBankMemo(resp.getBankMemo());
            provideRespDto.setStatus(AcctStatusEnum.SUCCESS.getCode());

        } else if (StringUtils.equals(resp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setReason(JSONObject.toJSONString(resp.getReason()));
            provideRespDto.setStatus(AcctStatusEnum.FAIL.getCode());

        } else {
            // 处理中
            provideRespDto.setStatus(AcctStatusEnum.EXECUTE.getCode());
        }

        provideRespDto.setOutbackData(JSONObject.toJSON(resp));
        return ResponseDto.successResp(provideRespDto);
    }
}
