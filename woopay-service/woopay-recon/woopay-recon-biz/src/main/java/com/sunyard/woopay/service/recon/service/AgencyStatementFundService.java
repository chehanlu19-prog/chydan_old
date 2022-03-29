package com.sunyard.woopay.service.recon.service;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.ReProcessLog;

public interface AgencyStatementFundService {

	R agencyStatementFund(ReProcessLog processLog) throws Exception;
}
