package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 电子账簿查询请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Data
public class BalanceQueryIssueReqDto implements BaseReqDto{

    /**
     * 用户ID
     */
    @ApiModelProperty(value="用户ID")
    private String bizUserId;

    /**
     * 电子账簿ID
     */
    @ApiModelProperty(value="电子账簿ID")
    private String balanceAcctId;

    @Override
    public void validateParam() {

    }
}
