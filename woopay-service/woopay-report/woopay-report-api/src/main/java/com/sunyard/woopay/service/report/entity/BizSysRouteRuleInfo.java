package com.sunyard.woopay.service.report.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 业务系统路由规则信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@Data
@TableName("biz_sys_route_rule_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统路由规则信息表")
public class BizSysRouteRuleInfo extends Model<BizSysRouteRuleInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;

    /**
     * 路由编号
     */
    @ApiModelProperty(value="路由编号")
    private String routeId;

    /**
     * 路由规则编号
     */
    @ApiModelProperty(value="路由规则编号")
    private String routeRuleId;

    /**
     * 网关银行编号
     */
    @ApiModelProperty(value="网关银行编号")
    private String gateBankId;

    /**
     * 网关渠道编号
     */
    @ApiModelProperty(value="网关渠道编号")
    private String gateChnId;

    /**
     * 优先级
     */
    @ApiModelProperty(value="优先级")
    private String priority;

    /**
     * 时间范围
     */
    @ApiModelProperty(value="时间范围")
    private String timeScope;

    /**
     * 金额下限
     */
    @ApiModelProperty(value="金额下限")
    private BigDecimal minAmt;

    /**
     * 金额上限
     */
    @ApiModelProperty(value="金额上限")
    private BigDecimal maxAmt;

    /**
     * 执行概率
     */
    @ApiModelProperty(value="执行概率")
    private Double probability;

    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime crtTime;

    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updTime;

}
