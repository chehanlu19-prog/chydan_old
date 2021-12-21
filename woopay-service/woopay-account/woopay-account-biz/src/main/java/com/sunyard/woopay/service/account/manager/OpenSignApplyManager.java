package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.account.dto.req.UserSignApplyReqDto;
import com.sunyard.woopay.service.account.dto.resp.UserSignApplyRespDto;
import com.sunyard.woopay.service.account.enums.AcctBizError;
import com.sunyard.woopay.service.account.exception.AccountException;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.channel.dto.request.SignApplyDto;
import com.sunyard.woopay.service.channel.dto.request.SignStatusQuerySto;
import com.sunyard.woopay.service.channel.dto.response.SignApplyResDto;
import com.sunyard.woopay.service.channel.dto.response.SignStatusQueryResSto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 签约申请
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class OpenSignApplyManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    /**
     * 签约申请
     * @param userSignApplyReqDto
     * @return
     */
    public R signApplyHandler(UserSignApplyReqDto userSignApplyReqDto){
        try {
            log.info("收到签约申请请求:{}", JSONUtil.toJsonStr(userSignApplyReqDto));
            // 校验请求参数
            userSignApplyReqDto.validateParam();

            // 查询电子账户
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                    Wrappers.<AcctInfoMain>query().lambda()
                            .eq(AcctInfoMain::getBlngSrcTp, userSignApplyReqDto.getBlngSrcTp())
                            .eq(AcctInfoMain::getBlngSrcId, userSignApplyReqDto.getBlngSrcId())
                            .eq(AcctInfoMain::getGalleryId, userSignApplyReqDto.getGalleryId()));
            log.info("查询电子账户记录：{}", JSONUtil.toJsonStr(acctInfoMain));
            if(null == acctInfoMain){
                return R.failed("未查询到电子账户记录！");
            }

            // 校验开户状态，开户完成才能进行签约
            AcctLogApply acctLogApply1 = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getDeletedFlag, "0")
                            .eq(AcctLogApply::getApplyType, AcctOpenProcessEnum.OPEN_APPLY.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, userSignApplyReqDto.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, userSignApplyReqDto.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, userSignApplyReqDto.getGalleryId()));
            if(null==acctLogApply1 || !StringUtils.equals(acctLogApply1.getApplyStatus(), "S")){
                return R.failed("电子账户未完成开户申请，请先完成开户！");
            }

            // 查询签约进度
            AcctLogApply acctLogApply = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getDeletedFlag, "0")
                            .eq(AcctLogApply::getApplyType, AcctOpenProcessEnum.SIGN_APPLY.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, userSignApplyReqDto.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, userSignApplyReqDto.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, userSignApplyReqDto.getGalleryId()));
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogApply));
            if(null != acctLogApply){
                if(StringUtils.equals(acctLogApply.getApplyStatus(), "S")){
                    return R.failed("电子账户已经完成签约申请操作！");
                }
                // 再次提交，先伪删除上次申请记录，再新增本次申请记录
                AcctLogApply newAcctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(userSignApplyReqDto, newAcctLogApply);
                newAcctLogApply.setApplyData(JSONUtil.toJsonStr(userSignApplyReqDto));
                newAcctLogApply.setApplyType(AcctOpenProcessEnum.SIGN_APPLY.getCode());
                newAcctLogApply.setGalleryReqId(sequence.nextNo());
                acctLogApplyService.againInsert(acctLogApply, newAcctLogApply);
                acctLogApply = newAcctLogApply;

            } else {
                // 初次提交，新增申请记录
                acctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(userSignApplyReqDto, acctLogApply);
                acctLogApply.setApplyData(JSONUtil.toJsonStr(userSignApplyReqDto));
                acctLogApply.setApplyType(AcctOpenProcessEnum.SIGN_APPLY.getCode());
                acctLogApply.setGalleryReqId(sequence.nextNo());
                acctLogApplyService.insert(acctLogApply);
            }

            // 组装通道请求参数
            SignApplyDto signApplyDto = buildSignApplyReqParam(userSignApplyReqDto,acctInfoMain,acctLogApply);
            log.info("发送签约申请请求至通道前置，参数：{}", JSONUtil.toJsonStr(signApplyDto));

            // 调用通道前置接口
            R result = cpcnServiceFeign.signApply(signApplyDto);
            log.info("发送签约申请请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));

            // 处理回执结果，封装应答
            return buildResponse(result, acctLogApply);

        } catch (Exception e) {
            log.error("签约申请，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 处理回执结果，封装应答
     * @param result
     * @param acctLogApply
     * @return
     */
    private R buildResponse(R result, AcctLogApply acctLogApply){
        UserSignApplyRespDto userSignApplyRespDto = new UserSignApplyRespDto();
        if(result.getCode() != CommonConstants.SUCCESS){
            acctLogApply.setApplyStatus("F");
            userSignApplyRespDto.setResult("F");
            userSignApplyRespDto.setResultMsg(result.getMsg());
        } else {
            // 解析通道回执明细数据
            SignApplyResDto signApplyResDto = ConvertUtils.convertData(result.getData(), SignApplyResDto.class);
            if(StringUtils.equals(signApplyResDto.getStatus(), "10")){
                // 受理成功
                acctLogApply.setApplyStatus("S");
                acctLogApply.setGalleryBackId(signApplyResDto.getApplyNo());
                userSignApplyRespDto.setResult("S");
            } else {
                acctLogApply.setApplyStatus("F");
                userSignApplyRespDto.setResult("F");
                userSignApplyRespDto.setResultMsg(result.getMsg());
            }
        }
        // 更新签约结果
        acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
        acctLogApplyService.update(acctLogApply);
        return R.ok(userSignApplyRespDto);
    }

    /**
     * 组装签约申请参数
     * @param reqDto
     * @return
     */
    private SignApplyDto buildSignApplyReqParam(UserSignApplyReqDto reqDto, AcctInfoMain acctInfoMain, AcctLogApply acctLogApply) {
        try {
            SignApplyDto signApplyDto = new SignApplyDto();
            BeanUtils.copyProperties(reqDto, signApplyDto);
            signApplyDto.setApplyNo(acctLogApply.getGalleryReqId());
            signApplyDto.setUserID(acctInfoMain.getOutUserId());
            signApplyDto.setProtocolNumber(reqDto.getProtocolNumber());
            signApplyDto.setOperationType("10");
            signApplyDto.setImmediatelySign("10");

            String protocolSignerType = reqDto.getProtocolSignerType();
            if(StringUtils.equals(protocolSignerType, "20")){
                signApplyDto.setAgentName(reqDto.getConsigneePersonInfo().getName());
                signApplyDto.setAgentPhoneNumber(reqDto.getConsigneePersonInfo().getContactNumber());
                signApplyDto.setAgentIDNumber(reqDto.getConsigneePersonInfo().getNumber());
            }
            signApplyDto.setProtocolSignerType(protocolSignerType);
            return signApplyDto;
        } catch (Exception e) {
            log.error("签约入网请求数据，组装处理失败！！！", e);
            throw new AccountException(AcctBizError.BUILD_REQUEST_DATA_ERR);
        }
    }

    /**
     * TODO 定时任务触发，签约结果查询
     * @param acctLogApply
     * @return
     */
    public R signApplyQueryHandler(AcctLogApply acctLogApply){
        try {
            log.info("收到开户申请请求:{}", JSONUtil.toJsonStr(acctLogApply));
            // 组装通道请求参数
            SignStatusQuerySto signStatusQuerySto = new SignStatusQuerySto();
            signStatusQuerySto.setApplyNo(acctLogApply.getGalleryBackId());
            log.info("发送用户签约状态查询请求至通道前置，参数：{}", JSONUtil.toJsonStr(signStatusQuerySto));

            // 调用通道前置接口
            R result = cpcnServiceFeign.signStatusQuery(signStatusQuerySto, SecurityConstants.FROM_IN);
            log.info("发送用户签约状态查询请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));
            // 处理回执结果，封装应答
            return buildSignApplyQueryResponse(result, acctLogApply);

        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 签约结果查询，处理结果
     * @param result
     * @param acctLogApply
     * @return
     */
    private R buildSignApplyQueryResponse(R result, AcctLogApply acctLogApply) {
        if(result.getCode() != CommonConstants.SUCCESS){
            return R.failed(result.getMsg());
        }
        // 解析通道回执明细数据
        SignStatusQueryResSto signStatusQueryResSto = ConvertUtils.convertData(result.getData(), SignStatusQueryResSto.class);
        if(StringUtils.equals(signStatusQueryResSto.getStatus(), "10")){
            acctLogApply.setReserve1(JSONUtil.toJsonStr(signStatusQueryResSto));
            acctLogApply.setApplyStatus("S");
            // 更新签约结果
            acctLogApplyService.update(acctLogApply);
            return R.ok(signStatusQueryResSto);
        }
        return R.failed(signStatusQueryResSto);
    }
}
