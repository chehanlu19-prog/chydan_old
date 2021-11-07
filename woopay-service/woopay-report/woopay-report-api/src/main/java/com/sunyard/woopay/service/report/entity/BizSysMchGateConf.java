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
 * 网关业务配置管理表
 *
 * @author pigx code generator
 * @date 2021-01-14 16:33:43
 */
@Data
@TableName("biz_sys_mch_gate_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "网关业务配置管理表")
public class BizSysMchGateConf extends Model<BizSysMchGateConf> {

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
     * 业务类型
     */
    @ApiModelProperty(value="业务类型")
    private String bizType;

    /**
     * 应用类型
     */
    @ApiModelProperty(value="应用类型")
    private String appType;

    /**
     * 路由编号
     */
    @ApiModelProperty(value="路由编号")
    private String routeId;

    /**
     * 状态：N-正常 C-关闭
     */
    @ApiModelProperty(value="状态")
    private String status;

    /**
     * 业务费率
     */
    @ApiModelProperty(value="业务费率")
    private String rate;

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
