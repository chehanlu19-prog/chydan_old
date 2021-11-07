package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import com.sunyard.woopay.service.account.enums.ParamError;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 记账交易查询请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Data
public class PaymentQueryIssueReqDto implements BaseReqDto {

    /**
     * 业务系统编号
     */
    @ApiModelProperty(value = "业务系统编号")
    private String bizSysId;

    /**
     * 平台交易流水号（主单）
     */
    @ApiModelProperty(value = "平台交易流水号（主单）")
    private String srcTransId;

    /**
     * 平台交易流水号（商户）
     */
    @ApiModelProperty(value = "平台交易流水号（商户）")
    private String srcMchTransId;

    @Override
    public void validateParam() {

        if(StringUtils.isEmpty(this.bizSysId)){
            throw new ParamValidateIllegalException(ParamError.MUST_BIZ_SYS_ID);
        }

        if(StringUtils.isEmpty(this.srcTransId)){
            throw new ParamValidateIllegalException(ParamError.MUST_SRC_TRANS_ID);
        }
    }
}
