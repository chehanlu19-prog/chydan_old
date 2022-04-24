package com.sunyard.woopay.service.recon.service;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.ReProcessLog;

public interface AgencyStatementPlatService {

	R agencyStatementPlat(ReProcessLog processLog) throws Exception;
}
