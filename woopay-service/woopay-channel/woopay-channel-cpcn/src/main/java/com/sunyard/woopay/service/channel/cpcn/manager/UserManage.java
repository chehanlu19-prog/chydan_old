package com.sunyard.woopay.service.channel.cpcn.manager;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import com.sunyard.woopay.service.channel.cpcn.tools.CpcnResultTool;
import com.sunyard.woopay.service.channel.dto.request.*;
import com.sunyard.woopay.service.channel.dto.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import payment.api.tx.enrollment.Tx7703Request;
import payment.api.tx.enrollment.Tx7703Response;
import payment.api.tx.enrollment.Tx7704Request;
import payment.api.tx.enrollment.Tx7704Response;
import payment.api.tx.foundationaccount.*;
import payment.api.tx.gatheringaccredit.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName UserManage
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.manager
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/23 16:43
 * @Version: V1.0
 */
@Service
@Slf4j
public class UserManage {

    @Autowired
    private TxnSendService txnSendService;

    @Autowired
    private WoopayConfig woopayConfig;

	/**
	 * @Method: signApply
	 * @Description: 用户签约申请
	 * @author: guangw.dang
	 * @Date: 2021/11/23 16:57
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
	 */
    public R<SignApplyResDto> signApply(SignApplyDto signApplyDto) throws Exception {

        // 创建交易请求对象
        Tx7703Request tx7703Request = new Tx7703Request();
        BeanUtils.copyProperties(signApplyDto, tx7703Request);
		tx7703Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx7703Request);
        Tx7703Response tx7703ResDto = new Tx7703Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx7703ResDto.getCode(),tx7703ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx7703ResDto)) {
            SignApplyResDto signApplyResDto = new SignApplyResDto();
            BeanUtils.copyProperties(tx7703ResDto,signApplyResDto);
            return R.ok(signApplyResDto);
        } else {
            return R.failed(tx7703ResDto.getMessage());
        }
    }

	/**
	 * @Method: signStatusQuery
	 * @Description: 用户签约状态查询
	 * @author: guangw.dang
	 * @Date: 2021/11/23 16:57
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
	 */
    public R<SignStatusQueryResSto> signStatusQuery(SignStatusQuerySto signStatusQuerySto) throws Exception {

        // 创建交易请求对象
        Tx7704Request tx7704Request = new Tx7704Request();
        BeanUtils.copyProperties(signStatusQuerySto,tx7704Request);
		tx7704Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx7704Request);
        Tx7704Response tx7704ResDto = new Tx7704Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx7704ResDto.getCode(),tx7704ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx7704ResDto)) {
            SignStatusQueryResSto signStatusQueryResSto = new SignStatusQueryResSto();
            BeanUtils.copyProperties(tx7704ResDto,signStatusQueryResSto);
            return R.ok(signStatusQueryResSto);
        } else {
            return R.failed(tx7704ResDto.getMessage());
        }
    }

	/**
	 * @Method: merchantIntoPiece
	 * @Description: 商户进件
	 * @author: guangw.dang
	 * @Date: 2021/11/23 16:57
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
	 */
    public R<MerchantIntoPieceResDto> merchantIntoPiece(MerchantIntoPieceDto merchantIntoPieceDto) throws Exception {

        // 2.创建交易请求对象
        Tx2734Request tx2734Request = new Tx2734Request();
        BeanUtils.copyProperties(merchantIntoPieceDto, tx2734Request);
		if(merchantIntoPieceDto.getAttachInfoList() != null && merchantIntoPieceDto.getAttachInfoList().size()>0) {
			ArrayList<AttachInfo> list = merchantIntoPieceDto.getAttachInfoList();
			ArrayList<payment.api.vo.AttachInfo> attachInfoList = new ArrayList<>();
			for (int i = 0; i < list.size(); i++) {
				payment.api.vo.AttachInfo attachInfo = new payment.api.vo.AttachInfo();
				AttachInfo attachInfo1 = list.get(i);
				BeanUtils.copyProperties(attachInfo1, attachInfo);
				attachInfoList.add(attachInfo);
			}
			tx2734Request.setAttachInfoList(attachInfoList);
		}
		tx2734Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx2734Request);
        Tx2734Response tx2734ResDto = new Tx2734Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx2734ResDto.getCode(),tx2734ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx2734ResDto)) {
            MerchantIntoPieceResDto merchantIntoPieceResDto = new MerchantIntoPieceResDto();
            BeanUtils.copyProperties(tx2734ResDto,merchantIntoPieceResDto);
            return R.ok(merchantIntoPieceResDto);
        } else {
            return R.failed(tx2734ResDto.getMessage());
        }
    }

	/**
	 * @Method: merchantIntoPieceQuery
	 * @Description: 商户进件状态查询
	 * @author: guangw.dang
	 * @Date: 2021/11/23 16:57
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
	 */
    public R<MerchantIntoPieceQueryResDto> merchantIntoPieceQuery(MerchantIntoPieceQueryDto merchantIntoPieceQueryDto) throws Exception {
        // 2.创建交易请求对象
        Tx2735Request tx2735Request = new Tx2735Request();
        BeanUtils.copyProperties(merchantIntoPieceQueryDto, tx2735Request);
		tx2735Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx2735Request);
        Tx2735Response tx2735ResDto = new Tx2735Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx2735ResDto.getCode(),tx2735ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx2735ResDto)) {
            MerchantIntoPieceQueryResDto merchantIntoPieceQueryResDto = new MerchantIntoPieceQueryResDto();
            BeanUtils.copyProperties(tx2735ResDto,merchantIntoPieceQueryResDto);
            return R.ok(merchantIntoPieceQueryResDto);
        } else {
            return R.failed(tx2735ResDto.getMessage());
        }
    }

	/**
	 * @Method: cardBinQuery
	 * @Description: 卡binc查询
	 * @author: guangw.dang
	 * @Date: 2021/11/23 16:57
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
	 */
    public R<CardBinQueryResDto> cardBinQuery(CardBinQueryDto cardBinQueryDto) throws Exception {
        // 2.创建交易请求对象
        Tx2751Request tx2751Request = new Tx2751Request();
        BeanUtils.copyProperties(cardBinQueryDto,tx2751Request);
		tx2751Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx2751Request);
        Tx2751Response tx2751ResDto = new Tx2751Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx2751ResDto.getCode(),tx2751ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx2751ResDto)) {
            CardBinQueryResDto cardBinQueryResDto = new CardBinQueryResDto();
            BeanUtils.copyProperties(tx2751ResDto,cardBinQueryResDto);
            return R.ok(cardBinQueryResDto);
        } else {
            return R.failed(tx2751ResDto.getMessage());
        }
    }

	/**
	 * @Method: userInfoQuery
	 * @Description: 用户信息查询
	 * @author: guangw.dang
	 * @Date: 2021/11/23 16:57
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
	 */
    public R<UserInfoQuerResDto> userInfoQuery(UserInfoQueryDto userInfoQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4691Request tx4691Request = new Tx4691Request();
        BeanUtils.copyProperties(userInfoQueryDto, tx4691Request);
		tx4691Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4691Request);
        Tx4691Response tx4691ResDto = new Tx4691Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx4691ResDto.getCode(),tx4691ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx4691ResDto)) {
            UserInfoQuerResDto userInfoQuerResDto = new UserInfoQuerResDto();
            BeanUtils.copyProperties(tx4691ResDto,userInfoQuerResDto);
            if(StringUtils.isNotEmpty(tx4691ResDto.getBalance())){
				String resBalance = NumberUtils.centToYuanAsString(tx4691ResDto.getBalance());
				userInfoQuerResDto.setBalance(resBalance);
			}
			if(StringUtils.isNotEmpty(tx4691ResDto.getReceivedBalance())){
				String resReceivedBalance = NumberUtils.centToYuanAsString(tx4691ResDto.getReceivedBalance());
				userInfoQuerResDto.setReceivedBalance(resReceivedBalance);
			}
			if(StringUtils.isNotEmpty(tx4691ResDto.getReceivableBalance())){
				String resReceivableBalance = NumberUtils.centToYuanAsString(tx4691ResDto.getReceivableBalance());
				userInfoQuerResDto.setReceivableBalance(resReceivableBalance);
			}
			if(StringUtils.isNotEmpty(tx4691ResDto.getFrozenAmount())){
				String resFrozenAmount = NumberUtils.centToYuanAsString(tx4691ResDto.getFrozenAmount());
				userInfoQuerResDto.setFrozenAmount(resFrozenAmount);
			}
            return R.ok(userInfoQuerResDto);
        } else {
            return R.failed(tx4691ResDto.getMessage());
        }
    }

	/**
	 * @Method: userAccountQuery
	 * @Description: 用户账户明细查询
	 * @author: guangw.dang
	 * @Date: 2021/11/23 16:57
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
	 */
    public R<UserAccountQueryResDto> userAccountQuery(UserAccountQueryDto userAccountQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4692Request tx4692Request = new Tx4692Request();
        BeanUtils.copyProperties(userAccountQueryDto, tx4692Request);
		tx4692Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4692Request);
        Tx4692Response tx4692ResDto = new Tx4692Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx4692ResDto.getCode(),tx4692ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx4692ResDto)) {
            UserAccountQueryResDto userAccountQueryResDto = new UserAccountQueryResDto();
            BeanUtils.copyProperties(tx4692ResDto,userAccountQueryResDto);
			if(tx4692ResDto.getItemList() != null && tx4692ResDto.getItemList().size()>0) {
				List<Item> itemList = new ArrayList<>();
				List<payment.api.vo.Item> list = tx4692ResDto.getItemList();
				for (int i = 0; i < list.size(); i++) {
					Item item = new Item();
					payment.api.vo.Item item1 = list.get(i);
					BeanUtils.copyProperties(item1, item);
					BigDecimal resAmount = NumberUtils.centToYuan(item1.getAmount());
					item.setAmount(resAmount.longValue());
					if(StringUtils.isNotEmpty(item1.getReceivable())){
						String resReceivable = NumberUtils.centToYuanAsString(item1.getReceivable());
						item.setReceivable(resReceivable);
					}
					if(StringUtils.isNotEmpty(item1.getFrozen())){
						String resFrozen = NumberUtils.centToYuanAsString(item1.getFrozen());
						item.setFrozen(resFrozen);
					}
					if(StringUtils.isNotEmpty(item1.getBalance())){
						String resBalance = NumberUtils.centToYuanAsString(item1.getBalance());
						item.setBalance(resBalance);
					}
					itemList.add(item);
				}
				userAccountQueryResDto.setItemList(itemList);
			}
			return R.ok(userAccountQueryResDto);
        } else {
            return R.failed(tx4692ResDto.getMessage());
        }
    }

	/**
	 * @Method: bankAccountBindQuery
	 * @Description: 绑定银行账户查询
	 * @author: guangw.dang
	 * @Date: 2021/11/23 16:57
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
	 */
    public R<BankAccountBindQueryResDto> bankAccountBindQuery(BankAccountBindQueryDto bankAccountBindQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4693Request tx4693Request = new Tx4693Request();
        BeanUtils.copyProperties(bankAccountBindQueryDto, tx4693Request);
		tx4693Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4693Request);
        Tx4693Response tx4693ResDto = new Tx4693Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx4693ResDto.getCode(),tx4693ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx4693ResDto)) {
			BankAccountBindQueryResDto bankAccountBindQueryResDto = new BankAccountBindQueryResDto();
			if(tx4693ResDto.getBankAccountList() != null && tx4693ResDto.getBankAccountList().size()>0) {
				ArrayList<BankAccount> bankAccountList = new ArrayList<>();
				ArrayList<payment.api.vo.BankAccount> list = tx4693ResDto.getBankAccountList();
				for (int i = 0; i < list.size(); i++) {
					BankAccount bankAccount = new BankAccount();
					payment.api.vo.BankAccount bankAccount1 = list.get(i);
					BeanUtils.copyProperties(bankAccount1, bankAccount);
					bankAccountList.add(bankAccount);
				}
				bankAccountBindQueryResDto.setBankAccountList(bankAccountList);
			}
			bankAccountBindQueryResDto.setUserID(tx4693ResDto.getUserID());
			return R.ok(bankAccountBindQueryResDto);
        } else {
            return R.failed(tx4693ResDto.getMessage());
        }
    }

	/**
	 * @Method: elecReceiptDownload
	 * @Description: 电子回单下载
	 * @author: guangw.dang
	 * @Date: 2021/11/23 19:36
	 * @param: [request]
	 * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4698Response>
	 */
    public R<EelecReceiptDownloadResDto> elecReceiptDownload(EelecReceiptDownloadDto eelecReceiptDownloadDto) throws Exception {

        // 2.创建交易请求对象
        Tx4698Request tx4698Request = new Tx4698Request();
        BeanUtils.copyProperties(eelecReceiptDownloadDto, tx4698Request);
		tx4698Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterface4File(), tx4698Request);
        Tx4698Response tx4698ResDto = new Tx4698Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx4698ResDto.getCode(),tx4698ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx4698ResDto)) {
            EelecReceiptDownloadResDto eelecReceiptDownloadRes = new EelecReceiptDownloadResDto();
            BeanUtils.copyProperties(tx4698ResDto, eelecReceiptDownloadRes);
            return R.ok(eelecReceiptDownloadRes);
        } else {
            return R.failed(tx4698ResDto.getMessage());
        }
    }
}
