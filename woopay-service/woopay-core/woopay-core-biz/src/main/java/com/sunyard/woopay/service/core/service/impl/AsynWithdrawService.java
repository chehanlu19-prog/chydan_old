package com.sunyard.woopay.service.core.service.impl;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.api.common.constant.enums.ChannelTypeEnum;
import com.kuye.chydan.api.common.constant.enums.MessageTransType;
import com.kuye.chydan.api.common.constant.enums.ReceiverType;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.StringUtils;
import com.kuye.chydan.service.channel.dto.builder.WithdrawDtoBuilder;
import com.kuye.chydan.service.channel.dto.request.WithDrawalDto;
import com.kuye.chydan.service.channel.dto.response.WithDrawalResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.core.dto.req.CapitalLogCreateReqDto;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventReqParam;
import com.kuye.chydan.service.message.dto.MessageSendNotifyRequestDto;
import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
import com.kuye.chydan.service.order.dto.resp.GalleryCreateRespDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.exception.UnknownException;
import com.sunyard.woopay.common.core.util.JsonUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.data.entity.CapitalLogGallery;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.config.CpcnConfig;
import com.sunyard.woopay.service.core.dto.CapitallogCreateReqDtoBuilder;
import com.sunyard.woopay.service.core.manager.CapitalLogManager;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2022/1/19 21:10
 */

@Service
@Slf4j
public class AsynWithdrawService {

    @Autowired(required = false)
    private ChydanAcctFeign chydanAcctFeign;

    @Autowired(required = false)
    private ChydanCpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    private CapitalLogManager capitalLogManager;

    @Autowired
    private CpcnConfig cpcnConfig;

    @Resource
    private ChydanMessageNotifyFeign messageNotifyFeign;

    /**
     * 异步执行提现操作
     * @param orderLogFund
     * @param bookQueryRespDto
     */
    @Async
    public void execute(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
        executeComm(orderLogFund,bookQueryRespDto);
    }

    /**
     * 同步执行提现操作
     * @param orderLogFund
     * @param bookQueryRespDto
     */
    public void sysExecute(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
        executeComm(orderLogFund,bookQueryRespDto);
    }


    public void executeComm(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
        // 创建通道下单流水
        CapitalLogCreateReqDto orderLogGallery = packOrderLogGallery(orderLogFund, bookQueryRespDto);
        // 记录订单
        R<GalleryCreateRespDto> r2 = capitalLogManager.galleryCreate(orderLogGallery);
        if (r2.isFail()) {
            throw new BusinessProcessFailException(OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getCode(), r2.getMsg());
        }
        // 组装通道报文
        WithDrawalDto withDrawalDto = packRechargeDto(r2.getData(), orderLogGallery, orderLogFund);
        withDrawalDto.setNoticeURL(cpcnConfig.getNoticeUrl());
        com.kuye.chydan.common.core.constant.R<WithDrawalResDto> r3 = cpcnServiceFeign.withDrawal(withDrawalDto,SecurityConstants.FROM_IN);
        if (r3.isFail() || r3.getData() == null) {
            //TODO 下单失败 回退资金  冻结转可用
            log.info("下单失败,回退资金,冻结转可用:资金流水号{},账簿号{}",orderLogFund.getOrderId(),bookQueryRespDto.getBookNo());
            dealError(orderLogFund,bookQueryRespDto,r3.getCode() +"",r3.getMsg());
            throw new BusinessProcessFailException(OrderPayDealError.GALLERY_ORDER_FAIL.getCode(), r3.getMsg());
        }
        WithDrawalResDto result = r3.getData();
        switch (result.getStatus()) {
            case "20":
                // 处理中
                log.info("下单成功，通道处理中，通道回执:{}",result);
                processing(result.getResponseCode(), result.getResponseMessage(), orderLogFund, orderLogGallery);
                break;
            case "40":
                // 处理失败
                log.info("下单成功，通道处理失败，通道回执:{}",result);
                dealFailed(result, orderLogFund, orderLogGallery,bookQueryRespDto);
                break;
            default:
                // 未知情况
                break;
        }
    }

