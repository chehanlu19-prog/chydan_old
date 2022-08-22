package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kuye.chydan.common.core.constant.R;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctPayTypeEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.dto.req.ConsigneePersonInfo;
import com.sunyard.woopay.service.core.dto.req.IncomeApplyInfoDto;
import com.sunyard.woopay.service.core.dto.req.SignApplyInfoDto;
import com.sunyard.woopay.service.core.dto.req.UserIncomeApplyReqDto;
import com.sunyard.woopay.service.core.dto.req.UserSignApplyReqDto;
import com.sunyard.woopay.service.core.dto.resp.UserSignApplyRespDto;
import com.sunyard.woopay.service.core.entity.ConsigneePo;
import com.sunyard.woopay.service.core.service.CoreAcqGalleryInfoService;
import com.sunyard.woopay.service.core.service.CoreOrganExpandInfoService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author daoq.c
 * @description 签约进件
 * @createTime 2021/12/5 11:16
 */
@Slf4j
@Service
public class OpenSignManager {

    @Value("${woopay.appId.h5}")
    private String appIdH5;

    @Value("${woopay.appId.applet}")
    private String appIdApplet;

    @Autowired
    private OpenSignApplyManager openSignApplyManager;

    @Autowired
    private OpenIncomeManager openIncomeManager;

    @Autowired
    private CoreOrganInfoService coreOrganInfoService;

    @Autowired
    private CoreOrganExpandInfoService coreOrganExpandInfoService;

    @Autowired
    private CoreAcqGalleryInfoService coreAcqGalleryInfoService;

