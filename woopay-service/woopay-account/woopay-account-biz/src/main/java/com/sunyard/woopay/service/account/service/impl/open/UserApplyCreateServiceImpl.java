package com.sunyard.woopay.service.account.service.impl.open;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.BizUserTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.detail.UserApplyDetailData;
import com.sunyard.woopay.service.account.dto.detail.info.IdCardInfo;
import com.sunyard.woopay.service.account.dto.detail.info.SettleAcctInfo;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.UseApplyProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideRespDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.UserApplyHandler;
import com.sunyard.woopay.service.account.service.*;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Map;

/**
 * 进件申请
 *
 * @author daoq.c
 * @date 2021-03-21 11:10:55
 */
@Slf4j
@Service("userApplyCreateService")
public class UserApplyCreateServiceImpl extends AbstractCommonReqService<UserApplyIssueReqDto> {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private OssService ossService;

    @Autowired
    private OutAccountSystemApi outAccountApiClient;

    @Autowired
    private VUsrInfoService vUsrInfoService;

    @Autowired
    private UserApplyHandler userApplyHandler;

    @Autowired
    private VAccountApplyLogService vAccountApplyLogService;

    @Autowired
    private VAccountRouteUsrDefaultService vAccountRouteUsrDefaultService;

	@Autowired
	private VUserApplicationService vUserApplicationService;

    /**
     * 业务校验
     * @param reqDto
     * @param context
     */
    @Override
    public void bizValidate(UserApplyIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始进行业务校验");
        // 判断用户进件申请是否成功
         userApplyValidate(reqDto, context);
        // 校验业务系统
        BizSysInfo bizSysInfo = verifyBizSys(reqDto.getBizSysId(), context);
        String accountRouteId;
        // 根据业务类型，获取账户路由ID
        if(StringUtils.equals(bizSysInfo.getType(), BizTypeEnum.ONLINE.getCode())){
            // B2C场景，使用业务系统账户路由编号
            accountRouteId = querySysAcctRouteId(reqDto.getBizSysId());
        } else {
            // B2B场景，使用接口上送的账户路由编号
            accountRouteId = reqDto.getAccountRouteId();
        }
        // 查询账户路由
        VAccountRouteInfo vAccountRouteInfo = verifyAccountRoute(accountRouteId, context);
        // 查询校验外部账户系统
        verifyAccountSystem(vAccountRouteInfo.getAccountSysId(), context);
    }

    /**
     * 业务处理
     * @param reqDto
     * @param context
     * @return
     */
    @Override
    public ResponseDto doBiz(UserApplyIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始进行业务处理");
        // 业务系统
        BizSysInfo bizSysInfo = (BizSysInfo)context.get("bizSysInfo");
        // 外部账户系统配置信息
        VAccountSystemInfo vAccountSystemInfo = (VAccountSystemInfo)context.get("vAccountSystemInfo");
        // 账户路由信息
        VAccountRouteInfo vAccountRouteInfo = (VAccountRouteInfo)context.get("vAccountRouteInfo");
        // 进件流水
        VAccountApplyLog vAccountApplyLog = (VAccountApplyLog)context.get("vAccountApplyLog");
        if(null == vAccountApplyLog){
            log.info("创建用户进件流水");
            vAccountApplyLog = buildUserApplyLog(reqDto);
            vAccountApplyLogService.record(vAccountApplyLog);
        }

        log.info("发送用户进件请求");
        ResponseDto responseDto = executeUserApplication(reqDto, vAccountRouteInfo, vAccountSystemInfo, vAccountApplyLog);
        log.info("更新用户进件结果");
        updateApplyResult(responseDto, reqDto, vAccountApplyLog, vAccountRouteInfo, bizSysInfo);

        // 封装应答数据
        return buildRespContent(responseDto, vAccountApplyLog);
    }

