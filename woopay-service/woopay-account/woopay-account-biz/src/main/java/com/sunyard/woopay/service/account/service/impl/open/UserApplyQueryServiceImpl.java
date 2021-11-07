package com.sunyard.woopay.service.account.service.impl.open;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyQueryIssueRespDto;
import com.sunyard.woopay.service.account.entity.VAccountApplyLog;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.handler.UserApplyHandler;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.service.VAccountApplyLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 进件申请结果查询
 *
 * @author daoq.c
 * @date 2021-03-21 11:10:55
 */
@Service("userApplyQueryService")
public class UserApplyQueryServiceImpl extends AbstractCommonReqService<UserApplyQueryIssueReqDto>{

    @Autowired
    private VAccountApplyLogService vAccountApplyLogService;

    @Autowired
    private UserApplyHandler userApplyHandler;

    @Override
    public void bizValidate(UserApplyQueryIssueReqDto reqDto, Map<String, Object> context) {

    }

    @Override
    public ResponseDto doBiz(UserApplyQueryIssueReqDto reqDto, Map<String, Object> context) {

        // 查询条件
        QueryWrapper<VAccountApplyLog> queryWrapper = new QueryWrapper<>();
        if(StringUtils.isNotEmpty(reqDto.getApplyId())){
            queryWrapper.lambda().eq(VAccountApplyLog::getApplyId, reqDto.getApplyId());
        }else {
			queryWrapper.lambda().eq(VAccountApplyLog::getReqApplyId, reqDto.getReqApplyId());
		}
        // 查询数据库，进件流水表
        VAccountApplyLog vAccountApplyLog = vAccountApplyLogService.getOne(queryWrapper);

        if(null == vAccountApplyLog){
            // 进件流水未查询到
            throw new AccountException(AcctBusinessError.APPLY_LOG_NO_EXIST);
        }
        UserApplyQueryIssueRespDto issueRespDto = new UserApplyQueryIssueRespDto();
        // 进件失败
        if(StringUtils.equals(vAccountApplyLog.getStatus(), UserApplyEnum.APPLY_FAIL.getCode())){
            issueRespDto.setFailReason(vAccountApplyLog.getErrMessage());
        }
        issueRespDto.setApplyStatus(vAccountApplyLog.getStatus());
        issueRespDto.setApplyId(vAccountApplyLog.getApplyId());
        issueRespDto.setReqApplyId(vAccountApplyLog.getReqApplyId());
        if(null != vAccountApplyLog.getAcctValidation()){
            issueRespDto.setAcctValidation(vAccountApplyLog.getAcctValidation().toString());
        }
        return ResponseDto.successResp(issueRespDto);
    }
}
