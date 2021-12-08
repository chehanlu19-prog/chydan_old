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
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.account.dto.req.UserSignApplyReqDto;
import com.sunyard.woopay.service.account.dto.resp.UserSignApplyRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.channel.dto.request.SignApplyDto;
import com.sunyard.woopay.service.channel.dto.request.SignStatusQuerySto;
import com.sunyard.woopay.service.channel.dto.response.SignApplyResDto;
import com.sunyard.woopay.service.channel.dto.response.SignStatusQueryResSto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 签约申请
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class SignApplyManager {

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
            // 查询签约进度
            AcctLogApply acctLogApply = acctLogApplyService.getOne(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getApplyType, OpenAcctProcessEnum.SIGN_APPLY.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, userSignApplyReqDto.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, userSignApplyReqDto.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, userSignApplyReqDto.getGalleryId()));
            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogApply));
            if(null == acctLogApply){
                // 初次提交，新增申请记录
                acctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(userSignApplyReqDto, acctLogApply);
                acctLogApply.setApplyData(JSONUtil.toJsonStr(userSignApplyReqDto));
                acctLogApply.setApplyType(OpenAcctProcessEnum.SIGN_APPLY.getCode());
                acctLogApplyService.insert(acctLogApply);
            } else {
                if(StringUtils.equals(acctLogApply.getApplyStatus(), "S")){
                    return R.failed("电子账户已经完成签约申请操作！");
                }
                // 再次提交，先伪删除上次申请记录，再新增本次申请记录
                AcctLogApply newAcctLogApply = new AcctLogApply();
                BeanUtils.copyProperties(userSignApplyReqDto, newAcctLogApply);
                newAcctLogApply.setApplyData(JSONUtil.toJsonStr(userSignApplyReqDto));
                newAcctLogApply.setApplyType(OpenAcctProcessEnum.SIGN_APPLY.getCode());
                acctLogApplyService.againInsert(acctLogApply, newAcctLogApply);
                acctLogApply = newAcctLogApply;
            }
            // 组装通道请求参数
            SignApplyDto signApplyDto = buildSignApplyReqParam(userSignApplyReqDto);
            log.info("发送影印件采集请求至通道前置，参数：{}", JSONUtil.toJsonStr(signApplyDto));
            // 调用通道前置接口
            R result = cpcnServiceFeign.signApply(signApplyDto);
            log.info("发送影印件采集请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));

            // 处理回执结果，封装应答
            return buildResponse(result, acctLogApply);

        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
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
            userSignApplyRespDto.setResult("F");
            userSignApplyRespDto.setResultMsg(result.getMsg());
            return R.failed(userSignApplyRespDto);
        }
        // 解析通道回执明细数据
        SignApplyResDto signApplyResDto = ConvertUtils.convertData(result.getData(), SignApplyResDto.class);
        if(StringUtils.equals(signApplyResDto.getStatus(), "10")){
            acctLogApply.setApplyStatus("A");// TODO 受理成功
            acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(signApplyResDto));
            acctLogApply.setGalleryBackId(signApplyResDto.getApplyNo());
            // 更新签约结果
            acctLogApplyService.update(acctLogApply);
            userSignApplyRespDto.setResult("S");
            return R.ok(userSignApplyRespDto);
        }
        userSignApplyRespDto.setResult("F");
        userSignApplyRespDto.setResultMsg(result.getMsg());
        return R.failed(userSignApplyRespDto);
    }

    /**
     * 组装签约申请参数
     * @param reqDto
     * @return
     */
    private SignApplyDto buildSignApplyReqParam(UserSignApplyReqDto reqDto) {
        SignApplyDto signApplyDto = new SignApplyDto();
        BeanUtils.copyProperties(reqDto, signApplyDto);
        signApplyDto.setUserID(reqDto.getBlngSrcId());
        signApplyDto.setProtocolNumber(reqDto.getProtocolNumber());
        return signApplyDto;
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
            R result = cpcnServiceFeign.signStatusQuery(signStatusQuerySto);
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