    /**
     * 组件用户进件流水
     * @param reqDto
     * @return
     */
    private VAccountApplyLog buildUserApplyLog(UserApplyIssueReqDto reqDto) {
        // 组件数据
        VAccountApplyLog vAccountApplyLog = BeanUtils.copyProperties(reqDto, VAccountApplyLog.class);
        // 主键，雪花算法
        vAccountApplyLog.setApplyId(sequence.nextNo());
        vAccountApplyLog.setReqApplyId(reqDto.getReqApplyId());
        vAccountApplyLog.setReqApplyData(JSONObject.toJSONString(reqDto.getUserApplyDetailData()));
        vAccountApplyLog.setAccountRouteId(reqDto.getAccountRouteId());
        return vAccountApplyLog;
    }

    /**
     * 组装下游返回数据
     * @param responseDto
     * @return
     */
    private ResponseDto<UserApplyIssueRespDto> buildRespContent(ResponseDto responseDto, VAccountApplyLog vAccountApplyLog) {
        ResponseDto bizResp = new ResponseDto();
        bizResp.setCode(responseDto.getCode());
        bizResp.setMsg(responseDto.getMsg());
        bizResp.setSubCode(responseDto.getSubCode());
        bizResp.setSubMsg(responseDto.getSubMsg());
        if(StringUtils.equals(responseDto.getCode(), RespCode.SUCCESS.code())){
            UseApplyProvideRespDto useApplyProvideRespDto = ConvertUtils
                    .convertData(responseDto.getBizContent(), UseApplyProvideRespDto.class);
            // 封装返回下游
            UserApplyIssueRespDto respContentDto = new UserApplyIssueRespDto();
            respContentDto.setApplyId(vAccountApplyLog.getApplyId());
            respContentDto.setReqApplyId(vAccountApplyLog.getReqApplyId());
            respContentDto.setApplyStatus(useApplyProvideRespDto.getApplyStatus());
            bizResp.setBizContent(respContentDto);
        }
        return bizResp;
    }

    /**
     * 更新数据
     * @param responseDto
     * @param reqDto
     * @param vAccountApplyLog
     * @param vAccountRouteInfo
     */
    private void updateApplyResult(ResponseDto responseDto, UserApplyIssueReqDto reqDto,
                                   VAccountApplyLog vAccountApplyLog, VAccountRouteInfo vAccountRouteInfo, BizSysInfo bizSysInfo) {
        try {
            if(StringUtils.equals(responseDto.getCode(), RespCode.SUCCESS.code()) && null != responseDto.getBizContent()) {
                // 解析返回数据
                UseApplyProvideRespDto useApplyProvideRespDto = ConvertUtils
                        .convertData(responseDto.getBizContent(), UseApplyProvideRespDto.class);
                switch (UserApplyEnum.get(useApplyProvideRespDto.getApplyStatus())){
                    case APPLY_FAIL:
                        // 更新进件流水（状态、账户通道返回数据）
                        vAccountApplyLog.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
                        vAccountApplyLog.setErrMessage(useApplyProvideRespDto.getFailedReason());
                        vAccountApplyLogService.update(vAccountApplyLog);
                        updateUserApplication(vAccountApplyLog);
						break;

                    case APPLY_SUCCESS:
                        // 更新进件流水
                        vAccountApplyLog.setBackApplyId(useApplyProvideRespDto.getBackApplyId());
                        vAccountApplyLog.setBackData(JSONObject.toJSONString(useApplyProvideRespDto));
                        vAccountApplyLog.setStatus(UserApplyEnum.APPLY_SUCCESS.getCode());
                        // 组装绑定账户
                        VSettleAcctInfo vSettleAcctInfo = buildVSettleAcctInfo(useApplyProvideRespDto, reqDto, vAccountRouteInfo.getAccountSysId());
                        // 组装电子账簿
                        VBalanceAcctInfo vBalanceAcctInfo = buildVSubBalanceAcctInfo(useApplyProvideRespDto, reqDto, vAccountRouteInfo.getAccountSysId());
                        // 处理用户默认账户路由编号（B2B）
                        VAccountRouteUsrDefault routeUsrDefault = buildUserDefaultRoute(bizSysInfo.getType(), reqDto.getBizUsrId(), vAccountRouteInfo.getAccountRouteId());
                        // 创建电子账簿、绑定账户、更新进件流水（状态、账户通道返回数据）
                        userApplyHandler.initUserApply(vAccountApplyLog, vSettleAcctInfo, vBalanceAcctInfo, routeUsrDefault);
                        updateUserApplication(vAccountApplyLog);
						break;

                    case APPLY_EXECUTE:
                        // 更新进件流水（状态、账户通道返回数据）
                        vAccountApplyLog.setStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
                        vAccountApplyLog.setBackApplyId(useApplyProvideRespDto.getBackApplyId());
                        vAccountApplyLog.setErrMessage(useApplyProvideRespDto.getFailedReason());
                        vAccountApplyLogService.update(vAccountApplyLog);
						break;
					default:
						break;
                }
            }else {
                // 更新失败结果
                vAccountApplyLog.setStatus(UserApplyEnum.APPLY_FAIL.getCode());
                vAccountApplyLog.setErrCode(responseDto.getSubCode());
                vAccountApplyLog.setErrMessage(responseDto.getSubMsg());
                vAccountApplyLogService.update(vAccountApplyLog);
                updateUserApplication(vAccountApplyLog);
            }

        }catch (Exception e){
            log.error("更新进件结果失败：", e);
            throw new AccountException(AcctBusinessError.HANDLER_APPLY_RESULT_ERROR);
        }
    }

