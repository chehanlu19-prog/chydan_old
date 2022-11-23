package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.ApiRespContentDto;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.CustomerPhoneUpdDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerPhoneUpdReqDto;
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
    private ChydanCoreFeign coreFeign;

    public ApiRespDto<String> phoneUpd(CustomerPhoneUpdReqDto reqContentDto) {
        log.info("修改手机号入参数{}",reqContentDto);
		CustomerPhoneUpdDto reqDto = new CustomerPhoneUpdDto();
		BeanUtils.copyProperties(reqContentDto,reqDto);
        R<ApiRespContentDto> result=coreFeign.customerPhoneUpdate(reqDto);
        log.info("修改手机号调核心出参数{}",result);
        return ApiRespDto.success(ResponseDto.successResp(result.getData()));
    }
}
