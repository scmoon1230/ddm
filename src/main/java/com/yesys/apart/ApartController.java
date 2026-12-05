package com.yesys.apart;

import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.util.Map;
import java.util.Objects;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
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
public class ApartController {
	private final ApartDAO apartDAO = new ApartDAO();
    private final com.yesys.attach.AttachService attachService = new com.yesys.attach.AttachService();

	@InitBinder("apartForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("id", "nm", "addr1", "addr2", "addr3", "phone", "fax", "email", "officeLoc", "comment", "useYn");
	}

	@RequestMapping(value = "/apart/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("apartSearch") ApartDTO search, HttpServletRequest req, Model model) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));

		return CommUtil.getLoginUser(req).getContextSubPath()+"/apart/list";
	}

	@RequestMapping(value = "/apart/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("apartSearch") ApartDTO search, HttpServletRequest req) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));
		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), apartDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<ApartDTO> list = apartDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"apartList", list,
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

	@RequestMapping(value = "/apart/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		ApartDTO apart = apartDAO.getDetail(id);
		model.addAttribute("apart", apart);
        model.addAttribute("attachments", attachService.list("apart", apart == null ? null : apart.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/apart/detail";
	}

	@RequestMapping(value = "/apart/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		BigInteger maxNumber = BigInteger.ZERO;
		for (String id : apartDAO.getAutoIdList()) {
			if (id != null && id.matches("a0[0-9]*")) {
				maxNumber = maxNumber.max(new BigInteger(id.substring(1)));
			}
		}
		String nextNumber = maxNumber.add(BigInteger.ONE).toString();
		String nextId = "a" + "0".repeat(Math.max(0, 5 - nextNumber.length())) + nextNumber;
		model.addAttribute("nextApartId", nextId);

		return CommUtil.getLoginUser(req).getContextSubPath()+"/apart/write";
	}

	@RequestMapping(value = "/apart/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("apartForm") ApartDTO apart, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
        if (!com.yesys.comm.IdPolicy.isValid(req.getParameter("id"))) {
            return com.yesys.comm.SaveResponse.validation("invalidId");
        }
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}
		if (apartDAO.getDetail(req.getParameter("id")) != null) {
			return SaveResponse.validation("duplicateId");
		}

		normalizeApart(apart, req);
		apart.setDelYn("N");
		apart.setRegUserId(loginUser.getId());
		try {
            saveAttachments(req, apart, loginUser, true);
        } catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		ApartCache.refresh();
		return SaveResponse.success(req, "/apart/list" + buildListQuery(req));
	}

	@RequestMapping(value = "/apart/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		ApartDTO apart = apartDAO.getDetail(id);
		model.addAttribute("apart", apart);
        model.addAttribute("attachments", attachService.list("apart", apart == null ? null : apart.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/apart/update";
	}

	@RequestMapping(value = "/apart/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("apartForm") ApartDTO apart, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		normalizeApart(apart, req);
		applyDeletionChange(apart, loginUser, req.getParameter("delYn"));
        apart.setUpdUserId(loginUser.getId());
		try {
            saveAttachments(req, apart, loginUser, false);
        } catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		ApartCache.refresh();
		return SaveResponse.success(req, "/apart/detail" + buildDetailQuery(req, apart.getId()));
	}

	@RequestMapping(value = "/apart/delete", method = {RequestMethod.POST})
	public String deleteApart(HttpServletRequest req) throws UnsupportedEncodingException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		ApartDTO apart = new ApartDTO();
		apart.setId(req.getParameter("id"));
		apart.setUpdUserId(loginUser.getId());
		apart.setDelYn("Y");
		apartDAO.update(apart);

		ApartCache.refresh();
		return "redirect:/apart/list" + buildListQuery(req);
	}

	private void saveAttachments(HttpServletRequest req, ApartDTO apart, UserDTO user, boolean create) throws java.io.IOException {
        java.util.List<org.springframework.web.multipart.MultipartFile> files =
            req instanceof org.springframework.web.multipart.MultipartHttpServletRequest multipart
                ? multipart.getFiles("files") : java.util.Collections.emptyList();
        String[] selected = req.getParameterValues("deleteAttachIds");
        java.util.List<String> deleted = create || selected == null
            ? java.util.Collections.emptyList() : java.util.Arrays.asList(selected);
        attachService.save(ApartAttachments.target(apart, user, create), files, deleted, user.getId(), req.getParameter("attachmentPurpose"));
    }

    private void normalizeApart(ApartDTO apart, HttpServletRequest req) {
		apart.setPointX(readFloat(req.getParameter("pointX")));
		apart.setPointY(readFloat(req.getParameter("pointY")));
	}

	private String validateRequiredFields(HttpServletRequest req) {
		if (isBlank(req.getParameter("id"))) return "requiredId";
		if (isBlank(req.getParameter("nm"))) return "requiredNm";
		for (String field : new String[] {"id", "nm", "phone", "fax", "email", "officeLoc", "addr1", "addr2", "addr3"}) {
			String value = req.getParameter(field);
			if (value != null && value.codePointCount(0, value.length()) > 50) return "fieldTooLong";
		}
		return null;
	}

	    private void applyDeletionChange(ApartDTO apart, UserDTO loginUser, String delYn) {
        apart.setDelYn(null);
        if (!"ADMIN".equals(loginUser.getRoleCd()) || delYn == null) return;
        if (!"Y".equals(delYn) && !"N".equals(delYn)) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "삭제여부는 Y 또는 N이어야 합니다.");
        }
        apart.setDelYn(delYn);
    }
    private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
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


	@RequestMapping(value = "/apart/checkIdUnique", method = RequestMethod.GET)
	public ResponseEntity<Map<String, Boolean>> checkIdUnique(HttpServletRequest req) {
		String id = req.getParameter("id");
		boolean isUnique = com.yesys.comm.IdPolicy.isValid(id) && apartDAO.getDetail(id.trim()) == null;
		return ResponseEntity.ok(Map.of("isUnique", isUnique));
	}

	private Float readFloat(String value) {
		if (isBlank(value)) return null;
		try { return Float.valueOf(value.trim()); } catch (NumberFormatException e) { return null; }
	}

    @RequestMapping(value = "/apart/excel", method = RequestMethod.POST)
    public ResponseEntity<?> exportExcel(@ModelAttribute("apartSearch") ApartDTO search, HttpServletRequest req) throws java.io.IOException {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
		//search.setOrderBy(Objects.toString(search.getOrderBy(), ""));
        com.yesys.comm.ListExcelController.prepareAll(search);
        return com.yesys.comm.ListExcelController.exportList(apartDAO.getList(search), "apart");
    }
}