    /**
     * 用户进件申请表更新
     * @param vAccountApplyLog
     */
    private void updateUserApplication(VAccountApplyLog vAccountApplyLog) {
        VUserApplication vUserApplication = new VUserApplication();
        vUserApplication.setApplyId(vAccountApplyLog.getReqApplyId());
        vUserApplication.setResApplyId(vAccountApplyLog.getApplyId());
        vUserApplication.setApplyResult(vAccountApplyLog.getStatus());
        vUserApplication.setAcctValidation(vAccountApplyLog.getAcctValidation());
        vUserApplicationService.updateById(vUserApplication);

        VUsrInfo vUsrInfoOne = vUsrInfoService.getOne(
                Wrappers.lambdaQuery(VUsrInfo.class)
                        .eq(VUsrInfo::getBizUsrId, vAccountApplyLog.getBizUsrId())
                        .eq(VUsrInfo::getUsrType, vAccountApplyLog.getUserType()));
        vUsrInfoOne.setApplyFlag(vAccountApplyLog.getStatus());
        vUsrInfoService.updateById(vUsrInfoOne);
    }

	/**
     * 组装用户子电子账簿
     * @param useApplyProvideRespDto
     * @param reqDto
     * @return
     */
    private VBalanceAcctInfo buildVSubBalanceAcctInfo(UseApplyProvideRespDto useApplyProvideRespDto, UserApplyIssueReqDto reqDto, String accountSysId) {
        VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
        vBalanceAcctInfo.setSubBalanceAcctId(sequence.nextNo());
        // 外部账户系统编号
        vBalanceAcctInfo.setRefSysId(accountSysId);
        vBalanceAcctInfo.setBizUserId(reqDto.getBizUsrId());
        vBalanceAcctInfo.setRefBalanceAcctId(useApplyProvideRespDto.getRefBalanceAcctId());
        vBalanceAcctInfo.setRefBalanceAcctNo(useApplyProvideRespDto.getRefBalanceAcctNo());
        vBalanceAcctInfo.setRefSysUserId(useApplyProvideRespDto.getRefSysUserId());
        // 交易授权码
        vBalanceAcctInfo.setPassword(reqDto.getUserApplyDetailData().getPassword());
        return vBalanceAcctInfo;
    }

