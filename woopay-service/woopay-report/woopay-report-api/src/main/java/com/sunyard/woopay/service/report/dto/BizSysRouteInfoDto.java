package com.sunyard.woopay.service.report.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 业务系统路由信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@Data
public class BizSysRouteInfoDto {

    /**
     * 主键
     */
    private String id;

    /**
     * 业务系统编号
     */
    private String bizSysId;

    /**
     * 路由编号
     */
    private String routeId;

    /**
     * 路由名称
     */
    private String routeName;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 状态
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime crtTime;

    /**
     * 修改时间
     */
    private LocalDateTime updTime;

}
