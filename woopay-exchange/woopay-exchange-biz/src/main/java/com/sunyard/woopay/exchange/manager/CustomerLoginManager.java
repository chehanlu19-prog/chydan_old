package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.OrderLinkCustomerReq;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginResDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/6/13 14:10
 */
@Slf4j
@Service
public class CustomerLoginManager {

    @Autowired(required = false)
    private ChydanOrderFeign chydanOrderFeign;


    /**
     * 小程序用户登录
     *
     * @param reqDto
     */
    public NewApiRespDto<CustomerLoginResDto> service(CustomerLoginReqDto reqDto) {
        //此处只做简单的参数检查，其他的业务逻辑交给具体的模块处理
        NewApiRespDto<CustomerLoginResDto> apiRespDto;
        CustomerLoginResDto customerLoginResDto = new CustomerLoginResDto();
        try {
            // 为了捕获异常。
            ParamValidateUtils.validate(reqDto);
            OrderLinkCustomerReq orderReqDto = new OrderLinkCustomerReq();

            orderReqDto.setOrderId(reqDto.getOrderId());
            orderReqDto.setCustomerId(reqDto.getCustomerId());
            orderReqDto.setCustomerName(reqDto.getCustomerName());
            orderReqDto.setPhoneNumber(reqDto.getPhoneNumber());
            log.info("订单设置用户id入参：{}", JSONUtil.toJsonStr(orderReqDto));
            SingleResponse singleResponse = chydanOrderFeign.customerOrder(orderReqDto, SecurityConstants.FROM);
            log.info("订单设置用户id响应:{}", JSONUtil.toJsonStr(singleResponse));
            if (singleResponse.isSuccess()) {
                customerLoginResDto.setResult("S");
                customerLoginResDto.setResultMsg("成功");
                apiRespDto = NewApiRespDto.success();
                apiRespDto.build(customerLoginResDto);
            } else {
                apiRespDto = NewApiRespDto.fail(singleResponse.getErrCode(), singleResponse.getErrMessage());
            }
        } catch (Exception e) {
            log.error("用户登录异常：{}", e.getMessage());
            customerLoginResDto.setResult("F");
            customerLoginResDto.setResultMsg(e.getMessage());
            apiRespDto = NewApiRespDto.fail(ApiRespCode.MISS_PARAM.getCode(), ApiRespCode.MISS_PARAM.getMsg());
        }

        apiRespDto.build(customerLoginResDto);

        return apiRespDto;
    }


}
