package com.yesys.contractor;

import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.yesys.comm.CommUtil;
import com.yesys.comm.SaveResponse;
import com.yesys.user.UserDTO;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ContractorController {
	private final ContractorDAO contractorDAO = new ContractorDAO();
    private final com.yesys.attach.AttachService attachService = new com.yesys.attach.AttachService();

	@InitBinder("contractorForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("id", "nm", "phone", "fax", "email", "presidentNm", "presidentPhone", "addr1", "addr2", "addr3", "comment", "agencyId", "useYn");
	}

	@RequestMapping(value = "/contractor/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("contractorSearch") ContractorDTO search, HttpServletRequest req, Model model) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));

		return CommUtil.getLoginUser(req).getContextSubPath()+"/contractor/list";
	}

	@RequestMapping(value = "/contractor/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("contractorSearch") ContractorDTO search, HttpServletRequest req) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));
		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), contractorDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<ContractorDTO> list = contractorDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"contractorList", list,
			"pageInfo", Map.of(
				"page", pageInfo.getPage(),
                "recordPerPage", pageInfo.getRecordPerPage(),
				"totalRecordCount", pageInfo.getTotalRecordCount(),
				"startPage", pageInfo.getStartPage(),
				"endPage", pageInfo.getEndPage(),
				"prev", pageInfo.isPrev(),
				"next", pageInfo.isNext(),
				"sortField", search.getSortField(),
				"sortDirection", search.getSortDirection())));
	}

	@RequestMapping(value = "/contractor/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		ContractorDTO contractor = contractorDAO.getDetail(id);
		model.addAttribute("contractor", contractor);
        model.addAttribute("attachments", attachService.list("contractor", contractor == null ? null : contractor.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/contractor/detail";
	}

	@RequestMapping(value = "/contractor/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		BigInteger maxNumber = BigInteger.ZERO;
		for (String id : contractorDAO.getAutoIdList()) {
			if (id != null && id.matches("c0[0-9]*")) {
				maxNumber = maxNumber.max(new BigInteger(id.substring(1)));
			}
		}
		String nextNumber = maxNumber.add(BigInteger.ONE).toString();
		String nextId = "c" + "0".repeat(Math.max(0, 5 - nextNumber.length())) + nextNumber;
		model.addAttribute("nextContractorId", nextId);

		return CommUtil.getLoginUser(req).getContextSubPath()+"/contractor/write";
	}

	@RequestMapping(value = "/contractor/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("contractorForm") ContractorDTO contractor, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
        if (!com.yesys.comm.IdPolicy.isValid(req.getParameter("id"))) {
            return com.yesys.comm.SaveResponse.validation("invalidId");
        }
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		if (isBlank(req.getParameter("id"))) {
			return SaveResponse.validation("requiredId");
		}
		if (isBlank(req.getParameter("nm"))) {
			return SaveResponse.validation("requiredNm");
		}
		if (contractorDAO.getDetail(req.getParameter("id").trim()) != null) {
			return SaveResponse.validation("duplicateId");
		}

		normalizeContractor(contractor, req);
		validateAgencySelection(contractor.getAgencyId());
		contractor.setDelYn("N");
		contractor.setRegUserId(loginUser.getId());
		try {
            saveAttachments(req, contractor, loginUser, true);
        } catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		ContractorCache.refresh();
		return SaveResponse.success(req, "/contractor/list" + buildListQuery(req));
	}

	@RequestMapping(value = "/contractor/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		ContractorDTO contractor = contractorDAO.getDetail(id);
		model.addAttribute("contractor", contractor);
        model.addAttribute("attachments", attachService.list("contractor", contractor == null ? null : contractor.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/contractor/update";
	}

	@RequestMapping(value = "/contractor/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("contractorForm") ContractorDTO contractor, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		if (isBlank(req.getParameter("id"))) {
			return SaveResponse.validation("requiredId");
		}
		if (isBlank(req.getParameter("nm"))) {
			return SaveResponse.validation("requiredNm");
		}

		normalizeContractor(contractor, req);
		ContractorDTO existing = contractorDAO.getDetail(contractor.getId());
		if (existing == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contractor not found");
		}
		validateAgencySelection(contractor.getAgencyId());
		applyDeletionChange(contractor, loginUser, req.getParameter("delYn"));
        contractor.setUpdUserId(loginUser.getId());
		try {
            saveAttachments(req, contractor, loginUser, false);
        } catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		ContractorCache.refresh();
		return SaveResponse.success(req, "/contractor/detail" + buildDetailQuery(req, contractor.getId()));
	}

	@RequestMapping(value = "/contractor/delete", method = {RequestMethod.POST})
	public String deleteContractor(HttpServletRequest req) throws UnsupportedEncodingException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		ContractorDTO contractor = new ContractorDTO();
		contractor.setId(req.getParameter("id"));
		contractor.setUpdUserId(loginUser.getId());
		contractor.setDelYn("Y");
		contractorDAO.update(contractor);

		ContractorCache.refresh();
		return "redirect:/contractor/list" + buildListQuery(req);
	}

	private void saveAttachments(HttpServletRequest req, ContractorDTO contractor, UserDTO user, boolean create) throws java.io.IOException {
        java.util.List<org.springframework.web.multipart.MultipartFile> files =
            req instanceof org.springframework.web.multipart.MultipartHttpServletRequest multipart
                ? multipart.getFiles("files") : java.util.Collections.emptyList();
        String[] selected = req.getParameterValues("deleteAttachIds");
        java.util.List<String> deleted = create || selected == null
            ? java.util.Collections.emptyList() : java.util.Arrays.asList(selected);
        attachService.save(ContractorAttachments.target(contractor, user, create), files, deleted, user.getId(), req.getParameter("attachmentPurpose"));
    }

    private void normalizeContractor(ContractorDTO contractor, HttpServletRequest req) {
		validateContractorLengths(req);
        contractor.setPresidentNm(normalizePresidentField(contractor.getPresidentNm()));
        contractor.setPresidentPhone(normalizePresidentField(contractor.getPresidentPhone()));
		contractor.setPointX(readFloat(req.getParameter("pointX")));
		contractor.setPointY(readFloat(req.getParameter("pointY")));
		// Attachment IDs are assigned by the attachment service.
		contractor.setAgencyId(com.yesys.prprt.PrprtCache.isAgencyEnabled() ? normalizeAgencyIds(contractor.getAgencyId()) : null);
	}

	    private void validateContractorLengths(HttpServletRequest req) {
        for (String field : new String[] {"id", "nm", "phone", "fax", "email", "addr1", "addr2", "addr3"}) {
            String value = req.getParameter(field);
            if (value != null && value.codePointCount(0, value.length()) > 50) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "시공업체 ID, 이름, 연락처, 주소는 각 50자 이내로 입력하세요.");
            }
        }
        String useYn = req.getParameter("useYn");
        if (useYn != null && useYn.length() > 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사용여부는 1자 이내로 입력하세요.");
        }
    }
    private String normalizePresidentField(String value) {
        if (value == null) return null;
        value = value.trim();
        if (value.codePointCount(0, value.length()) > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "대표자이름과 대표자전화는 각각 50자 이내로 입력하세요.");
        }
        return value;
    }

    private void validateAgencySelection(String agencyIds) {
        if (!com.yesys.prprt.PrprtCache.isAgencyEnabled()) return;
        if (isBlank(agencyIds)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "발주처를 하나 이상 선택하세요.");
        }
        com.yesys.agency.AgencyDAO agencyDAO = new com.yesys.agency.AgencyDAO();
        for (String id : agencyIds.split(",")) {
            com.yesys.agency.AgencyDTO agency = agencyDAO.getDetail(id);
            if (agency == null || !"Y".equals(agency.getUseYn()) || !"N".equals(agency.getDelYn())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사용 가능한 발주처를 발주처로 선택하세요.");
            }
        }
    }

    private String normalizeAgencyIds(String value) {
		String ids = Arrays.stream(Objects.toString(value, "").split(","))
				.map(String::trim).filter(id -> !id.isEmpty()).distinct().collect(Collectors.joining(","));
		if (ids.codePointCount(0, ids.length()) > 50) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "발주처 ID 합계는 쉼표를 포함하여 50자 이하여야 합니다.");
		}
		return ids;
	}

	    private void applyDeletionChange(ContractorDTO contractor, UserDTO loginUser, String delYn) {
        contractor.setDelYn(null);
        if (!"ADMIN".equals(loginUser.getRoleCd()) || delYn == null) return;
        if (!"Y".equals(delYn) && !"N".equals(delYn)) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "삭제여부는 Y 또는 N이어야 합니다.");
        }
        contractor.setDelYn(delYn);
    }
    private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private Float readFloat(String value) {
		if (isBlank(value)) return null;
		try { return Float.valueOf(value.trim()); } catch (NumberFormatException e) { return null; }
	}

	@RequestMapping(value = "/contractor/checkIdUnique", method = RequestMethod.GET)
	public ResponseEntity<Map<String, Boolean>> checkIdUnique(HttpServletRequest req) {
		String id = req.getParameter("id");
		boolean isUnique = com.yesys.comm.IdPolicy.isValid(id) && contractorDAO.getDetail(id.trim()) == null;
		return ResponseEntity.ok(Map.of("isUnique", isUnique));
	}

	private String buildListQuery(HttpServletRequest req) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
		appendQuery(query, "sortField", req.getParameter("sortField"));
		appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchId", req.getParameter("searchId"));
		appendQuery(query, "searchNm", req.getParameter("searchNm"));
		appendQuery(query, "searchAddr1", req.getParameter("searchAddr1"));
		appendQuery(query, "searchAddr2", req.getParameter("searchAddr2"));
		appendQuery(query, "searchAddr3", req.getParameter("searchAddr3"));
		appendQuery(query, "searchAgencyId", req.getParameter("searchAgencyId"));
		appendQuery(query, "searchPhone", req.getParameter("searchPhone"));
		appendQuery(query, "searchEmail", req.getParameter("searchEmail"));
		appendQuery(query, "searchUseYn", req.getParameter("searchUseYn"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String buildDetailQuery(HttpServletRequest req, String id) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "id", id);
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
		appendQuery(query, "sortField", req.getParameter("sortField"));
		appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchId", req.getParameter("searchId"));
		appendQuery(query, "searchNm", req.getParameter("searchNm"));
		appendQuery(query, "searchAddr1", req.getParameter("searchAddr1"));
		appendQuery(query, "searchAddr2", req.getParameter("searchAddr2"));
		appendQuery(query, "searchAddr3", req.getParameter("searchAddr3"));
		appendQuery(query, "searchAgencyId", req.getParameter("searchAgencyId"));
		appendQuery(query, "searchPhone", req.getParameter("searchPhone"));
		appendQuery(query, "searchEmail", req.getParameter("searchEmail"));
		appendQuery(query, "searchUseYn", req.getParameter("searchUseYn"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private void appendQuery(StringBuilder query, String name, String value) throws UnsupportedEncodingException {
		if (value == null) return;
		if (query.length() > 0) query.append('&');
		query.append(name).append('=').append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
	}

    @RequestMapping(value = "/contractor/excel", method = RequestMethod.POST)
    public ResponseEntity<?> exportExcel(@ModelAttribute("contractorSearch") ContractorDTO search, HttpServletRequest req) throws java.io.IOException {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));
        com.yesys.comm.ListExcelController.prepareAll(search);
        return com.yesys.comm.ListExcelController.exportList(contractorDAO.getList(search), "contractor");
    }
}
