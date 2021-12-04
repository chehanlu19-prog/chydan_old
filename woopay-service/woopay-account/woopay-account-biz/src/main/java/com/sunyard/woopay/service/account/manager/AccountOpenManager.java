package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.data.entity.AcctLogProcess;
import com.sunyard.woopay.service.account.dto.req.OpenAccountReqDto;
import com.sunyard.woopay.service.account.dto.resp.OpenAccountRespDto;
import com.sunyard.woopay.service.account.enums.AcctBizError;
import com.sunyard.woopay.service.account.exception.AccountException;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.account.service.AcctLogProcessService;
import com.sunyard.woopay.service.channel.dto.request.OpenAccountDto;
import com.sunyard.woopay.service.channel.dto.response.OpenAccountResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 开通账户
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class AccountOpenManager {

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AcctLogProcessService acctLogProcessService;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    /**
     * 开户申请
     * @param openAccountReqDto
     * @return
     */
    public R openAccountHandler(OpenAccountReqDto openAccountReqDto){
        try {
            log.info("收到开户申请请求:{}", JSONUtil.toJsonStr(openAccountReqDto));
            // 请求参数校验
            openAccountReqDto.validateParam();
            // 查询账户开户流程进度
            AcctLogProcess acctLogProcess = acctLogProcessService.getOne(
                    Wrappers.<AcctLogProcess>query().lambda()
                            .eq(AcctLogProcess::getAcctType, openAccountReqDto.getAcctType())
                            .eq(AcctLogProcess::getBlngSrcTp, openAccountReqDto.getBlngSrcTp())
                            .eq(AcctLogProcess::getBlngSrcId, openAccountReqDto.getBlngSrcId())
                            .eq(AcctLogProcess::getGalleryId, openAccountReqDto.getGalleryId()));
            log.info("账户开通流程进度：{}", JSONUtil.toJsonStr(acctLogProcess));
            // 校验开户流程节点状态
            verifyOpenAcctProcess(acctLogProcess);

            // 查询账户开通申请记录
            AcctLogApply acctLogApply = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getReqAcctApplyId, openAccountReqDto.getReqApplyId()));
            log.info("账户开通申请记录：{}", JSONUtil.toJsonStr(acctLogApply));
            if(null == acctLogApply){
                AcctLogApply acctLogApplyData = new AcctLogApply();
                BeanUtils.copyProperties(openAccountReqDto, acctLogApplyData);
                acctLogApplyService.save(acctLogApplyData);
            } else {
                // 校验开户申请记录
                verifyAcctLogApply(openAccountReqDto, acctLogApply);
            }
            // 组装通道前置服务接口参数
            OpenAccountDto openAccountDto = buildOpenAccountReqParam(openAccountReqDto, acctLogApply, acctLogProcess);
            log.info("发送开户请求至通道前置，参数：{}", JSONUtil.toJsonStr(openAccountDto));

            // 调用通道前置服务接口
            R result = sendOpenAccountRequest(openAccountDto);
            log.info("发送开户请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));
            // 处理回执结果，封装应答
            return buildResponse(result, openAccountReqDto, acctLogApply);

        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     *
     * @param result
     * @param openAccountReqDto
     * @param acctLogApply
     * @return
     */
    private R buildResponse(R result, OpenAccountReqDto openAccountReqDto, AcctLogApply acctLogApply){
        OpenAccountRespDto openAccountRespDto = new OpenAccountRespDto();
        if(result.getCode() != CommonConstants.SUCCESS){
            openAccountRespDto.setResult("F");
            openAccountRespDto.setResultMsg(result.getMsg());
            return R.failed(openAccountRespDto);
        }
        OpenAccountResDto openAccountResDto = ConvertUtils.convertData(result.getData(), OpenAccountResDto.class);
        if(! StringUtils.equals(openAccountResDto.getStatus(), "10")){
            openAccountRespDto.setResult("F");
            openAccountRespDto.setResultMsg(openAccountResDto.getResponseMessage());
            return R.failed(openAccountRespDto);
        }
        // 创建商户主体账户数据
        createAcctMain(openAccountReqDto, openAccountResDto);
        openAccountRespDto.setResult("S");
        openAccountRespDto.setApplyId(acctLogApply.getAcctApplyId());
        return R.ok(openAccountRespDto);
    }

    /**
     * 校验账户申请流水
     * @param openAccountReqDto
     * @param acctLogApply
     */
    private void verifyAcctLogApply(OpenAccountReqDto openAccountReqDto, AcctLogApply acctLogApply) {
        if(StringUtils.equals(openAccountReqDto.getReqApplyId(), acctLogApply.getReqAcctApplyId())){
            throw new AccountException(AcctBizError.REQ_APPLY_ID_REPEAT);
        }
        /*if(StringUtils.equals(acctLogApply.getApplyStatus(), "")){
            // TODO
        }*/
    }

    /**
     * 创建主体账户
     * @param openAccountReqDto
     * @param openAccountResDto
     * @return
     */
    private Boolean createAcctMain(OpenAccountReqDto openAccountReqDto, OpenAccountResDto openAccountResDto) {
        AcctInfoMain acctInfoMain = new AcctInfoMain();
        BeanUtils.copyProperties(openAccountReqDto, acctInfoMain);
        acctInfoMain.setOutAcctNo(openAccountResDto.getEAccountNumber());
        return acctInfoMainService.insert(acctInfoMain);
    }

    /**
     * 校验开户前准备工作是否满足
     * @param acctLogProcess
     */
    private void verifyOpenAcctProcess(AcctLogProcess acctLogProcess){
        if(null == acctLogProcess){
            throw new AccountException(AcctBizError.OPEN_REQUIRE_ERR);
        }
        if(StringUtils.equals(acctLogProcess.getImageFileFlag(), "01")){
            // 判断影印件采集上送是否已完成
            throw new AccountException(AcctBizError.OPEN_REQUIRE_ERR);
        }
        if(StringUtils.equals(acctLogProcess.getBindCardFlag(), "01")){
            // 判断绑定银行卡账户是否已完成
            throw new AccountException(AcctBizError.OPEN_REQUIRE_ERR);
        }
    }

    /**
     * 组装绑卡请求参数
     * @param reqDto
     * @param acctLogApply
     * @param acctLogProcess
     * @return
     */
    private OpenAccountDto buildOpenAccountReqParam(OpenAccountReqDto reqDto, AcctLogApply acctLogApply, AcctLogProcess acctLogProcess) {
        try {
            OpenAccountDto openAccountDto = new OpenAccountDto();
            openAccountDto.setTxSN(acctLogApply.getAcctApplyId());
            openAccountDto.setUserID(reqDto.getBlngSrcId());
            openAccountDto.setParentUserID(reqDto.getBlngSrcId());
            openAccountDto.setAcceptanceConfirmType("10");
            // 账户层级：1级
            openAccountDto.setAccountLevel("1");
            openAccountDto.setImageCollectionTxSN(acctLogProcess.getImageFileTxSn());
            openAccountDto.setBusinessType("10");
            if(StringUtils.equals(reqDto.getAcctType(), "00")){
                // 企业开户
                openAccountDto.setUserType("12");
                // 企业信息域
                openAccountDto.setCorporationName(reqDto.getBusinessInfo().getCompanyName());
                openAccountDto.setCorporationShort(reqDto.getBusinessInfo().getShortCompanyName());
                openAccountDto.setCorType("01");
                openAccountDto.setUnifiedSocialCreditCode(reqDto.getBusinessInfo().getNumber());
                openAccountDto.setAllLicenceIssDate(reqDto.getBusinessInfo().getIssDate());
                openAccountDto.setAllLicenceExpiryDate(reqDto.getBusinessInfo().getExpiryDate());
                openAccountDto.setCorEmail(reqDto.getBusinessInfo().getEmail());
                openAccountDto.setCorAddress(reqDto.getBusinessInfo().getCompanyAddress());
                openAccountDto.setProvince(reqDto.getBusinessInfo().getProvince());
                openAccountDto.setCity(reqDto.getBusinessInfo().getCity());
                openAccountDto.setDistrict(reqDto.getBusinessInfo().getDistrict());
                openAccountDto.setScale(reqDto.getBusinessInfo().getScale());
                openAccountDto.setBasicAcctNo(reqDto.getBusinessInfo().getBasicAcctNo());
                // 行业类别信息域
                openAccountDto.setCategoryType(reqDto.getIndustryCategoryInfo().getCategoryType());
                openAccountDto.setIndustryBelongType(reqDto.getIndustryCategoryInfo().getIndustryBelongType());
                openAccountDto.setIndustry(reqDto.getIndustryCategoryInfo().getIndustry());
                // 法人信息域
                openAccountDto.setLegalPersonName(reqDto.getLegalPersonInfo().getName());
                openAccountDto.setLegalCredentialType(reqDto.getLegalPersonInfo().getType());
                openAccountDto.setLegalCredentialNumber(reqDto.getLegalPersonInfo().getNumber());
                openAccountDto.setLegalPersonIssDate(reqDto.getLegalPersonInfo().getIssDate());
                openAccountDto.setLegalPersonExpiryDate(reqDto.getLegalPersonInfo().getExpiryDate());
                openAccountDto.setLegalPersonContactNumber(reqDto.getLegalPersonInfo().getContactNumber());
                openAccountDto.setLegalPersonEmail(reqDto.getLegalPersonInfo().getEmail());
                // 经办人信息域
                openAccountDto.setConsigneeName(reqDto.getConsigneePersonInfo().getName());
                openAccountDto.setConsigneeCredentialType(reqDto.getConsigneePersonInfo().getType());
                openAccountDto.setConsigneeCredentialNumber(reqDto.getConsigneePersonInfo().getNumber());
                openAccountDto.setConsigneeIssDate(reqDto.getConsigneePersonInfo().getIssDate());
                openAccountDto.setConsigneeExpiryDate(reqDto.getConsigneePersonInfo().getExpiryDate());
                openAccountDto.setConsigneeContactNumber(reqDto.getConsigneePersonInfo().getContactNumber());

            } else if(StringUtils.equals(reqDto.getAcctType(), "01")){
                // 个体（后续接入）
                openAccountDto.setUserType("13");

            }
            // 开户方式为"开户并绑卡"时，上送绑定银行账户域
            if(StringUtils.equals(reqDto.getOpenType(), "01")){
                openAccountDto.setBindingTxSN(acctLogProcess.getBindCardTxSn());
                openAccountDto.setBankID(reqDto.getBindBankCardInfo().getBankCode());
                openAccountDto.setBankAccountNumber(reqDto.getBindBankCardInfo().getBankAcctNo());
                openAccountDto.setBankPhoneNumber(reqDto.getBindBankCardInfo().getBankPhoneNumber());
                openAccountDto.setCNAPSCode(reqDto.getBindBankCardInfo().getBankBranchCode());
                openAccountDto.setBranchName(reqDto.getBindBankCardInfo().getBankBranchName());
                openAccountDto.setBankProvince(reqDto.getBindBankCardInfo().getProvince());
                openAccountDto.setBankCity(reqDto.getBindBankCardInfo().getCity());
            }
            return openAccountDto;

        } catch (Exception e) {
            log.error("组装开户请求参数，处理失败！！！", e);
            throw new AccountException(AcctBizError.BUILD_REQUEST_DATA_ERR);
        }
    }

    /**
     * 发送开户请求至通道前置
     * @param openAccountDto
     * @return
     */
    private R sendOpenAccountRequest(OpenAccountDto openAccountDto) {
        try {
            R result = cpcnServiceFeign.openAccount(openAccountDto);
            return result;
        } catch (Exception e) {
            log.error("发送开户请求至通道前置，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }
}