    /**
     * 组件用户默认账户路由
     * @param bizUsrId
     * @param accountRouteId
     * @return
     */
    private VAccountRouteUsrDefault buildUserDefaultRoute(String bizSysType, String bizUsrId, String accountRouteId){
        if(StringUtils.equals(bizSysType, BizTypeEnum.ONLINE.getCode())){
            // B2C场景，不需要设置
            return null;
        }
        VAccountRouteUsrDefault routeUsrDefault = vAccountRouteUsrDefaultService
                .getOne(Wrappers.<VAccountRouteUsrDefault>lambdaQuery()
                        .eq(VAccountRouteUsrDefault::getBizUsrId, bizUsrId));
        log.info("VAccountRouteUsrDefault：{}", JSONObject.toJSON(routeUsrDefault));
        if(null != routeUsrDefault){
            return null;
        }
        // 未配置默认账户路由，这时候创建下
        routeUsrDefault = new VAccountRouteUsrDefault();
        routeUsrDefault.setBizUsrId(bizUsrId);
        routeUsrDefault.setAccountRouteId(accountRouteId);
        return routeUsrDefault;
    }

    /**
     * 组装绑定账户信息
     * @param useApplyProvideRespDto
     * @param reqDto
     * @return
     */
    private VSettleAcctInfo buildVSettleAcctInfo(UseApplyProvideRespDto useApplyProvideRespDto, UserApplyIssueReqDto reqDto, String refSysId) {
        VSettleAcctInfo vSettleAcctInfo = new VSettleAcctInfo();
        vSettleAcctInfo.setBizUsrId(reqDto.getBizUsrId());

        // 外部账户系统
        vSettleAcctInfo.setRefSysId(refSysId);
        // 外部账户系统用户号
        vSettleAcctInfo.setRefSysUserId(useApplyProvideRespDto.getRefSysUserId());
        // 外部账户系统绑定账户ID
        vSettleAcctInfo.setRefSettleAcctId(useApplyProvideRespDto.getSettleAcctId());

        SettleAcctInfo settleAcctInfo = reqDto.getUserApplyDetailData().getSettleAcctInfo();
        // 银行账户类型
        vSettleAcctInfo.setBankAcctType(settleAcctInfo.getType());
        // 开户银行编码
        vSettleAcctInfo.setBankCode(settleAcctInfo.getBankCode());
        // 开户银行省市编码
        vSettleAcctInfo.setBankAddressCode(settleAcctInfo.getBankAddressCode());
        // 开户银行联行号
        vSettleAcctInfo.setBankBranchCode(settleAcctInfo.getBankBranchCode());
        // 银行账号
        vSettleAcctInfo.setBankAcctNo(settleAcctInfo.getBankAcctNo());
        // 户名
        vSettleAcctInfo.setBankAcctName(settleAcctInfo.getName());
        return vSettleAcctInfo;
    }

    /**
     * 用户进件申请
     * @param reqDto
     * @param vAccountRouteInfo
     * @param vAccountSystemInfo
     * @return
     */
    private ResponseDto executeUserApplication(UserApplyIssueReqDto reqDto, VAccountRouteInfo vAccountRouteInfo,
                                               VAccountSystemInfo vAccountSystemInfo, VAccountApplyLog vAccountApplyLog) {
        ResponseDto responseDto = null;
        if(StringUtils.equals(reqDto.getUserType(), BizUserTypeEnum.PERSON.getCode())){
            // 处理进件数据
            CusApplyProvideReqDto cusApplyProvideReqDto = buildPersonApplyData(reqDto, vAccountSystemInfo, vAccountApplyLog);
            log.info("个人用户进件数据：{}", JSONObject.toJSON(cusApplyProvideReqDto));
            // 发起进件请求
            try {
                responseDto = outAccountApiClient.sendPersonApplication(cusApplyProvideReqDto);
                log.info("个人用户进件结果：{}", JSONObject.toJSON(responseDto));
            }catch (Exception e){
                log.error("个人用户进件失败：", e);
                throw new AccountException(AcctBusinessError.UNKNOWN_APPLY_ERROR);
            }

        } else if(StringUtils.equals(reqDto.getUserType(), BizUserTypeEnum.MERCHANT.getCode())){
            // 处理进件数据
            MchApplyProvideReqDto mchApplyProvideReqDto = buildMerchantApplyData(reqDto, vAccountSystemInfo, vAccountApplyLog);
            log.info("二级商户进件数据：{}", JSONObject.toJSON(mchApplyProvideReqDto));
            try {
                responseDto = outAccountApiClient.sendMerchantApplication(mchApplyProvideReqDto);
                log.info("二级商户进件结果：{}", JSONObject.toJSON(responseDto));
            }catch (Exception e){
                log.error("二级商户进件失败：", e);
                throw new AccountException(AcctBusinessError.UNKNOWN_APPLY_ERROR);
            }
        }
        return responseDto;
    }


