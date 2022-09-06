package com.sunyard.woopay.service.core.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.builder.RechargeDtoBuilder;
import com.kuye.chydan.service.channel.dto.request.RechargeDto;
import com.kuye.chydan.service.channel.dto.response.RechargeResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.core.dto.req.CapitalLogCreateReqDto;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.kuye.chydan.service.order.dto.req.GalleryCreateReqDto;
import com.kuye.chydan.service.order.dto.req.GalleryLogUpdateReqDto;
import com.kuye.chydan.service.order.dto.resp.GalleryCreateRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.kuye.chydan.service.order.dto.req.account.ElecBookPo;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeValues;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.CapitalLogGallery;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.builder.GalleryCreateReqDtoBuilder;
import com.sunyard.woopay.service.core.dto.CapitallogCreateReqDtoBuilder;
import com.sunyard.woopay.service.core.dto.req.AcctRechargeReqContent;
import com.sunyard.woopay.service.core.dto.resp.OrderPayRechargeRespContent;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author hwx
 * @description 充值交易处理类-新
 * @createTime 2022/05/25 14:31
 */
@Slf4j
@Service
public class PlatAcctRechargeManager {

    @Autowired(required = false)
    private ChydanOrderFeign woopayOrderFeign;

    @Autowired
    private ChydanAcctFeign accountServiceFeign;


    @Autowired(required = false)
    private ChydanCpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private CapitalLogManager capitalLogManager;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private OrderLogFundService orderLogFundService;

    /**
     * 处理充值业务
     *
     * @param reqDto
     * @return
     */
    public NewApiRespDto<OrderPayRechargeRespContent> rechargePlat(AcctRechargeReqContent reqDto) {
            // 管理端发起需获取当前用户信息
            WoopayUser user = getUser();
            // 存入
            reqDto.setOperatorId(user.getId().toString());
            reqDto.setOperatorName(user.getUsername());
//        }
        // 根据账户号+账簿类型查询电子账簿
        ElecBookPo elecBookPo = queryAndValidate(reqDto.getAcctNo(), reqDto.getBookType());
        // 验证账户所属源+所属源编号与接口传递是否一致
        validateBlngSrc(elecBookPo, reqDto);
        // 记录订单,订单状态为待充值
        OrderLogFund orderLogFund = packOrderLog(reqDto, elecBookPo);
        //入参转化
//		OrderLogFundDto orderLogFundReqDto = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
        log.info("资方充值订单流水：{}",orderLogFund);
        R<Boolean> r = orderLogFundService.saveFundLog(orderLogFund);
        if (r.isFail()|| !r.getData()) {
//            throw new BusinessProcessFailException(OrderPayDealError.ORDER_RECORD_FAIL.getCode(), r.getMsg());
            log.info("记录订单,订单状态为待充值————失败：",r.getMsg());
            return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.ORDER_RECORD_FAIL.getCode(),r.getMsg()));
        }
        // 记录通道流水表,调用通道充值接口
