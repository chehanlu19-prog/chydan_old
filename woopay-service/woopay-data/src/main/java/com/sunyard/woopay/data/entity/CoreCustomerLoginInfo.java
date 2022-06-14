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
 * 客户登录信息表
 *
 * @author lvzhen
 * @date 2022-06-13 15:58:21
 */
@Data
@TableName("core_customer_login_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "客户登录信息表")
public class CoreCustomerLoginInfo extends Model<CoreCustomerLoginInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 客户号
     */
    @ApiModelProperty(value="客户号")
    private String customerId;

    /**
     * 客户名称
     */
    @ApiModelProperty(value="客户名称")
    private String customerName;

    /**
     * 客户手机号
     */
    @ApiModelProperty(value="客户手机号")
    private String phoneNumber;

    /**
     * 唯一识别号
     */
    @ApiModelProperty(value="唯一识别号")
    private String unionId;

    /**
     * 微信的openId
     */
    @ApiModelProperty(value="微信的openId")
    private String openId;

    /**
     * 外部订单号
     */
    @ApiModelProperty(value="外部订单号")
    private String outOrderId;

    /**
     * 设备信息
     */
    @ApiModelProperty(value="设备信息")
    private String devcinfo;

    /**
     * 登录时间
     */
    @ApiModelProperty(value="登录时间")
    private LocalDateTime loginTime;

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