    /**
     * 个人用户进件数据处理
     * @param reqDto
     * @param vAccountSystemInfo
     * @return
     */
    private CusApplyProvideReqDto buildPersonApplyData(UserApplyIssueReqDto reqDto, VAccountSystemInfo vAccountSystemInfo, VAccountApplyLog vAccountApplyLog) {
        CusApplyProvideReqDto cusApplyProvideReqDto = new CusApplyProvideReqDto();
        try {
            // 进件数据详情
            UserApplyDetailData userApplyDetailData = reqDto.getUserApplyDetailData();
            // 身份证
            IdCardInfo idCardInfo = userApplyDetailData.getIdCardInfo();
            if(StringUtils.isEmpty(idCardInfo.getCopy())){
                throw new AccountException(AcctBusinessError.IDCARD_COPY_EMPTY);
            }
            // 上传证件人像面照片
            idCardInfo.setCopy(uploadImg(idCardInfo.getCopy(), vAccountSystemInfo));
            if(StringUtils.isEmpty(idCardInfo.getNational())){
                throw new AccountException(AcctBusinessError.IDCARD_NATIONAL_EMPTY);
            }
            // 上传证件人像面照片
            idCardInfo.setNational(uploadImg(idCardInfo.getNational(), vAccountSystemInfo));
            // 外部请求DTO
            BeanUtils.copyProperties(reqDto, CusApplyProvideReqDto.class);
            cusApplyProvideReqDto.setApplyId(vAccountApplyLog.getApplyId());
            cusApplyProvideReqDto.setIdCardInfo(idCardInfo);
            cusApplyProvideReqDto.setMobileNumber(userApplyDetailData.getMobileNumber());
            cusApplyProvideReqDto.setPassword(userApplyDetailData.getPassword());
            cusApplyProvideReqDto.setSmsCode(userApplyDetailData.getSmsCode());
//        cusApplyProvideReqDto.setMetadata((Map)JSONObject.parse(userApplyDetailData.getMetadata()));
            cusApplyProvideReqDto.setVAccountSystemInfo(vAccountSystemInfo);
            cusApplyProvideReqDto.setSettleAcctInfo(userApplyDetailData.getSettleAcctInfo());
        } catch (AccountException e) {
            log.error("个人用户进件数据处理失败", e);
            throw e;
        } catch (Exception e) {
            log.error("调用个人用户进件接口，执行失败", e);
            throw new AccountException(AcctBusinessError.PACK_APPLY_PARAMS_ERROR);
        }
        return cusApplyProvideReqDto;
    }

