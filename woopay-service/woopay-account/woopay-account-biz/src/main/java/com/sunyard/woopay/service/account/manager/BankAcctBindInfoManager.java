package com.sunyard.woopay.service.account.manager;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.service.account.dto.req.BankAcctBindReqDto;
import com.sunyard.woopay.service.account.dto.resp.BankAcctBindRespDto;
import com.sunyard.woopay.service.account.service.BankAcctBindInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2022/1/19 9:40
 */
@Service
public class BankAcctBindInfoManager {

    @Autowired
    private BankAcctBindInfoService bankAcctBindInfoService;

    public List<BankAcctBindRespDto> selectOrganWithdraw(BankAcctBindReqDto bankAcctBindDto) {
        // 校验传入参数
        bankAcctBindDto.validateParam();
        // 校验登录用户所属机构
        WoopayUser user = getUser();
        if (!StringUtils.equals(user.getOrganId(), bankAcctBindDto.getBlngSrcId())) {
            throw new AuthValidateException(OrderPayDealError.USER_NO_AUTH);
        }
        BankAcctBindInfo condition = BeanUtils.copyProperties(bankAcctBindDto, BankAcctBindInfo.class);
        condition.setBindType("0");
        condition.setBindStatus("0");
        List<BankAcctBindInfo> bankAcctBindInfoList = bankAcctBindInfoService.list(Wrappers.query(condition));

        List<BankAcctBindRespDto> respDtoList = new ArrayList<>();
        for (BankAcctBindInfo bankAcctBindInfo : bankAcctBindInfoList) {
            String bindLogId = bankAcctBindInfo.getBindLogId();
            String cardNo = bankAcctBindInfo.getBankAcctNo();
            cardNo = cardNo.substring(cardNo.length() - 4);
            String payMethodName = bankAcctBindInfo.getBankName() + "(" + cardNo + ")";
            respDtoList.add(new BankAcctBindRespDto(bindLogId, payMethodName,bankAcctBindInfo.getBankId()));
        }
        return respDtoList;
    }

    private WoopayUser getUser() {
        WoopayUser user = SecurityUtils.getUser();
        if (user == null || user.getId() == null || StringUtils.isEmpty(user.getId().toString())) {
            throw new AuthValidateException(OrderPayDealError.USER_NOT_LOGIN);
        }
        return user;
    }
}
