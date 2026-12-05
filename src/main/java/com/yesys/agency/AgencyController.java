package com.yesys.agency;

import java.io.UnsupportedEncodingException;
import java.util.List;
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
public class AgencyController {
	private final AgencyDAO agencyDAO = new AgencyDAO();
    private final com.yesys.attach.AttachService attachService = new com.yesys.attach.AttachService();

	@InitBinder("agencyForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("id", "nm", "phone", "fax", "email", "presidentNm", "presidentPhone", "addr1", "addr2", "addr3", "comment", "useYn");
	}

	@RequestMapping(value = "/agency/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("agencySearch") AgencyDTO search, HttpServletRequest req, Model model) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));

		return CommUtil.getLoginUser(req).getContextSubPath()+"/agency/list";
	}

	@RequestMapping(value = "/agency/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("agencySearch") AgencyDTO search, HttpServletRequest req) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));
		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), agencyDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<AgencyDTO> list = agencyDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"agencyList", list,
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

	@RequestMapping(value = "/agency/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		AgencyDTO agency = agencyDAO.getDetail(id);
		model.addAttribute("agency", agency);
        model.addAttribute("attachments", attachService.list("agency", agency == null ? null : agency.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/agency/detail";
	}

	@RequestMapping(value = "/agency/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		return CommUtil.getLoginUser(req).getContextSubPath()+"/agency/write";
	}

	@RequestMapping(value = "/agency/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("agencyForm") AgencyDTO agency, HttpServletRequest req) throws UnsupportedEncodingException {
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
		if (agencyDAO.getDetail(req.getParameter("id").trim()) != null) {
			return SaveResponse.validation("duplicateId");
		}

		normalizeAgency(agency, req);
		agency.setDelYn("N");
		agency.setRegUserId(loginUser.getId());
		try {
            saveAttachments(req, agency, loginUser, true);
        } catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		AgencyCache.refresh();
        com.yesys.contractor.ContractorCache.refresh();
		return SaveResponse.success(req, "/agency/list" + buildListQuery(req));
	}

	@RequestMapping(value = "/agency/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		AgencyDTO agency = agencyDAO.getDetail(id);
		model.addAttribute("agency", agency);
        model.addAttribute("attachments", attachService.list("agency", agency == null ? null : agency.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/agency/update";
	}

	@RequestMapping(value = "/agency/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("agencyForm") AgencyDTO agency, HttpServletRequest req) throws UnsupportedEncodingException {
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

		normalizeAgency(agency, req);
		AgencyDTO existing = agencyDAO.getDetail(agency.getId());
		if (existing == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Agency not found");
		}
		applyDeletionChange(agency, loginUser, req.getParameter("delYn"));
        agency.setUpdUserId(loginUser.getId());
		try {
            saveAttachments(req, agency, loginUser, false);
        } catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		AgencyCache.refresh();
        com.yesys.contractor.ContractorCache.refresh();
		return SaveResponse.success(req, "/agency/detail" + buildDetailQuery(req, agency.getId()));
	}

	@RequestMapping(value = "/agency/delete", method = {RequestMethod.POST})
	public String deleteAgency(HttpServletRequest req) throws UnsupportedEncodingException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		AgencyDTO agency = new AgencyDTO();
		agency.setId(req.getParameter("id"));
		agency.setUpdUserId(loginUser.getId());
		agency.setDelYn("Y");
		agencyDAO.update(agency);
        AgencyCache.refresh();
        com.yesys.contractor.ContractorCache.refresh();

		return "redirect:/agency/list" + buildListQuery(req);
	}

	private void saveAttachments(HttpServletRequest req, AgencyDTO agency, UserDTO user, boolean create) throws java.io.IOException {
        java.util.List<org.springframework.web.multipart.MultipartFile> files =
            req instanceof org.springframework.web.multipart.MultipartHttpServletRequest multipart
                ? multipart.getFiles("files") : java.util.Collections.emptyList();
        String[] selected = req.getParameterValues("deleteAttachIds");
        java.util.List<String> deleted = create || selected == null
            ? java.util.Collections.emptyList() : java.util.Arrays.asList(selected);
        attachService.save(AgencyAttachments.target(agency, user, create), files, deleted, user.getId(), req.getParameter("attachmentPurpose"));
    }

    private void normalizeAgency(AgencyDTO agency, HttpServletRequest req) {
		validateAgencyLengths(req);
        agency.setPresidentNm(normalizePresidentField(agency.getPresidentNm()));
        agency.setPresidentPhone(normalizePresidentField(agency.getPresidentPhone()));
		agency.setPointX(readFloat(req.getParameter("pointX")));
		agency.setPointY(readFloat(req.getParameter("pointY")));
		// Attachment IDs are assigned by the attachment service.
	}

	    private void validateAgencyLengths(HttpServletRequest req) {
        for (String field : new String[] {"id", "nm", "phone", "fax", "email", "addr1", "addr2", "addr3"}) {
            String value = req.getParameter(field);
            if (value != null && value.codePointCount(0, value.length()) > 50) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "발주처 아이디, 이름, 연락처, 주소는 각 50자 이내로 입력하세요.");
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

	    private void applyDeletionChange(AgencyDTO agency, UserDTO loginUser, String delYn) {
        agency.setDelYn(null);
        if (!"ADMIN".equals(loginUser.getRoleCd()) || delYn == null) return;
        if (!"Y".equals(delYn) && !"N".equals(delYn)) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "삭제여부는 Y 또는 N이어야 합니다.");
        }
        agency.setDelYn(delYn);
    }
    private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private Float readFloat(String value) {
		if (isBlank(value)) return null;
		try { return Float.valueOf(value.trim()); } catch (NumberFormatException e) { return null; }
	}

	@RequestMapping(value = "/agency/checkIdUnique", method = RequestMethod.GET)
	public ResponseEntity<Map<String, Boolean>> checkIdUnique(HttpServletRequest req) {
		String id = req.getParameter("id");
		boolean isUnique = com.yesys.comm.IdPolicy.isValid(id) && agencyDAO.getDetail(id.trim()) == null;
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

    @RequestMapping(value = "/agency/excel", method = RequestMethod.POST)
    public ResponseEntity<?> exportExcel(@ModelAttribute("agencySearch") AgencyDTO search, HttpServletRequest req) throws java.io.IOException {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));
        com.yesys.comm.ListExcelController.prepareAll(search);
        return com.yesys.comm.ListExcelController.exportList(agencyDAO.getList(search), "agency");
    }
}