package com.sunyard.woopay.service.account.dto.provide.open.cusApplications;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

/**
 * 个人用户进件结果查询
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class CusApplyQueryProvideReqDto extends BaseReqDto{

    /**
     * 平台进件订单号
     */
    private String applyId;

	/**
	 * 银联云直通订单号
	 */
	private String backApplyId;


}