//        GalleryCreateReqDto orderLogGallery = packOrderLogGallery(orderLogFund, elecBookPo);
        CapitalLogCreateReqDto orderLogGallery=packOrderLogGallery(orderLogFund,elecBookPo);
        log.info("通道订单流水订单流水：{}",orderLogGallery);
        R<GalleryCreateRespDto> r2 = capitalLogManager.galleryCreate(orderLogGallery);
        if (r2.isFail()) {
//            throw new BusinessProcessFailException(OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getCode(), r2.getMsg());
            log.info("记录通道流水表,调用通道充值接口————失败：",r.getMsg());
            return NewApiRespDto.fail(OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getCode(),r.getMsg());
        }
        // 组装通道报文
        RechargeDto rechargeDto = packRechargeDto(r2.getData(), orderLogGallery, reqDto);
        com.kuye.chydan.common.core.constant.R<RechargeResDto> r3 = cpcnServiceFeign.recharge(rechargeDto,SecurityConstants.FROM_IN);
        if (r3.isFail() || r3.getData() == null || StringUtils.isEmpty(r3.getData().getEBankPayURL())) {
//            throw new BusinessProcessFailException(OrderPayDealError.GALLERY_ORDER_FAIL.getCode(), r3.getMsg());
            log.info("通道下单失败：",r.getMsg());
            return NewApiRespDto.fail(OrderPayDealError.GALLERY_ORDER_FAIL.getCode(),r.getMsg());
        }
        // 更新通道流水状态
        CapitalLogGallery galleryLogUpdate = new CapitalLogGallery();
        galleryLogUpdate.setTradeNo(r2.getData().getGalleryOrderId());
        // 支付中
        galleryLogUpdate.setTrxStatus("2");
        R r4 = capitalLogManager.galleryLogUpdate(galleryLogUpdate);
        if (r4.isFail()) {
//            throw new UnknownException(OrderPayDealError.GALLERY_ORDER_UPDATE_FAIL.getCode(), r4.getMsg());
            log.info("更新订单支付通道流水失败：",r.getMsg());
            return NewApiRespDto.fail(OrderPayDealError.GALLERY_ORDER_UPDATE_FAIL.getCode(),r.getMsg());
        }
        // 更新充值订单状态
        orderLogFund.setOrderStatus("1");
        orderLogFund.setOrderStatusDesc("支付中");
        orderLogFund.setRespMsg("充值中");
        orderLogFund.setRespCode(r3.getData().getResponseCode());
        orderLogFund.setEbankPayUrl(r3.getData().getEBankPayURL());
        //orderLogFund复制
        R<Boolean> r5 = orderLogFundService.updateFundLog(orderLogFund);
        if (r5.isFail() || !r5.getData())  {
//            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(), r5.getMsg());
            log.info("更新订单流水失败：",r.getMsg());
            return NewApiRespDto.fail(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(),r.getMsg());
        }
        // 组装应答报文
        log.info("充值下单成功，返回收银台连接：",r3.getData().getEBankPayURL());
        return NewApiRespDto.success(NewResponseDto.successResp(new OrderPayRechargeRespContent(r3.getData().getEBankPayURL())));
        // 异步获取充值结果
        // 更新充值结果，充值成功发起记账
        // 记账成功,充值完成
    }

    private RechargeDto packRechargeDto(GalleryCreateRespDto data, CapitalLogCreateReqDto capitalLogCreateReqDto, AcctRechargeReqContent content) {
        return RechargeDtoBuilder.instance().txSN(data.getGalleryOrderId())
                .userID(capitalLogCreateReqDto.getPayeeAcctNo())
                .amount(capitalLogCreateReqDto.getAmount())
                .pageURL(content.getPageURL())
                .bankID(content.getBankId())
                .bankAccountType(content.getBankAccountType())
                .build();
    }

    private CapitalLogCreateReqDto packOrderLogGallery(OrderLogFund orderLogFund, ElecBookPo elecBookPo) {
        return CapitallogCreateReqDtoBuilder.initRecharge(orderLogFund, elecBookPo).build();
    }

    private OrderLogFund packOrderLog(AcctRechargeReqContent content, ElecBookPo elecBookPo) {

        String orderId = sequence.nextNo();
        return OrderLogFundBuilder.init()
                .orderId(orderId)
                .outOrderId(StringUtils.isEmpty(content.getOutOrderId()) ? orderId : content.getOutOrderId())
                .actionType("0")
                .requestDate(DateUtils.getDate())
                .requestTime(DateUtils.getTime())
                .blngSrcTp(content.getBlngSrcTp())
                .blngSrcId(content.getBlngSrcId())
                .acctNo(content.getAcctNo())
                .bookType(content.getBookType())
                .bookNo(elecBookPo.getBookNo())
                .actionAmt(new BigDecimal(content.getAmount()))
                .operatorSource("1")
                .operatorId(content.getOperatorId())
                .operatorName(content.getOperatorName())
                .bankId(content.getBankId())
                .bankAccountType(content.getBankAccountType())
                .payerId(content.getBankId())
                .cashierId(elecBookPo.getBookNo())
                .cashierName(elecBookPo.getBookName())
                .build();
    }

    private void validateBlngSrc(ElecBookPo elecBookPo, AcctRechargeReqContent content) {
        if (!StringUtils.equals(elecBookPo.getBlngSrcTp(), content.getBlngSrcTp())) {
            ParamValidateUtils.throwIllegalParamException("blngSrcTp");
        }
        if (!StringUtils.equals(elecBookPo.getBlngSrcId(), content.getBlngSrcId())) {
            ParamValidateUtils.throwIllegalParamException("blngSrcId");
        }
    }

    private ElecBookPo queryAndValidate(@NotNull @MaxLength(64) String acctNo, @NotNull @RangeValues({"01", "02", "03", "04", "05"}) String bookType) {
        SingleResponse<ElecBookPo> r = accountServiceFeign.findOne(acctNo, bookType, SecurityConstants.FROM_IN);
        if (!r.isSuccess()) {
            throw new BusinessProcessFailException(OrderPayDealError.BOOK_QUERY_FAIL);
        }
        ElecBookPo elecBookPo = r.getData();
        if (elecBookPo == null) {
            throw new BusinessProcessFailException(OrderPayDealError.BOOK_NOT_EXIST);
        }
        return elecBookPo;
    }

    private WoopayUser getUser() {
        WoopayUser user = SecurityUtils.getUser();
        if (user == null || user.getId() == null || StringUtils.isEmpty(user.getId().toString())) {
            throw new AuthValidateException(OrderPayDealError.USER_NOT_LOGIN);
        }
        return user;
    }

}
