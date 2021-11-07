package com.sunyard.woopay.service.account.dto.issue.open;

import com.sunyard.woopay.common.core.constant.enums.BizUserTypeEnum;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.service.account.dto.detail.UserApplyDetailData;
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
public class UserApplyIssueReqDto implements BaseReqDto {

    /**
     * 业务系统编号
     */
    private String bizSysId;

    /**
     * 系统用户号
     */
    private String bizUsrId;

    /**
     * 用户类型：企业用户-M，个人用户-P
     */
    private String userType;

    /**
     * 是否设置为默认收款户
     */
    private String defaultFlag;

    /**
     * 账户路由编号
     */
    private String accountRouteId;

    /**
     * 申请编号
     */
    private String reqApplyId;

    /**
     * 平台申请编号
     */
    private String ApplyId;

    /**
     * 进件需要上送的内容
     */
    private UserApplyDetailData userApplyDetailData;

    @Override
    public void validateParam() {
        // TODO 重要数据进行校验处理
        if(null==BizUserTypeEnum.get(this.userType)){
            throw new ParamValidateIllegalException(ParamError.ILLEGAL_USER_TYPE);
        }
    }
}
