package com.sunyard.woopay.service.account.dto.issue.open;

import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

/**
 * 个人用户进件手机号验证
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class UserApplySmsCodeIssueReqDto implements BaseReqDto {

    /**
     * 手机号
     */
    private String mobileNumber;

    @Override
    public void validateParam() {
        // 校验
    }
}
