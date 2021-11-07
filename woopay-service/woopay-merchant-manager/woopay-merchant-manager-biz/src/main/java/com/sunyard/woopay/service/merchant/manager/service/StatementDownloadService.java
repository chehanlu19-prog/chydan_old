package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.StatementDownloadReqDto;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.StatementDownloadRespDto;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单业务处理
 * @date 2021-05-06 10:56:55
 * @Version 1.0
 */
public interface StatementDownloadService {

	ResponseDto<StatementDownloadRespDto> download(StatementDownloadReqDto req);
}
