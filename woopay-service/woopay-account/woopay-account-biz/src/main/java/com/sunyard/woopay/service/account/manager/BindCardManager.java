package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.constant.enums.OpenAcctProcessEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.account.dto.req.BindBankCardConfirmReqDto;
import com.sunyard.woopay.service.account.dto.req.BindBankCardReqDto;
import com.sunyard.woopay.service.account.dto.resp.BindBankCardConfirmRespDto;
import com.sunyard.woopay.service.account.dto.resp.BindBankCardRespDto;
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
public class BindCardManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    /**
     * 绑卡确认
     * @param bindBankCardConfirmReqDto
     * @return
     */
    public R bindBankCardConfirmHandler(BindBankCardConfirmReqDto bindBankCardConfirmReqDto){
        try {
            log.info("收到绑卡确认请求:{}", JSONUtil.toJsonStr(bindBankCardConfirmReqDto));
            // 请求参数校验
            bindBankCardConfirmReqDto.validateParam();

            // 查询最新一次记录，电子账户是否已经完成绑卡
            AcctLogApply acctLogApply = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getDeletedFlag, "0")// 0-正常 1-伪删除
                            .eq(AcctLogApply::getApplyType, OpenAcctProcessEnum.BIND_CARD.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, bindBankCardConfirmReqDto.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, bindBankCardConfirmReqDto.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, bindBankCardConfirmReqDto.getGalleryId()));
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogApply));
            // 判断能否拿到通道侧返回绑卡流水号
            if(null == acctLogApply || StringUtils.isEmpty(acctLogApply.getGalleryBackId())){
                return R.failed("未查询到绑卡流水号，须先完成绑卡操作！");
            }
            // 发送绑卡请求至通道前置
            R result = sendBindCardConfirmRequest(bindBankCardConfirmReqDto, acctLogApply);
            // 处理回执结果，封装应答
            return buildBindCardResponse(result, acctLogApply);

        } catch (Exception e) {
            log.error("绑卡确认请求，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 处理回执结果，封装应答
     * @param result
     * @param acctLogApply
     * @return
     */
    private R buildBindCardResponse(R result, AcctLogApply acctLogApply) {
        if(result.getCode() != CommonConstants.SUCCESS){
            BindBankCardConfirmRespDto bindBankCardConfirmRespDto = new BindBankCardConfirmRespDto();
            bindBankCardConfirmRespDto.setResult("F");
            bindBankCardConfirmRespDto.setResultMsg(result.getMsg());
            return R.failed(bindBankCardConfirmRespDto);
        }
        // 解析通道前置（中金）回执明细
        CardBindConfirmResDto cardBindConfirmResDto = ConvertUtils.convertData(result.getData(), CardBindConfirmResDto.class);
        if(StringUtils.equals(cardBindConfirmResDto.getStatus(), "10")){
            BindBankCardConfirmRespDto bindBankCardConfirmRespDto = new BindBankCardConfirmRespDto();
            bindBankCardConfirmRespDto.setResult("S");
            bindBankCardConfirmRespDto.setAvailableVeriCount(cardBindConfirmResDto.getAvailableVeriCount());
            bindBankCardConfirmRespDto.setDeadLine(cardBindConfirmResDto.getDeadLine());
            // 更新绑卡确认结果
            acctLogApply.setReserve1(JSONUtil.toJsonStr(bindBankCardConfirmRespDto));
            acctLogApplyService.update(acctLogApply);
            return R.ok(bindBankCardConfirmRespDto);
        } else {
            BindBankCardConfirmRespDto bindBankCardConfirmRespDto = new BindBankCardConfirmRespDto();
            bindBankCardConfirmRespDto.setResult("F");
            bindBankCardConfirmRespDto.setResultMsg(cardBindConfirmResDto.getResponseMessage());
            return R.failed(bindBankCardConfirmRespDto);
        }
    }

    /**
     * 发送绑卡确认请求
     * @param bindBankCardConfirmReqDto
     * @param acctLogApply
     * @return
     */
    private R sendBindCardConfirmRequest(BindBankCardConfirmReqDto bindBankCardConfirmReqDto, AcctLogApply acctLogApply) {
        try {
            CardBindConfirmDto cardBindConfirmDto = new CardBindConfirmDto();
            cardBindConfirmDto.setTxSN(acctLogApply.getGalleryBackId());
            // 区分验证方式
            if(StringUtils.equals(bindBankCardConfirmReqDto.getAcctType(), "01")){
                cardBindConfirmDto.setAmount(bindBankCardConfirmReqDto.getVerifyAmount());
                cardBindConfirmDto.setVerifyWay("20");
            } else {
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
     * @param bindBankCardReqDto
     * @return
     */
    public R bindBankCardHandler(BindBankCardReqDto bindBankCardReqDto){
        try {
            log.info("收到绑定银行卡请求:{}", JSONUtil.toJsonStr(bindBankCardReqDto));
            // 请求参数校验
            bindBankCardReqDto.validateParam();

            // 查询绑卡进度
            AcctLogApply acctLogApply = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getDeletedFlag, "0")
                            .eq(AcctLogApply::getBlngSrcTp, bindBankCardReqDto.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, bindBankCardReqDto.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, bindBankCardReqDto.getGalleryId())
                            .eq(AcctLogApply::getApplyType, OpenAcctProcessEnum.BIND_CARD.getCode()));
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogApply));

            if(null == acctLogApply){
                // 初次提交，新增申请记录
                acctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(bindBankCardReqDto, acctLogApply);
                acctLogApply.setApplyData(JSONUtil.toJsonStr(bindBankCardReqDto));
                acctLogApply.setApplyType(OpenAcctProcessEnum.BIND_CARD.getCode());
                acctLogApplyService.insert(acctLogApply);

            } else {
                // 校验绑卡是否已经完成
                if(StringUtils.equals(acctLogApply.getApplyStatus(), "S")){
                    return R.failed("电子账户已经完成绑卡操作！");
                }
                // 再次提交，先伪删除上次申请记录，再新增本次申请记录
                AcctLogApply newAcctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(bindBankCardReqDto, newAcctLogApply);
                newAcctLogApply.setApplyData(JSONUtil.toJsonStr(bindBankCardReqDto));
                newAcctLogApply.setApplyType(OpenAcctProcessEnum.BIND_CARD.getCode());
                acctLogApplyService.againInsert(acctLogApply, newAcctLogApply);
                acctLogApply = newAcctLogApply;
            }

            // 发送绑卡请求至通道前置
            R result = sendCardBindRequest(bindBankCardReqDto);

            // 处理回执结果，封装应答
            return buildResponse(result, acctLogApply);

        } catch (Exception e) {
            log.error("绑定银行卡请求，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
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
            bindBankCardRespDto.setResult("F");
            bindBankCardRespDto.setResultMsg(result.getMsg());
            return R.failed(bindBankCardRespDto);
        }
        CardBindResDto cardBindResDto = ConvertUtils.convertData(result.getData(), CardBindResDto.class);
        if(StringUtils.equals(cardBindResDto.getStatus(), "10")){
            acctLogApply.setApplyStatus("S");
            acctLogApply.setGalleryId(cardBindResDto.getBindingTxSN());
            acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(cardBindResDto));
            // 更新开户流程绑卡状态
            acctLogApplyService.update(acctLogApply);
            bindBankCardRespDto.setResult("S");
            return R.ok(bindBankCardRespDto);
        } else {
            bindBankCardRespDto.setResult("F");
            bindBankCardRespDto.setResultMsg(cardBindResDto.getResponseMessage());
            return R.failed(bindBankCardRespDto);
        }
    }

    /**
     * 发送绑卡请求至通道前置
     * @param bindBankCardReqDto
     * @return
     */
    private R sendCardBindRequest(BindBankCardReqDto bindBankCardReqDto) {
        try {
            // 组装请求参数
            CardBindDto cardBindDto = new CardBindDto();
            cardBindDto.setBindingTxSN(sequence.nextNo());// 银行账户绑定流水号
            cardBindDto.setUserID(bindBankCardReqDto.getBlngSrcId());
            cardBindDto.setBankAccountName(bindBankCardReqDto.getBindBankCardInfo().getName());
            cardBindDto.setBankAccountNumber(bindBankCardReqDto.getBindBankCardInfo().getBankAcctNo());
            cardBindDto.setBankCardType("10");
            cardBindDto.setOperationFlag(bindBankCardReqDto.getOperationFlag());
            cardBindDto.setBankID(bindBankCardReqDto.getBindBankCardInfo().getBankCode());
            cardBindDto.setBankPhoneNumber(bindBankCardReqDto.getBindBankCardInfo().getBankPhoneNumber());
            // 判断绑卡用户类型
            if(StringUtils.equals(bindBankCardReqDto.getAcctType(), "00")){
                // 小额打款
                cardBindDto.setBindingWay("10");
                cardBindDto.setBankAccountType("11");
            } else if(StringUtils.equals(bindBankCardReqDto.getAcctType(), "01")){
                // 短信验证
                cardBindDto.setBindingWay("20");
                cardBindDto.setBankAccountType("12");
            }
            cardBindDto.setBranchName(bindBankCardReqDto.getBindBankCardInfo().getBankBranchName());
            cardBindDto.setCity(bindBankCardReqDto.getBindBankCardInfo().getCity());
            cardBindDto.setProvince(bindBankCardReqDto.getBindBankCardInfo().getProvince());
            cardBindDto.setCNAPSCode(bindBankCardReqDto.getBindBankCardInfo().getBankBranchCode());
            cardBindDto.setCredentialType(bindBankCardReqDto.getCredentialType());
            cardBindDto.setCredentialNumber(bindBankCardReqDto.getCredentialNumber());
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
