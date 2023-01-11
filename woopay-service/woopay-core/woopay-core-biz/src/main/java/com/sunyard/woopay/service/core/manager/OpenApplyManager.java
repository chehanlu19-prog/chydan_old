package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.channel.dto.request.OpenAccountDto;
import com.kuye.chydan.service.channel.dto.response.OpenAccountResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.core.dto.req.ConsigneePersonInfo;
import com.sunyard.woopay.service.core.dto.req.OpenAccountReqDto;
import com.sunyard.woopay.service.core.dto.resp.OpenAccountRespDto;
import com.sunyard.woopay.service.core.enums.AcctBizError;
import com.sunyard.woopay.service.core.exception.AccountException;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import com.sunyard.woopay.service.core.service.AcctLogApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author daoq.c
 * @description 开通账户
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class OpenApplyManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired(required = false)
    private ChydanCpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    @Autowired(required = false)
    private ChydanOrderFeign chydanAcctFeign;

	@Autowired
	private AcctInfoMainService acctInfoMainService;

    /**
     * 开户申请
     *
     * @param openAccountReqDto
     * @return
     */
    public R openAccountHandler(OpenAccountReqDto openAccountReqDto) {
        try {
            log.info("收到开户申请请求:{}", JSONUtil.toJsonStr(openAccountReqDto));
            // 请求参数校验
            openAccountReqDto.validateParam();
            // 查询电子账户
//            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
//                    Wrappers.<AcctInfoMain>query().lambda()
//                            .eq(AcctInfoMain::getBlngSrcTp, openAccountReqDto.getBlngSrcTp())
//                            .eq(AcctInfoMain::getBlngSrcId, openAccountReqDto.getBlngSrcId())
//                            .eq(AcctInfoMain::getGalleryId, openAccountReqDto.getGalleryId()));
//            AcctInfoMainDto acctInfoMain = chydanAcctFeign.findOneAcct(openAccountReqDto.getBlngSrcId(), openAccountReqDto.getBlngSrcTp(), openAccountReqDto.getGalleryId(),"").getData();
//            BeanUtils.copyProperties()
			R<AcctInfoMainDto> r = acctInfoMainService.findOne(openAccountReqDto.getBlngSrcId(), openAccountReqDto.getBlngSrcTp(), openAccountReqDto.getGalleryId(),"");
			if(r.isFail()){
				return R.failed("未查询到电子账户记录！");
			}
			AcctInfoMainDto acctInfoMain = r.getData();
            if (null == acctInfoMain) {
                return R.failed("开户前，须先完成影印件采集和账户绑卡！");
            }
            if (StringUtils.equals(acctInfoMain.getStatus(), AcctBookStatusEnum.NORMAL.getCode())) {
                return R.failed("电子账户已经完成开通，无需重复发起！！！");
            }
            // 查询开户流水记录
            List<AcctLogApply> acctLogApplys = acctLogApplyService.list(
                    Wrappers.<AcctLogApply>query().lambda()
                            .eq(AcctLogApply::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
                            .eq(AcctLogApply::getBlngSrcTp, openAccountReqDto.getBlngSrcTp())
                            .eq(AcctLogApply::getBlngSrcId, openAccountReqDto.getBlngSrcId())
                            .eq(AcctLogApply::getGalleryId, openAccountReqDto.getGalleryId()));
            log.info("账户开通流程进度：{}", JSONUtil.toJsonStr(acctLogApplys));
            if (acctLogApplys.size() == 0) {
                return R.failed("开户前，须先完成影印件采集和账户绑卡！");
            }
            AcctLogApply acctLogApply = null;
            OpenAccountDto openAccountDto = new OpenAccountDto();
            // 遍历开户进度枚举值
            Map<String, AcctOpenProcessEnum> openAcctProcessEnumMap = AcctOpenProcessEnum.getList();
            for (AcctOpenProcessEnum map : openAcctProcessEnumMap.values()) {
                Boolean status = false;
                // 只校验影印件采集、电子账户绑卡（确认）、开户申请
                if (!StringUtils.equals(map.getCode(), AcctOpenProcessEnum.BIND_CARD.getCode())
                        && !StringUtils.equals(map.getCode(), AcctOpenProcessEnum.IMAGE_COLLECT.getCode())
                        && !StringUtils.equals(map.getCode(), AcctOpenProcessEnum.OPEN_APPLY.getCode())) {
                    continue;
                }
                log.info("执行业务校验，业务类型：{}，业务描述：{} ", map.getCode(), map.getMsg());
                for (AcctLogApply obj : acctLogApplys) {
                    // 根据申请类型，匹配申请流水记录
                    if (!StringUtils.equals(obj.getApplyType(), map.getCode())) {
                        continue;
                    }
                    status = true;
                    if (StringUtils.equals(obj.getApplyType(), AcctOpenProcessEnum.IMAGE_COLLECT.getCode())) {
                        // 校验影印件采集状态
                        if (StringUtils.equals(obj.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())
                                || StringUtils.equals(obj.getApplyStatus(), AcctApplyStatusEnum.ACCEPT.getCode())) {
                            // 通道流水号
                            openAccountDto.setImageCollectionTxSN(obj.getGalleryBackId());
                            break;
                        } else {
                            return R.failed("影印件采集未完成，请优先处理！");
                        }
                    } else if (StringUtils.equals(obj.getApplyType(), AcctOpenProcessEnum.BIND_CARD.getCode())) {
                        // 校验绑卡状态
                        if (StringUtils.equals(obj.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())) {
                            break;
                        } else {
                            return R.failed("账户绑卡未完成，请优先处理！");
                        }
                    } else if (StringUtils.equals(obj.getApplyType(), AcctOpenProcessEnum.BIND_CARD_CONFIRM.getCode())) {
                        // 校验绑卡确认状态
                        if (StringUtils.equals(obj.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())) {
                            break;
                        } else {
                            return R.failed("账户绑卡确认未完成，请优先处理！");
                        }
                    } else if (StringUtils.equals(obj.getApplyType(), AcctOpenProcessEnum.OPEN_APPLY.getCode())) {
                        // 校验开户申请状态
                        if (StringUtils.equals(obj.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())) {
                            return R.failed("电子账户已经完成开通，无需重复发起！");
                        } else if (StringUtils.equals(obj.getApplyStatus(), AcctApplyStatusEnum.PROCESS.getCode())) {
                            return R.failed("电子账户正在开通中，请耐心等待！");
                        } else {
                            acctLogApply = obj;
                            break;
                        }
                    }
                }
                if (!status && !StringUtils.equals(map.getCode(), AcctOpenProcessEnum.OPEN_APPLY.getCode())) {
                    return R.failed("开户前，须先完成" + map.getMsg() + "处理！");
                }
            }
            // 登记开户申请流水
            R record = saveAcctApplyLog(acctLogApply, openAccountReqDto);
            if (record.isFail()) {
                log.error("登记开户申请流水失败，原因：{}", record.getMsg());
                return R.failed(record.getMsg());
            }
            acctLogApply = (AcctLogApply) record.getData();
            // 组装通道前置服务接口参数
            openAccountDto = buildRequestParam(openAccountReqDto, openAccountDto, acctInfoMain, acctLogApply);
            log.info("发送开户请求至通道前置，参数：{}", JSONUtil.toJsonStr(openAccountDto));

            // 调用通道前置服务接口
            R result = cpcnServiceFeign.openAccount(openAccountDto);
            log.info("发送开户请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));

            // 处理回执结果，封装应答
            return buildResponse(result, acctInfoMain, acctLogApply);

        } catch (Exception e) {
            log.error("影印件采集上传，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 登记开户申请流水
     *
     * @param acctLogApply
     * @param openAccountReqDto
     * @return
     */
    private R saveAcctApplyLog(AcctLogApply acctLogApply, OpenAccountReqDto openAccountReqDto) {
        if (null == acctLogApply) {
            // 初次提交
            acctLogApply = new AcctLogApply();
            acctLogApply.setApplyType(AcctOpenProcessEnum.OPEN_APPLY.getCode());
            BeanUtils.copyProperties(openAccountReqDto, acctLogApply);
            acctLogApply.setApplyData(JSONUtil.toJsonStr(openAccountReqDto));
            acctLogApply.setApplyType(AcctOpenProcessEnum.OPEN_APPLY.getCode());
            acctLogApply.setGalleryReqId(sequence.nextNo());
            acctLogApplyService.insert(acctLogApply);
            log.info("初次提交，账户开通申请记录：{}", JSONUtil.toJsonStr(acctLogApply));
        } else {
            // 再次提交，伪删除上次提交申请记录
            AcctLogApply newAcctLogApply = new AcctLogApply();
            BeanUtils.copyProperties(openAccountReqDto, newAcctLogApply);
            newAcctLogApply.setApplyData(JSONUtil.toJsonStr(openAccountReqDto));
            newAcctLogApply.setApplyType(AcctOpenProcessEnum.OPEN_APPLY.getCode());
            newAcctLogApply.setGalleryReqId(sequence.nextNo());
            acctLogApplyService.againInsert(acctLogApply, newAcctLogApply);
            acctLogApply = newAcctLogApply;
            log.info("再次提交，账户开通申请记录：{}", JSONUtil.toJsonStr(newAcctLogApply));
        }
        return R.ok(acctLogApply);
    }

    /**
     * 处理回执结果，封装应答
     *
     * @param result
     * @param acctInfoMain
     * @param acctLogApply
     * @return
     */
    private R buildResponse(R result, AcctInfoMainDto acctInfoMain, AcctLogApply acctLogApply) {
        OpenAccountRespDto openAccountRespDto = new OpenAccountRespDto();
        if (result.isFail()) {
            // 异常失败
            openAccountRespDto.setResultMsg(result.getMsg());
            openAccountRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
            acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
        } else {
            OpenAccountResDto openAccountResDto = ConvertUtils.convertData(result.getData(), OpenAccountResDto.class);
            if (StringUtils.equals(openAccountResDto.getStatus(), "30")) {
                // 30-成功
//                acctInfoMain.setOutAcctNo(openAccountResDto.getEAccountNumber());
                acctInfoMain.setStatus(AcctOpenProcessEnum.OPEN_APPLY.getCode());
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
                // 业务明细结果
                openAccountRespDto.setResult(AcctApplyStatusEnum.SUCCESS.getCode());
                openAccountRespDto.setApplyId(acctLogApply.getApplyId());

            } else if (StringUtils.equals(openAccountResDto.getStatus(), "10")
                    || StringUtils.equals(openAccountResDto.getStatus(), "20")) {
                // 10-受理成功 20-处理中
//                acctInfoMain.setOutAcctNo(openAccountResDto.getEAccountNumber());
                acctInfoMain.setStatus(AcctOpenProcessEnum.OPEN_APPLY.getCode());
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.PROCESS.getCode());
                // 业务明细结果
                openAccountRespDto.setResult(AcctApplyStatusEnum.PROCESS.getCode());
                openAccountRespDto.setApplyId(acctLogApply.getApplyId());
            } else {
                // 失败
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
                openAccountRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
                openAccountRespDto.setResultMsg(openAccountResDto.getResponseMessage());
            }
        }
        acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
        acctLogApplyService.update(acctLogApply);
       // chydanAcctFeign.updateAcct(acctInfoMain);
		acctInfoMainService.updateAcct(acctInfoMain);
        return R.ok(openAccountRespDto);
    }

    /**
     * 组装开户请求参数
     *
     * @param reqDto
     * @param acctInfoMain
     * @param acctLogApply
     * @return
     */
    private OpenAccountDto buildRequestParam(OpenAccountReqDto reqDto, OpenAccountDto openAccountDto, AcctInfoMainDto acctInfoMain, AcctLogApply acctLogApply) {
        try {
            openAccountDto.setTxSN(acctLogApply.getGalleryReqId());
            openAccountDto.setUserID(acctInfoMain.getGalleryUserId());
            // 账户层级：1级
            openAccountDto.setAccountLevel("1");
            openAccountDto.setBusinessType("10");
            if (StringUtils.equals(reqDto.getAcctType(), "00")) {
                // 企业开户
                openAccountDto.setUserType("12");
                // 企业信息域 CorporationInfo
                openAccountDto.setCorporationName(reqDto.getCorporationInfo().getCorporationName());
                openAccountDto.setCorporationShort(reqDto.getCorporationInfo().getCorporationShort());
                openAccountDto.setCategoryType(reqDto.getCorporationInfo().getCategoryType());
                openAccountDto.setCorEmail(reqDto.getCorporationInfo().getCorEmail());
                openAccountDto.setCorAddress(reqDto.getCorporationInfo().getCorAddress());
                openAccountDto.setProvince(reqDto.getCorporationInfo().getProvince());
                openAccountDto.setCity(reqDto.getCorporationInfo().getCity());
                openAccountDto.setDistrict(reqDto.getCorporationInfo().getDistrict());
                openAccountDto.setIndustryBelongType(reqDto.getCorporationInfo().getIndustryBelongType());
                openAccountDto.setIndustry(reqDto.getCorporationInfo().getIndustry());
                openAccountDto.setScale(reqDto.getCorporationInfo().getScale());
                openAccountDto.setBasicAcctNo(reqDto.getCorporationInfo().getBasicAcctNo());
//                openAccountDto.setApprovalNo(reqDto.getCorporationInfo().getApprovalNo());
                openAccountDto.setCorType("01");
                // 营业执照信息域 BusinessInfo
                openAccountDto.setUnifiedSocialCreditCode(reqDto.getBusinessInfo().getNumber());
                openAccountDto.setAllLicenceIssDate(reqDto.getBusinessInfo().getIssDate());
                openAccountDto.setAllLicenceExpiryDate(reqDto.getBusinessInfo().getExpiryDate());
                // 法人信息域 LegalPersonInfo
                openAccountDto.setLegalPersonName(reqDto.getLegalPersonInfo().getName());
                openAccountDto.setLegalCredentialType(reqDto.getLegalPersonInfo().getType());
                openAccountDto.setLegalCredentialNumber(reqDto.getLegalPersonInfo().getNumber());
                openAccountDto.setLegalPersonIssDate(reqDto.getLegalPersonInfo().getIssDate());
                openAccountDto.setLegalPersonExpiryDate(reqDto.getLegalPersonInfo().getExpiryDate());
                openAccountDto.setLegalPersonContactNumber(reqDto.getLegalPersonInfo().getContactNumber());
                openAccountDto.setLegalPersonEmail(reqDto.getLegalPersonInfo().getEmail());
                /**
                 * 经办人信息域 ConsigneePersonInfo
                 * 法人证件类型为港澳居民来往内地通行证、台湾居民来往大陆通行证、外国护照时，必填；
                 */
                ConsigneePersonInfo c = reqDto.getConsigneePersonInfo();
                if (null != c && StringUtils.isNotEmpty(c.getName(), c.getType(), c.getNumber(), c.getIssDate(), c.getExpiryDate(), c.getContactNumber())) {
                    openAccountDto.setConsigneeName(reqDto.getConsigneePersonInfo().getName());
                    openAccountDto.setConsigneeCredentialType(reqDto.getConsigneePersonInfo().getType());
                    openAccountDto.setConsigneeCredentialNumber(reqDto.getConsigneePersonInfo().getNumber());
                    openAccountDto.setConsigneeIssDate(reqDto.getConsigneePersonInfo().getIssDate());
                    openAccountDto.setConsigneeExpiryDate(reqDto.getConsigneePersonInfo().getExpiryDate());
                    openAccountDto.setConsigneeContactNumber(reqDto.getConsigneePersonInfo().getContactNumber());
                }
                // 控股人信息域 ControlerPersonInfo
                /*if(null != reqDto.getControlerPersonInfo()){
                    openAccountDto.setShareholder(reqDto.getControlerPersonInfo().getShareholder());
                    openAccountDto.setController(reqDto.getControlerPersonInfo().getController());
                    openAccountDto.setBeneficiary(reqDto.getControlerPersonInfo().getController());
                }*/

            } else if (StringUtils.equals(reqDto.getAcctType(), "01")) {
                // 个体工商户开户
                openAccountDto.setUserType("13");
                // 个体工商信息域 RetailerInfo
                openAccountDto.setRetailerRegNumber(reqDto.getRetailerInfo().getRetailerRegNumber());
                openAccountDto.setRetailerName(reqDto.getRetailerInfo().getRetailerName());
                openAccountDto.setRetailerLicenseIssDate(reqDto.getRetailerInfo().getRetailerLicenseIssDate());
                openAccountDto.setRetailerLicenseExpiryDate(reqDto.getRetailerInfo().getRetailerLicenseExpiryDate());
                openAccountDto.setRetailerAddress(reqDto.getRetailerInfo().getRetailerAddress());
                openAccountDto.setRetailerProvince(reqDto.getRetailerInfo().getRetailerProvince());
                openAccountDto.setRetailerDistrict(reqDto.getRetailerInfo().getRetailerDistrict());
                openAccountDto.setRetailerBusinessScope(reqDto.getRetailerInfo().getRetailerBusinessScope());
                // 经营者信息域 OperatorInfo
                openAccountDto.setManagerName(reqDto.getOperatorInfo().getName());
                openAccountDto.setManagerContactNumber(reqDto.getOperatorInfo().getContactNumber());
                openAccountDto.setManagerCredentialAddress(reqDto.getOperatorInfo().getCredentialAddress());
                openAccountDto.setManagerCredentialNumber(reqDto.getOperatorInfo().getCredentialNumber());
                openAccountDto.setManagerCredentialType(reqDto.getOperatorInfo().getCredentialType());
                openAccountDto.setManagerEmail(reqDto.getOperatorInfo().getEmail());
                openAccountDto.setManagerExpiryDate(reqDto.getOperatorInfo().getExpiryDate());
                openAccountDto.setManagerIssDate(reqDto.getOperatorInfo().getIssDate());
                openAccountDto.setManagerOccupation(reqDto.getOperatorInfo().getOccupation());
            }
            return openAccountDto;

        } catch (Exception e) {
            log.error("开户申请组装请求参数，处理失败！！！", e);
            throw new AccountException(AcctBizError.BUILD_REQUEST_DATA_ERR);
        }
    }
}
