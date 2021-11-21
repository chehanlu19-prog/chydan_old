package com.sunyard.woopay.credit.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.credit.entity.VUsrInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@FeignClient(value = "woopay-credit-biz", contextId = "3")
public interface IntoFeign {

 /*   *//**
     * 进件结果通知
     *
     * @param
     * @return
     */
    @GetMapping("/into/applicationsNotify")
	void applicationsNotify(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 进件结果通知
	 *
	 * @param
	 * @return
	 */
	@GetMapping("/into/accountVerifyNotify")
	void accountVerifyNotify(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 用户进件信息查询
	 * @param bizUsrId
	 * @param usrType
	 * @return
	 */
	@GetMapping("/into/queryUserInfo")
	ResponseDto<VUsrInfo> queryUserInfo(@RequestParam(value = "bizUsrId") String bizUsrId, @RequestParam(value = "usrType") String usrType);

}
