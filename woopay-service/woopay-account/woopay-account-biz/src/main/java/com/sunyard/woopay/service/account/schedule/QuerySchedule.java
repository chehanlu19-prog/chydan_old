package com.sunyard.woopay.service.account.schedule;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.AcctInfoMain;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author daoq.c
 * @description 查询接口
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class QuerySchedule {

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
    public void getAccountResultJobHandler() {
        List<AcctLogApply> acctLogApplyList = acctLogApplyService.queryByNotFinishApplyStatus();
        for (AcctLogApply acctLogApply : acctLogApplyList) {
            try {
                switch (AcctOpenProcessEnum.get(acctLogApply.getApplyType())) {
                    case BIND_CARD:
                        // 绑卡查询
                        bindCardResultQuery(acctLogApply);
                        break;
                    case OPEN_APPLY:
                        // 开户查询
                        openResultQuery(acctLogApply);
                        break;
                    case SIGN_APPLY:
                        // 签约查询
                        signResultQuery(acctLogApply);
                        break;
                    case INTO_PIECE_APPLY:
                        // 进件查询
                        incomeResultQuery(acctLogApply);
                        break;
                    default:
                        continue;
                }
            } catch (Exception e) {
                log.error("调用通道前置中心，查询{}结果，执行异常失败！！！", AcctOpenProcessEnum.get(acctLogApply.getApplyType()).getMsg(), e);
            }
        }
    }

    /**
     * 查询开户申请结果
     *
     * @param acctLogApply
     * @return
     */
    private void openResultQuery(AcctLogApply acctLogApply) {
        try {
            AccountOrCardQueryDto accountOrCardQueryDto = new AccountOrCardQueryDto();
            accountOrCardQueryDto.setSourceTxCode("4601");
            accountOrCardQueryDto.setSourceTxSN(acctLogApply.getGalleryReqId());
            if (StringUtils.equals(acctLogApply.getAcctType(), "00")) {
                accountOrCardQueryDto.setUserType("12");
            } else if (StringUtils.equals(acctLogApply.getAcctType(), "01")) {
                accountOrCardQueryDto.setUserType("13");
            }
            // 调用通道前置中心，查询开户申请结果
            R<AccountOrCardQueryResDto> result = cpcnServiceFeign.accountOrCardQuery(accountOrCardQueryDto, SecurityConstants.FROM_IN);
            log.info("调用通道前置中心，查询开户申请结果：{}", JSONUtil.toJsonStr(result));
            if (result.isFail()) {
                log.error("调用通道前置中心，查询开户申请结果失败，原因：{}", JSONUtil.toJsonStr(result));
            }
            if (StringUtils.equals(result.getData().getStatus(), "30")) {
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
            } else if (StringUtils.equals(result.getData().getStatus(), "40")) {
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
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
     *
     * @param acctLogApply
     * @return
     */
    public void bindCardResultQuery(AcctLogApply acctLogApply) {
        try {
            AccountOrCardQueryDto accountOrCardQueryDto = new AccountOrCardQueryDto();
            accountOrCardQueryDto.setSourceTxCode("4611");
            accountOrCardQueryDto.setSourceTxSN(acctLogApply.getGalleryReqId());
            // 账户类型（00-企业，01-个体）
            if (StringUtils.equals(acctLogApply.getAcctType(), "00")) {
                accountOrCardQueryDto.setUserType("12");
            } else if (StringUtils.equals(acctLogApply.getAcctType(), "01")) {
                accountOrCardQueryDto.setUserType("13");
            }
            // 调用通道前置中心，查询绑卡结果
            R<AccountOrCardQueryResDto> result = cpcnServiceFeign.accountOrCardQuery(accountOrCardQueryDto, SecurityConstants.FROM_IN);
            log.info("调用通道前置中心，查询绑卡结果：{}", JSONUtil.toJsonStr(result));
            if (result.isFail()) {
                log.error("调用通道前置中心，查询绑卡结果失败，原因：{}", JSONUtil.toJsonStr(result));
                return;
            }
            acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
            // 绑卡状态，10=已受理，20=处理中，30=成功，40=失败
            if (StringUtils.equals(result.getData().getBindingStatus(), "30")) {
                // 成功
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
                acctLogApplyService.saveBindCard(acctLogApply);
            } else if (StringUtils.equals(result.getData().getStatus(), "40")) {
                // 失败
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
                acctLogApplyService.update(acctLogApply);
            } else {
                return;
            }
            // 更新申请流水记录
            acctLogApplyService.update(acctLogApply);

        } catch (Exception e) {
            log.error("调用通道前置中心，查询绑卡结果，执行异常失败！！！", e);
        }
    }

    /**
     * 查询签约入网申请结果
     *
     * @param acctLogApply
     * @return
     */

    public void signResultQuery(AcctLogApply acctLogApply) {
        try {
            SignStatusQuerySto signStatusQuerySto = new SignStatusQuerySto();
            signStatusQuerySto.setApplyNo(acctLogApply.getGalleryReqId());
            // 调用通道前置中心，查询签约入网申请结果
            R<SignStatusQueryResSto> result = cpcnServiceFeign.signStatusQuery(signStatusQuerySto, SecurityConstants.FROM_IN);
            log.info("调用通道前置中心，查询签约入网申请结果：{}", JSONUtil.toJsonStr(result));
            if (result.isFail()) {
                log.error("调用通道前置中心，查询签约入网申请结果失败，原因：{}", result.getMsg());
            }
            // 签约状态，10=未签约，20=已签约
            if (StringUtils.equals(result.getData().getStatus(), "20")) {
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
                acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
                // 更新申请流水记录
                acctLogApplyService.update(acctLogApply);
            }
        } catch (Exception e) {
            log.error("调用通道前置中心，查询签约入网申请结果，执行异常失败！！！", e);
        }
    }

    /**
     * 查询商户进件结果
     *
     * @param acctLogApply
     * @return
     */
    @Transactional
    public void incomeResultQuery(AcctLogApply acctLogApply) {
        try {
            MerchantIntoPieceQueryDto merchantIntoPieceQueryDto = new MerchantIntoPieceQueryDto();
            merchantIntoPieceQueryDto.setApplyNo(acctLogApply.getGalleryReqId());
            // 调用通道前置中心，查询商户进件结果
            R<MerchantIntoPieceQueryResDto> result = cpcnServiceFeign.merchantIntoPieceQuery(merchantIntoPieceQueryDto, SecurityConstants.FROM_IN);
            log.info("调用通道前置中心，商户进件结果：{}", JSONUtil.toJsonStr(result));
            if (result.isFail()) {
                log.info("调用通道前置中心，商户进件结果失败，原因：{}", result.getMsg());
                return;
            }
            acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
            // 进件状态 20 - 受理成功，30 - 正反扫权限已获取，其他待处理，40 - 全部权限已获取，50 - 失败
            if (StringUtils.equals(result.getData().getStatus(), "50")) {
                // 失败
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
                // 更新申请流水记录
                acctLogApplyService.update(acctLogApply);

            } else if (StringUtils.equals(result.getData().getStatus(), "40")) {
                // 商户号授权状态:10=未授权 20=已授权
                if (StringUtils.equals(result.getData().getAuthStatus(), "20")) {
                    // 查询电子账户
                    AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                            Wrappers.<AcctInfoMain>query().lambda()
                                    .eq(AcctInfoMain::getBlngSrcTp, acctLogApply.getBlngSrcTp())
                                    .eq(AcctInfoMain::getBlngSrcId, acctLogApply.getBlngSrcId())
                                    .eq(AcctInfoMain::getGalleryId, acctLogApply.getGalleryId()));
                    acctInfoMain.setStatus("00");
                    acctInfoMainService.updateById(acctInfoMain);
                    acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());

                } else if (StringUtils.equals(result.getData().getAuthStatus(), "10")) {
                    acctLogApply.setApplyStatus(AcctApplyStatusEnum.PROCESS.getCode());
                }
            } else {
                return;
            }
            // 处理进件结果状态
            if (StringUtils.equals(result.getData().getStatus(), "40") && StringUtils.equals(result.getData().getAuthStatus(), "20")) {
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
                // 查询电子账户
                AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                        Wrappers.<AcctInfoMain>query().lambda()
                                .eq(AcctInfoMain::getBlngSrcTp, acctLogApply.getBlngSrcTp())
                                .eq(AcctInfoMain::getBlngSrcId, acctLogApply.getBlngSrcId())
                                .eq(AcctInfoMain::getGalleryId, acctLogApply.getGalleryId()));
                acctInfoMain.setStatus("00");
                acctInfoMainService.updateById(acctInfoMain);
                // 更新申请流水记录
                acctLogApplyService.update(acctLogApply);
                // 更新申请流水记录
                acctLogApplyService.update(acctLogApply);

            } else if (StringUtils.equals(result.getData().getStatus(), "40") && StringUtils.equals(result.getData().getAuthStatus(), "10")) {
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.PROCESS.getCode());
                // 更新申请流水记录
                acctLogApplyService.update(acctLogApply);
            }
        } catch (Exception e) {
            log.error("调用通道前置中心，商户进件结果，执行异常失败！！！", e);
        }
    }
}
