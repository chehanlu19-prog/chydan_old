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
import com.sunyard.woopay.service.account.dto.req.OpenAccountReqDto;
import com.sunyard.woopay.service.account.dto.req.UserSignApplyReqDto;
import com.sunyard.woopay.service.account.dto.resp.UserSignApplyRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.channel.dto.request.SignApplyDto;
import com.sunyard.woopay.service.channel.dto.response.SignApplyResDto;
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
            // 查询电子账户数据
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                    Wrappers.<AcctInfoMain>query().lambda()
                            .eq(AcctInfoMain::getBlngSrcTp, userSignApplyReqDto.getBlngSrcTp())
                            .eq(AcctInfoMain::getBlngSrcId, userSignApplyReqDto.getBlngSrcId())
                            .eq(AcctInfoMain::getGalleryId, userSignApplyReqDto.getGalleryId()));
            log.info("查询电子账户记录：{}", JSONUtil.toJsonStr(acctInfoMain));
            if(null == acctInfoMain){
                return R.failed("未查询到电子账户记录！");
            }
            // 组装通道请求参数
            SignApplyDto signApplyDto = buildSignApplyReqParam(userSignApplyReqDto);
            log.info("发送影印件采集请求至通道前置，参数：{}", JSONUtil.toJsonStr(signApplyDto));

            // 调用通道前置接口
            R result = cpcnServiceFeign.signApply(signApplyDto);
            log.info("发送影印件采集请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));
            // 处理回执结果，封装应答
            return buildResponse(result, userSignApplyReqDto);

        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 处理回执结果，封装应答
     * @param result
     * @param userSignApplyReqDto
     * @return
     */
    private R buildResponse(R result, UserSignApplyReqDto userSignApplyReqDto){
        UserSignApplyRespDto userSignApplyRespDto = new UserSignApplyRespDto();
        if(result.getCode() != CommonConstants.SUCCESS){
            userSignApplyRespDto.setResult("F");
            userSignApplyRespDto.setResultMsg(result.getMsg());
            return R.failed(userSignApplyRespDto);
        }
        // 解析通道回执明细数据
        SignApplyResDto signApplyResDto = ConvertUtils.convertData(result.getData(), SignApplyResDto.class);
        if(StringUtils.equals(signApplyResDto.getStatus(), "10")){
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
     * 签约结果查询
     * @param openAccountReqDto
     * @return
     */
    public R signApplyQueryHandler(OpenAccountReqDto openAccountReqDto){
        try {
            log.info("收到开户申请请求:{}", JSONUtil.toJsonStr(openAccountReqDto));

            return null;
        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }
}
