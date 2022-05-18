package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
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
import com.sunyard.woopay.data.entity.DataboardCusum;
import com.sunyard.woopay.data.entity.DataboardMchDetail;
import com.sunyard.woopay.data.mapper.DataboardCusumMapper;
import com.sunyard.woopay.service.account.dto.req.UserSignApplyReqDto;
import com.sunyard.woopay.service.account.dto.resp.UserSignApplyRespDto;
import com.sunyard.woopay.service.account.enums.AcctBizError;
import com.sunyard.woopay.service.account.exception.AccountException;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.channel.dto.request.SignApplyDto;
import com.sunyard.woopay.service.channel.dto.response.SignApplyResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.dto.req.DataboradUpdateReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;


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
                            .eq(AcctLogApply::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
                            .eq(AcctLogApply::getApplyType, AcctOpenProcessEnum.OPEN_APPLY.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, userSignApplyReqDto.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, userSignApplyReqDto.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, userSignApplyReqDto.getGalleryId()));
            if(null==acctLogApply1 || !StringUtils.equals(acctLogApply1.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())){
                return R.failed("电子账户未完成开户申请，请先完成开户！");
            }
            // 查询签约进度
            AcctLogApply acctLogApply = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
                            .eq(AcctLogApply::getApplyType, AcctOpenProcessEnum.SIGN_APPLY.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, userSignApplyReqDto.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, userSignApplyReqDto.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, userSignApplyReqDto.getGalleryId()));
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogApply));
            if(null != acctLogApply){
                if(StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())){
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
        if(result.isFail()){
            acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
            userSignApplyRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
            userSignApplyRespDto.setResultMsg(result.getMsg());
        } else {
            // 解析通道回执明细数据
            SignApplyResDto signApplyResDto = ConvertUtils.convertData(result.getData(), SignApplyResDto.class);
            if(StringUtils.equals(signApplyResDto.getStatus(), "10")){
                // 受理成功
                acctLogApply.setGalleryBackId(signApplyResDto.getApplyNo());
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.ACCEPT.getCode());
                userSignApplyRespDto.setResult(AcctApplyStatusEnum.ACCEPT.getCode());

                //TODO 更新数据看板
				DataboradUpdateReqDto updateReqDto = new DataboradUpdateReqDto();//更新看板数据请求Dto
				DataboardCusum databoardCusum = new DataboardCusum();
				databoardCusum.setCusumContractorNum(1);//累计签约商户数
				databoardCusum.setCusumDate(LocalDateTime.now());
				updateReqDto.setDataboardCusum(databoardCusum);//累计看板
				//更新看板数据
				log.info("更新看板数据入参{}",updateReqDto);
				woopayOrderFeign.saveDataBoard(updateReqDto, SecurityConstants.FROM_IN);
            } else {
                // 受理失败
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
                userSignApplyRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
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
            // 操作类型，10-签约(默认)，20-绑卡并签约
            signApplyDto.setOperationType("10");
            // 立即签约,10-是,20-否
            signApplyDto.setImmediatelySign("10");
            // 协议签署人类型,10-企业法人,20-经办人,30-个体工商户自身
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
}
