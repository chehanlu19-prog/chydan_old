package com.sunyard.woopay.service.order.dto.req.notice;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/17 14:12
 * @description：
 * @modified By：
 * @version:
 */
@Data
public class CustomerNoticeDto {

    /**
     * 客户编号
     */
    @ApiModelProperty(value="客户编号")
    private String customerId;

    /**
     * 客户名称
     */
    @ApiModelProperty(value="客户名称")
    private String customerName;
}
