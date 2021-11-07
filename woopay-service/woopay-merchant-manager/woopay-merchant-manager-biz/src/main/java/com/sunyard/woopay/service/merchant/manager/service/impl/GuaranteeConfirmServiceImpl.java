package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.provide.trade.*;
import com.sunyard.woopay.service.merchant.manager.service.GuaranteeConfirmService;
import com.unionpay.upyzt.Upyzt;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.CombinedDepositConfirm;
import com.unionpay.upyzt.model.GuaranteeConfirm;
import com.unionpay.upyzt.param.Extra;
import com.unionpay.upyzt.param.ProductInfo;
import com.unionpay.upyzt.resp.CombinedDepositConfirmResp;
import com.unionpay.upyzt.resp.GuaranteeConfirmResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by Administrator on 2021/4/2 0002.
 */
@Slf4j
@Service
public class GuaranteeConfirmServiceImpl implements GuaranteeConfirmService {

    @Override
    public ResponseDto guaranteeConfirm(GuaranteeConfirmProvideReqDto reqDto) {

        // 组装数据
        Map<String, Object> params = buildReqParams(reqDto);
        log.info("担保确认，请求体【{}】", JSONObject.toJSON(params));

        GuaranteeConfirmResp resp = null;
        try {
            // 调用接口发起
            resp = GuaranteeConfirm.create(params);
            log.info("担保确认，响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-担保确认接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());
        } catch (Exception e) {
            log.error("调用云直通-担保确认接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }

        // 3.封装返回
        return buildRespData(resp, reqDto);
    }

    private ResponseDto buildRespData(GuaranteeConfirmResp depositResp, GuaranteeConfirmProvideReqDto reqDto) {
        GuaranteeConfirmProvideRespDto provideRespDto = BeanUtils.copyProperties(depositResp, GuaranteeConfirmProvideRespDto.class);

        provideRespDto.setConfirmId(reqDto.getConfirmId());
        provideRespDto.setConfirmOrderId(reqDto.getRefConfirmOrderId());
        provideRespDto.setAmount(reqDto.getAmount());

        if (StringUtils.equals(depositResp.getStatus(), "succeeded")) {
            // 成功

            provideRespDto.setRefBackConfirmId(depositResp.getGuaranteeConfirmId());
            provideRespDto.setStatus(UserApplyEnum.APPLY_SUCCESS.getCode());

        } else if (StringUtils.equals(depositResp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setReason(JSONObject.toJSONString(depositResp.getReason()));
            provideRespDto.setStatus(UserApplyEnum.APPLY_FAIL.getCode());

        } else {
            // 处理中
            provideRespDto.setStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
        }
        provideRespDto.setOutbackData(JSONObject.toJSON(depositResp));
        return ResponseDto.successResp(provideRespDto);
    }

    /**
     * 组装请求参数
     *
     * @param req
     * @return
     */
    private Map<String, Object> buildReqParams(GuaranteeConfirmProvideReqDto req) {
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("guarantee_payment_id", req.getRefConfirmOrderId());
            params.put("out_order_no", req.getConfirmId());
            params.put("sent_at", OffsetDateTime.now().toString());
            params.put("amount", NumberUtils.yuanToCentString(req.getAmount()));
            params.put("password", Upyzt.encryptField(req.getPaassword()));
            params.put("remark", req.getRemark());
            params.put("metadata", req.getMetadata());
            Extra extra = new Extra();
            List<ProductInfo> productInfos = req.getExtra().getProductInfos()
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
            log.error("组装担保确认请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "担保确认请求参数组装失败");
        }
        return params;
    }


    @Override
    public ResponseDto combinedGuaranteeConfirm(CombinedDepositsConfirmProvideReqDto provideReqDto) {
        // 1.组装数据
        Map<String, Object> params = buildCombinedConfirmParams(provideReqDto);
        log.info("合并支付担保确认，请求体【{}】", JSONObject.toJSON(params));
        CombinedDepositConfirmResp resp = null;
        try {
            // 调用接口发起
            resp = CombinedDepositConfirm.create(params);
            log.info("合并支付担保确认，响应体【{}】", JSONObject.toJSON(resp));

        } catch (UpyztException e) {
            log.error("调用云直通-合并支付担保确认接口，数据处理失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());
        } catch (Exception e) {
            log.error("调用云直通-合并支付担保确认接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 3.封装返回
        return buildRespData(resp, provideReqDto);
    }

    /**
     * 组装响应
     * @param resp
     * @param reqDto
     * @return
     */
    private ResponseDto buildRespData(CombinedDepositConfirmResp resp, CombinedDepositsConfirmProvideReqDto reqDto) {
        CombinedDepositsConfirmProvideRespDto provideRespDto = BeanUtils.copyProperties(resp, CombinedDepositsConfirmProvideRespDto.class);
        provideRespDto.setConfirmId(reqDto.getConfirmId());
        provideRespDto.setGuaranteeDepositId(reqDto.getGuaranteeDepositId());
        provideRespDto.setAmount(reqDto.getAmount());
        if (StringUtils.equals(resp.getStatus(), "succeeded")) {
            // 成功
            provideRespDto.setCombinedDepositConfirmId(provideRespDto.getCombinedDepositConfirmId());
            provideRespDto.setStatus(UserApplyEnum.APPLY_SUCCESS.getCode());
        } else if (StringUtils.equals(resp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setReason(JSONObject.toJSONString(provideRespDto.getReason()));
            provideRespDto.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
        } else {
            // 处理中
            provideRespDto.setStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
        }
        return ResponseDto.successResp(provideRespDto);
    }


    /**
     * 组装合并支付担保确认参数
     * @param provideReqDto
     * @return
     */
    private Map<String,Object> buildCombinedConfirmParams(CombinedDepositsConfirmProvideReqDto provideReqDto){
        Map<String, Object> params = new HashMap<>();
        try {
            params.put("guarantee_deposit_id", provideReqDto.getGuaranteeDepositId());
            params.put("out_order_no", provideReqDto.getConfirmId());
            params.put("sent_at", OffsetDateTime.now().toString());
            params.put("amount", NumberUtils.yuanToCent(provideReqDto.getAmount()));
            params.put("password", Upyzt.encryptField(provideReqDto.getPassword()));
            params.put("remark", provideReqDto.getRemark());
            params.put("metadata", provideReqDto.getMetadata());
            if(null != provideReqDto.getExtra()){
                Extra extra = new Extra();
                List<ProductInfo> productInfos = provideReqDto.getExtra().getProductInfos()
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
            }
        } catch (Exception e){
            log.error("组装合并支付担保确认请求参数，处理异常错误", e);
            throw new ParamValidateMissException("request params error", "合并支付担保确认请求参数组装失败");
        }
        return params;
    }

    /**
     * 合并支付担保确认结果查询
     * @param provideReqDto
     * @return
     */
    @Override
    public ResponseDto combinedGuaranteeConfirmQuery(CombinedDepositsConfirmQueryProvideReqDto provideReqDto) {
        log.info("合并支付担保确认结果查询，请求体【{}】", JSONObject.toJSON(provideReqDto));
        CombinedDepositConfirmResp resp = null;
        try {
            if(StringUtils.isNotEmpty(provideReqDto.getGuaranteeDepositId())){
                resp = CombinedDepositConfirm.retrieveById(provideReqDto.getGuaranteeDepositId());
            } else {
                resp = CombinedDepositConfirm.retrieveByOutOrderNo(provideReqDto.getConfirmId());
            }
            log.info("合并支付担保确认结果查询，响应体【{}】", JSONObject.toJSON(resp));
        } catch (UpyztException e) {
            log.error("调用云直通-合并支付担保确认结果查询接口，数据处理失败！！！", e);
            log.error(e.getCode());
            log.error(e.getField());
            log.error(e.getIssue());
            log.error(e.toString());
            log.error(e.getMessage());
            log.error(e.getLocalizedMessage());
            String failReason = e.getIssue() != null ? "，"+e.getIssue() : "";
            return ResponseDto.failureResp(e.getCode(), e.getMessage()+failReason);
        } catch (Exception e) {
            log.error("调用云直通-合并支付担保确认结果查询接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
        // 封装返回
        return buildQueryRespData(resp, provideReqDto);
    }

    /**
     * 分装合并支付担保确认查询结果
     * @param resp
     * @param provideReqDto
     * @return
     */
    private ResponseDto buildQueryRespData(CombinedDepositConfirmResp resp, CombinedDepositsConfirmQueryProvideReqDto provideReqDto) {
        CombinedDepositsConfirmQueryProvideRespDto provideRespDto = BeanUtils.copyProperties(resp, CombinedDepositsConfirmQueryProvideRespDto.class);
        provideRespDto.setConfirmId(provideReqDto.getConfirmId());
        provideRespDto.setGuaranteeDepositId(provideReqDto.getGuaranteeDepositId());
        provideRespDto.setAmount(NumberUtils.centToYuan(resp.getAmount()));
        if (StringUtils.equals(resp.getStatus(), "succeeded")) {
            // 成功
            provideRespDto.setCombinedDepositConfirmId(provideRespDto.getCombinedDepositConfirmId());
            provideRespDto.setStatus(UserApplyEnum.APPLY_SUCCESS.getCode());
        } else if (StringUtils.equals(resp.getStatus(), "failed")) {
            // 失败
            provideRespDto.setReason(JSONObject.toJSONString(provideRespDto.getReason()));
            provideRespDto.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
        } else {
            // 处理中
            provideRespDto.setStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
        }
        provideRespDto.setOutbackData(JSONObject.toJSON(resp));
        return ResponseDto.successResp(provideRespDto);
    }
}
