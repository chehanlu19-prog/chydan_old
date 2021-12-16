package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.OpenAcctProcessEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.channel.dto.request.AccountOrCardQueryDto;
import com.sunyard.woopay.service.channel.dto.request.MerchantIntoPieceQueryDto;
import com.sunyard.woopay.service.channel.dto.request.SignStatusQuerySto;
import com.sunyard.woopay.service.channel.dto.response.AccountOrCardQueryResDto;
import com.sunyard.woopay.service.channel.dto.response.MerchantIntoPieceQueryResDto;
import com.sunyard.woopay.service.channel.dto.response.SignStatusQueryResSto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author daoq.c
 * @description 查询接口
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class JobQueryManager {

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
     * 查询开户申请结果
     */
    @XxlJob("AccountResultJobHandler")
    public void AccountResultJobHandler() {
//        System.setProperty("spring.security.strategy", "MODE_INHERITABLETHREADLOCAL");
        List<AcctLogApply> acctLogApplyList = acctLogApplyService.queryByNotFinishApplyStatus();
        for(AcctLogApply acctLogApply : acctLogApplyList){
            try {
                switch (OpenAcctProcessEnum.get(acctLogApply.getApplyType())) {
                    case BIND_CARD:
                        bindCardResultQuery(acctLogApply);
                        break;
                    case OPEN_APPLY:
                        openResultQuery(acctLogApply);
                        break;
                    case SIGN_APPLY:
                        signResultQuery(acctLogApply);
                        break;
                    case INTO_PIECE_APPLY:
                        incomeResultQuery(acctLogApply);
                        break;
                    default:
                        continue;
                }
            } catch (Exception e){
                log.error("调用通道前置中心，查询{}结果，执行异常失败！！！", OpenAcctProcessEnum.get(acctLogApply.getApplyType()).getMsg(), e);
            }
        }
    }

    /**
     * 查询开户申请结果
     * @param acctLogApply
     * @return
     */
    private void openResultQuery(AcctLogApply acctLogApply){
        try {
            AccountOrCardQueryDto accountOrCardQueryDto = new AccountOrCardQueryDto();
            accountOrCardQueryDto.setSourceTxCode("4601");
            accountOrCardQueryDto.setSourceTxSN(acctLogApply.getGalleryReqId());
            if(StringUtils.equals(acctLogApply.getAcctType(), "00")){
                accountOrCardQueryDto.setUserType("12");
            } else if(StringUtils.equals(acctLogApply.getAcctType(), "01")){
                accountOrCardQueryDto.setUserType("13");
            }
            // 调用开户申请查询接口
            R<AccountOrCardQueryResDto> result = cpcnServiceFeign.accountOrCardQuery(accountOrCardQueryDto, SecurityConstants.FROM_IN);
            log.info("调用通道前置中心，查询开户申请结果：{}", JSONUtil.toJsonStr(result));

            if(result.isFail()){
                log.error("调用通道前置中心，查询开户申请结果失败，原因：{}", JSONUtil.toJsonStr(result));
            }
            if(StringUtils.equals(result.getData().getStatus(), "30")){
                acctLogApply.setApplyStatus("S");
            } else if(StringUtils.equals(result.getData().getStatus(), "40")){
                acctLogApply.setApplyStatus("F");
            } else {
                return;
            }
            // 更新申请流水记录
            acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
            acctLogApplyService.update(acctLogApply);

        } catch (Exception e) {
            log.error("调用通道前置中心，查询开户申请结果，执行异常失败！！！", e);
        }
    }

    /**
     * 查询绑卡结果
     * @param acctLogApply
     * @return
     */
    public void bindCardResultQuery(AcctLogApply acctLogApply) {
        try {
            AccountOrCardQueryDto accountOrCardQueryDto = new AccountOrCardQueryDto();
            accountOrCardQueryDto.setSourceTxCode("4611");
            accountOrCardQueryDto.setSourceTxSN(acctLogApply.getGalleryReqId());
            if(StringUtils.equals(acctLogApply.getAcctType(), "00")){
                accountOrCardQueryDto.setUserType("12");
            } else if(StringUtils.equals(acctLogApply.getAcctType(), "01")){
                accountOrCardQueryDto.setUserType("13");
            }
            // 查询通道前置
            R<AccountOrCardQueryResDto> result = cpcnServiceFeign.accountOrCardQuery(accountOrCardQueryDto, SecurityConstants.FROM_IN);
            log.info("调用通道前置中心，查询绑卡结果：{}", JSONUtil.toJsonStr(result));
            if(result.isFail()){
                log.error("调用通道前置中心，查询绑卡结果失败，原因：{}", JSONUtil.toJsonStr(result));
            }
            if(StringUtils.equals(result.getData().getStatus(), "30")){
                acctLogApply.setApplyStatus("S");
            } else if(StringUtils.equals(result.getData().getStatus(), "40")){
                acctLogApply.setApplyStatus("F");
            } else {
                return;
            }
            acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
            acctLogApplyService.update(acctLogApply);
        } catch (Exception e){
            log.error("调用通道前置中心，查询绑卡结果，执行异常失败！！！", e);
        }
    }

    /**
     * 查询签约入网申请结果
     * @param acctLogApply
     * @return
     */
    public void signResultQuery(AcctLogApply acctLogApply) {
        try {
            SignStatusQuerySto signStatusQuerySto = new SignStatusQuerySto();
            signStatusQuerySto.setApplyNo(acctLogApply.getGalleryReqId());
            R<SignStatusQueryResSto> result = cpcnServiceFeign.signStatusQuery(signStatusQuerySto, SecurityConstants.FROM_IN);
            log.info("调用通道前置中心，查询签约入网申请结果：{}", JSONUtil.toJsonStr(result));
            if(result.isFail()){
                log.error("调用通道前置中心，查询签约入网申请结果失败，原因：{}", result.getMsg());
            }
            if(StringUtils.equals(result.getData().getStatus(), "20")){
                acctLogApply.setApplyStatus("S");
                acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
                // 更新申请流水记录
                acctLogApplyService.update(acctLogApply);
            }
        } catch (Exception e){
            log.error("调用通道前置中心，查询签约入网申请结果，执行异常失败！！！", e);
        }
    }

    /**
     * 查询商户进件结果
     * @param acctLogApply
     * @return
     */
    public void incomeResultQuery(AcctLogApply acctLogApply) {
        try {
            MerchantIntoPieceQueryDto merchantIntoPieceQueryDto = new MerchantIntoPieceQueryDto();
            merchantIntoPieceQueryDto.setApplyNo(acctLogApply.getGalleryReqId());
            R<MerchantIntoPieceQueryResDto> result = cpcnServiceFeign.merchantIntoPieceQuery(merchantIntoPieceQueryDto, SecurityConstants.FROM_IN);
            log.info("调用通道前置中心，商户进件结果：{}", JSONUtil.toJsonStr(result));
            if(result.isFail()){
                log.info("调用通道前置中心，商户进件结果失败，原因：{}", result.getMsg());
            }
            if(StringUtils.equals(result.getData().getStatus(), "50")){
                acctLogApply.setApplyStatus("F");
            } else {
                if(StringUtils.equals(result.getData().getAuthStatus(), "20")){
                    acctLogApply.setApplyStatus("S");
                }
                return;
            }
            // 更新申请流水记录
            acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
            acctLogApplyService.update(acctLogApply);
        } catch (Exception e){
            log.error("调用通道前置中心，商户进件结果，执行异常失败！！！", e);
        }
    }
}
