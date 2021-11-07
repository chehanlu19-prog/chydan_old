package com.sunyard.woopay.service.account.dto.issue.open;

import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import com.sunyard.woopay.service.account.enums.ParamError;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户进件请求
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class UserApplyQueryIssueReqDto implements BaseReqDto {

    /**
     * 平台返回进件申请编号
     */
    private String applyId;

    /**
     * 请求进件申请编号
     */
    private String reqApplyId;

    @Override
    public void validateParam() {
        // 请求进件申请编号和平台进件编号，不能同时为空
        if(StringUtils.isEmpty(this.applyId) && StringUtils.isEmpty(reqApplyId)){
            throw new ParamValidateIllegalException(ParamError.MUST_APPLYID_REQAPPLYID);
        }
    }
}
