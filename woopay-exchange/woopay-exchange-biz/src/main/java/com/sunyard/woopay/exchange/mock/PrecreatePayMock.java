package com.sunyard.woopay.exchange.mock;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.annotation.IgnoreScan;
import com.sunyard.woopay.exchange.controller.outer.ExchangeApiController;
import com.sunyard.woopay.exchange.mock.answer.PrecreateAnswer;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import javax.annotation.PostConstruct;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/3 14:02
 */

@IgnoreScan
//@Component
public class PrecreatePayMock {

    @Autowired
    private ExchangeApiController exchangeApiController;

    @PostConstruct
    public void init() {

        AbstractCommonReqService mockBean = Mockito.mock(AbstractCommonReqService.class);
        ReflectionTestUtils.setField(exchangeApiController, "precreatePayOrderService", mockBean);
        // 收到请求
        Mockito.when(mockBean.service(Mockito.any(ApiReqDto.class))).thenAnswer(new PrecreateAnswer());

    }
}
