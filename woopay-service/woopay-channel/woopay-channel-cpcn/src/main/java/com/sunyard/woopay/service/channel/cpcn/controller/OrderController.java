package com.sunyard.woopay.service.channel.cpcn.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.manager.OrderManager;
import com.sunyard.woopay.service.channel.dto.request.*;
import com.sunyard.woopay.service.channel.dto.response.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName OrderController
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.controller
 * @Description: 交易订单相关接口
 * @Description: 延迟分账以及查询暂时不涉及
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/23 19:37
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping
@Api(value = "Order", tags = "交易订单相关接口")
public class OrderController {

    @Autowired
    private OrderManager orderManager;

    /**
     * @Method: payApi
     * @Description: 支付API
     * @author: guangw.dang
     * @Date: 2021/11/23 20:19
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5011Response>
     */
	@ApiOperation(value = "支付API", notes = "支付API")
    @Inner(value = false)
    @RequestMapping("/payApi")
    public R<PayApiResDto> payApi(@RequestBody PayApiDto payApiDto) throws Exception {
		try {
			return orderManager.payApi(payApiDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: orderColse
     * @Description: 订单关闭
     * @author: guangw.dang
     * @Date: 2021/11/23 20:23
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5014Response>
     */
	@ApiOperation(value = "订单关闭", notes = "订单关闭")
    @Inner(value = false)
    @RequestMapping("/orderColse")
    public R<OrderColseResDto> orderColse(@RequestBody OrderColseDto orderColseDto) throws Exception {
		try {
			return orderManager.orderColse(orderColseDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: quickPaymentConf
     * @Description: 快捷支付确认（短信验证）
     * @author: guangw.dang
     * @Date: 2021/11/23 20:28
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5015Response>
     */
	@ApiOperation(value = "快捷支付确认（短信验证）", notes = "快捷支付确认（短信验证）")
    @Inner(value = false)
    @RequestMapping("/quickPaymentConf")
    public R<QuickPaymentConfResDto> quickPaymentConf(@RequestBody QuickPaymentConfDto quickPaymentConfDto) throws Exception {
		try {
			return orderManager.quickPaymentConf(quickPaymentConfDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: PayQuery
     * @Description: 支付查询
     * @author: guangw.dang
     * @Date: 2021/11/23 20:32
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5016Response>
     */
	@ApiOperation(value = "支付查询", notes = "支付查询")
    @Inner(value = false)
    @RequestMapping("/payQuery")
    public R<PayQueryResDto> payQuery(@RequestBody PayQueryDto payQueryDto) throws Exception {
		try {
			return orderManager.payQuery(payQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: refund
     * @Description: 退款
     * @author: guangw.dang
     * @Date: 2021/11/23 20:36
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5021Response>
     */
	@ApiOperation(value = "退款", notes = "退款")
    @Inner(value = false)
    @RequestMapping("/refund")
    public R<RefundResDto> refund(@RequestBody RefundDto refundDto) throws Exception {
		try {
			return orderManager.refund(refundDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: refundQuery
     * @Description: 退款查询
     * @author: guangw.dang
     * @Date: 2021/11/23 20:39
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5026Response>
     */
	@ApiOperation(value = "退款查询", notes = "退款查询")
    @Inner(value = false)
    @RequestMapping("/refundQuery")
    public R<RefundQueryResDto> refundQuery(@RequestBody RefundQueryDto refundQueryDto) throws Exception {
		try {
			return orderManager.refundQuery(refundQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: delayAccount
     * @Description: 延迟分账
     * @author: guangw.dang
     * @Date: 2021/11/23 20:44
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5031Response>
     */
	@ApiOperation(value = "延迟分账", notes = "延迟分账")
    @Inner(value = false)
    @RequestMapping("/delayAccount")
    public R<DelayAccountResDto> delayAccount(@RequestBody DelayAccountDto delayAccountDto) throws Exception {
		try {
			return orderManager.delayAccount(delayAccountDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: delayAccountQuery
     * @Description: 延迟分账查询
     * @author: guangw.dang
     * @Date: 2021/11/23 20:45
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.aggregate.Tx5031Response>
     */
	@ApiOperation(value = "延迟分账查询", notes = "延迟分账查询")
    @Inner(value = false)
    @RequestMapping("/delayAccountQuery")
    public R<DelayAccountQueryResDto> delayAccountQuery(@RequestBody DelayAccountQueryDto delayAccountQueryDto) throws Exception {
		try {
			return orderManager.delayAccountQuery(delayAccountQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: userTradePermQuery
     * @Description: 用户权限开通查询
     * @author: guangw.dang
     * @Date: 2021/11/23 20:54
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4695Response>
     */
	@ApiOperation(value = "用户权限开通查询", notes = "用户权限开通查询")
    @Inner(value = false)
    @RequestMapping("/userTradePermQuery")
    public R<UserTradePermQueryResDto> userTradePermQuery(@RequestBody UserTradePermQueryDto userTradePermQueryDto) throws Exception {
		try {
			return orderManager.userTradePermQuery(userTradePermQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

    /**
     * @Method: statementDownload
     * @Description: 对账单下载
     * @author: guangw.dang
     * @Date: 2021/11/23 21:00
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.statement.Tx1850Response>
     */
	@ApiOperation(value = "对账单下载", notes = "对账单下载")
    @Inner(value = false)
    @RequestMapping("/statementDownload")
    public R<StatementDownloadResDto> statementDownload(@RequestBody StatementDownloadDto statementDownloadDto) throws Exception {
		try {
			return orderManager.statementDownload(statementDownloadDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }

}
