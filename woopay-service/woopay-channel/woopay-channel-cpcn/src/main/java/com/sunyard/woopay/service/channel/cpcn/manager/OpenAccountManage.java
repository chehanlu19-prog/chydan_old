package com.sunyard.woopay.service.channel.cpcn.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import com.sunyard.woopay.service.channel.cpcn.tools.CpcnResultTool;
import com.sunyard.woopay.service.channel.dto.request.*;
import com.sunyard.woopay.service.channel.dto.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import payment.api.tx.foundationaccount.*;
import payment.api.tx.payroll.Tx4600Request;
import payment.api.tx.payroll.Tx4600Response;

import java.util.ArrayList;

/**
 * @ClassName OpenAccountManage
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.manager
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/22 19:58
 * @Version: V1.0
 */
@Service
@Slf4j
public class OpenAccountManage {

    @Autowired
    private TxnSendService txnSendService;

    @Autowired
    private WoopayConfig woopayConfig;

    /**
     * @Method: photoCopyCollect
     * @Description: 影印件采集
     * @author: guangw.dang
     * @Date: 2021/11/23 10:03
     * @param: [copyCollectDto]
     */
    public R photoCopyCollect(PhotoCopyCollectDto copyCollectDto) throws Exception {
        // 2.创建交易请求对象
        Tx4600Request tx4600Request = new Tx4600Request();
        BeanUtils.copyProperties(copyCollectDto, tx4600Request);
        ArrayList<ImageInfo> imageInfoList1 = copyCollectDto.getImageInfoList();
        ArrayList<payment.api.vo.ImageInfo> imageInfoList = new ArrayList<>();
        for (int i = 0; i < imageInfoList1.size(); i++) {
            payment.api.vo.ImageInfo imageInfo = new payment.api.vo.ImageInfo();
            ImageInfo imageInfo1 = imageInfoList1.get(i);
            BeanUtils.copyProperties(imageInfo1, imageInfo);
            imageInfoList.add(imageInfo);
            log.info("imageInfo信息:{}", JSONUtil.toJsonStr(imageInfoList));
        }
        tx4600Request.setImageInfoList(imageInfoList);
		tx4600Request.setInstitutionID(woopayConfig.getInstitutionID());
        InteractionDto result = txnSendService.execute(woopayConfig.getInterface4File(), tx4600Request);
        Tx4600Response tx4600ResDto = new Tx4600Response(result.getMessage(), result.getSignature());
        log.info("解析应答数据:Code={}, plaintext={}",tx4600ResDto.getCode(),tx4600ResDto.getResponsePlainText());
        if (CpcnResultTool.isSuccess(tx4600ResDto)) {
            PhotoCopyCollectResDto copyCollectResDto = new PhotoCopyCollectResDto();
            BeanUtils.copyProperties(tx4600ResDto, copyCollectResDto);
            return R.ok(copyCollectResDto);
        } else {
            return R.failed(tx4600ResDto.getMessage());
        }
    }

