package com.sunyard.woopay.service.channel.cpcn.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.manager.OpenAccountManage;
import com.sunyard.woopay.service.channel.dto.request.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import payment.api.tx.foundationaccount.*;
import payment.api.tx.payroll.Tx4600Response;

/**
 * @ClassName depositbank
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.controller
 * @Description: 综合支付接口
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/22 19:50
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping
public class OpenAccountController {

    @Autowired
    private OpenAccountManage openAccountManage;

    /**
     * @Method: photoCopyCollect
     * @Description: 影印件采集接口
     * @author: guangw.dang
     * @Date: 2021/11/23 9:38
     * @param: [request]
     * @return java.lang.Object
     */
    @Inner(value = false)
    @RequestMapping("/photoCopyCollect")
    public ResponseDto<Tx4600Response> photoCopyCollect(@RequestBody PhotoCopyCollectDto copyCollectDto) throws Exception {

        return openAccountManage.photoCopyCollect(copyCollectDto);
    }

    /**
     * @Method: cardBind
     * @Description: 绑卡接口
     * @author: guangw.dang
     * @Date: 2021/11/23 9:38
     * @param: [request]
     * @return java.lang.Object
     */
    @Inner(value = false)
    @RequestMapping("/cardBind")
    public ResponseDto<Tx4611Response> cardBind(@RequestBody CardBindDto cardBindDto) throws Exception {

        return openAccountManage.cardBind(cardBindDto);
    }

    /**
     * @Method: cardBindConfirm
     * @Description: 绑卡确认接口
     * @author: guangw.dang
     * @Date: 2021/11/23 9:39
     * @param: [request]
     * @return java.lang.Object
     */
    @Inner(value = false)
    @RequestMapping("/cardBindConfirm")
    public ResponseDto<Tx4613Response> cardBindConfirm(@RequestBody CardBindConfirmDto cardBindConfirmDto) throws Exception {

        return openAccountManage.cardBindConfirm(cardBindConfirmDto);
    }

    /**
     * @Method: openAccount
     * @Description: 开户接口
     * @author: guangw.dang
     * @Date: 2021/11/23 9:39
     * @param: [request]
     * @return java.lang.Object
     */
    @Inner(value = false)
    @RequestMapping("/openAccount")
    public ResponseDto<Tx4601Response> openAccount(@RequestBody OpenAccountDto openAccountDto) throws Exception {

        return openAccountManage.openAccount(openAccountDto);
    }

    /**
     * @Method: accountOrCardQuery
     * @Description: 开户/绑卡查询
     * @author: guangw.dang
     * @Date: 2021/11/23 10:32
     * @param: [request]
     * @return java.lang.Object
     */
    @Inner(value = false)
    @RequestMapping("/accountOrCardQuery")
    public ResponseDto<Tx4616Response> accountOrCardQuery(@RequestBody AccountOrCardQueryDto accountOrCardQueryDto) throws Exception {

        return openAccountManage.accountOrCardQuery(accountOrCardQueryDto);
    }

    /**
     * @Method: accountOrCardQuery
     * @Description: 充值
     * @author: guangw.dang
     * @Date: 2021/11/23 10:34
     * @param: [request]
     * @return java.lang.Object
     */
    @Inner(value = false)
    @RequestMapping("/recharge")
    public ResponseDto<Tx4641Response> recharge(@RequestBody RechargeDto rechargeDto) throws Exception {

        return openAccountManage.recharge(rechargeDto);
    }

    /**
     * @Method: withDrawal
     * @Description: 提现
     * @author: guangw.dang
     * @Date: 2021/11/23 10:45
     * @param: [request]
     * @return java.lang.Object
     */
    @Inner(value = false)
    @RequestMapping("/withDrawal")
    public ResponseDto<Tx4643Response> withDrawal(@RequestBody WithDrawalDto withDrawalDto) throws Exception {

        return openAccountManage.withDrawal(withDrawalDto);
    }

    /**
     * @Method: rechargeOrWithDrawalQuery
     * @Description: 充值/提现查询
     * @author: guangw.dang
     * @Date: 2021/11/23 11:14
     * @param: [request]
     * @return java.lang.Object
     */
    @Inner(value = false)
    @RequestMapping("/rechargeOrWithDrawalQuery")
    public ResponseDto<Tx4663Response> rechargeOrWithDrawalQuery(@RequestBody RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto) throws Exception {

        return openAccountManage.rechargeOrWithDrawalQuery(rechargeOrWithDrawalQueryDto);
    }

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻
     * @author: guangw.dang
     * @Date: 2021/11/23 11:23
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4656Request>
     */
    @Inner(value = false)
    @RequestMapping("/balanceFreezeOrUnfreeze")
    public ResponseDto<Tx4663Response> balanceFreezeOrUnfreeze(@RequestBody BalanceFreezeOrUnfreezeDto balanceFreezeOrUnfreezeDto) throws Exception {

        return openAccountManage.balanceFreezeOrUnfreeze(balanceFreezeOrUnfreezeDto);
    }

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻查询
     * @author: guangw.dang
     * @Date: 2021/11/23 11:23
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4656Request>
     */
    @Inner(value = false)
    @RequestMapping("/balanceFreezeOrUnfreezeQuery")
    public ResponseDto<Tx4664Response> balanceFreezeOrUnfreezeQuery(@RequestBody BalanceFreezeOrUnfreezeQueryDto balanceFreezeOrUnfreezeQueryDto) throws Exception {

        return openAccountManage.balanceFreezeOrUnfreezeQuery(balanceFreezeOrUnfreezeQueryDto);
    }

}
