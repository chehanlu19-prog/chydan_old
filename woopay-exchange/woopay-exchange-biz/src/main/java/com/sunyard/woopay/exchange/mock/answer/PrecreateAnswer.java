package com.sunyard.woopay.exchange.mock.answer;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;

/**
 * Created by zhangxin on 2018/5/17.
 */
public class PrecreateAnswer extends CommonAnswer<ApiReqDto> {

    @Override
    protected ApiRespDto response(ApiReqDto reqDto) {
        return null;
    }
}