    private void processing(String responseCode, String responseMessage, OrderLogFund orderLogFund, CapitalLogCreateReqDto orderLogGallery) {
        // 更新通道流水状态
        CapitalLogGallery galleryLogUpdateReqDto = new CapitalLogGallery();
        galleryLogUpdateReqDto.setTradeNo(orderLogGallery.getTradeNo());
        // 支付中
        galleryLogUpdateReqDto.setTrxStatus("2");
        galleryLogUpdateReqDto.setRespCode(responseCode);
        galleryLogUpdateReqDto.setRespMsg(responseMessage);
        R r1 = capitalLogManager.galleryLogUpdate(galleryLogUpdateReqDto);
        // 更新充值订单状态
        orderLogFund.setOrderStatus("1");
        orderLogFund.setOrderStatusDesc("处理中");
        //入参转换
//		OrderLogFundDto orderLogFundReqDto = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
        R<Boolean> r2 = orderLogFundService.updateFundLog(orderLogFund);
        if (r2.isFail()||!r2.getData()) {
            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(), OrderPayDealError.ORDER_UPDATE_FAIL.getMsg());
        }
    }

    private void dealFailed(WithDrawalResDto result, OrderLogFund orderLogFund, CapitalLogCreateReqDto orderLogGallery,BookQueryRespDto bookQueryRespDto) {
        // 更新通道流水状态
        CapitalLogGallery galleryLogUpdateReqDto = new CapitalLogGallery();
        galleryLogUpdateReqDto.setTradeNo(orderLogGallery.getTradeNo());
        // 支付失败
        galleryLogUpdateReqDto.setTrxStatus("4");
        galleryLogUpdateReqDto.setRespCode(result.getResponseCode());
        galleryLogUpdateReqDto.setRespMsg(result.getResponseMessage());
        galleryLogUpdateReqDto.setExtRespInfo(JsonUtil.beanToJsonAsStr(result));
        R r1 = capitalLogManager.galleryLogUpdate(galleryLogUpdateReqDto);
        // 更新提现订单状态
        orderLogFund.setOrderStatus("6");
        orderLogFund.setOrderStatusDesc("已失败");
        orderLogFund.setRespCode(result.getResponseCode());
        orderLogFund.setRespMsg(result.getResponseMessage());
        //入参转换
//		OrderLogFundDto orderLogFundReqDto = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
        sendMessage(orderLogFund.getOrderId(),result.getResponseMessage());
		R<Boolean> r2 = orderLogFundService.updateFundLog(orderLogFund);
        if (r2.isFail()||!r2.getData()) {
            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(),OrderPayDealError.ORDER_UPDATE_FAIL.getMsg());
        }
        // 调用账户中心回退资金
        dealError(orderLogFund,bookQueryRespDto,result.getResponseCode(),result.getResponseMessage());
    }


    private WithDrawalDto packRechargeDto(GalleryCreateRespDto data, CapitalLogCreateReqDto galleryCreateReqDto, OrderLogFund content) {
        return WithdrawDtoBuilder.instance().txSN(data.getGalleryOrderId())
                .userID(galleryCreateReqDto.getPayeeAcctNo())
                .bindingTxSN(content.getBkAcctId())
                .arrivalType(StringUtils.equals(content.getReserve1(), "0") ? "20" : "10")
                .amount(galleryCreateReqDto.getAmount())
                .build();
    }

    private CapitalLogCreateReqDto packOrderLogGallery(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
        CapitallogCreateReqDtoBuilder builder = CapitallogCreateReqDtoBuilder.initWithdraw(orderLogFund,bookQueryRespDto);
        builder.setPayerAcctNo(bookQueryRespDto.getOutUserId());
        builder.setPayerName(bookQueryRespDto.getAcctName());
        builder.setPayeeAcctNo(bookQueryRespDto.getOutUserId());
        builder.setPayeeName(bookQueryRespDto.getAcctName());
        return builder.build();
    }

    private void dealError(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto,String code ,String msg) {
        log.info("通道处理失败，资金回退");
        TransElecDto transElecDto=pack(orderLogFund,bookQueryRespDto);
        SingleResponse rr=chydanAcctFeign.transAcctBooK(transElecDto, SecurityConstants.FROM_IN);
        if (!rr.isSuccess() || rr.getData()==null) {
            throw new UnknownException(SystemError.UNKNOWN_ERROR.getCode(),"资金回退失败！");
        }
        orderLogFund.setOrderStatus("6");
        orderLogFund.setOrderStatusDesc("已失败");
        orderLogFund.setRespCode(code);
        orderLogFund.setRespMsg(msg);
        //入参转换
//		OrderLogFundDto orderLogFundReqDto = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
//		R<Boolean> r = woopayOrderFeign.updateOrderLogFund(orderLogFundReqDto);
//        if (r.isFail() || !r.getData()) {
//            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(), r.getMsg());
//        }
        sendMessage(orderLogFund.getOrderId(),msg);
        R<Boolean> r2 = orderLogFundService.updateFundLog(orderLogFund);
        if (r2.isFail()||!r2.getData()) {
            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(),OrderPayDealError.ORDER_UPDATE_FAIL.getMsg());
        }
    }

    /**
     * 组装回退资金入参
     * @param orderLogFund
     * @param bookQueryRespDto
     * @return
     */
    private TransElecDto pack(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
        TransElecDto condition = new TransElecDto();
        condition.setBlngSrcTp(orderLogFund.getBlngSrcTp());
        condition.setBlngSrcId(orderLogFund.getBlngSrcId());
        condition.setGalleryId(bookQueryRespDto.getGalleryId());
        condition.setBookType(orderLogFund.getBookType());
        condition.setTransType("1");//划转类型 冻结转可用
        condition.setTransAmt(orderLogFund.getActionAmt().toString());
        condition.setTradeNo(orderLogFund.getOrderId());
        if(StringUtils.isNotEmpty(orderLogFund.getRemark())){
            condition.setRemark(orderLogFund.getRemark());
        }
        return condition;
    }

    private void sendMessage(String orderId,String errorMsg) {

        //封装消息参数
        MessageSendNotifyRequestDto messageSendNotifyRequestDto = new MessageSendNotifyRequestDto();
        messageSendNotifyRequestDto.setRouteMeth(ChannelTypeEnum.FEI_SHU_ROBOT.getCode()); //路由方式-飞书机器人
        messageSendNotifyRequestDto.setTransType(MessageTransType.RECHARGE_WITHDRAW_EXEC.getCode()); //充值提现处理异常预警
        messageSendNotifyRequestDto.setReceiveType(ReceiverType.P.getCode()); //平台接收
        EventReqParam eventReqParam = new EventReqParam();

        Map<String, Object> map = new HashMap();
        map.put("orderType", "提现");
        map.put("orderId", orderId);
        map.put("errorMsg", errorMsg);
        eventReqParam.setTemplateParam(map);
        messageSendNotifyRequestDto.setEventParam(eventReqParam);
        log.info("发送飞书入参:【{}】", JSON.toJSON(messageSendNotifyRequestDto));
        messageNotifyFeign.sendMessage(messageSendNotifyRequestDto,SecurityConstants.FROM_IN);

    }
}
