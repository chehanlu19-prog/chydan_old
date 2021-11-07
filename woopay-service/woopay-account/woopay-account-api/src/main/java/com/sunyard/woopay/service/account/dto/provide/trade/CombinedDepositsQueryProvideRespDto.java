package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.DepositRespParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseRespDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 合并支付充值查询响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class CombinedDepositsQueryProvideRespDto extends BaseRespDto {

    /**
     * 合并支付平台 订单号
     */
    private String combinedReqOrderId;

    /**
     * 合并支付账户渠道系统订单号
     */
    private String combinedDepositId;

    /**
     * 交易状态
     */
    private String status;

    /**
     * 充值明细
     */
    private List<DepositRespParam> depositResults;

    /**
     * 备注
     */
    private String remark;

    /**
     * 扩展字段
     */
    private Extra extra;

    /**
     * 自定义参数
     */
    private String metadata;

}
