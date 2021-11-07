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
public class UserApplySmsCodeIssueRespDto {

    /**
     * 手机号
     */
    private String mobileNumber;

    /**
     * 验证状态（S-成功 F-失败）
     */
    private String status;

}
