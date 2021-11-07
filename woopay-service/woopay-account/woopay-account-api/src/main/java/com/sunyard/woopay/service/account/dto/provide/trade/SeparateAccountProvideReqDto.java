package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.TransferParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 资金分账请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class SeparateAccountProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号
     */
    private String reqOrderId;

    /**
     * 付款电子账簿ID
     */
    private String payBalanceAcctId;

    /**
     * 分账信息
     */
    private List<TransferParam> transferParams;

    /**
     * 交易授权码
     */
    private String password;

    /**
     * 扩展字段
     */
    private Extra extra;

    /**
     * 备注
     */
    private String remark;

    /**
     * 自定义参数
     */
    private String metadata;

}