    /**
     * 二级商户进件数据处理
     * @param reqDto
     * @param vAccountSystemInfo
     * @return
     */
    private MchApplyProvideReqDto buildMerchantApplyData(UserApplyIssueReqDto reqDto, VAccountSystemInfo vAccountSystemInfo, VAccountApplyLog vAccountApplyLog) {
        MchApplyProvideReqDto provideReqDto = new MchApplyProvideReqDto();
        try {
            // 进件数据详情
            UserApplyDetailData userApplyDetailData = reqDto.getUserApplyDetailData();
            // 上传营业执照扫描件
            if(StringUtils.isEmpty(userApplyDetailData.getBusinessLicenseInfo().getCopy())){
                throw new AccountException(AcctBusinessError.BUSINESS_LICENSE_EMPTY);
            }
            // 赋值云直通返回的图片mediaId
            userApplyDetailData.getBusinessLicenseInfo().setCopy(uploadImg(userApplyDetailData.getBusinessLicenseInfo().getCopy(), vAccountSystemInfo));
            // 上传组织机构代码证照片
            if(null!=userApplyDetailData.getOrganizationCertInfo() && StringUtils.isNotEmpty(userApplyDetailData.getOrganizationCertInfo().getCopy())){
                String mediaId = uploadImg(userApplyDetailData.getOrganizationCertInfo().getCopy(), vAccountSystemInfo);
                // 赋值云直通返回的图片mediaId
                userApplyDetailData.getOrganizationCertInfo().setCopy(mediaId);
            }
            // 上传税务登记证照片
            if(null!=userApplyDetailData.getTaxRegistrationCertInfo() && StringUtils.isNotEmpty(userApplyDetailData.getTaxRegistrationCertInfo().getCopy())){
                String mediaId = uploadImg(userApplyDetailData.getTaxRegistrationCertInfo().getCopy(), vAccountSystemInfo);
                // 赋值云直通返回的图片mediaId
                userApplyDetailData.getTaxRegistrationCertInfo().setCopy(mediaId);
            }
            // 上传法人证件照图片
            if(null != userApplyDetailData.getLegalPersonIdCardInfo()){
                // 人像面
                if(StringUtils.isEmpty(userApplyDetailData.getLegalPersonIdCardInfo().getCopy())){
                    throw new AccountException(AcctBusinessError.LEGALPERSON_IDCARD_COPY_EMPTY);
                }
                String mediaId1 = uploadImg(userApplyDetailData.getLegalPersonIdCardInfo().getCopy(), vAccountSystemInfo);
                // 赋值云直通返回的图片mediaId
                userApplyDetailData.getLegalPersonIdCardInfo().setCopy(mediaId1);
                // 国徽面
                if(StringUtils.isEmpty(userApplyDetailData.getLegalPersonIdCardInfo().getNational())){
                    throw new AccountException(AcctBusinessError.LEGALPERSON_IDCARD_NATIONAL_EMPTY);
                }
                String mediaId2 = uploadImg(userApplyDetailData.getLegalPersonIdCardInfo().getNational(), vAccountSystemInfo);
                // 赋值云直通返回的图片mediaId
                userApplyDetailData.getLegalPersonIdCardInfo().setNational(mediaId2);
            }
            // 上传联系人身份证人像面照片
            if(null != userApplyDetailData.getContactIdCardInfo()){
                // 人像面
                if(StringUtils.isNotEmpty(userApplyDetailData.getContactIdCardInfo().getCopy())){
                    String mediaId = uploadImg(userApplyDetailData.getContactIdCardInfo().getCopy(), vAccountSystemInfo);
                    userApplyDetailData.getContactIdCardInfo().setCopy(mediaId);
                }
                // 国徽面
                if(StringUtils.isNotEmpty(userApplyDetailData.getContactIdCardInfo().getNational())){
                    String mediaId = uploadImg(userApplyDetailData.getContactIdCardInfo().getNational(), vAccountSystemInfo);
                    // 赋值云直通返回的图片mediaId
                    userApplyDetailData.getContactIdCardInfo().setNational(mediaId);
                }
            }
            // 上传补充说明图片
//        String additionImgs = userApplyDetailData.getAdditionImgs();
//        if(StringUtils.isNotEmpty(additionImgs)){
//
//        }
            // 自定义图片
//        provideReqDto.setAdditionImgs();
            // 外部请求DTO
            BeanUtils.copyProperties(reqDto, MchApplyProvideReqDto.class);
            provideReqDto.setApplyId(vAccountApplyLog.getApplyId());
            provideReqDto.setOrganizationType(userApplyDetailData.getOrganizationType());
            provideReqDto.setShortName(userApplyDetailData.getShortName());
            provideReqDto.setBusinessLicense(userApplyDetailData.getBusinessLicenseInfo());
            provideReqDto.setOrganizationCert(userApplyDetailData.getOrganizationCertInfo());
            provideReqDto.setTaxRegistrationCert(userApplyDetailData.getTaxRegistrationCertInfo());
            provideReqDto.setSettleAcct(userApplyDetailData.getSettleAcctInfo());
            provideReqDto.setLegalPersonIdCard(userApplyDetailData.getLegalPersonIdCardInfo());
            provideReqDto.setContactIdCard(userApplyDetailData.getContactIdCardInfo());
            provideReqDto.setLegalPersonMobileNumber(userApplyDetailData.getLegalPersonMobileMumber());
            provideReqDto.setContactMobileNumber(userApplyDetailData.getContactMobileNumber());
            provideReqDto.setContactEmail(userApplyDetailData.getContactEmail());
            provideReqDto.setBusinessInfo(userApplyDetailData.getBusinessInfo());
            provideReqDto.setHoldingCompany(userApplyDetailData.getHoldingCompanyInfo());
            provideReqDto.setPassword(userApplyDetailData.getPassword());
        } catch (AccountException e) {
            log.error("二级商户进件数据处理失败", e);
            throw e;
        } catch (Exception e) {
            log.error("调用二级商户进件接口，执行失败", e);
            throw new AccountException(AcctBusinessError.PACK_APPLY_PARAMS_ERROR);
        }
        return provideReqDto;
    }


