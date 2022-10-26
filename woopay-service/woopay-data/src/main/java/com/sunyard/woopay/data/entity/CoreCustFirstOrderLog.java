package com.sunyard.woopay.data.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 客户首次订单记录
 *
 * @author lvzhen
 * @date 2022-06-13 15:58:21
 */
@Data
@TableName("core_cust_first_order_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "客户首次订单记录")
public class CoreCustFirstOrderLog extends Model<CoreCustFirstOrderLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long logId;

    /**
     * 客户号
     */
    @ApiModelProperty(value="客户号")
    private String customerId;

    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String merchantId;

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String orderId;

    /**
     * 订单类型
     */
    @ApiModelProperty(value="订单类型")
    private String orderType;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

}
