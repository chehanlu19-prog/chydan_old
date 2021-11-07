package com.sunyard.woopay.service.account.dto.provide.open.cusApplications;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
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
public class CusSmsCodeProvideReqDto extends BaseReqDto{

    /**
     * 手机号码
     */
    private String mobileNumber;
}
