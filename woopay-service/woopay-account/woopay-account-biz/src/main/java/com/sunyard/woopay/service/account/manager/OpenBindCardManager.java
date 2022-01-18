package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.account.dto.req.BindBankCardConfirmReqDto;
import com.sunyard.woopay.service.account.dto.req.BindBankCardReqDto;
import com.sunyard.woopay.service.account.dto.resp.BindBankCardConfirmRespDto;
import com.sunyard.woopay.service.account.dto.resp.BindBankCardRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.channel.dto.request.CardBindConfirmDto;
import com.sunyard.woopay.service.channel.dto.request.CardBindDto;
import com.sunyard.woopay.service.channel.dto.response.CardBindConfirmResDto;
import com.sunyard.woopay.service.channel.dto.response.CardBindResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 开通账户
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class OpenBindCardManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    /**
     * 绑卡确认申请
     * @param reqDto
     * @return
     */
    public R bindBankCardConfirmHandler(BindBankCardConfirmReqDto reqDto){
        try {
            log.info("收到绑卡确认请求:{}", JSONUtil.toJsonStr(reqDto));
            // 请求参数校验
            reqDto.validateParam();
            // 查询绑卡申请流水
            AcctLogApply acctLogApply = queryApplyLog(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId(),AcctOpenProcessEnum.BIND_CARD.getCode());
            log.info("电子账户绑卡申请进度：{}", JSONUtil.toJsonStr(acctLogApply));
            if(null == acctLogApply || StringUtils.isEmpty(acctLogApply.getGalleryBackId())){
                return R.failed("账户绑卡未完成，请优先处理！");
            }
            String bizTxnId = acctLogApply.getGalleryBackId();
            // 查询绑卡确认申请流水
            AcctLogApply confirmApplyLog = queryApplyLog(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId(),AcctOpenProcessEnum.BIND_CARD_CONFIRM.getCode());
            log.info("电子账户绑卡确认申请进度：{}", JSONUtil.toJsonStr(confirmApplyLog));
            if(null != confirmApplyLog){
                if(StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())){
                    return R.ok("账户绑卡确认申请已完成！");
                }
                // 再次提交，先伪删除上次申请记录，再新增本次申请记录
                AcctLogApply newAcctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(reqDto, newAcctLogApply);
                newAcctLogApply.setApplyData(JSONUtil.toJsonStr(reqDto));
                newAcctLogApply.setApplyType(AcctOpenProcessEnum.BIND_CARD_CONFIRM.getCode());
                newAcctLogApply.setGalleryReqId(sequence.nextNo());
                acctLogApplyService.againInsert(acctLogApply, newAcctLogApply);
                acctLogApply = newAcctLogApply;
            } else {
                // 初次提交，新增申请记录
                acctLogApply = BeanUtils.copyProperties(reqDto, AcctLogApply.class);
                acctLogApply.setApplyData(JSONUtil.toJsonStr(reqDto));
                acctLogApply.setApplyType(AcctOpenProcessEnum.BIND_CARD_CONFIRM.getCode());
                acctLogApply.setGalleryReqId(sequence.nextNo());
                acctLogApplyService.insert(acctLogApply);
            }
            // 发送绑卡请求至通道前置
            R result = sendBindCardConfirmRequest(reqDto, acctLogApply, bizTxnId);
            // 处理回执结果，封装应答
            return buildBindCardConfirmResponse(result, acctLogApply);

        } catch (Exception e) {
            log.error("绑卡确认请求，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 查询申请记录
     * @param blngSrcId
     * @param blngSrcTp
     * @param galleryId
     * @param applyType
     * @return
     */
    private AcctLogApply queryApplyLog(String blngSrcId, String blngSrcTp, String galleryId, String applyType){
        AcctLogApply acctLogApply = acctLogApplyService.getOne(
                Wrappers.<AcctLogApply>query().lambda()
                        .eq(AcctLogApply::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())// 0-正常 1-伪删除
                        .eq(AcctLogApply::getApplyType, applyType)
                        .eq(AcctLogApply::getBlngSrcTp, blngSrcTp)
                        .eq(AcctLogApply::getBlngSrcId, blngSrcId)
                        .eq(AcctLogApply::getGalleryId, galleryId));
        return acctLogApply;
    }

    /**
     * 处理回执结果，封装应答
     * @param result
     * @param acctLogApply
     * @return
     */
    private R buildBindCardConfirmResponse(R result, AcctLogApply acctLogApply) {
        BindBankCardConfirmRespDto bindBankCardConfirmRespDto = new BindBankCardConfirmRespDto();
        if(result.getCode() != CommonConstants.SUCCESS){
            bindBankCardConfirmRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
            bindBankCardConfirmRespDto.setResultMsg(result.getMsg());
            acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
        } else {
            CardBindConfirmResDto cardBindConfirmResDto = ConvertUtils.convertData(result.getData(), CardBindConfirmResDto.class);
            if(StringUtils.equals(cardBindConfirmResDto.getStatus(), "30")){
                // 确认成功
                bindBankCardConfirmRespDto.setResult(AcctApplyStatusEnum.SUCCESS.getCode());
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
            }  else {
                // 确认失败
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
                bindBankCardConfirmRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
                bindBankCardConfirmRespDto.setResultMsg(cardBindConfirmResDto.getResponseMessage());
            }
        }
        acctLogApply.setGalleryBackOtherData(JSONUtil.toJsonStr(result));
        acctLogApplyService.update(acctLogApply);
        return R.ok(bindBankCardConfirmRespDto);
    }

    /**
     * 发送绑卡确认请求
     * @param bindBankCardConfirmReqDto
     * @param acctLogApply
     * @return
     */
    private R sendBindCardConfirmRequest(BindBankCardConfirmReqDto bindBankCardConfirmReqDto, AcctLogApply acctLogApply, String bizTxnId) {
        try {
            // 请求参数
            CardBindConfirmDto cardBindConfirmDto = new CardBindConfirmDto();
            cardBindConfirmDto.setTxSN(bizTxnId);
            if(StringUtils.equals(bindBankCardConfirmReqDto.getAcctType(), "00")){
                cardBindConfirmDto.setAmount(bindBankCardConfirmReqDto.getVerifyAmount());
                cardBindConfirmDto.setVerifyWay("20");
            } else if(StringUtils.equals(bindBankCardConfirmReqDto.getAcctType(), "01")){
                cardBindConfirmDto.setSMSCode(bindBankCardConfirmReqDto.getSmsCode());
                cardBindConfirmDto.setVerifyWay("10");
            }
            log.info("发送绑卡请求至通道前置，参数：{}", JSONUtil.toJsonStr(bindBankCardConfirmReqDto));

            // 调用接口
            R result = cpcnServiceFeign.cardBindConfirm(cardBindConfirmDto);
            log.info("发送绑卡请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));
            return result;

        } catch (Exception e) {
            log.error("发送绑卡确认请求至通道前置，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }


    /**
     * 绑定银行卡
     * @param reqDto
     * @return
     */
    public R bindBankCardHandler(BindBankCardReqDto reqDto){
        try {
            log.info("收到绑定银行卡请求:{}", JSONUtil.toJsonStr(reqDto));
            // 请求参数校验
            reqDto.validateParam();
            // 查询电子账户
            AcctInfoMain acctInfoMain = acctInfoMainService.findOne(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId());
            log.info("查询电子账户记录：{}", JSONUtil.toJsonStr(acctInfoMain));
            if(null == acctInfoMain){
                // 创建电子账户信息
                acctInfoMain = saveAcctMain(reqDto);
                log.info("创建电子账户记录：{}", JSONUtil.toJsonStr(acctInfoMain));
            } else {
                if(StringUtils.equals(acctInfoMain.getStatus(), AcctApplyStatusEnum.SUCCESS.getCode())){
                    return R.failed("电子账户已经完成开户申请！！！");
                }
            }
            // 查询绑卡进度
            AcctLogApply acctLogApply = queryApplyLog(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId(),AcctOpenProcessEnum.BIND_CARD.getCode());
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogApply));
            if(null != acctLogApply){
                // 校验绑卡是否已经完成
                if(StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())){
                    return R.failed("电子账户已经完成绑卡操作！");
                }
                // 再次提交，先伪删除上次申请记录，再新增本次申请记录
                AcctLogApply newAcctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(reqDto, newAcctLogApply);
                newAcctLogApply.setApplyData(JSONUtil.toJsonStr(reqDto));
                newAcctLogApply.setApplyType(AcctOpenProcessEnum.BIND_CARD.getCode());
                newAcctLogApply.setGalleryReqId(sequence.nextNo());
                acctLogApplyService.againInsert(acctLogApply, newAcctLogApply);
                acctLogApply = newAcctLogApply;
            } else {
                // 初次提交，新增申请记录
                acctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(reqDto, acctLogApply);
                acctLogApply.setApplyData(JSONUtil.toJsonStr(reqDto));
                acctLogApply.setApplyType(AcctOpenProcessEnum.BIND_CARD.getCode());
                acctLogApply.setGalleryReqId(sequence.nextNo());
                acctLogApplyService.insert(acctLogApply);
            }
            // 发送绑卡请求至通道前置
            R result = sendCardBindRequest(reqDto, acctInfoMain, acctLogApply);
            // 处理回执结果，封装应答
            return buildResponse(result, acctLogApply);
        } catch (Exception e) {
            log.error("绑定银行卡请求，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 创建电子账户
     * @param bindBankCardReqDto
     * @return
     */
    private AcctInfoMain saveAcctMain(BindBankCardReqDto bindBankCardReqDto) {
        AcctInfoMain acctInfoMain = new AcctInfoMain();
        BeanUtils.copyProperties(bindBankCardReqDto, AcctInfoMain.class);
        acctInfoMain.setAcctNo(sequence.nextNo());
        acctInfoMain.setBlngSrcId(bindBankCardReqDto.getBlngSrcId());
        acctInfoMain.setBlngSrcTp(bindBankCardReqDto.getBlngSrcTp());
        acctInfoMain.setGalleryId(bindBankCardReqDto.getGalleryId());
        acctInfoMain.setAcctType(bindBankCardReqDto.getAcctType());
        acctInfoMain.setAcctName(bindBankCardReqDto.getBlngSrcName());
        acctInfoMain.setOutUserId(sequence.nextNo());
        acctInfoMainService.insert(acctInfoMain);
        return acctInfoMain;
    }

    /**
     * 处理回执结果，封装应答
     * @param result
     * @param acctLogApply
     * @return
     */
    private R buildResponse(R result, AcctLogApply acctLogApply) {
        // 解析通道前置回执明细
        BindBankCardRespDto bindBankCardRespDto = new BindBankCardRespDto();
        if(result.getCode() != CommonConstants.SUCCESS){
            bindBankCardRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
            bindBankCardRespDto.setResultMsg(result.getMsg());
            return R.failed(bindBankCardRespDto);
        }
        CardBindResDto cardBindResDto = ConvertUtils.convertData(result.getData(), CardBindResDto.class);
        acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
        switch (cardBindResDto.getStatus()) {
            case "10":
                // 处理中
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.PROCESS.getCode());
                acctLogApply.setGalleryId(cardBindResDto.getBindingTxSN());
                bindBankCardRespDto.setResult(AcctApplyStatusEnum.SUCCESS.getCode());
                break;
            case "15":
                // 待短信验证
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.PROCESS.getCode());
                acctLogApply.setGalleryBackId(cardBindResDto.getBindingTxSN());
                // 更新开户流程绑卡状态
                acctLogApplyService.update(acctLogApply);
                bindBankCardRespDto.setResult(AcctApplyStatusEnum.SUCCESS.getCode());
                break;
            case "17":
                // 待被动打款验证
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.PROCESS.getCode());
                acctLogApply.setGalleryBackId(cardBindResDto.getBindingTxSN());
                bindBankCardRespDto.setResult(AcctApplyStatusEnum.SUCCESS.getCode());
                break;
            case "18":
                // 被动已打款待验证
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.PROCESS.getCode());
                acctLogApply.setGalleryBackId(cardBindResDto.getBindingTxSN());
                bindBankCardRespDto.setResult(AcctApplyStatusEnum.SUCCESS.getCode());
                break;
            case "30":
                // 成功
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
                acctLogApply.setGalleryBackId(cardBindResDto.getBindingTxSN());
                bindBankCardRespDto.setResult(AcctApplyStatusEnum.SUCCESS.getCode());
                break;
            case "40":
                // 失败
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
                bindBankCardRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
                bindBankCardRespDto.setResultMsg(cardBindResDto.getResponseMessage());
                break;
            default:
                return R.failed("绑卡结果解析失败！");
        }

        // 更新开户流程绑卡状态
        acctLogApplyService.update(acctLogApply);
        return R.ok(bindBankCardRespDto);
    }

    /**
     * 组装参数，发送绑卡请求至通道前置
     * @param bindBankCardReqDto
     * @param acctInfoMain
     * @return
     */
    private R sendCardBindRequest(BindBankCardReqDto bindBankCardReqDto, AcctInfoMain acctInfoMain, AcctLogApply acctLogApply) {
        try {
            // 组装请求参数
            CardBindDto cardBindDto = new CardBindDto();
            // 银行账户绑定流水号
            cardBindDto.setBindingTxSN(acctLogApply.getGalleryReqId());
            cardBindDto.setUserID(acctInfoMain.getOutUserId());
            cardBindDto.setBankAccountName(bindBankCardReqDto.getBindBankCardInfo().getName());
            cardBindDto.setBankAccountNumber(bindBankCardReqDto.getBindBankCardInfo().getBankAcctNo());
            cardBindDto.setBankCardType("10");
            cardBindDto.setOperationFlag("10");
            cardBindDto.setBankID(bindBankCardReqDto.getBindBankCardInfo().getBankCode());
            cardBindDto.setBankPhoneNumber(bindBankCardReqDto.getBindBankCardInfo().getBankPhoneNumber());
            // 判断绑卡用户类型
            if(StringUtils.equals(bindBankCardReqDto.getAcctType(), "00")){
                // 小额打款
                cardBindDto.setBindingWay("20");
                cardBindDto.setBankAccountType("12");
            } else if(StringUtils.equals(bindBankCardReqDto.getAcctType(), "01")){
                // 短信验证
                cardBindDto.setBindingWay("10");
                cardBindDto.setBankAccountType("11");
            }
            cardBindDto.setBranchName(bindBankCardReqDto.getBindBankCardInfo().getBankBranchName());
            cardBindDto.setCity(bindBankCardReqDto.getBindBankCardInfo().getCity());
            cardBindDto.setProvince(bindBankCardReqDto.getBindBankCardInfo().getProvince());
            cardBindDto.setCNAPSCode(bindBankCardReqDto.getBindBankCardInfo().getBankBranchCode());
            /*cardBindDto.setCredentialType(bindBankCardReqDto.getCredentialType());
            cardBindDto.setCredentialNumber(bindBankCardReqDto.getCredentialNumber());*/
            log.info("发送绑卡请求至通道前置，参数：{}", JSONUtil.toJsonStr(cardBindDto));
            // 发送通道前置（中金）
            R result = cpcnServiceFeign.cardBind(cardBindDto);
            log.info("发送绑卡请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));
            return result;
        } catch (Exception e) {
            log.error("发送绑卡请求至通道前置，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }
}
