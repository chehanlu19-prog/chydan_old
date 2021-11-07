package com.sunyard.woopay.service.account.dto.issue.open;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户路由查询响应参数
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
@ApiModel(value = "账户路由查询响应参数")
public class AcctRoute {

    /**
     * 业务系统ID
     */
    @ApiModelProperty(value="业务系统ID")
    private String bizSysId;

    /**
     * 账户路由ID
     */
    @ApiModelProperty(value="账户路由ID")
    private String acctRouteId;

    /**
     * 账户路由名
     */
    @ApiModelProperty(value="账户路由名")
    private String acctRouteName;
}
