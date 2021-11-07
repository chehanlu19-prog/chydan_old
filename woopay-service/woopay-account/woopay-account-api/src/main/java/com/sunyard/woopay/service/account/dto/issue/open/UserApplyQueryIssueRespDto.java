package com.sunyard.woopay.service.account.dto.issue.open;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户进件响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class UserApplyQueryIssueRespDto {

    /**
     * 平台返回进件申请编号
     */
    private String applyId;

    /**
     * 请求进件申请编号
     */
    private String reqApplyId;

    /**
     * 进件状态
     */
    private String applyStatus;

    /**
     * 审核失败驳回原因
     */
    private String failReason;

    /**
     * 账户验证信息（商户向云直通打款）
     */
    private String acctValidation;

}
