package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.detail.DepositReqParam;
import com.sunyard.woopay.service.account.dto.detail.DepositRespParam;
import com.sunyard.woopay.service.account.dto.provide.trade.*;
import com.sunyard.woopay.service.merchant.manager.enums.PayTypeEnum;
import com.sunyard.woopay.service.merchant.manager.service.DepositsService;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.CombinedDeposit;
import com.unionpay.upyzt.model.Deposit;
import com.unionpay.upyzt.param.Extra;
import com.unionpay.upyzt.param.ProductInfo;
import com.unionpay.upyzt.resp.CombinedDepositResp;
import com.unionpay.upyzt.resp.DepositResp;
import com.unionpay.upyzt.resp.DepositResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 13:56
 * @Description: TODO
 */
@Slf4j
@Service
public class DepositsServiceImpl implements DepositsService {

    @Override
    public ResponseDto create(DepositsProvideReqDto reqDto) {
        // 封装请求参数
        Map<String, Object> params = packCreateParam(reqDto);
        log.info("支付充值请求体【{}】", JSONObject.toJSON(params));
        DepositResp resp = null;
        try {
            // 调用接口
            resp = Deposit.create(params);
            log.info("支付充值响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-支付充值接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-支付充值接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildRespData(resp, reqDto);
    }

    /**
     * 封装响应
     * @param depositResp
     * @param reqDto
     * @return
     */
    private ResponseDto buildRespData(DepositResp depositResp, DepositsProvideReqDto reqDto) {
        DepositsProvideRespDto provideRespDto = BeanUtils.copyProperties(depositResp, DepositsProvideRespDto.class);
        provideRespDto.setDepositId(depositResp.getDepositId());
        provideRespDto.setReqOrderId(depositResp.getOutOrderNo());
        provideRespDto.setMetadata(JSONObject.toJSONString(depositResp));
        if (StringUtils.equals(depositResp.getStatus(), "succeeded")) {
            // 成功
            provideRespDto.setAmount(reqDto.getAmount());
            provideRespDto.setBalanceAcctId(depositResp.getBalanceAcctId());
            provideRespDto.setBackSeqId(reqDto.getBackSeqId());
            provideRespDto.setGateBankId(reqDto.getGateBankId());
            provideRespDto.setStatus(AcctStatusEnum.SUCCESS.getCode());

        } else if (StringUtils.equals(depositResp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setReason(JSONObject.toJSONString(depositResp.getReason()));
            provideRespDto.setStatus(AcctStatusEnum.FAIL.getCode());

        } else {
            // 处理中
            provideRespDto.setStatus(AcctStatusEnum.EXECUTE.getCode());
        }
        provideRespDto.setOutbackData(JSONObject.toJSON(depositResp));
        return ResponseDto.successResp(provideRespDto);
    }


    /**
     * 封装请求参数
     * @param reqDto
     * @return
     */
    public Map<String, Object> packCreateParam(DepositsProvideReqDto reqDto){
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("out_order_no", reqDto.getReqOrderId());
            params.put("sent_at", OffsetDateTime.now().toString());
            params.put("amount", NumberUtils.yuanToCentString(reqDto.getAmount()));
            params.put("balance_acct_id", reqDto.getBalanceId());
            params.put("deposit_type", reqDto.getDepositType());
            params.put("payment_type", PayTypeEnum.getMsg(reqDto.getGateBankId())==null?reqDto.getGateBankId():PayTypeEnum.getMsg(reqDto.getGateBankId()));
            params.put("payment_trade_no", reqDto.getBackSeqId());
            params.put("payment_succeeded_at", convertDateTime(reqDto.getBackSeqTime()).toString());
            params.put("remark", "");
            params.put("metadata", reqDto.getMetadata());
            Extra extra = new Extra();
            List<ProductInfo> productInfos = reqDto.getExtra().getProductInfos()
                    .stream()
                    .map(obj -> {
                        ProductInfo productInfo = new ProductInfo();
                        productInfo.setOrderAmount(NumberUtils.yuanToCent(obj.getOrderAmount()));
                        productInfo.setOrderNo(obj.getOrderNo());
                        productInfo.setProductCount(Integer.valueOf(obj.getProductCount()));
                        productInfo.setProductName(obj.getProductName());
                        return productInfo;
                    }).collect(Collectors.toList());
            extra.setProductInfos(productInfos);
            params.put("extra", extra);

        } catch (Exception e){
            log.error("组装支付充值请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "支付充值请求参数组装失败");
        }
        return params;
    }

    public static OffsetDateTime convertDateTime(String dateTime) {
        String text = DateUtils.toDateStr(dateTime);
        LocalDateTime localDateTime = LocalDateTime
                .parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return OffsetDateTime.of(localDateTime, ZoneId.systemDefault().getRules().getOffset(localDateTime));
    }

    @Override
    public ResponseDto combinedCreate(CombinedDepositsProvideReqDto reqDto) {
        // 封装请求参数
        Map<String, Object> params = packCombinedCreateParam(reqDto);
        log.info("合并支付充值请求体【{}】", JSONObject.toJSON(params));
        CombinedDepositResp resp = null;
        try {
            // 调用接口
            resp = CombinedDeposit.create(params);
            log.info("合并支付充值响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-合并支付充值接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-合并支付充值接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildCombinedRespData(resp, reqDto);
    }

    /**
     * 封装请求参数
     * @param reqDto
     * @return
     */
    public Map<String, Object> packCombinedCreateParam(CombinedDepositsProvideReqDto reqDto){
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("combined_out_order_no", reqDto.getCombinedReqOrderId());
            params.put("sent_at", OffsetDateTime.now().toString());
            params.put("deposit_type", reqDto.getDepositType());
            params.put("payment_type", reqDto.getGateBankId());
            params.put("payment_trade_no", reqDto.getBackSeqId());
            params.put("payment_succeeded_at", convertDateTime(reqDto.getBackSeqTime()).toString());

            // 明细数据
            List<Map<String, Object>> depositParams = new ArrayList<>(1);
            for(DepositReqParam depositParam : reqDto.getDepositParams()){
                Map<String, Object> map = new HashMap<>();
                BigDecimal actualAmount= depositParam.getActualAmount() == null ? BigDecimal.ZERO : depositParam.getActualAmount();
                BigDecimal feeAmount= depositParam.getFeeAmount() == null ? BigDecimal.ZERO : depositParam.getFeeAmount();

                BigDecimal amount = actualAmount.add(feeAmount);
                long amt = NumberUtils.yuanToCent(amount);
                log.info("amount：{}", amt);

                map.put("amount", NumberUtils.yuanToCent(amount));
                map.put("balance_acct_id", depositParam.getBalanceAcctId());
                map.put("out_order_no", depositParam.getSrcMchTransId());
                if(StringUtils.isNotEmpty(depositParam.getRemark())){
                    map.put("remark", depositParam.getRemark());
                }
                Extra extra = new Extra();
                List<ProductInfo> productInfos = depositParam.getExtra().getProductInfos()
                        .stream()
                        .map(obj -> {
                            ProductInfo productInfo = new ProductInfo();
                            long amt1 = NumberUtils.yuanToCent(obj.getOrderAmount());
                            log.info("amount：{}", amt1);
                            productInfo.setOrderAmount(NumberUtils.yuanToCent(obj.getOrderAmount()));
                            productInfo.setOrderNo(obj.getOrderNo());
                            productInfo.setProductCount(Integer.valueOf(obj.getProductCount()));
                            productInfo.setProductName(obj.getProductName());
                            return productInfo;
                        }).collect(Collectors.toList());
                extra.setProductInfos(productInfos);
                map.put("extra", extra);

                depositParams.add(map);
            }
            params.put("deposit_params", depositParams);

        } catch (Exception e){
            log.error("组装合并支付充值请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "合并支付充值请求参数组装失败");
        }
        return params;
    }

    /**
     * 封装响应
     * @param combinedDepositResp
     * @param reqDto
     * @return
     */
    private ResponseDto buildCombinedRespData(CombinedDepositResp combinedDepositResp, CombinedDepositsProvideReqDto reqDto) {

        CombinedDepositsProvideRespDto provideRespDto = BeanUtils
                .copyProperties(combinedDepositResp, CombinedDepositsProvideRespDto.class);
        provideRespDto.setCombinedReqOrderId(reqDto.getCombinedReqOrderId());
        provideRespDto.setCombinedDepositId(combinedDepositResp.getCombinedDepositId());
        provideRespDto.setOutbackData(JSONObject.toJSON(combinedDepositResp));
        switch (combinedDepositResp.getStatus()){
            case "succeeded":
                // 成功
                provideRespDto.setStatus(AcctStatusEnum.SUCCESS.getCode());
                break;
            case "partially_succeeded":
                // 部分成功
                provideRespDto.setStatus(AcctStatusEnum.PARTIALLY_SUCCEE.getCode());
                break;
            case "failed":
                provideRespDto.setStatus(AcctStatusEnum.FAIL.getCode());
                break;
            default:
                // 处理中
                provideRespDto.setStatus(AcctStatusEnum.EXECUTE.getCode());
                break;
        }
        // 处理返回结果数据
        List<DepositRespParam> depositResults =
                handlerDepositResults(combinedDepositResp.getDepositResults(), reqDto.getDepositParams());

        provideRespDto.setDepositResults(depositResults);
        return ResponseDto.successResp(provideRespDto);
    }

    private List<DepositRespParam> handlerDepositResults(List<DepositResult> depositResults, List<DepositReqParam> depositReqParams) {
        // 返回结果集
        List<DepositRespParam> depositRespParams = new ArrayList<>();
        for(DepositReqParam depositReqParam : depositReqParams){
            // 转换为返回结果
            DepositRespParam depositRespParam = BeanUtils.copyProperties(depositReqParam, DepositRespParam.class);
            for (int i = 0; i < depositResults.size(); i++) {
                // 判断是否为同一笔子订单
                if(StringUtils.equals(depositReqParam.getSrcMchTransId(), depositResults.get(i).getOutOrderNo())){

                    switch (depositResults.get(i).getStatus()){
                        case "succeeded":
                            depositRespParam.setDepositId(depositResults.get(i).getDepositId());
                            depositRespParam.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            break;
                        case "processing":
                            depositRespParam.setDepositId(depositResults.get(i).getDepositId());
                            depositRespParam.setStatus(AcctStatusEnum.EXECUTE.getCode());
                            break;
                        case "failed":
                            depositRespParam.setDepositId(depositResults.get(i).getDepositId());
                            depositRespParam.setStatus(AcctStatusEnum.FAIL.getCode());
                            depositRespParam.setReason(depositResults.get(i).getReason());
                            break;
                        default:
                            break;
                    }
                }
            }
            depositRespParams.add(depositRespParam);
        }
        return depositRespParams;
    }


    @Override
    public ResponseDto combinedQuery(CombinedDepositsQueryProvideReqDto reqDto) {

        log.info("合并支付充值结果查询，请求体【{}】", JSONObject.toJSON(reqDto));
        CombinedDepositResp resp = null;
        try {

            if(StringUtils.isNotEmpty(reqDto.getCombinedDepositId())){
                resp = CombinedDeposit.retrieveById(reqDto.getCombinedDepositId());
            } else {
                resp = CombinedDeposit.retrieveByOutOrderNo(reqDto.getCombinedReqOrderId());
            }
            log.info("合并支付充值结果查询，响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-合并支付充值查询接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-合并支付充值结果查询接口，发送请求失败！！！", e);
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
    private ResponseDto buildQueryRespData(CombinedDepositResp resp, CombinedDepositsQueryProvideReqDto reqDto) {

        CombinedDepositsQueryProvideRespDto provideRespDto = BeanUtils.copyProperties(resp, CombinedDepositsQueryProvideRespDto.class);
        provideRespDto.setCombinedDepositId(resp.getCombinedDepositId());
        provideRespDto.setCombinedReqOrderId(reqDto.getCombinedReqOrderId());
        provideRespDto.setMetadata(JSONObject.toJSONString(resp.getMetadata()));

        switch (resp.getStatus()){
            case "succeeded":
                provideRespDto.setStatus(AcctStatusEnum.SUCCESS.getCode());
                break;

            case "partially_succeeded":
                provideRespDto.setStatus(AcctStatusEnum.PARTIALLY_SUCCEE.getCode());
                break;

            case "failed":
                provideRespDto.setStatus(AcctStatusEnum.FAIL.getCode());
                break;

            default:
                provideRespDto.setStatus(AcctStatusEnum.EXECUTE.getCode());
                break;
        }

        List<DepositRespParam> depositRespParams = handlerSubDepositResult(resp.getDepositResults());
        provideRespDto.setDepositResults(depositRespParams);

        provideRespDto.setOutbackData(JSONObject.toJSON(resp));
        return ResponseDto.successResp(provideRespDto);
    }

    /**
     * 处理子单明细
     * @param depositResults
     * @return
     */
    private List<DepositRespParam> handlerSubDepositResult(List<DepositResult> depositResults){
        // 处理返回子单明细
        List<DepositRespParam> depositRespParams = depositResults
            .stream()
            .map(obj -> {
                DepositRespParam depositRespParam = new DepositRespParam();
                BeanUtils.copyProperties(obj, DepositRespParam.class);
                depositRespParam.setDepositId(obj.getDepositId());
                depositRespParam.setSrcMchTransId(obj.getOutOrderNo());
                depositRespParam.setBalanceAcctId(obj.getBalanceAcctId());
                depositRespParam.setAmount(NumberUtils.centToYuan(obj.getAmount()));
                depositRespParam.setBackSeqId(obj.getPaymentTradeNo());
                depositRespParam.setGateBankId(obj.getPaymentType());
                depositRespParam.setSrcMchTransId(obj.getOutOrderNo());

                switch (obj.getStatus()){
                    case "succeeded":
                        depositRespParam.setStatus(AcctStatusEnum.SUCCESS.getCode());
                        break;
                    case "processing":
                        depositRespParam.setStatus(AcctStatusEnum.EXECUTE.getCode());
                        break;
                    case "failed":
                        depositRespParam.setStatus(AcctStatusEnum.FAIL.getCode());
                        depositRespParam.setReason(obj.getReason());
                        break;
                    default:
                        break;
                }
                return depositRespParam;

        }).collect(Collectors.toList());

        return depositRespParams;
    }

}