    /**
     * @Method: cardBind
     * @Description: 绑卡
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [cardBindDto]
     */
    public R cardBind(CardBindDto cardBindDto) throws Exception {

        // 2.创建交易请求对象
        Tx4611Request tx4611Request = new Tx4611Request();
        BeanUtils.copyProperties(cardBindDto, tx4611Request);
		tx4611Request.setInstitutionID(woopayConfig.getInstitutionID());
        InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4611Request);
        Tx4611Response tx4611ResDto = new Tx4611Response(result.getMessage(), result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4611ResDto));
        if (CpcnResultTool.isSuccess(tx4611ResDto)) {
            CardBindResDto cardBindResDto = new CardBindResDto();
            BeanUtils.copyProperties(tx4611ResDto, cardBindResDto);
            return R.ok(cardBindResDto);
        } else {
            return R.failed(tx4611ResDto.getMessage());
        }
    }

    /**
     * @Method: cardBindConfirm
     * @Description: 绑卡确认
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [cardBindConfirmDto]
     */
    public R cardBindConfirm(CardBindConfirmDto cardBindConfirmDto) throws Exception {

        // 2.创建交易请求对象
        Tx4613Request tx4613Request = new Tx4613Request();
        BeanUtils.copyProperties(cardBindConfirmDto, tx4613Request);
		tx4613Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4613Request);
        Tx4613Response tx4613ResDto = new Tx4613Response(result.getMessage(), result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4613ResDto));
        if (CpcnResultTool.isSuccess(tx4613ResDto)) {
            CardBindConfirmResDto cardBindConfirmResDto = new CardBindConfirmResDto();
            BeanUtils.copyProperties(tx4613ResDto, cardBindConfirmResDto);
            return R.ok(cardBindConfirmResDto);
        } else {
            return R.failed(tx4613ResDto.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: openAccount
     * @Description: 开户
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [request]
     */
    public R openAccount(OpenAccountDto openAccountDto) throws Exception {

        // 2.创建交易请求对象
        Tx4601Request tx4601Request = new Tx4601Request();
        BeanUtils.copyProperties(openAccountDto, tx4601Request);
        ArrayList<ShareholderPart> list = openAccountDto.getShareholderPartsList();
        ArrayList<payment.api.vo.ShareholderPart> shareholderPartsList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            payment.api.vo.ShareholderPart shareholderPart = new payment.api.vo.ShareholderPart();
            ShareholderPart shareholderPart1 = list.get(i);
            BeanUtils.copyProperties(shareholderPart1, shareholderPart);
            shareholderPartsList.add(shareholderPart);
        }
        tx4601Request.setShareholderPartsList(shareholderPartsList);
		tx4601Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4601Request);
        Tx4601Response tx4601ResDto = new Tx4601Response(result.getMessage(),result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4601ResDto));
        if (CpcnResultTool.isSuccess(tx4601ResDto)) {
            OpenAccountResDto openAccountResDto = new OpenAccountResDto();
            BeanUtils.copyProperties(tx4601ResDto, openAccountResDto);
            return R.ok(openAccountResDto);
        } else {
            return R.failed(tx4601ResDto.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: accountOrCardQuery
     * @Description: 开户/绑卡查询
     * @author: guangw.dang
     * @Date: 2021/11/23 10:17
     * @param: [request]
     */
    public R accountOrCardQuery(AccountOrCardQueryDto accountOrCardQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4616Request tx4616Request = new Tx4616Request();
        BeanUtils.copyProperties(accountOrCardQueryDto, tx4616Request);
		tx4616Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4616Request);
        Tx4616Response tx4616ResDto = new Tx4616Response(result.getMessage(),result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4616ResDto));
        if (CpcnResultTool.isSuccess(tx4616ResDto)) {
            AccountOrCardQueryResDto accountOrCardQueryResDto = new AccountOrCardQueryResDto();
            BeanUtils.copyProperties(tx4616ResDto, accountOrCardQueryResDto);
            return R.ok(accountOrCardQueryResDto);
        } else {
            return R.failed(tx4616ResDto.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: recharge
     * @Description: 充值
     * @author: guangw.dang
     * @Date: 2021/11/23 10:38
     * @param: [request]
     */
    public R recharge(RechargeDto rechargeDto) throws Exception {

        // 2.创建交易请求对象
        Tx4641Request tx4641Request = new Tx4641Request();
        BeanUtils.copyProperties(rechargeDto, tx4641Request);
		tx4641Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4641Request);
        Tx4641Response tx4641ResDto = new Tx4641Response(result.getMessage(),result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4641ResDto));
        if (CpcnResultTool.isSuccess(tx4641ResDto)) {
            RechargeResDto rechargeResDto = new RechargeResDto();
            BeanUtils.copyProperties(tx4641ResDto, rechargeResDto);
            return R.ok(rechargeResDto);
        } else {
            return R.failed(tx4641ResDto.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: withDrawal
     * @Description: 提现
     * @author: guangw.dang
     * @Date: 2021/11/23 10:45
     * @param: [request]
     */
    public R withDrawal(WithDrawalDto withDrawalDto) throws Exception {

        // 2.创建交易请求对象
        Tx4643Request tx4643Request = new Tx4643Request();
        BeanUtils.copyProperties(withDrawalDto, tx4643Request);
		tx4643Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4643Request);
        Tx4643Response tx4643ResDto = new Tx4643Response(result.getMessage(),result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4643ResDto));
        if (CpcnResultTool.isSuccess(tx4643ResDto)) {
            WithDrawalResDto withDrawalResDto = new WithDrawalResDto();
            BeanUtils.copyProperties(tx4643ResDto, withDrawalResDto);
            return R.ok(withDrawalResDto);
        } else {
            return R.failed(tx4643ResDto.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: rechargeOrWithDrawalQuery
     * @Description: 充值/提现查询
     * @author: guangw.dang
     * @Date: 2021/11/23 11:14
     * @param: [request]
     */
    public R rechargeOrWithDrawalQuery(RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4656Request tx4656Request = new Tx4656Request();
        BeanUtils.copyProperties(rechargeOrWithDrawalQueryDto, tx4656Request);
		tx4656Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4656Request);
        Tx4656Response tx4656ResDto = new Tx4656Response(result.getMessage(),result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4656ResDto));
		if (CpcnResultTool.isSuccess(tx4656ResDto)) {
            RechargeOrWithDrawalQueryResDto rechargeOrWithDrawalQueryResDto = new RechargeOrWithDrawalQueryResDto();
            BeanUtils.copyProperties(tx4656ResDto, rechargeOrWithDrawalQueryResDto);
            return R.ok(rechargeOrWithDrawalQueryResDto);
        } else {
            return R.failed(tx4656ResDto.getMessage());
        }
    }

    /**
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4656Request>
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻
     * @author: guangw.dang
     * @Date: 2021/11/23 11:23
     * @param: [request]
     */
    public R balanceFreezeOrUnfreeze(BalanceFreezeOrUnfreezeDto balanceFreezeOrUnfreezeDto) throws Exception {

        // 2.创建交易请求对象
        Tx4663Request tx4663Request = new Tx4663Request();
        BeanUtils.copyProperties(balanceFreezeOrUnfreezeDto, tx4663Request);
		tx4663Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4663Request);
        Tx4663Response tx4663ResDto = new Tx4663Response(result.getMessage(),result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4663ResDto));
		if (CpcnResultTool.isSuccess(tx4663ResDto)) {
            BalanceFreezeOrUnfreezeResDto balanceFreezeResDto = new BalanceFreezeOrUnfreezeResDto();
            BeanUtils.copyProperties(tx4663ResDto, balanceFreezeResDto);
            return R.ok(balanceFreezeResDto);
        } else {
            return R.failed(tx4663ResDto.getMessage());
        }
    }

    /**
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4656Request>
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻查询
     * @author: guangw.dang
     * @Date: 2021/11/23 11:23
     * @param: [request]
     */
    public R balanceFreezeOrUnfreezeQuery(BalanceFreezeOrUnfreezeQueryDto balanceFreezeOrUnfreezeQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4664Request tx4664Request = new Tx4664Request();
        BeanUtils.copyProperties(balanceFreezeOrUnfreezeQueryDto, tx4664Request);
		tx4664Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4664Request);
        Tx4664Response tx4664ResDto = new Tx4664Response(result.getMessage(),result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4664ResDto));
		if (CpcnResultTool.isSuccess(tx4664ResDto)) {
            BalanceFreezeOrUnfreezeQueryResDto balanceFreezeQueryResDto = new BalanceFreezeOrUnfreezeQueryResDto();
            BeanUtils.copyProperties(tx4664ResDto, balanceFreezeQueryResDto);
            return R.ok(balanceFreezeQueryResDto);
        } else {
            return R.failed(tx4664ResDto.getMessage());
        }
    }
}
