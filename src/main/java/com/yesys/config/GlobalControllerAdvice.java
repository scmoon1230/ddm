package com.yesys.config;

import java.util.List;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.yesys.apart.ApartCache;
import com.yesys.apart.ApartDTO;
import com.yesys.code.CodeCache;
import com.yesys.code.CodeDTO;
import com.yesys.contractor.ContractorCache;
import com.yesys.contractor.ContractorDTO;
import com.yesys.prprt.PrprtCache;
import com.yesys.user.UserCache;
import com.yesys.user.UserDTO;

/**
 * 컨트롤러에서 화면(JSP)을 열 때 캐시된 기초 정보(코드, 아파트, 시공업체, 사용자)를 Model로 자동 전달
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("useAgency")
    public boolean getUseAgency() {
        return PrprtCache.isAgencyEnabled();
    }

    @ModelAttribute("globalPrprtList")
    public List<com.yesys.prprt.PrprtDTO> getGlobalPrprtList() {
        return PrprtCache.getPrprtList();
    }

    @ModelAttribute("globalCodeList")
    public List<CodeDTO> getGlobalCodeList() {
        return CodeCache.getCodeList();
    }

    @ModelAttribute("globalCodeGrpList")
    public List<CodeDTO> getGlobalCodeGrpList() {
        return CodeCache.getCodeGrpList();
    }

    @ModelAttribute("globalApartList")
    public List<ApartDTO> getGlobalApartList() {
        return ApartCache.getApartList();
    }

    @ModelAttribute("globalAgencyList")
    public List<com.yesys.agency.AgencyDTO> getGlobalAgencyList() {
        return com.yesys.agency.AgencyCache.getAgencyList();
    }
    @ModelAttribute("globalContractorList")
    public List<ContractorDTO> getGlobalContractorList() {
        return ContractorCache.getContractorList();
    }

    @ModelAttribute("globalUserList")
    public List<UserDTO> getGlobalUserList() {
        return UserCache.getUserList();
    }
}
