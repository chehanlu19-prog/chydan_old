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
import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentParam;
import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentResult;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeDepositProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeDepositProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeQueryProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.GuaranteeService;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.CombinedGuaranteeDeposit;
import com.unionpay.upyzt.param.Extra;
import com.unionpay.upyzt.param.ProductInfo;
import com.unionpay.upyzt.resp.CombinedGuaranteeDepositResp;
import com.unionpay.upyzt.resp.GuaranteeDepositResult;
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
 * Created by Administrator on 2021/4/2 0002.
 */
@Slf4j
@Service
public class GuaranteeServiceImpl implements GuaranteeService {

    @Override
    public ResponseDto combinedCreate(CombinedGuaranteeDepositProvideReqDto reqDto) {
        // 组装数据
        Map<String, Object> params = buildReqParams(reqDto);
        log.info("合并支付担保下单，请求体【{}】", JSONObject.toJSON(params));
        CombinedGuaranteeDepositResp resp = null;
        try {
            // 调用接口发起
            resp = CombinedGuaranteeDeposit.create(params);
            log.info("合并支付担保下单，响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-合并支付担保下单接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-合并支付担保下单接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 返回响应
        return buildRespData(resp, reqDto);
    }

    /**
     * 封装返回
     * @param depositResp
     * @param reqDto
     * @return
     */
    private ResponseDto buildRespData(CombinedGuaranteeDepositResp depositResp, CombinedGuaranteeDepositProvideReqDto reqDto) {

        CombinedGuaranteeDepositProvideRespDto provideRespDto = BeanUtils
                .copyProperties(depositResp, CombinedGuaranteeDepositProvideRespDto.class);
        provideRespDto.setReqOrderId(reqDto.getReqOrderId());
        provideRespDto.setRefBackOrderId(depositResp.getCombinedGuaranteeDepositId());
        provideRespDto.setOutbackData(JSONObject.toJSON(depositResp));
        switch (depositResp.getStatus()){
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
        List<GuaranteePaymentResult> guaranteePaymentResults =
                handleGuaranteePaymentDetails(depositResp.getGuaranteeDepositResults(), reqDto.getGuaranteePaymentParams());

        provideRespDto.setGuaranteePaymentResults(guaranteePaymentResults);
        return ResponseDto.successResp(provideRespDto);
    }

    /**
     * 处理合单明细
     * @param guaranteeDepositResults
     * @param guaranteePaymentDetails
     * @return
     */
    private List<GuaranteePaymentResult> handleGuaranteePaymentDetails(List<GuaranteeDepositResult> guaranteeDepositResults,
                                                                       List<GuaranteePaymentParam> guaranteePaymentDetails){
        List<GuaranteePaymentResult> guaranteePaymentResults = new ArrayList<>();
        // 处理结果数据
        for(GuaranteePaymentParam guaranteePaymentDetail : guaranteePaymentDetails){
            // 转换为返回结果
            GuaranteePaymentResult guaranteePaymentResult = BeanUtils
                    .copyProperties(guaranteePaymentDetail, GuaranteePaymentResult.class);
            for (int i = 0; i < guaranteeDepositResults.size(); i++) {
                if(StringUtils.equals(guaranteePaymentDetail.getSrcMchTransId(), guaranteeDepositResults.get(i).getOutOrderNo())){
                    switch (guaranteeDepositResults.get(i).getStatus()){
                        case "succeeded":
                            guaranteePaymentResult.setGuaranteeDepositId(guaranteeDepositResults.get(i).getGuaranteeDepositId());
                            guaranteePaymentResult.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            break;
                        case "processing":
                            guaranteePaymentResult.setGuaranteeDepositId(guaranteeDepositResults.get(i).getGuaranteeDepositId());
                            guaranteePaymentResult.setStatus(AcctStatusEnum.EXECUTE.getCode());
                            break;
                        case "failed":
                            guaranteePaymentResult.setGuaranteeDepositId(guaranteeDepositResults.get(i).getGuaranteeDepositId());
                            guaranteePaymentResult.setStatus(AcctStatusEnum.FAIL.getCode());
                            guaranteePaymentDetail.setSrcMchTransId(guaranteeDepositResults.get(i).getReason());
                            break;
						default:
							break;
                    }
                }
            }
            guaranteePaymentResults.add(guaranteePaymentResult);
        }
        return guaranteePaymentResults;
    }

    /**
     * 组装请求参数
     *
     * @param req
     * @return
     */
    private Map<String, Object> buildReqParams(CombinedGuaranteeDepositProvideReqDto req) {
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("combined_out_order_no", req.getReqOrderId());
            params.put("sent_at", OffsetDateTime.now().toString());
            // 充值类型
            params.put("deposit_type", req.getDepositType());
            // 支付通道类型编码，通过网关银行转换
            params.put("payment_type", req.getGateBankId());
            params.put("payment_trade_no", req.getBackSeqId());
            params.put("payment_succeeded_at", convertDateTime(req.getBackSeqTime()).toString());// DateUtils.parseByYmdhms(req.getBackSeqTime())

            // 支付担保下单明细
            List<Map<String, Object>> guaranteeDepositParams = new ArrayList<>(1);
            for(GuaranteePaymentParam guaranteeDepositReq : req.getGuaranteePaymentParams()){
                Map<String, Object> guaranteeDepositParam = new HashMap<>();
                BigDecimal actualAmount= guaranteeDepositReq.getActualAmount() == null ? BigDecimal.ZERO : guaranteeDepositReq.getActualAmount();
                BigDecimal feeAmount= guaranteeDepositReq.getFeeAmount() == null ? BigDecimal.ZERO : guaranteeDepositReq.getFeeAmount();
                BigDecimal amount = actualAmount.add(feeAmount);
                long amt = NumberUtils.yuanToCent(amount);
                log.info("amount：{}", amt);
                guaranteeDepositParam.put("amount", NumberUtils.yuanToCent(amount));
                guaranteeDepositParam.put("balance_acct_id", guaranteeDepositReq.getBalanceAcctId());
                guaranteeDepositParam.put("out_order_no", guaranteeDepositReq.getSrcMchTransId());
                if(StringUtils.isNotEmpty(guaranteeDepositReq.getRemark())){
                    guaranteeDepositParam.put("remark", guaranteeDepositReq.getRemark());
                }
                if(StringUtils.isNotEmpty(guaranteeDepositReq.getMetadata())){
                    guaranteeDepositParam.put("metadata", guaranteeDepositReq.getMetadata());
                }
                Extra extra = new Extra();
                List<ProductInfo> productInfos = guaranteeDepositReq.getExtra().getProductInfos()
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

                guaranteeDepositParam.put("extra", extra);
                guaranteeDepositParams.add(guaranteeDepositParam);
            }
            params.put("guarantee_deposit_params", guaranteeDepositParams);
        } catch (Exception e){
            log.error("组装合并支付担保下单请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "合并支付担保下单请求参数组装失败");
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
    public ResponseDto combinedQuery(CombinedGuaranteeQueryProvideReqDto reqDto) {
        log.info("合并支付担保下单订单查询，请求体【{}】", JSONObject.toJSON(reqDto));
        CombinedGuaranteeDepositResp resp = null;
        try {

            if(StringUtils.isNotEmpty(reqDto.getRefBackOrderId())){
                resp = CombinedGuaranteeDeposit.retrieveById(reqDto.getRefBackOrderId());
            } else {
                resp = CombinedGuaranteeDeposit.retrieveByOutOrderNo(reqDto.getReqOrderId());
            }
            log.info("合并支付担保下单订单查询，响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-合并支付担保下单订单查询接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());

        } catch (Exception e) {
            log.error("调用云直通-合并支付担保下单订单查询接口，发送请求失败！！！", e);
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
    private ResponseDto buildQueryRespData(CombinedGuaranteeDepositResp resp, CombinedGuaranteeQueryProvideReqDto reqDto) {

        CombinedGuaranteeQueryProvideRespDto provideRespDto = BeanUtils
                .copyProperties(resp, CombinedGuaranteeQueryProvideRespDto.class);
        provideRespDto.setReqOrderId(reqDto.getReqOrderId());
        provideRespDto.setRefBackOrderId(resp.getCombinedGuaranteeDepositId());
        provideRespDto.setOutbackData(JSONObject.toJSON(resp));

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

        List<GuaranteePaymentResult> depositRespParams = handlerGuaranteeDepositResults(resp.getGuaranteeDepositResults());
        provideRespDto.setGuaranteePaymentResults(depositRespParams);

        provideRespDto.setOutbackData(JSONObject.toJSON(resp));
        return ResponseDto.successResp(provideRespDto);
    }

    private List<GuaranteePaymentResult> handlerGuaranteeDepositResults(List<GuaranteeDepositResult> guaranteeDepositResults) {
        // 处理返回子单明细
        List<GuaranteePaymentResult> depositRespParams = guaranteeDepositResults
                .stream()
                .map(obj -> {

                    GuaranteePaymentResult guaranteePaymentResult = new GuaranteePaymentResult();
                    BeanUtils.copyProperties(obj, GuaranteePaymentResult.class);
                    guaranteePaymentResult.setBalanceAcctId(obj.getBalanceAcctId());
                    guaranteePaymentResult.setAmount(NumberUtils.centToYuan(obj.getAmount()));
                    guaranteePaymentResult.setBackSeqId(obj.getPaymentTradeNo());
                    guaranteePaymentResult.setGateBankId(obj.getPaymentType());
                    guaranteePaymentResult.setSrcMchTransId(obj.getOutOrderNo());
                    guaranteePaymentResult.setGuaranteeDepositId(obj.getGuaranteeDepositId());

                    switch (obj.getStatus()){
                        case "succeeded":
                            guaranteePaymentResult.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            break;
                        case "processing":
                            guaranteePaymentResult.setStatus(AcctStatusEnum.EXECUTE.getCode());
                            break;
                        case "failed":
                            guaranteePaymentResult.setStatus(AcctStatusEnum.FAIL.getCode());
                            guaranteePaymentResult.setReason(obj.getReason());
                            break;
                        default:
                            break;
                    }
                    return guaranteePaymentResult;

                }).collect(Collectors.toList());

        return depositRespParams;
    }
}
