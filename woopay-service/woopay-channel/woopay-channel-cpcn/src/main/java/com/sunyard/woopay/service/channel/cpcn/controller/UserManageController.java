package com.sunyard.woopay.service.channel.cpcn.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.manager.UserManage;
import com.sunyard.woopay.service.channel.dto.request.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import payment.api.tx.enrollment.Tx7703Response;
import payment.api.tx.enrollment.Tx7704Response;
import payment.api.tx.foundationaccount.Tx4691Response;
import payment.api.tx.foundationaccount.Tx4692Response;
import payment.api.tx.foundationaccount.Tx4693Response;
import payment.api.tx.foundationaccount.Tx4698Response;
import payment.api.tx.gatheringaccredit.Tx2734Response;
import payment.api.tx.gatheringaccredit.Tx2735Response;
import payment.api.tx.gatheringaccredit.Tx2751Response;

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
    @Inner(value = false)
    @RequestMapping("/signApply")
    public ResponseDto<Tx7703Response> signApply(@RequestBody SignApplyDto signApplyDto) throws Exception {

        return userManage.signApply(signApplyDto);
    }

    /**
     * @Method: signStatusQuery
     * @Description: 用户签约状态查询
     * @author: guangw.dang
     * @Date: 2021/11/23 16:57
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
     */
    @Inner(value = false)
    @RequestMapping("/signStatusQuery")
    public ResponseDto<Tx7704Response> signStatusQuery(@RequestBody SignStatusQuerySto signStatusQuerySto) throws Exception {

        return userManage.signStatusQuery(signStatusQuerySto);
    }

    /**
     * @Method: merchantIntoPiece
     * @Description: 商户进件
     * @author: guangw.dang
     * @Date: 2021/11/23 16:57
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
     */
    @Inner(value = false)
    @RequestMapping("/merchantIntoPiece")
    public ResponseDto<Tx2734Response> merchantIntoPiece(@RequestBody MerchantIntoPieceDto merchantIntoPieceDto) throws Exception {

        return userManage.merchantIntoPiece(merchantIntoPieceDto);
    }

    /**
     * @Method: merchantIntoPieceQuery
     * @Description: 商户进件状态查询
     * @author: guangw.dang
     * @Date: 2021/11/23 16:57
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
     */
    @Inner(value = false)
    @RequestMapping("/merchantIntoPieceQuery")
    public ResponseDto<Tx2735Response> merchantIntoPieceQuery(@RequestBody MerchantIntoPieceQueryDto merchantIntoPieceQueryDto) throws Exception {

        return userManage.merchantIntoPieceQuery(merchantIntoPieceQueryDto);
    }

    /**
     * @Method: cardBinQuery
     * @Description: 卡binc查询
     * @author: guangw.dang
     * @Date: 2021/11/23 16:57
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
     */
    @Inner(value = false)
    @RequestMapping("/cardBinQuery")
    public ResponseDto<Tx2751Response> cardBinQuery(@RequestBody CardBinQueryDto cardBinQueryDto) throws Exception {

        return userManage.cardBinQuery(cardBinQueryDto);
    }

    /**
     * @Method: userInfoQuery
     * @Description: 用户信息查询
     * @author: guangw.dang
     * @Date: 2021/11/23 16:57
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
     */
    @Inner(value = false)
    @RequestMapping("/userInfoQuery")
    public ResponseDto<Tx4691Response> userInfoQuery(@RequestBody UserInfoQueryDto userInfoQueryDto) throws Exception {

        return userManage.userInfoQuery(userInfoQueryDto);
    }

    /**
     * @Method: userAccountQuery
     * @Description: 用户账户明细查询
     * @author: guangw.dang
     * @Date: 2021/11/23 16:57
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
     */
    @Inner(value = false)
    @RequestMapping("/userAccountQuery")
    public ResponseDto<Tx4692Response> userAccountQuery(@RequestBody UserAccountQueryDto userAccountQueryDto) throws Exception {

        return userManage.userAccountQuery(userAccountQueryDto);
    }

    /**
     * @Method: bankAccountBindQuery
     * @Description: 绑定银行账户查询
     * @author: guangw.dang
     * @Date: 2021/11/23 16:57
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.enrollment.Tx7703Response>
     */
    @Inner(value = false)
    @RequestMapping("/bankAccountBindQuery")
    public ResponseDto<Tx4693Response> bankAccountBindQuery(@RequestBody BankAccountBindQueryDto bankAccountBindQueryDto) throws Exception {

        return userManage.bankAccountBindQuery(bankAccountBindQueryDto);
    }

    /**
     * @Method: elecReceiptDownload
     * @Description: 电子回单下载
     * @author: guangw.dang
     * @Date: 2021/11/23 19:36
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4698Response>
     */
    @Inner(value = false)
    @RequestMapping("/elecReceiptDownload")
    public ResponseDto<Tx4698Response> elecReceiptDownload(@RequestBody EelecReceiptDownloadDto eelecReceiptDownloadDto) throws Exception {

        return userManage.elecReceiptDownload(eelecReceiptDownloadDto);
    }



}
