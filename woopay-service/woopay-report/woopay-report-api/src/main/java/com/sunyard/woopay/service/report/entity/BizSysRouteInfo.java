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
 * 业务系统路由信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@Data
@TableName("biz_sys_route_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统路由信息表")
public class BizSysRouteInfo extends Model<BizSysRouteInfo> {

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
     * 路由名称
     */
    @ApiModelProperty(value="路由名称")
    private String routeName;

    /**
     * 业务类型
     */
    @ApiModelProperty(value="业务类型")
    private String bizType;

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
