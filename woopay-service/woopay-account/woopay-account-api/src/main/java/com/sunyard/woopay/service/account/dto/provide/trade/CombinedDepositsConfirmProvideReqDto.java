package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.TransferParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 合并支付担保确认
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class CombinedDepositsConfirmProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号（平台）
     */
    private String confirmId;

    /**
     * 确认单号（账户系统）
     */
    private String guaranteeDepositId;

    /**
     * 确认金额
     */
    private BigDecimal amount;

    /**
     * 分账信息
     */
    private List<TransferParam> transferParams;

    /**
     * 扩展字段
     */
    private Extra extra;

    /**
     * 自定义参数
     */
    private String metadata;

    /**
     * 交易授权码
     */
    private String password;

    /**
     * 备注
     */
    private String remark;

}
