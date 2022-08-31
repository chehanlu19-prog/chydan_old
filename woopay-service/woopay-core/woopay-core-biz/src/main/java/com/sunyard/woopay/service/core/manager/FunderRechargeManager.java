package com.sunyard.woopay.service.core.manager;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.builder.RechargeDtoBuilder;
import com.kuye.chydan.service.channel.dto.request.RechargeDto;
import com.kuye.chydan.service.channel.dto.response.RechargeResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.core.dto.req.AcctFundRechargeDto;
import com.kuye.chydan.service.core.dto.req.CapitalLogCreateReqDto;
import com.kuye.chydan.service.core.dto.req.FunderWithdrawReqDto;
import com.kuye.chydan.service.core.dto.resp.FunderRechargeRespContent;
import com.kuye.chydan.service.core.dto.resp.FunderWithdrawRespDto;
import com.kuye.chydan.service.order.dto.req.account.ElecBookPo;
import com.kuye.chydan.service.order.dto.resp.GalleryCreateRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeValues;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.CapitalLogGallery;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.service.core.dto.CapitallogCreateReqDtoBuilder;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import com.sunyard.woopay.service.core.service.impl.AsynWithdrawService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description 资方充值
 * @Author : zyf
 * @Date : 2021/11/28 09:44
 * @Version : 1.0
 */
@Slf4j
@Service("funderRechargeService")
public class FunderRechargeManager {

    @Autowired(required = false)
    private ChydanAcctFeign accountServiceFeign;

    @Autowired(required = false)
    private ChydanCpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    private CapitalLogManager capitalLogManager;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private AsynWithdrawService asynWithdrawService;

    public SingleResponse<FunderRechargeRespContent> funderRechanrge(AcctFundRechargeDto reqDto){
        log.info("资方提现入参:{}",reqDto);
        //参数检验
        reqDto.validateParam();
        Map<String, Object> context=new HashMap<>();
        //充值
        Rresult<FunderRechargeRespContent> makeRechargeRe = makeRecharge(reqDto);
        if(makeRechargeRe.isFail()){
            return  SingleResponse.buildFailure(makeRechargeRe.getCode(),makeRechargeRe.getMsg());
        }
        return SingleResponse.buildSuccess(makeRechargeRe.getData());

    }

    private void validateDuplicate(String outOrderId) {
        if (StringUtils.isEmpty(outOrderId)) {
            ParamValidateUtils.throwMissParamException("outOrderId");
        }
        OrderLogFund fundInfo = orderLogFundService.queryWithdraw(outOrderId);
        if (fundInfo != null) {
            // 查询失败, 订单服务异常
            throw new OrderPayDealException(OrderPayDealError.ORDER_REQ_REPEAT_ERROR);
        }
    }


