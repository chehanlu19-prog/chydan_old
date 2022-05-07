package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.dto.MkAdjustRespDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.exchange.dto.staticdto.PrecreatePayOrderStaticReqDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.CustomerPhoneUpdDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author ：hwx
 * @date ：Created in 2022/4/29 10:19
 * @description：手机号修改
 * @modified By：
 * @version: 1.0
 */

@Slf4j
@Service
public class CustomerPhoneManager {

    @Autowired
    private CoreFeign coreFeign;

    public ApiRespDto<String> phoneUpd(CustomerPhoneUpdDto reqContentDto) {
        log.info("修改手机号入参数{}",reqContentDto);
        R<ApiRespContentDto> result=coreFeign.customerPhoneUpdate(reqContentDto);
        log.info("修改手机号调核心出参数{}",result);
        return ApiRespDto.success(ResponseDto.successResp(result.getData()));
    }
}
