package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.DepositReqParam;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 合并支付充值请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class CombinedDepositsProvideReqDto extends BaseReqDto {

    /**
     * 合并支付平台 订单号
     */
    private String combinedReqOrderId;

    /**
     * 充值类型
     */
    private String depositType;

    /**
     * 支付类型
     */
    private String gateBankId;

    /**
     * 支付通道订单号
     */
    private String backSeqId;

    /**
     * 支付通道支付成功时间
     */
    private String backSeqTime;

    /**
     * 充值参数明细
     */
    private List<DepositReqParam> depositParams;

//    /**
//     * 备注
//     */
//    private String remark;
//
//    /**
//     * 扩展字段
//     */
//    private String extra;
//
//    /**
//     * 自定义参数
//     */
//    private String metadata;

}