    public Rresult<FunderRechargeRespContent> makeRecharge(AcctFundRechargeDto reqContentDto) {
        FunderRechargeRespContent funderRechargeRespContent=new FunderRechargeRespContent();
        // 接口需要校验外部订单号, 不允许出现相同的提现订单， 出现失败使用新的外部订单号再次提交即可
        OrderLogFund fundInfo = orderLogFundService.queryWithdraw(reqContentDto.getOutOrderId());
        if(null !=fundInfo){
            log.info("重复的外部请求流水:{}", reqContentDto.getOutOrderId());
//            throw new OrderPayDealException(OrderPayDealError.ORDER_REQ_REPEAT_ERROR);
            funderRechargeRespContent.setResult("ORDER_REQ_REPEAT_ERROR");
            funderRechargeRespContent.setResultMsg(OrderPayDealError.ORDER_REQ_REPEAT_ERROR.getMsg());
            return Rresult.failed("REPEAT_OUT_REQUEST", "请求订单号重复！");
        }
        //TODO 根据账户号+账簿类型查询电子账簿  默认使用资方余额账簿 BOOK_BALANCE
        ElecBookPo elecBookPo = queryAndValidate(reqContentDto.getAcctId(), "BOOK_BALANCE");
        // 验证账户所属源+所属源编号与接口传递是否一致
        log.info("账户信息:{}",elecBookPo);
        validateBlngSrc(elecBookPo, reqContentDto);
        // 记录订单,订单状态为待充值
        OrderLogFund orderLogFund = packOrderLog(reqContentDto, elecBookPo);
        log.info("资方充值订单流水：{}",orderLogFund);
        Boolean r = orderLogFundService.save(orderLogFund);
        if (!r) {
//            throw new BusinessProcessFailException(OrderPayDealError.ORDER_RECORD_FAIL.getCode(), r.getMsg());
//            return ApiRespDto.ok(ResponseDto.failureResp(OrderPayDealError.ORDER_RECORD_FAIL.getCode(),r.getMsg()));
            funderRechargeRespContent.setResult(OrderPayDealError.ORDER_RECORD_FAIL.getCode());
            funderRechargeRespContent.setResultMsg(OrderPayDealError.ORDER_RECORD_FAIL.getMsg());
            return Rresult.failed(OrderPayDealError.ORDER_RECORD_FAIL.getCode(), OrderPayDealError.ORDER_RECORD_FAIL.getMsg());
        }
        // 记录通道流水表,调用通道充值接口
//        GalleryCreateReqDto orderLogGallery = packOrderLogGallery(orderLogFund, elecBookPo);
        CapitalLogCreateReqDto orderLogGallery=packOrderLogGallery(orderLogFund,elecBookPo);
        log.info("通道订单流水订单流水：{}",orderLogGallery);
        R<GalleryCreateRespDto> r2 = capitalLogManager.galleryCreate(orderLogGallery);
        if (r2.isFail()) {
            funderRechargeRespContent.setResult(OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getCode());
            funderRechargeRespContent.setResultMsg(OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getMsg());
            return Rresult.failed(OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getCode(), OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getMsg());        }
        // 组装通道报文
        RechargeDto rechargeDto = packRechargeDto(r2.getData(), orderLogGallery, reqContentDto);
        R<RechargeResDto> r3 = cpcnServiceFeign.recharge(rechargeDto);
        if (r3.isFail() || r3.getData() == null || StringUtils.isEmpty(r3.getData().getEBankPayURL())) {
            String message="";
            if(StringUtils.isEmpty(r3.getData().getResponseMessage())){
                message=r3.getMsg();
            }else {
                message=r3.getData().getResponseMessage();
            }
            funderRechargeRespContent.setResult(OrderPayDealError.GALLERY_ORDER_FAIL.getCode());
            funderRechargeRespContent.setResultMsg(message);
            return Rresult.failed(OrderPayDealError.GALLERY_ORDER_FAIL.getCode(), message);
        }
        // 更新通道流水状态
        CapitalLogGallery galleryLogUpdate = new CapitalLogGallery();
        galleryLogUpdate.setTradeNo(r2.getData().getGalleryOrderId());
        // 支付中
        galleryLogUpdate.setTrxStatus("2");
        R r4 = capitalLogManager.galleryLogUpdate(galleryLogUpdate);
        if (r4.isFail()) {
            funderRechargeRespContent.setResult(OrderPayDealError.GALLERY_ORDER_UPDATE_FAIL.getCode());
            funderRechargeRespContent.setResultMsg(r4.getMsg());
            return Rresult.failed(OrderPayDealError.GALLERY_ORDER_UPDATE_FAIL.getCode(), "通道流水更新失败");
        }
        // 更新充值订单状态
        orderLogFund.setOrderStatus("1");
        orderLogFund.setOrderStatusDesc("支付中");
        orderLogFund.setRespMsg("充值中");
        orderLogFund.setRespCode(r3.getData().getResponseCode());
        orderLogFund.setEbankPayUrl(r3.getData().getEBankPayURL());

        if (!orderLogFundService.updateById(orderLogFund)) {
            funderRechargeRespContent.setResult(OrderPayDealError.ORDER_UPDATE_FAIL.getCode());
            funderRechargeRespContent.setResultMsg(OrderPayDealError.ORDER_UPDATE_FAIL.getMsg());
            return Rresult.failed(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(), "通道流水更新失败");
    }
        // 组装应答报文
//        FunderRechargeRespContent funderRechargeRespContent=new FunderRechargeRespContent(r3.getData().getEBankPayURL());
        funderRechargeRespContent.setEBankPayURL(r3.getData().getEBankPayURL());
        funderRechargeRespContent.setResult("S");
        funderRechargeRespContent.setResultMsg("充值申请成功");
        return Rresult.ok(funderRechargeRespContent,"充值申请成功");
        // 异步获取充值结果
        // 更新充值结果，充值成功发起记账
        // 记账成功,充值完成
    }

    private RechargeDto packRechargeDto(GalleryCreateRespDto data, CapitalLogCreateReqDto capitalLogCreateReqDto, AcctFundRechargeDto content) {
        if(StringUtils.isEmpty(content.getPageURL())){
            content.setPageURL("https://www.baidu.com/");
        }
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

    private OrderLogFund packOrderLog(AcctFundRechargeDto content,ElecBookPo elecBookPo) {
        String orderId = sequence.nextNo();
        return OrderLogFundBuilder.init()
                .orderId(orderId)
                .outOrderId(StringUtils.isEmpty(content.getOutOrderId()) ? orderId : content.getOutOrderId())
                .actionType("0")
                .requestDate(DateUtils.getDate())
                .requestTime(DateUtils.getTime())
                .blngSrcTp(content.getOrganType())
                .blngSrcId(content.getOrganId())
                .acctNo(content.getAcctId())
                .bookType(elecBookPo.getBookType())
                .bookNo(elecBookPo.getBookNo())
                .actionAmt(new BigDecimal(content.getAmount()))
                .operatorSource("0")
                .operatorId(content.getOperatorId())
                .operatorName(content.getOperatorName())
                .bankId(content.getBankId())
                .bankAccountType(content.getBankAccountType())
                .payerId(content.getBankId())
                .cashierId(elecBookPo.getBookNo())
                .cashierName(elecBookPo.getBookName())
                .build();
    }

    private void validateBlngSrc(ElecBookPo elecBookPo, AcctFundRechargeDto acctFundRechargeDto) {
        if (!StringUtils.equals(elecBookPo.getBlngSrcTp(), acctFundRechargeDto.getOrganType())) {
            ParamValidateUtils.throwIllegalParamException("blngSrcTp");
        }
        if (!StringUtils.equals(elecBookPo.getBlngSrcId(), acctFundRechargeDto.getOrganId())) {
            ParamValidateUtils.throwIllegalParamException("blngSrcId");
        }
    }

    private ElecBookPo queryAndValidate(@NotNull @MaxLength(64) String acctNo, @NotNull @RangeValues({"01", "02", "03", "04", "05","06","07"}) String bookType) {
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



}
