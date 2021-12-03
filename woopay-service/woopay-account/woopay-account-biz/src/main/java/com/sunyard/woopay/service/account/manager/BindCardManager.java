package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctLogProcess;
import com.sunyard.woopay.service.account.dto.req.BindBankCardConfirmReqDto;
import com.sunyard.woopay.service.account.dto.req.BindBankCardReqDto;
import com.sunyard.woopay.service.account.dto.resp.BindBankCardConfirmRespDto;
import com.sunyard.woopay.service.account.dto.resp.BindBankCardRespDto;
import com.sunyard.woopay.service.account.service.AcctLogProcessService;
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
    private AcctLogProcessService acctLogProcessService;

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

            // 查询账户开户流程进度
            AcctLogProcess acctLogProcess = acctLogProcessService.getOne(
                    Wrappers.<AcctLogProcess>query().lambda()
                            .eq(AcctLogProcess::getAcctType, bindBankCardConfirmReqDto.getAcctType())
                            .eq(AcctLogProcess::getBlngSrcTp, bindBankCardConfirmReqDto.getBlngSrcTp())
                            .eq(AcctLogProcess::getBlngSrcId, bindBankCardConfirmReqDto.getBlngSrcId())
                            .eq(AcctLogProcess::getGalleryId, bindBankCardConfirmReqDto.getGalleryId()));
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogProcess));

            if(null==acctLogProcess || StringUtils.isEmpty(acctLogProcess.getBindCardTxSn())){
                return R.failed("未查询到绑卡流水号，须先完成绑卡操作！");
            }
            // 发送绑卡请求至通道前置
            R result = sendBindCardConfirmRequest(bindBankCardConfirmReqDto, acctLogProcess);
            // 处理回执结果，封装应答
            return buildBindCardResponse(result, acctLogProcess);

        } catch (Exception e) {
            log.error("绑卡确认请求，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 处理回执结果，封装应答
     * @param result
     * @param acctLogProcess
     * @return
     */
    private R buildBindCardResponse(R result, AcctLogProcess acctLogProcess) {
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
     * @param acctLogProcess
     * @return
     */
    private R sendBindCardConfirmRequest(BindBankCardConfirmReqDto bindBankCardConfirmReqDto, AcctLogProcess acctLogProcess) {
        try {
            CardBindConfirmDto cardBindConfirmDto = new CardBindConfirmDto();
            cardBindConfirmDto.setTxSN(acctLogProcess.getBindCardTxSn());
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

            // 查询账户开户流程进度
            AcctLogProcess acctLogProcess = acctLogProcessService.getOne(
                    Wrappers.<AcctLogProcess>query().lambda()
                            .eq(AcctLogProcess::getAcctType, bindBankCardReqDto.getAcctType())
                            .eq(AcctLogProcess::getBlngSrcTp, bindBankCardReqDto.getBlngSrcTp())
                            .eq(AcctLogProcess::getBlngSrcId, bindBankCardReqDto.getBlngSrcId())
                            .eq(AcctLogProcess::getGalleryId, bindBankCardReqDto.getGalleryId()));
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogProcess));
            if(null == acctLogProcess){
                // 新增账户开户流程记录
                acctLogProcess = new AcctLogProcess();
                BeanUtils.copyProperties(bindBankCardReqDto, acctLogProcess);
                acctLogProcessService.insert(acctLogProcess);
            }
            // 校验账户是否已经完成绑卡
            if(StringUtils.equals(acctLogProcess.getBindCardFlag(), "03")){
                return R.failed("电子账户已经完成绑卡操作！");
            }
            // 发送绑卡请求至通道前置
            R result = sendCardBindRequest(bindBankCardReqDto);
            // 处理回执结果，封装应答
            return buildResponse(result, acctLogProcess);

        } catch (Exception e) {
            log.error("绑定银行卡请求，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 处理回执结果，封装应答
     * @param result
     * @param acctLogProcess
     * @return
     */
    private R buildResponse(R result, AcctLogProcess acctLogProcess) {
        // 解析通道前置回执明细
        BindBankCardRespDto bindBankCardRespDto = new BindBankCardRespDto();
        if(result.getCode() != CommonConstants.SUCCESS){
            bindBankCardRespDto.setResult("F");
            bindBankCardRespDto.setResultMsg(result.getMsg());
            return R.failed(bindBankCardRespDto);
        }
        CardBindResDto cardBindResDto = ConvertUtils.convertData(result.getData(), CardBindResDto.class);
        if(StringUtils.equals(cardBindResDto.getStatus(), "10")){
            // 更新开户流程绑卡状态
            updateAcctLogProcess(acctLogProcess, cardBindResDto);
            bindBankCardRespDto.setResult("S");
            return R.ok(bindBankCardRespDto);
        } else {
            bindBankCardRespDto.setResult("F");
            bindBankCardRespDto.setResultMsg(cardBindResDto.getResponseMessage());
            return R.failed(bindBankCardRespDto);
        }
    }

    /**
     * 更新绑卡标识、通道返回流水号
     * @param acctLogProcess
     * @param cardBindResDto
     */
    private void updateAcctLogProcess(AcctLogProcess acctLogProcess, CardBindResDto cardBindResDto){
        acctLogProcess.setBindCardFlag("S");
        acctLogProcess.setBindCardTxSn(cardBindResDto.getBindingTxSN());
        acctLogProcessService.update(acctLogProcess);
    }

    /**
     * 发送绑卡请求至通道前置
     * @param bindBankCardReqDto
     * @return
     */
    private R sendCardBindRequest(BindBankCardReqDto bindBankCardReqDto) {
        try {
            CardBindDto cardBindDto = new CardBindDto();
            cardBindDto.setBindingTxSN(sequence.nextNo());// 银行账户绑定流水号
            cardBindDto.setUserID(bindBankCardReqDto.getBlngSrcId());
            cardBindDto.setAcceptanceConfirmType("10");// 确权方式
            cardBindDto.setBankAccountName(bindBankCardReqDto.getBindBankCardInfo().getName());
            cardBindDto.setBankAccountNumber(bindBankCardReqDto.getBindBankCardInfo().getBankAcctNo());
            cardBindDto.setBankAccountType(bindBankCardReqDto.getAcctType());
            cardBindDto.setBankCardType(bindBankCardReqDto.getOperationFlag());
            cardBindDto.setBankID(bindBankCardReqDto.getBindBankCardInfo().getBankCode());
            cardBindDto.setBankPhoneNumber(bindBankCardReqDto.getBindBankCardInfo().getBankPhoneNumber());
            cardBindDto.setBindingWay("0");
            cardBindDto.setBranchName(bindBankCardReqDto.getBindBankCardInfo().getBankBranchName());
            cardBindDto.setCity(bindBankCardReqDto.getBindBankCardInfo().getCity());
            cardBindDto.setProvince(bindBankCardReqDto.getBindBankCardInfo().getProvince());
            cardBindDto.setCNAPSCode(bindBankCardReqDto.getBindBankCardInfo().getBankBranchCode());
            cardBindDto.setCredentialType(bindBankCardReqDto.getCredentialType());
            cardBindDto.setCredentialNumber(bindBankCardReqDto.getCredentialNumber());
            cardBindDto.setOperationFlag(bindBankCardReqDto.getOperationFlag());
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
