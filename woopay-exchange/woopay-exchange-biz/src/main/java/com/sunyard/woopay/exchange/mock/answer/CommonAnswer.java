package com.sunyard.woopay.exchange.mock.answer;

import com.sunyard.woopay.common.core.dto.ApiRespDto;
import org.apache.commons.lang.ArrayUtils;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Created by zhangxin on 2018/5/17.
 */
public abstract class CommonAnswer<T> implements Answer<ApiRespDto> {

    @Override
    public ApiRespDto answer(InvocationOnMock invocationOnMock) throws Throwable {
        Object[] args = invocationOnMock.getArguments();
        if (ArrayUtils.isEmpty(args)) {
            return null;
        }
        Object reqDto = args[0];
        if (reqDto == null) {
            return null;
        }
        return this.response((T) reqDto);
    }

    protected abstract ApiRespDto response(T reqDto);
}
