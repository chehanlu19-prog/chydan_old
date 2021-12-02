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
            // TODO 业务校验

            // 发送绑卡请求至通道前置
            R result = sendCardBindConfirmRequest(bindBankCardConfirmReqDto);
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
        } catch (Exception e) {
            log.error("绑卡确认请求，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 发送绑卡确认请求至通道前置
     * @param bindBankCardConfirmReqDto
     * @return
     */
    private R sendCardBindConfirmRequest(BindBankCardConfirmReqDto bindBankCardConfirmReqDto) {
        try {
            CardBindConfirmDto cardBindConfirmDto = new CardBindConfirmDto();
            cardBindConfirmDto.setAmount(bindBankCardConfirmReqDto.getVerifyAmount());
            cardBindConfirmDto.setTxSN(bindBankCardConfirmReqDto.getBindCardTxSn());
            cardBindConfirmDto.setSMSCode(bindBankCardConfirmReqDto.getSmsCode());
            log.info("发送绑卡请求至通道前置，参数：{}", JSONUtil.toJsonStr(bindBankCardConfirmReqDto));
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
            log.info("账户开通流程进度：{}", JSONUtil.toJsonStr(acctLogProcess));
            if(null == acctLogProcess){
                // 新增账户开户流程记录
                acctLogProcess = new AcctLogProcess();
                BeanUtils.copyProperties(bindBankCardReqDto, acctLogProcess);
                acctLogProcessService.insert(acctLogProcess);
            }
            // 校验账户是否已经完成绑卡
            if(StringUtils.equals(acctLogProcess.getBindCardFlag(), "04")){
                return R.failed(bindBankCardReqDto, "账户已经完成绑卡");
            }
            // 发送绑卡请求至通道前置
            R result = sendCardBindRequest(bindBankCardReqDto);
            if(result.getCode() != CommonConstants.SUCCESS){
                BindBankCardRespDto bindBankCardRespDto = new BindBankCardRespDto();
                bindBankCardRespDto.setResult("F");
                bindBankCardRespDto.setResultMsg(result.getMsg());
                return R.failed(bindBankCardRespDto);
            }
            // 解析通道前置回执明细
            CardBindResDto cardBindResDto = ConvertUtils.convertData(result.getData(), CardBindResDto.class);
            if(StringUtils.equals(cardBindResDto.getStatus(), "10")){
                // 更新开户流程绑卡状态
                acctLogProcess.setBindCardFlag("S");
                acctLogProcess.setBindCardTxSn(cardBindResDto.getBindingTxSN());
                acctLogProcessService.update(acctLogProcess);
                BindBankCardRespDto bindBankCardRespDto = new BindBankCardRespDto();
                bindBankCardRespDto.setResult("S");
                return R.ok(bindBankCardRespDto);
            } else {
                BindBankCardRespDto bindBankCardRespDto = new BindBankCardRespDto();
                bindBankCardRespDto.setResult("F");
                bindBankCardRespDto.setResultMsg(cardBindResDto.getResponseMessage());
                return R.failed(bindBankCardRespDto);
            }
        } catch (Exception e) {
            log.error("绑定银行卡请求，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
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
            cardBindDto.setAcceptanceConfirmType("10");// 确权方式
            cardBindDto.setBankAccountName(bindBankCardReqDto.getBindBankCardInfo().getName());
            cardBindDto.setBankAccountNumber(bindBankCardReqDto.getBindBankCardInfo().getBankAcctNo());
            cardBindDto.setBankAccountType(bindBankCardReqDto.getAcctType());// TODO 账户类型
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
