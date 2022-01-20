package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.exception.UnknownException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.exchange.dto.OrderPayRechargeReqContent;
import com.sunyard.woopay.exchange.dto.OrderPayRechargeRespContent;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.channel.builder.RechargeDtoBuilder;
import com.sunyard.woopay.service.channel.dto.request.RechargeDto;
import com.sunyard.woopay.service.channel.dto.response.RechargeResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.builder.GalleryCreateReqDtoBuilder;
import com.sunyard.woopay.service.order.dto.req.GalleryCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.GalleryLogUpdateReqDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryCreateRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author xin.zh
 * @description 充值交易处理类
 * @createTime 2021/12/16 21:40
 */
@Slf4j
@Service
public class RechargeManager {

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired
    private AccountServiceFeign accountServiceFeign;

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    /**
     * 处理充值业务
     *
     * @param reqDto
     * @return
     */
    public OrderPayRechargeRespContent service(ApiReqDto<OrderPayRechargeReqContent> reqDto) {
        // 充值手续费固定,预充值扣除
        // 根据发起来源不同做校验
        // 接口发起必须验证外部订单号是否重复
        if (StringUtils.equals(reqDto.getContent().getOperatorSource(), "0")) {
            validateDuplicate(reqDto.getContent().getOutOrderId());
        } else {
            // 管理端发起需获取当前用户信息
            WoopayUser user = getUser();
            // 存入
            reqDto.getContent().setOperatorId(user.getId().toString());
            reqDto.getContent().setOperatorName(user.getUsername());
        }
        // 根据账户号+账簿类型查询电子账簿
        ElecBookPo elecBookPo = queryAndValidate(reqDto.getContent().getAcctNo(), reqDto.getContent().getBookType());
        // 验证账户所属源+所属源编号与接口传递是否一致
        validateBlngSrc(elecBookPo, reqDto.getContent());
        // 记录订单,订单状态为待充值
        OrderLogFund orderLogFund = packOrderLog(reqDto, elecBookPo);
        R<Boolean> r = woopayOrderFeign.saveOrderLogFund(orderLogFund);
        if (r.isFail() || !r.getData()) {
            throw new BusinessProcessFailException(OrderPayDealError.ORDER_RECORD_FAIL.getCode(), r.getMsg());
        }
        // 记录通道流水表,调用通道充值接口
        GalleryCreateReqDto orderLogGallery = packOrderLogGallery(orderLogFund, elecBookPo);
        R<GalleryCreateRespDto> r2 = woopayOrderFeign.galleryCreate(orderLogGallery);
        if (r2.isFail()) {
            throw new BusinessProcessFailException(OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getCode(), r2.getMsg());
        }
        // 组装通道报文
        RechargeDto rechargeDto = packRechargeDto(r2.getData(), orderLogGallery, reqDto.getContent());
        R<RechargeResDto> r3 = cpcnServiceFeign.recharge(rechargeDto);
        if (r3.isFail() || r3.getData() == null || StringUtils.isEmpty(r3.getData().getEBankPayURL())) {
            throw new BusinessProcessFailException(OrderPayDealError.GALLERY_ORDER_FAIL.getCode(), r3.getMsg());
        }
        // 更新通道流水状态
        GalleryLogUpdateReqDto galleryLogUpdateReqDto = new GalleryLogUpdateReqDto();
        galleryLogUpdateReqDto.setGalleryOrderId(r2.getData().getGalleryOrderId());
        // 支付中
        galleryLogUpdateReqDto.setTrxStatus("2");
        R r4 = woopayOrderFeign.galleryLogUpdate(galleryLogUpdateReqDto);
        if (r4.isFail()) {
            throw new UnknownException(OrderPayDealError.GALLERY_ORDER_UPDATE_FAIL.getCode(), r4.getMsg());
        }
        // 更新充值订单状态
        orderLogFund.setOrderStatus("1");
        orderLogFund.setOrderStatusDesc("支付中");
        orderLogFund.setEbankPayUrl(r3.getData().getEBankPayURL());
        R<Boolean> r5 = woopayOrderFeign.updateOrderLogFund(orderLogFund);
        if (r5.isFail() || !r5.getData()) {
            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(), r5.getMsg());
        }
        // 组装应答报文
        return new OrderPayRechargeRespContent(r3.getData().getEBankPayURL());
        // 异步获取充值结果
        // 更新充值结果，充值成功发起记账
        // 记账成功,充值完成
    }

    private RechargeDto packRechargeDto(GalleryCreateRespDto data, GalleryCreateReqDto galleryCreateReqDto, OrderPayRechargeReqContent content) {
        return RechargeDtoBuilder.instance().txSN(data.getGalleryOrderId())
                .userID(galleryCreateReqDto.getPyeeId())
                .amount(galleryCreateReqDto.getAmt())
                .pageURL(content.getPageURL())
                .bankID(content.getBankId())
                .bankAccountType(content.getBankAccountType())
                .build();
    }

    private GalleryCreateReqDto packOrderLogGallery(OrderLogFund orderLogFund, ElecBookPo elecBookPo) {
        return GalleryCreateReqDtoBuilder.initRecharge(orderLogFund, elecBookPo).build();
    }

    private OrderLogFund packOrderLog(ApiReqDto<OrderPayRechargeReqContent> reqDto, ElecBookPo elecBookPo) {
        OrderPayRechargeReqContent content = reqDto.getContent();
        String orderId = sequence.nextNo();
        return OrderLogFundBuilder.init()
                .orderId(orderId)
                .outOrderId(StringUtils.isEmpty(content.getOutOrderId()) ? orderId : content.getOutOrderId())
                .actionType("0")
                .requestDate(reqDto.getReqDate())
                .requestTime(reqDto.getReqTime())
                .blngSrcTp(content.getBlngSrcTp())
                .blngSrcId(content.getBlngSrcId())
                .acctNo(content.getAcctNo())
                .bookType(content.getBookType())
                .bookNo(elecBookPo.getBookNo())
                .actionAmt(new BigDecimal(content.getActionAmt()))
                .operatorSource(content.getOperatorSource())
                .operatorId(content.getOperatorId())
                .operatorName(content.getOperatorName())
                .bankId(content.getBankId())
                .bankAccountType(content.getBankAccountType())
                .build();
    }

    private void validateBlngSrc(ElecBookPo elecBookPo, OrderPayRechargeReqContent content) {
        if (!StringUtils.equals(elecBookPo.getBlngSrcTp(), content.getBlngSrcTp())) {
            ParamValidateUtils.throwIllegalParamException("blngSrcTp");
        }
        if (!StringUtils.equals(elecBookPo.getBlngSrcId(), content.getBlngSrcId())) {
            ParamValidateUtils.throwIllegalParamException("blngSrcId");
        }
    }

    private ElecBookPo queryAndValidate(@NotNull @MaxLength(64) String acctNo, @NotNull @RangeValues({"01", "02", "03", "04", "05"}) String bookType) {
        R<ElecBookPo> r = accountServiceFeign.findOne(acctNo, bookType, SecurityConstants.FROM_IN);
        if (r.isFail()) {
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

    private void validateDuplicate(@MaxLength(64) @NotContainChinese @NotContainSpecialChar String outOrderId) {
        R<OrderLogFund> r = woopayOrderFeign.queryRecharge(outOrderId);
        if (r.isFail()) {
            log.error("查询充值订单失败, 应答码[{}], 应答信息[{}]", r.getCode(), r.getMsg());
            // 查询失败, 订单服务异常
            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
        if (r.getData() != null) {
            // 查询失败, 订单服务异常
            throw new BusinessProcessFailException(OrderPayDealError.REQ_ORDID_IS_REPEAT);
        }
    }
}
