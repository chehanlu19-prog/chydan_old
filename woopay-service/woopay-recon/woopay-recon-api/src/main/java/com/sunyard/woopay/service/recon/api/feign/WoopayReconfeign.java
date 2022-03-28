package com.sunyard.woopay.service.recon.api.feign;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.recon.dto.DownloadBillReqDto;
import com.sunyard.woopay.service.recon.dto.DownloadBillRespDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author wd
 * @program: woopay
 * @description: 对账feign服务
 * @date 2021-06-01 10:31:32
 * @Version 1.0
 */

@FeignClient(value = "woopay-recon-biz", contextId = "92")
public interface WoopayReconfeign {

	@PostMapping("/reconciliation/billFile/getReOrganBillFileLog")
	R<DownloadBillRespDto> getReOrganBillFileLog(@RequestBody DownloadBillReqDto downloadBillReqDto);

}
