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
 * 支付渠道配置表
 *
 * @author pigx code generator
 * @date 2021-02-01 14:39:47
 */
@Data
@TableName("biz_sys_mch_channel_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "支付渠道配置表")
public class BizSysMchChannelConf extends Model<BizSysMchChannelConf> {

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
     * 支付渠道编号
     */
    @ApiModelProperty(value="支付渠道编号")
    private String gateChnId;

    /**
     * 支付渠道名称
     */
    @ApiModelProperty(value="支付渠道名称")
    private String gateChnName;

    /**
     * mchId
     */
    @ApiModelProperty(value="mchId")
    private String mchId;

    /**
     * appId
     */
    @ApiModelProperty(value="appId")
    private String appId;

    /**
     * 参数域
     */
    @ApiModelProperty(value="参数域")
    private String params;

    /**
     * 费率
     */
    @ApiModelProperty(value="费率")
    private String costRate;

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
