package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.service.account.dto.detail.DepositReqParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 即时到账交易（合单）请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Data
@ApiModel(value = "即时到账交易（合单）请求DTO")
public class ImmediateReceiptIssueReqDto implements BaseReqDto {

    /**
     * 请求记账订单号
     */
    @ApiModelProperty(value = "请求记账订单号")
    private String reqAcctId;

    /**
     * 业务系统编号
     */
    @ApiModelProperty(value = "业务系统编号")
    private String bizSysId;

    /**
     * 业务系统用户（收款商户）
     */
    @ApiModelProperty(value = "业务系统用户（收款商户）")
    private String bizUsrId;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    private String bizType;

    /**
     * 应用类型
     */
    @ApiModelProperty(value = "应用类型")
    private String appType;

    /**
     * 总金额
     */
    @ApiModelProperty(value = "总金额（主单，扣除通道费用后）")
    private BigDecimal totalAmount;

    /**
     * 手续费
     */
    @ApiModelProperty(value = "手续费（主单，扣除通道费用后）")
    private BigDecimal feeAmount;

    /**
     * 实收金额
     */
    @ApiModelProperty(value = "实收金额（主单流水，扣除通道费用后）")
    private BigDecimal actualAmount;

    /**
     * 平台交易流水号（主单支付流水号）
     */
    @ApiModelProperty(value = "主单请求订单号")
    private String srcTransId;

    /**
     * 平台交易日期
     */
    @ApiModelProperty(value = "主单交易日期")
    private String srcTransDate;

    /**
     * 支付类型
     */
    @ApiModelProperty(value = "网关银行")
    private String gateBankId;

    /**
     * 支付渠道
     */
    @ApiModelProperty(value = "支付渠道")
    private String gateChnId;

    /**
     * 支付通道订单号
     */
    @ApiModelProperty(value = "支付渠道订单号")
    private String backSeqId;

    /**
     * 支付通道支付成功时间
     */
    @ApiModelProperty(value = "支付渠道支付时间")
    private String backSeqTime;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 自定义数据
     */
    @ApiModelProperty(value = "自定义数据")
    private String metadata;

    /**
     * 扩展参数
     */
    @ApiModelProperty(value = "扩展参数")
    private Extra extra;

    /**
     * 明细
     */
    @ApiModelProperty(value = "记账明细数据")
    private List<DepositReqParam> depositReqParams;

    @Override
    public void validateParam() {

    }
}
