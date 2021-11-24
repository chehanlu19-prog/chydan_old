package com.sunyard.woopay.service.channel.cpcn.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.manager.OrderManager;
import com.sunyard.woopay.service.channel.dto.request.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import payment.api.tx.aggregate.*;
import payment.api.tx.foundationaccount.Tx4695Response;
import payment.api.tx.statement.Tx1850Response;

/**
 * @ClassName OrderController
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.controller
 * @Description:  交易订单相关接口
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/23 19:37
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping
public class OrderController {

    @Autowired
    private OrderManager orderManager;

    /**
     * @Method: payApi
     * @Description: 交易API
     * @author: guangw.dang
     * @Date: 2021/11/23 20:19
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5011Response>
     */
    @Inner(value = false)
    @RequestMapping("/payApi")
    public ResponseDto<Tx5011Response> payApi(@RequestBody PayApiDto payApiDto) throws Exception {

        return orderManager.payApi(payApiDto);
    }

    /**
     * @Method: orderColse
     * @Description: 订单关闭
     * @author: guangw.dang
     * @Date: 2021/11/23 20:23
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5014Response>
     */
    @Inner(value = false)
    @RequestMapping("/orderColse")
    public ResponseDto<Tx5014Response> orderColse(@RequestBody OrderColseDto orderColseDto) throws Exception {

        return orderManager.orderColse(orderColseDto);
    }

    /**
     * @Method: quickPaymentConf
     * @Description: 快捷支付确认（短信验证）
     * @author: guangw.dang
     * @Date: 2021/11/23 20:28
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5015Response>
     */
    @Inner(value = false)
    @RequestMapping("/quickPaymentConf")
    public ResponseDto<Tx5015Response> quickPaymentConf(@RequestBody QuickPaymentConfDto quickPaymentConfDto) throws Exception {

        return orderManager.quickPaymentConf(quickPaymentConfDto);
    }

    /**
     * @Method: PayQuery
     * @Description: 支付查询
     * @author: guangw.dang
     * @Date: 2021/11/23 20:32
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5016Response>
     */
    @Inner(value = false)
    @RequestMapping("/payQuery")
    public ResponseDto<Tx5016Response> payQuery(@RequestBody PayQueryDto payQueryDto) throws Exception {

        return orderManager.payQuery(payQueryDto);
    }

    /**
     * @Method: refund
     * @Description: 退款
     * @author: guangw.dang
     * @Date: 2021/11/23 20:36
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5021Response>
     */
    @Inner(value = false)
    @RequestMapping("/refund")
    public ResponseDto<Tx5021Response> refund(@RequestBody RefundDto refundDto) throws Exception {

        return orderManager.refund(refundDto);
    }

    /**
     * @Method: refundQuery
     * @Description: 退款查询
     * @author: guangw.dang
     * @Date: 2021/11/23 20:39
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5026Response>
     */
    @Inner(value = false)
    @RequestMapping("/refundQuery")
    public ResponseDto<Tx5026Response> refundQuery(@RequestBody RefundQueryDto refundQueryDto) throws Exception {

        return orderManager.refundQuery(refundQueryDto);
    }

    /**
     * @Method: delayAccount
     * @Description: 延迟分账
     * @author: guangw.dang
     * @Date: 2021/11/23 20:44
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5031Response>
     */
    @Inner(value = false)
    @RequestMapping("/delayAccount")
    public ResponseDto<Tx5031Response> delayAccount(@RequestBody DelayAccountDto delayAccountDto) throws Exception {

        return orderManager.delayAccount(delayAccountDto);
    }

    /**
     * @Method: delayAccountQuery
     * @Description: 延迟分账查询
     * @author: guangw.dang
     * @Date: 2021/11/23 20:45
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5031Response>
     */
    @Inner(value = false)
    @RequestMapping("/delayAccountQuery")
    public ResponseDto<Tx5036Response> delayAccountQuery(@RequestBody DelayAccountQueryDto delayAccountQueryDto) throws Exception {

        return orderManager.delayAccountQuery(delayAccountQueryDto);
    }

    /**
     * @Method: userTradePermQuery
     * @Description: 用户交易权限查询
     * @author: guangw.dang
     * @Date: 2021/11/23 20:54
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4695Response>
     */
    @Inner(value = false)
    @RequestMapping("/userTradePermQuery")
    public ResponseDto<Tx4695Response> userTradePermQuery(@RequestBody UserTradePermQueryDto userTradePermQueryDto) throws Exception {

        return orderManager.userTradePermQuery(userTradePermQueryDto);
    }

    /**
     * @Method: statementDownload
     * @Description: 对账单下载
     * @author: guangw.dang
     * @Date: 2021/11/23 21:00
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.statement.Tx1850Response>
     */
    @Inner(value = false)
    @RequestMapping("/statementDownload")
    public ResponseDto<Tx1850Response> statementDownload(@RequestBody StatementDownloadDto statementDownloadDto) throws Exception {

        return orderManager.statementDownload(statementDownloadDto);
    }

}
