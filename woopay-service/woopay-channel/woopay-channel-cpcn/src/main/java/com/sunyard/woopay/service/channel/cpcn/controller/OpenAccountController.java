package com.sunyard.woopay.service.channel.cpcn.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.manager.OpenAccountManage;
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
@Api(value = "OpenAccount", tags = "开户相关接口")
public class OpenAccountController {

    @Autowired
    private OpenAccountManage openAccountManage;

    /**
     * @return java.lang.Object
     * @Method: photoCopyCollect
     * @Description: 影印件采集接口
     * @author: guangw.dang
     * @Date: 2021/11/23 9:38
     * @param: [request]
     */
    @ApiOperation(value = "影印件采集接口", notes = "影印件采集接口")
    @Inner(value = false)
    @PostMapping("/photoCopyCollect")
    public R<PhotoCopyCollectResDto> photoCopyCollect(@RequestBody PhotoCopyCollectDto copyCollectDto) {
        try {
            return openAccountManage.photoCopyCollect(copyCollectDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: cardBind
     * @Description: 绑卡接口
     * @author: guangw.dang
     * @Date: 2021/11/23 9:38
     * @param: [request]
     */
    @ApiOperation(value = "绑卡接口", notes = "绑卡接口")
    @Inner(value = false)
    @PostMapping("/cardBind")
    public R<CardBindResDto> cardBind(@RequestBody CardBindDto cardBindDto) {
        try {
            return openAccountManage.cardBind(cardBindDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: cardBindConfirm
     * @Description: 绑卡确认接口
     * @author: guangw.dang
     * @Date: 2021/11/23 9:39
     * @param: [request]
     */
    @ApiOperation(value = "绑卡确认接口", notes = "绑卡确认接口")
    @Inner(value = false)
    @PostMapping("/cardBindConfirm")
    public R<CardBindConfirmResDto> cardBindConfirm(@RequestBody CardBindConfirmDto cardBindConfirmDto) {
        try {
            return openAccountManage.cardBindConfirm(cardBindConfirmDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: openAccount
     * @Description: 开户接口
     * @author: guangw.dang
     * @Date: 2021/11/23 9:39
     * @param: [request]
     */
    @ApiOperation(value = "开户接口", notes = "开户接口")
    @Inner(value = false)
    @PostMapping("/openAccount")
    public R<OpenAccountResDto> openAccount(@RequestBody OpenAccountDto openAccountDto) {
        try {
            return openAccountManage.openAccount(openAccountDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: accountOrCardQuery
     * @Description: 开户/绑卡查询
     * @author: guangw.dang
     * @Date: 2021/11/23 10:32
     * @param: [request]
     */
    @ApiOperation(value = "户/绑卡查询", notes = "户/绑卡查询")
    @Inner(value = false)
    @PostMapping("/accountOrCardQuery")
    public R<AccountOrCardQueryResDto> accountOrCardQuery(@RequestBody AccountOrCardQueryDto accountOrCardQueryDto) {
        try {
            return openAccountManage.accountOrCardQuery(accountOrCardQueryDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * @return java.lang.Object
     * @Method: accountOrCardQuery
     * @Description: 充值
     * @author: guangw.dang
     * @Date: 2021/11/23 10:34
     * @param: [request]
     */
    @ApiOperation(value = "充值", notes = "充值")
    @Inner(value = false)
    @PostMapping("/recharge")
    public R<RechargeResDto> recharge(@RequestBody RechargeDto rechargeDto) {
        try {
            return openAccountManage.recharge(rechargeDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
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
    @ApiOperation(value = "提现", notes = "提现")
    @Inner(value = false)
    @PostMapping("/withDrawal")
    public R<WithDrawalResDto> withDrawal(@RequestBody WithDrawalDto withDrawalDto) {
        try {
            return openAccountManage.withDrawal(withDrawalDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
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
    @ApiOperation(value = "充值/提现查询", notes = "充值/提现查询")
    @Inner(value = false)
    @PostMapping("/rechargeOrWithDrawalQuery")
    public R<RechargeOrWithDrawalQueryResDto> rechargeOrWithDrawalQuery(@RequestBody RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto) {
        try {
            return openAccountManage.rechargeOrWithDrawalQuery(rechargeOrWithDrawalQueryDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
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
    @ApiOperation(value = "余额冻结/解冻", notes = "余额冻结/解冻")
    @Inner(value = false)
    @PostMapping("/balanceFreezeOrUnfreeze")
    public R<BalanceFreezeOrUnfreezeResDto> balanceFreezeOrUnfreeze(@RequestBody BalanceFreezeOrUnfreezeDto balanceFreezeOrUnfreezeDto) {
        try {
            return openAccountManage.balanceFreezeOrUnfreeze(balanceFreezeOrUnfreezeDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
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
    @ApiOperation(value = "余额冻结/解冻查询", notes = "余额冻结/解冻查询")
    @Inner(value = false)
    @PostMapping("/balanceFreezeOrUnfreezeQuery")
    public R<BalanceFreezeOrUnfreezeQueryResDto> balanceFreezeOrUnfreezeQuery(@RequestBody BalanceFreezeOrUnfreezeQueryDto balanceFreezeOrUnfreezeQueryDto) {
        try {
            return openAccountManage.balanceFreezeOrUnfreezeQuery(balanceFreezeOrUnfreezeQueryDto);
        } catch (Exception e) {
            log.info("系统异常", e);
            return R.failed(e.getMessage());
        }
    }

}
