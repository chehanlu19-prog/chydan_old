package com.sunyard.woopay.service.core.manager;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.service.core.dto.account.BankAcctFunderReqDto;
import com.kuye.chydan.service.core.dto.account.BankAcctFunderRespDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.service.core.dto.req.BankAcctBindReqDto;
import com.sunyard.woopay.service.core.dto.resp.BankAcctBindRespDto;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class BankAcctBindInfoManager {

    @Autowired
    private BankAcctBindInfoService bankAcctBindInfoService;

    public List<BankAcctBindRespDto> selectOrganWithdraw(BankAcctBindReqDto bankAcctBindDto) {
        // 校验传入参数
        bankAcctBindDto.validateParam();
        // 校验登录用户所属机构
        WoopayUser user = getUser();
        if (!StringUtils.equals(user.getOrganId(), bankAcctBindDto.getUserId())) {
            throw new AuthValidateException(OrderPayDealError.USER_NO_AUTH);
        }
        BankAcctBindInfo condition = BeanUtils.copyProperties(bankAcctBindDto, BankAcctBindInfo.class);
        condition.setBindType("0");
        condition.setBindStatus("0");
        condition.setBlngSrcTp(bankAcctBindDto.getUserType());
        condition.setBlngSrcId(bankAcctBindDto.getUserId());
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


    /**
     *  查询资方绑定的银行卡信息
     * @param dto
     * @return
     */
    public R<List<BankAcctFunderRespDto>> getFunderBankAcct(BankAcctFunderReqDto dto){
        log.info("资方绑定的银行卡信息查询:{}", JSONObject.toJSONString(dto));
        LambdaQueryWrapper<BankAcctBindInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotEmpty(dto.getGalleryId()),BankAcctBindInfo::getGalleryId, dto.getGalleryId())
                .eq(StringUtils.isNotEmpty(dto.getBlngSrcTp()),BankAcctBindInfo::getBlngSrcTp,dto.getBlngSrcTp())
                .eq(StringUtils.isNotEmpty(dto.getBlngSrcId()),BankAcctBindInfo::getBlngSrcId,dto.getBlngSrcId());
        List<BankAcctBindInfo> list = bankAcctBindInfoService.list(wrapper);
        if (CollectionUtils.isEmpty(list)){
            log.info("资方绑定的银行卡信息查询失败");
            return R.failed();
        }
        List<BankAcctFunderRespDto> respListDto = new ArrayList<>();
        BankAcctFunderRespDto bankAcctFunderRespDto = null;
        for (BankAcctBindInfo acctBindInfo : list) {
            bankAcctFunderRespDto = new BankAcctFunderRespDto();
            bankAcctFunderRespDto = BeanUtils.copyProperties(acctBindInfo,BankAcctFunderRespDto.class);
            respListDto.add(bankAcctFunderRespDto);
        }
        log.info("资方绑定的银行卡信息查询成功,{}",JSONObject.toJSONString(respListDto));
        return R.ok(respListDto);
    }
}
