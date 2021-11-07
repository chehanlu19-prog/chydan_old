package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import com.sunyard.woopay.service.account.enums.ParamError;
import lombok.Data;

/**
 * 提现交易查询请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Data
public class WithdrawalsQueryIssueReqDto implements BaseReqDto{

    /**
     * 业务系统请求订单号
     */
    private String reqWithdrawalsId;

    /**
     * 平台记账订单号
     */
    private String withdrawalsId;

    @Override
    public void validateParam() {

        if(StringUtils.isEmpty(reqWithdrawalsId) && StringUtils.isEmpty(withdrawalsId)){
            throw new ParamValidateIllegalException(ParamError.MUST_WITHDRAWALSID_REQWITHDRAWALSID);
        }
    }
}