    /**
     * 签约申请
     *
     * @param signApplyInfoDto
     * @return
     */
    public R signApply(SignApplyInfoDto signApplyInfoDto) {
        try {
            log.info("接收到签约申请参数：{}", JSONUtil.toJsonStr(signApplyInfoDto));
            // 1、查询商户信息
            CoreOrganInfo coreOrganInfo = coreOrganInfoService.getById(signApplyInfoDto.getOrganId());
            if (null == coreOrganInfo) {
                return R.failed("未查询到商户记录！");
            }
            // 2、查询收单通道，暂不支持多通道
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.last("limit 1");
            queryWrapper.orderByAsc("GALLERY_ID");
            CoreAcqGalleryInfo coreAcqGalleryInfo = coreAcqGalleryInfoService.getOne(queryWrapper);
            log.info("默认通道信息，{}", JSONUtil.toJsonStr(coreAcqGalleryInfo));
            if (null == coreAcqGalleryInfo) {
                return R.failed("未查询到收单通道！");
            }
            // 3、组装请求参数
            UserSignApplyReqDto userSignApplyReqDto = buildSignInfo(coreOrganInfo, coreAcqGalleryInfo, signApplyInfoDto);
            log.info("签约请求，调用账户中心，参数：{}", JSONUtil.toJsonStr(userSignApplyReqDto));
            // 4、调用账户中心-签约申请接口
//            R result = accountServiceFeign.signApply(userSignApplyReqDto);
			R result = openSignApplyManager.signApplyHandler(userSignApplyReqDto);
			if (result.isFail()) {
                log.error("签约申请失败，原因：{}", JSONUtil.toJsonStr(result));
                return R.failed(result.getMsg());
            }
            UserSignApplyRespDto respDto = ConvertUtils.convertData(result.getData(), UserSignApplyRespDto.class);
            log.info("签约请求，调用账户中心，回执：{}", JSONUtil.toJsonStr(respDto));
            if (StringUtils.equals(respDto.getResult(), "S") || StringUtils.equals(respDto.getResult(), "P") || StringUtils.equals(respDto.getResult(), "A")) {
                coreOrganInfo.setAcctStatus(AcctOpenProcessEnum.SIGN_APPLY.getCode());
                coreOrganInfoService.updateById(coreOrganInfo);
                return R.ok("签约入网成功！");
            } else {
                return R.failed(respDto.getResultMsg());
            }

        } catch (Exception e) {
            log.error("签约申请，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 组装签约请求参数
     *
     * @param coreOrganInfo
     * @param coreAcqGalleryInfo
     * @return
     */
    private UserSignApplyReqDto buildSignInfo(CoreOrganInfo coreOrganInfo, CoreAcqGalleryInfo coreAcqGalleryInfo, SignApplyInfoDto signApplyInfoDto) {
        UserSignApplyReqDto userSignApplyReqDto = new UserSignApplyReqDto();
        userSignApplyReqDto.setBlngSrcId(coreOrganInfo.getOrganId());
        userSignApplyReqDto.setBlngSrcTp(coreOrganInfo.getType());
        userSignApplyReqDto.setGalleryId(coreAcqGalleryInfo.getGalleryId());
        userSignApplyReqDto.setBlngSrcName(coreOrganInfo.getName());
        userSignApplyReqDto.setAcctType(coreOrganInfo.getUserType());
        userSignApplyReqDto.setProtocolNumber(signApplyInfoDto.getProtocolNumber());
        userSignApplyReqDto.setProtocolSignerType(signApplyInfoDto.getProtocolSignerType());
        userSignApplyReqDto.setProtocolSignPhoneNumber(signApplyInfoDto.getProtocolSignPhoneNumber());
        // 协议签署人类型为经办人时，需要传送
        if (StringUtils.equals(signApplyInfoDto.getProtocolSignerType(), "20")) {
            // 经办人信息域，从机构扩展信息取
            QueryWrapper queryWrapperIDCard = new QueryWrapper();
            queryWrapperIDCard.eq("organ_id", coreOrganInfo.getOrganId());
            queryWrapperIDCard.eq("param_name", "Consignee");
            CoreOrganExpandInfo coreOrganExpandInfo = coreOrganExpandInfoService.getOne(queryWrapperIDCard);
            if (null == coreOrganExpandInfo) {
                throw new RuntimeException("经办人信息查询失败！");
            }
            log.info("证件信息，{}", JSONUtil.toJsonStr(JSONUtil.toJsonStr(coreOrganExpandInfo.getParamValue())));
            ConsigneePo consigneePo = JSONUtil.toBean(JSONUtil.toJsonStr(coreOrganExpandInfo.getParamValue()), ConsigneePo.class);
            ConsigneePersonInfo consigneePersonInfo = new ConsigneePersonInfo();
            consigneePersonInfo.setContactNumber(consigneePo.getConsigneeContactNumber());
            consigneePersonInfo.setName(consigneePo.getConsigneeName());
            consigneePersonInfo.setNumber(consigneePo.getConsigneeCredentialNumber());
            userSignApplyReqDto.setConsigneePersonInfo(consigneePersonInfo);
        }
        return userSignApplyReqDto;
    }


    /**
     * 微信进件申请
     *
     * @param incomeApplyInfoDto
     * @return
     */
    public R incomeApply(IncomeApplyInfoDto incomeApplyInfoDto) {
        try {
            // 1、查询商户信息
            CoreOrganInfo coreOrganInfo = coreOrganInfoService.getById(incomeApplyInfoDto.getOrganId());
            if (null == coreOrganInfo) {
                return R.failed("未查询到商户记录！");
            }
            // 2、查询收单通道，暂不支持多通道
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.last("limit 1");
            queryWrapper.orderByAsc("GALLERY_ID");
            CoreAcqGalleryInfo coreAcqGalleryInfo = coreAcqGalleryInfoService.getOne(queryWrapper);
            log.info("默认通道信息，{}", JSONUtil.toJsonStr(coreAcqGalleryInfo));
            if (null == coreAcqGalleryInfo) {
                return R.failed("未查询到收单通道！");
            }
            // 3、组装请求参数
            UserIncomeApplyReqDto userIncomeApplyReqDto = buildIncomeInfo(coreOrganInfo, coreAcqGalleryInfo, incomeApplyInfoDto);
            log.info("商户进件申请，调用账户中心，参数：{}", JSONUtil.toJsonStr(userIncomeApplyReqDto));
            // 4、调用账户中心-商户进件申请接口
//            R result = accountServiceFeign.incomeApply(userIncomeApplyReqDto);
			com.kuye.chydan.common.core.constant.R result=openIncomeManager.incomeApplyHandler(userIncomeApplyReqDto);
            log.info("微信进件申请，调用账户中心，回执：{}", JSONUtil.toJsonStr(result));
            if (result.isFail()) {
                log.error("微信进件申请失败，原因：{}", JSONUtil.toJsonStr(result));
                return R.failed(result.getMsg());
            } else {
                UserSignApplyRespDto respDto = ConvertUtils.convertData(result.getData(), UserSignApplyRespDto.class);
                if (StringUtils.equals(respDto.getResult(), "S") || StringUtils.equals(respDto.getResult(), "P") || StringUtils.equals(respDto.getResult(), "A")) {
                    coreOrganInfo.setAcctStatus(AcctOpenProcessEnum.INTO_PIECE_APPLY.getCode());
                    coreOrganInfoService.updateById(coreOrganInfo);
                    return R.ok("微信进件受理成功！");
                } else {
                    return R.failed(respDto.getResultMsg());
                }
            }
        } catch (Exception e) {
            log.error("微信进件申请，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 组装商户进件数据
     *
     * @param coreOrganInfo
     * @param coreAcqGalleryInfo
     * @param incomeApplyInfoDto
     * @return
     */
    private UserIncomeApplyReqDto buildIncomeInfo(CoreOrganInfo coreOrganInfo, CoreAcqGalleryInfo coreAcqGalleryInfo, IncomeApplyInfoDto incomeApplyInfoDto) {
        UserIncomeApplyReqDto userIncomeApplyReqDto = new UserIncomeApplyReqDto();
        userIncomeApplyReqDto.setGalleryId(coreAcqGalleryInfo.getGalleryId());
        userIncomeApplyReqDto.setBlngSrcId(coreOrganInfo.getOrganId());
        userIncomeApplyReqDto.setBlngSrcTp(coreOrganInfo.getType());
        userIncomeApplyReqDto.setBlngSrcName(coreOrganInfo.getName());
        userIncomeApplyReqDto.setPayWay("10");
        userIncomeApplyReqDto.setAcctType(coreOrganInfo.getUserType());
        userIncomeApplyReqDto.setServicePhone(incomeApplyInfoDto.getServicePhone());
        userIncomeApplyReqDto.setCategory(incomeApplyInfoDto.getCategory());
        // 开通支付方式集合
        List<UserIncomeApplyReqDto.AttachPayInfo> attachPayInfoList = new ArrayList<>();
        Map<String, AcctPayTypeEnum> acctPayTypeEnumMap = AcctPayTypeEnum.getList();
        for (AcctPayTypeEnum map : acctPayTypeEnumMap.values()) {
            UserIncomeApplyReqDto.AttachPayInfo attachPayInfo = new UserIncomeApplyReqDto.AttachPayInfo();
            attachPayInfo.setPayType(map.getCode());
//            attachPayInfo.setAuthPath(incomeApplyInfoDto.getAuthPath());
            if (StringUtils.equals(map.getCode(), AcctPayTypeEnum.H5_PAY.getCode())) {
                attachPayInfo.setAppID(appIdH5);
            } else if (StringUtils.equals(map.getCode(), AcctPayTypeEnum.APPLET_PAY.getCode())) {
                attachPayInfo.setAppID(appIdApplet);
            }
            attachPayInfoList.add(attachPayInfo);

        }
        userIncomeApplyReqDto.setAttachPayInfoList(attachPayInfoList);
        return userIncomeApplyReqDto;
    }
}