    /**
     * 上传图片文件至外部账户系统，获取返回的media_id
     * @param fileId
     * @param vAccountSystemInfo
     * @return
     */
    private String uploadImg(String fileId, VAccountSystemInfo vAccountSystemInfo){

        // 根据文件ID，读取
        InputStream inputStream = readImgs(fileId);
        try {
            UploadImgProvideReqDto imgUploadProvideReqDto = new UploadImgProvideReqDto();
            imgUploadProvideReqDto.setFileData(IOUtils.toByteArray(inputStream));
            imgUploadProvideReqDto.setFileName(fileId);
            // 调用图片上传接口
            ResponseDto responseDto = outAccountApiClient.uploadFile(imgUploadProvideReqDto);
            log.info("文件上传响应：{}", JSONObject.toJSON(responseDto));
            if(StringUtils.equals(responseDto.getCode(), RespCode.SUCCESS.code())){
                UploadImgProvideRespDto imgUploadProvideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), UploadImgProvideRespDto.class);
                return imgUploadProvideRespDto.getMediaId();
            }
        } catch (Exception e){
            log.error("图片文件{}，上传处理失败", fileId, e);
            throw new AccountException(AcctBusinessError.UPLOAD_IMG_FAIL);
        }
        return null;
    }

    /**
     * 根据文件ID，读取文件
     * @param fileId
     * @return
     */
    private InputStream readImgs(String fileId){
        // 获取文件服务器文件
        InputStream inputStream = null;
        try {
            inputStream = ossService.loadStream(fileId);
            if(null == inputStream){
                throw new RuntimeException("获取图片文件异常");
            }
        } catch (Exception e){
            log.error("文件服务器，获取图片文件【{}】，失败", fileId, e);
            throw new AccountException(AcctBusinessError.FILESYS_GET_IMG_FAIL);
        }
        return inputStream;
    }

    /**
     * 校验进件流水
     * @param reqDto
     * @param context
     * @return
     */
    private void userApplyValidate(UserApplyIssueReqDto reqDto, Map<String, Object> context) {
        VAccountApplyLog vAccountApplyLog = vAccountApplyLogService.getOne(
                Wrappers.<VAccountApplyLog>lambdaQuery()
                        .eq(VAccountApplyLog::getBizSysId, reqDto.getBizSysId())
                        .eq(VAccountApplyLog::getReqApplyId, reqDto.getReqApplyId()));
        if(null == vAccountApplyLog){
            return;
        }
        // 进件成功，不再发起
        if(StringUtils.equals(vAccountApplyLog.getStatus(), UserApplyEnum.APPLY_SUCCESS.getCode())){
            throw new AccountException(AcctBusinessError.APPLY_SUCCESS);
        }
        context.put("vAccountApplyLog", vAccountApplyLog);
    }
}
