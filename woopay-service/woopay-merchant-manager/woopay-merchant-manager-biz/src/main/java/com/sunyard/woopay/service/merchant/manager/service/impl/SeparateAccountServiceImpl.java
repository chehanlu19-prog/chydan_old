package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.detail.TransferParam;
import com.sunyard.woopay.service.account.dto.detail.TransferResults;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountQueryProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.SeparateAccountService;
import com.unionpay.upyzt.Upyzt;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.Allocation;
import com.unionpay.upyzt.param.Extra;
import com.unionpay.upyzt.param.ProductInfo;
import com.unionpay.upyzt.param.TransferResultParam;
import com.unionpay.upyzt.resp.AllocationResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/17 13:20
 * @Description: TODO
 */
@Slf4j
@Service
public class SeparateAccountServiceImpl implements SeparateAccountService {

    @Override
    public ResponseDto create(SeparateAccountProvideReqDto reqDto) {

        // 封装请求参数
        Map<String, Object> params = packCreateParam(reqDto);
        log.info("资金分账，请求体【{}】", JSONObject.toJSON(reqDto));

        AllocationResp resp = null;
        try {
            // 调用接口
            resp = Allocation.create(params);
            log.info("资金分账，响应体【{}】", JSONObject.toJSON(resp));
        } catch (UpyztException e) {
            log.error("调用云直通-资金分账接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());
        } catch (Exception e) {
            log.error("调用云直通-资金分账接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", "999999", e.getMessage(), null);
        }

        // 封装返回
        return buildRespData(resp, reqDto);

    }

    /**
     * 封装响应
     * @param allocationResp
     * @param reqDto
     * @return
     */
    private ResponseDto buildRespData(AllocationResp allocationResp, SeparateAccountProvideReqDto reqDto) {
        // 处理分账结果
        SeparateAccountProvideRespDto provideRespDto = BeanUtils.copyProperties(allocationResp, SeparateAccountProvideRespDto.class);
        provideRespDto.setAllocationId(allocationResp.getAllocationId());
        provideRespDto.setReqOrderId(reqDto.getReqOrderId());
        provideRespDto.setOutbackData(JSONObject.toJSONString(allocationResp));

        if (StringUtils.equals(allocationResp.getStatus(), "succeeded")) {
            // 成功，遍历处理分账明细结果
            List<TransferResults> transferResults = handleTransferResult(allocationResp.getTransferResults());
            provideRespDto.setTransferResults(transferResults);
            provideRespDto.setStatus(AcctStatusEnum.SUCCESS.getCode());

        } else if (StringUtils.equals(allocationResp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setStatus(AcctStatusEnum.FAIL.getCode());

        } else {
            // 处理中
            provideRespDto.setStatus(AcctStatusEnum.EXECUTE.getCode());
        }

        return ResponseDto.successResp(provideRespDto);
    }

    private List<TransferResults> handleTransferResult(List<TransferResultParam> backTransferResultParams){
        List<TransferResults> transferResults = backTransferResultParams
                .stream()
                .map(obj -> {
                    // 转化
                    TransferResults transferResults1 = new TransferResults();
                    transferResults1.setRecvBalanceAcctId(obj.getRecvBalanceAcctId());
                    transferResults1.setAmount(NumberUtils.centToYuan(obj.getAmount()));
//                    transferResults1.setExtra(obj.getExtra());
                    transferResults1.setMetadata(obj.getMetadata());
                    switch (obj.getStatus()){
                        case "succeeded":
                            transferResults1.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            break;
                        case "processing":
                            transferResults1.setStatus(AcctStatusEnum.EXECUTE.getCode());
                            break;

                        case "failed":
                            transferResults1.setReason(obj.getReason());
                            transferResults1.setStatus(AcctStatusEnum.FAIL.getCode());
                            break;
                    }
                    return transferResults1;
                    // 重组集合
                }).collect(Collectors.toList());
        return transferResults;
    }

    /**
     * 封装请求参数
     * @param reqDto
     * @return
     */
    public Map<String, Object> packCreateParam(SeparateAccountProvideReqDto reqDto) {

        Map<String, Object> params = new HashMap<>();
        try {
            params.put("out_order_no", reqDto.getReqOrderId());
            params.put("sent_at", OffsetDateTime.now().toString());
            params.put("pay_balance_acct_id", reqDto.getPayBalanceAcctId());
            // 分账收款人明细数据
            List<Map<String, Object>> transferParams = new ArrayList<>();
            for(TransferParam transferParam : reqDto.getTransferParams()){
                Map<String, Object> param = new HashMap<>();
                param.put("recv_balance_acct_id", transferParam.getRecvBalanceId());
                param.put("amount", NumberUtils.yuanToCentString(transferParam.getAmount()));
                param.put("metadata", transferParam.getMetadata());
                param.put("remark", transferParam.getRemark());
                if(null != transferParam.getExtra()){
                    Extra extra = new Extra();
                    List<ProductInfo> productInfos = transferParam.getExtra().getProductInfos()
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
                    param.put("extra", extra);
                }
                transferParams.add(param);
            }
            params.put("transfer_params", transferParams);
            params.put("password", Upyzt.encryptField(reqDto.getPassword()));
            params.put("remark", reqDto.getRemark());
        } catch (Exception e){
            log.error("组装资金分账请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "资金分账请求参数组装失败");
        }
        return params;
    }

    @Override
    public ResponseDto query(SeparateAccountQueryProvideReqDto reqDto) {
        log.info("资金分账结果查询，请求体【{}】", JSONObject.toJSON(reqDto));
        AllocationResp resp = null;
        try {
            if(StringUtils.isNotEmpty(reqDto.getAllocationId())){
                resp = Allocation.retrieveById(reqDto.getAllocationId());
            } else {
                resp = Allocation.retrieveByOutOrderNo(reqDto.getReqOrderId());
            }
            log.info("资金分账结果查询，响应体【{}】", JSONObject.toJSON(resp));
        } catch (UpyztException e) {
            log.error("调用云直通-资金分账结果查询接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());
        } catch (Exception e) {
            log.error("调用云直通-资金分账结果查询接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }

        // 封装返回
        return buildQueryRespData(resp, reqDto);
    }

    /**
     * 封装响应
     * @param allocationResp
     * @param reqDto
     * @return
     */
    private ResponseDto buildQueryRespData(AllocationResp allocationResp, SeparateAccountQueryProvideReqDto reqDto) {
        // 处理分账结果
        SeparateAccountQueryProvideRespDto provideRespDto = BeanUtils.copyProperties(allocationResp, SeparateAccountQueryProvideRespDto.class);
        provideRespDto.setAllocationId(allocationResp.getAllocationId());
        provideRespDto.setReqOrderId(reqDto.getReqOrderId());
        provideRespDto.setOutbackData(JSONObject.toJSONString(allocationResp));

        if (StringUtils.equals(allocationResp.getStatus(), "succeeded")) {
            // 成功，遍历处理分账明细结果
            List<TransferResults> transferResults = handleTransferResult(allocationResp.getTransferResults());
            provideRespDto.setTransferResults(transferResults);
            provideRespDto.setStatus(AcctStatusEnum.SUCCESS.getCode());

        } else if (StringUtils.equals(allocationResp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setStatus(AcctStatusEnum.FAIL.getCode());

        } else {
            // 处理中
            provideRespDto.setStatus(AcctStatusEnum.EXECUTE.getCode());
        }

        return ResponseDto.successResp(provideRespDto);
    }
}
