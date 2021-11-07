package com.sunyard.woopay.service.report.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 网关业务配置管理表
 *
 * @author pigx code generator
 * @date 2021-01-14 16:33:43
 */
@Data
public class BizSysMchGateConfDto {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private String id;

    /**
     * 业务系统编号
     */
    private String bizSysId;

    /**
     * 网关银行编号
     */
    private String gateBankId;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 应用类型
     */
    private String appType;

    /**
     * 路由编号
     */
    private String routeId;

    /**
     * 状态：N-正常 C-关闭
     */
    private String status;

    /**
     * 业务费率
     */
    private String rate;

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

    /**
     * 支付渠道类型
     */
    private String chnType;
}
