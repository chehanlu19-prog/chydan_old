package com.sunyard.woopay.service.channel.cpcn.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.manager.UserManage;
import com.sunyard.woopay.service.channel.dto.request.*;
import com.sunyard.woopay.service.channel.dto.response.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName UserManageController
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.controller
 * @Description: 用户信息查询，用户签约，用户进件接口，
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/23 16:41
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping
@Api(value = "UserManage", tags = "用户信息查询，用户签约，用户进件接口")
public class UserManageController {

    @Autowired
    private UserManage userManage;

    /**
     * @Method: signApply
     * @Description: 用户签约申请
     * @author: guangw.dang
     * @Date: 2021/11/23 16:57
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
     */
	@ApiOperation(value = "用户签约申请", notes = "用户签约申请")
    @Inner(value = false)
    @PostMapping("/signApply")
    public R<SignApplyResDto> signApply(@RequestBody SignApplyDto signApplyDto) throws Exception {
		try {
			return userManage.signApply(signApplyDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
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
	@ApiOperation(value = "用户签约状态查询", notes = "用户签约状态查询")
    @Inner(value = false)
    @PostMapping("/signStatusQuery")
    public R<SignStatusQueryResSto> signStatusQuery(@RequestBody SignStatusQuerySto signStatusQuerySto) throws Exception {
		try {
			return userManage.signStatusQuery(signStatusQuerySto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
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
	@ApiOperation(value = "商户进件", notes = "商户进件")
    @Inner(value = false)
    @PostMapping("/merchantIntoPiece")
    public R<MerchantIntoPieceResDto> merchantIntoPiece(@RequestBody MerchantIntoPieceDto merchantIntoPieceDto) throws Exception {
		try {
			return userManage.merchantIntoPiece(merchantIntoPieceDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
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
	@ApiOperation(value = "商户进件状态查询", notes = "商户进件状态查询")
    @Inner(value = false)
    @PostMapping("/merchantIntoPieceQuery")
    public R<MerchantIntoPieceQueryResDto> merchantIntoPieceQuery(@RequestBody MerchantIntoPieceQueryDto merchantIntoPieceQueryDto) throws Exception {
		try {
			return userManage.merchantIntoPieceQuery(merchantIntoPieceQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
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
	@ApiOperation(value = "卡binc查询", notes = "卡binc查询")
    @Inner(value = false)
    @PostMapping("/cardBinQuery")
    public R<CardBinQueryResDto> cardBinQuery(@RequestBody CardBinQueryDto cardBinQueryDto) throws Exception {
		try {
			return userManage.cardBinQuery(cardBinQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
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
	@ApiOperation(value = "用户信息查询", notes = "用户信息查询")
    @Inner(value = false)
    @PostMapping("/userInfoQuery")
    public R<UserInfoQuerResDto> userInfoQuery(@RequestBody UserInfoQueryDto userInfoQueryDto) throws Exception {
		try {
			return userManage.userInfoQuery(userInfoQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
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
	@ApiOperation(value = "用户账户明细查询", notes = "用户账户明细查询")
    @Inner(value = false)
    @PostMapping("/userAccountQuery")
    public R<UserAccountQueryResDto> userAccountQuery(@RequestBody UserAccountQueryDto userAccountQueryDto) throws Exception {
		try {
			return userManage.userAccountQuery(userAccountQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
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
	@ApiOperation(value = "绑定银行账户查询", notes = "绑定银行账户查询")
    @Inner(value = false)
    @PostMapping("/bankAccountBindQuery")
    public R<BankAccountBindQueryResDto> bankAccountBindQuery(@RequestBody BankAccountBindQueryDto bankAccountBindQueryDto) throws Exception {
		try {
			return userManage.bankAccountBindQuery(bankAccountBindQueryDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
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
	@ApiOperation(value = "电子回单下载", notes = "电子回单下载")
    @Inner(value = false)
    @PostMapping("/elecReceiptDownload")
    public R<EelecReceiptDownloadResDto> elecReceiptDownload(@RequestBody EelecReceiptDownloadDto eelecReceiptDownloadDto) throws Exception {
		try {
			return userManage.elecReceiptDownload(eelecReceiptDownloadDto);
		}catch (Exception e) {
			log.info("系统异常", e);
			return R.failed(e.getMessage());
		}
    }
}
