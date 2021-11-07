package com.sunyard.woopay.service.report.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 业务系统网关银行表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@Data
@TableName("biz_sys_gate_bank_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统网关银行表")
public class BizSysGateBankInfo extends Model<BizSysGateBankInfo> {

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
     * 网关银行编号
     */
    @ApiModelProperty(value="网关银行编号")
    private String gateBankId;

    /**
     * 网关银行名称
     */
    @ApiModelProperty(value="网关银行名称")
    private String gateBankName;

    /**
     * 业务类型
     */
    @ApiModelProperty(value="业务类型")
    private String bizType;

    /**
     * 支付渠道类型
     */
    @ApiModelProperty(value="支付渠道类型")
    private String chnType;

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
