//package com.sunyard.woopay.service.account.manager;
//
//import cn.hutool.json.JSONUtil;
//import com.baomidou.mybatisplus.core.toolkit.Wrappers;
//import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
//import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
//import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
//import com.sunyard.woopay.common.core.util.BeanUtils;
//import com.sunyard.woopay.common.core.util.ConvertUtils;
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.core.util.StringUtils;
//import com.sunyard.woopay.common.core.util.enums.RespCode;
//import com.sunyard.woopay.common.sequence.sequence.Sequence;
//import com.sunyard.woopay.data.entity.AcctInfoMain;
//import com.sunyard.woopay.data.entity.AcctLogApply;
//import com.sunyard.woopay.service.account.dto.req.UserIncomeApplyReqDto;
//import com.sunyard.woopay.service.account.dto.resp.UserIncomeApplyRespDto;
//import com.sunyard.woopay.service.account.service.AcctInfoMainService;
//import com.sunyard.woopay.service.account.service.AcctLogApplyService;
//import com.sunyard.woopay.service.channel.dto.request.AttachInfo;
//import com.sunyard.woopay.service.channel.dto.request.MerchantIntoPieceDto;
//import com.sunyard.woopay.service.channel.dto.response.MerchantIntoPieceResDto;
//import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import java.util.ArrayList;
//
///**
// * @author daoq.c
// * @description 进件申请
// * @createTime 2021/11/24 10:10
// */
//@Slf4j
//@Service
//public class OpenIncomeManager {
//
//    @Autowired
//    @Qualifier("snowflakeSequence")
//    private Sequence sequence;
//
//    @Autowired
//    private CpcnServiceFeign cpcnServiceFeign;
//
//    @Autowired
//    private AcctInfoMainService acctInfoMainService;
//
//    @Autowired
//    private AcctLogApplyService acctLogApplyService;
//
//    /**
//     * 进件申请
//     * @param userIncomeApplyReqDto
//     * @return
//     */
//    public R incomeApplyHandler(UserIncomeApplyReqDto userIncomeApplyReqDto){
//        try {
//            log.info("收到进件申请请求:{}", JSONUtil.toJsonStr(userIncomeApplyReqDto));
//            // 请求参数校验
//            userIncomeApplyReqDto.validateParam();
//            // 查询电子账户
//            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
//                    Wrappers.<AcctInfoMain>query().lambda()
//                            .eq(AcctInfoMain::getBlngSrcTp, userIncomeApplyReqDto.getBlngSrcTp())
//                            .eq(AcctInfoMain::getBlngSrcId, userIncomeApplyReqDto.getBlngSrcId())
//                            .eq(AcctInfoMain::getGalleryId, userIncomeApplyReqDto.getGalleryId()));
//            log.info("查询电子账户记录：{}", JSONUtil.toJsonStr(acctInfoMain));
//            if(null == acctInfoMain){
//                return R.failed("未查询到电子账户记录！");
//            }
//            // 查询进件进度
//            AcctLogApply acctLogApply = acctLogApplyService.getOne(
//                    Wrappers.<AcctLogApply>query().lambda()
//                            .eq(AcctLogApply::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode())
//                            .eq(AcctLogApply::getApplyType, AcctOpenProcessEnum.INTO_PIECE_APPLY.getCode())
//                            .eq(AcctLogApply::getBlngSrcTp, userIncomeApplyReqDto.getBlngSrcTp())
//                            .eq(AcctLogApply::getBlngSrcId, userIncomeApplyReqDto.getBlngSrcId())
//                            .eq(AcctLogApply::getGalleryId, userIncomeApplyReqDto.getGalleryId()));
//            log.info("电子账户开户进度：{}", JSONUtil.toJsonStr(acctLogApply));
//            if(null != acctLogApply){
//                if(StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())){
//                    return R.failed("电子账户已经完成签约申请操作！");
//                }
//                // 再次提交，先伪删除上次申请记录，再新增本次申请记录
//                AcctLogApply newAcctLogApply = new AcctLogApply();
//                BeanUtils.copyProperties(userIncomeApplyReqDto, newAcctLogApply);
//                newAcctLogApply.setApplyData(JSONUtil.toJsonStr(userIncomeApplyReqDto));
//                newAcctLogApply.setApplyType(AcctOpenProcessEnum.INTO_PIECE_APPLY.getCode());
//                newAcctLogApply.setGalleryReqId(sequence.nextNo());
//                acctLogApplyService.againInsert(acctLogApply, newAcctLogApply);
//                acctLogApply = newAcctLogApply;
//            } else {
//                // 初次提交，新增申请记录
//                acctLogApply = new AcctLogApply();
//                BeanUtils.copyProperties(userIncomeApplyReqDto, acctLogApply);
//                acctLogApply.setGalleryReqId(sequence.nextNo());
//                acctLogApply.setApplyData(JSONUtil.toJsonStr(userIncomeApplyReqDto));
//                acctLogApply.setApplyType(AcctOpenProcessEnum.INTO_PIECE_APPLY.getCode());
//                acctLogApplyService.insert(acctLogApply);
//            }
//            // 组装通道请求参数
//            R result = executeIntoPiece(userIncomeApplyReqDto, acctLogApply, acctInfoMain);
//
//            // 处理业务结果，组装返回应答
//            return buildResponse(result, acctInfoMain, acctLogApply);
//
//        } catch (Exception e) {
//            log.error("商户进件申请，处理异常失败！！！", e);
//            return R.failed(RespCode.FAIL.value(), e.getMessage());
//        }
//    }
//
//    /**
//     * 处理业务结果，组装返回应答
//     * @param result
//     * @param acctInfoMain
//     * @param acctLogApply
//     * @return
//     */
//    private R buildResponse(R result, AcctInfoMain acctInfoMain, AcctLogApply acctLogApply) {
//        UserIncomeApplyRespDto userIncomeApplyRespDto = new UserIncomeApplyRespDto();
//        if(result.isFail()){
//            acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
//            userIncomeApplyRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
//            userIncomeApplyRespDto.setResultMsg(result.getMsg());
//        } else {
//            // 解析通道前置回执明细数据
//            MerchantIntoPieceResDto intoPieceResDto = ConvertUtils.convertData(result.getData(), MerchantIntoPieceResDto.class);
//            // 进件状态：20 - 受理成功 50 - 失败
//            if(StringUtils.equals(intoPieceResDto.getStatus(), "20")){
//                acctLogApply.setApplyStatus(AcctApplyStatusEnum.ACCEPT.getCode());
//                userIncomeApplyRespDto.setResult(AcctApplyStatusEnum.ACCEPT.getCode());
//            } else {
//                acctLogApply.setApplyStatus(AcctApplyStatusEnum.FAILED.getCode());
//                userIncomeApplyRespDto.setResult(AcctApplyStatusEnum.FAILED.getCode());
//                userIncomeApplyRespDto.setResultMsg(intoPieceResDto.getResponseMessage());
//            }
//        }
//        acctLogApply.setGalleryBackData(JSONUtil.toJsonStr(result));
//        acctLogApplyService.update(acctLogApply);
//        return R.ok(userIncomeApplyRespDto);
//    }
//
//    /**
//     * 商户进件
//     * @param userIncomeApplyReqDto
//     * @param acctLogApply
//     * @param acctInfoMain
//     * @return
//     */
//    private R executeIntoPiece(UserIncomeApplyReqDto userIncomeApplyReqDto, AcctLogApply acctLogApply, AcctInfoMain acctInfoMain) {
//        try {
//            // 请求参数
//            MerchantIntoPieceDto intoPieceDto = new MerchantIntoPieceDto();
//            intoPieceDto.setUserID(acctInfoMain.getOutUserId());
//            intoPieceDto.setApplyNo(acctLogApply.getGalleryReqId());
//            intoPieceDto.setBindingTxSN(acctLogApply.getGalleryReqId());
//            intoPieceDto.setCategory(userIncomeApplyReqDto.getCategory());
//            intoPieceDto.setPayWay(userIncomeApplyReqDto.getPayWay());
//            intoPieceDto.setServicePhone(userIncomeApplyReqDto.getServicePhone());
//
//            // 开通支付方式集合
//            ArrayList<AttachInfo> attachInfoList = new ArrayList<>();
//            for(UserIncomeApplyReqDto.AttachPayInfo attachPayInfo : userIncomeApplyReqDto.getAttachPayInfoList()){
//                AttachInfo attachInfo = new AttachInfo();
//                BeanUtils.copyProperties(attachPayInfo, attachInfo);
//                attachInfoList.add(attachInfo);
//            }
//            intoPieceDto.setAttachInfoList(attachInfoList);
//            log.info("发送商户进件请求至通道前置，参数：{}", JSONUtil.toJsonStr(intoPieceDto));
//
//            // 调用接口
//            R result = cpcnServiceFeign.merchantIntoPiece(intoPieceDto);
//            log.info("发送商户进件请求至通道前置，回执：{}", JSONUtil.toJsonStr(result));
//            return result;
//
//        } catch (Exception e) {
//            log.error("发送商户进件请求至通道前置，发送请求失败！！！", e);
//            return R.failed(RespCode.FAIL.value(), e.getMessage());
//        }
//    }
//
//
//}
