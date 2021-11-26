package com.sunyard.woopay.credit.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.AccessRespDto;
import com.sunyard.woopay.credit.entity.VUsrInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author li.xiang
 * @date 2021-11-26 15:21:53
 */
@FeignClient(value = "woopay-credit-biz", contextId = "3")
public interface IntoFeign {

	/**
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
	/**
	 * 客户额度授信
	 * @return
	 */
	@PostMapping("/cr/customer/credit/quota")
	R customerCreditQuota(@RequestBody CustomerCreditQuotaReqDto req);

	/**
	 * 商户额度授信
	 * @return
	 */
	@PostMapping("/cr/merchant/credit/quota")
	R merchantCreditQuota(@RequestBody MerchantCreditQuotaReqDto req);

}
