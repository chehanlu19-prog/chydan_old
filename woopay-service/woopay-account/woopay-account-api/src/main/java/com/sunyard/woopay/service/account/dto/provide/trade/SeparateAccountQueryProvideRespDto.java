package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.TransferResults;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseRespDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 资金分账结果查询响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class SeparateAccountQueryProvideRespDto extends BaseRespDto {

    /**
     * 请求订单号（平台）
     */
    private String reqOrderId;

    /**
     * 分账订单系统订单号（渠道）
     */
    private String allocationId;

    /**
     * 付款电子账簿ID
     */
    private String payBalanceAcctId;

    /**
     * 转账明细
     */
    private List<TransferResults> transferResults;

    /**
     * 状态
     */
    private String status;


    /**
     * 失败原因。
     */
    private String reason;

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
