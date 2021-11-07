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
public class UserApplyIssueRespDto {

    /**
     * 请求进件流水号
     */
    private String reqApplyId;

    /**
     * 平台进件流水号
     */
    private String applyId;

    /**
     * 进件状态
     */
    private String applyStatus;

}
