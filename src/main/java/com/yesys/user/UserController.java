package com.yesys.user;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.yesys.comm.CommUtil;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class UserController {
	private final UserDAO userDAO = new UserDAO();
    private final com.yesys.attach.AttachService attachService = new com.yesys.attach.AttachService();

	@InitBinder("userForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("id", "loginId", "loginPw", "nm", "phone", "email", "rankCd", "roleCd", "typeCd", "comment", "useYn");
	}

	@RequestMapping(value = "/user/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("userSearch") UserDTO search, HttpServletRequest req, Model model) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));


		return CommUtil.getLoginUser(req).getContextSubPath()+"/user/list";
	}

	@RequestMapping(value = "/user/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("userSearch") UserDTO search, HttpServletRequest req) {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));

		com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), userDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<UserDTO> list = userDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"userList", list,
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

	@RequestMapping(value = "/user/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		UserDTO user = requireUser(id);
		model.addAttribute("user", user);
        model.addAttribute("attachments", attachService.list("user", user == null ? null : user.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/user/detail";
	}

	@RequestMapping(value = "/user/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		return CommUtil.getLoginUser(req).getContextSubPath()+"/user/write";
	}

    @RequestMapping(value = "/user/doWrite", method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("userForm") UserDTO user, HttpServletRequest req) throws UnsupportedEncodingException {
        req.setCharacterEncoding("UTF-8");
        if (!com.yesys.comm.IdPolicy.isValid(req.getParameter("loginId"))) {
            return com.yesys.comm.SaveResponse.validation("invalidId");
        }
        UserDTO loginUser = CommUtil.getLoginUser(req);
        if (loginUser == null) return ResponseEntity.status(401).body(Map.of("message", "로그인 후 다시 시도하세요."));
        String validationError = validateRequiredFields(req, true);
        if (validationError != null) return userValidationError(validationError);
        if (userDAO.getByLoginId(req.getParameter("loginId").trim()) != null) {
            return ResponseEntity.status(409).body(Map.of("message", "이미 사용 중인 아이디입니다."));
        }
        user.setLoginId(user.getLoginId().trim());
        user.setUseYn(Objects.toString(user.getUseYn(), "Y"));
        user.setDelYn("N");
        user.setRegUserId(loginUser.getId());
        try {
            saveAttachments(req, user, loginUser, true);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", Objects.toString(e.getMessage(), "입력 내용을 확인하세요.")));
        } catch (java.io.IOException e) {
            return ResponseEntity.status(500).body(Map.of("message", Objects.toString(e.getMessage(), "첨부파일 저장에 실패했습니다.")));
        }
        UserCache.refresh();
        return ResponseEntity.ok(Map.of("redirectUrl", req.getContextPath() + "/user/list" + buildListQuery(req)));
    }

	@RequestMapping(value = "/user/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		String id = req.getParameter("id");
		UserDTO user = requireUser(id);
		model.addAttribute("user", user);
        model.addAttribute("attachments", attachService.list("user", user == null ? null : user.getId()));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/user/update";
	}

    @RequestMapping(value = "/user/doUpdate", method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("userForm") UserDTO user, HttpServletRequest req) throws UnsupportedEncodingException {
        req.setCharacterEncoding("UTF-8");
        UserDTO loginUser = CommUtil.getLoginUser(req);
        if (loginUser == null) return ResponseEntity.status(401).body(Map.of("message", "로그인 후 다시 시도하세요."));
        String validationError = validateRequiredFields(req, false);
        if (validationError != null) return userValidationError(validationError);
        applyDeletionChange(user, loginUser, req.getParameter("delYn"));
        UserDTO existing = requireUser(user.getId());
        user.setLoginId(existing.getLoginId());
        user.setUpdUserId(loginUser.getId());
        try {
            saveAttachments(req, user, loginUser, false);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", Objects.toString(e.getMessage(), "입력 내용을 확인하세요.")));
        } catch (java.io.IOException e) {
            return ResponseEntity.status(500).body(Map.of("message", Objects.toString(e.getMessage(), "첨부파일 저장에 실패했습니다.")));
        }
        UserCache.refresh();
        return ResponseEntity.ok(Map.of("redirectUrl", req.getContextPath() + "/user/detail" + buildDetailQuery(req, user.getId())));
    }

    private void applyDeletionChange(UserDTO user, UserDTO loginUser, String delYn) {
        user.setDelYn(null);
        if (!"ADMIN".equals(loginUser.getRoleCd()) || delYn == null) return;
        if (!"Y".equals(delYn) && !"N".equals(delYn)) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "삭제여부는 Y 또는 N이어야 합니다.");
        }
        user.setDelYn(delYn);
    }
    private ResponseEntity<Map<String, Object>> userValidationError(String code) {
        String message = switch (code) {
            case "fieldTooLong" -> "입력 항목은 50자 이내로 입력하세요.";
            case "invalidUseYn" -> "사용여부는 Y 또는 N이어야 합니다.";
            case "requiredId" -> "사용자 아이디가 필요합니다.";
            case "requiredLoginId" -> "로그인 ID를 입력하세요.";
            case "requiredLoginPw" -> "로그인 PW를 입력하세요.";
            case "requiredNm" -> "이름을 입력하세요.";
            case "requiredRoleCd" -> "역할을 선택하세요.";
            default -> "입력 내용을 확인하세요.";
        };
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }

	@RequestMapping(value = "/user/delete", method = {RequestMethod.POST})
	public String deleteUser(HttpServletRequest req) throws UnsupportedEncodingException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		UserDTO user = new UserDTO();
		UserDTO existing = requireUser(req.getParameter("id"));
        if (!Objects.equals(loginUser.getLoginId(), existing.getRegUserId())
                && !"ADMIN".equals(loginUser.getRoleCd()) && !"MANAGER".equals(loginUser.getRoleCd())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        }
        user.setId(existing.getId());
		user.setUpdUserId(loginUser.getId());
		user.setDelYn("Y");
		userDAO.update(user);

		UserCache.refresh();
		return "redirect:/user/list" + buildListQuery(req);
	}

	private void saveAttachments(HttpServletRequest req, UserDTO item, UserDTO loginUser, boolean create) throws java.io.IOException {
        java.util.List<org.springframework.web.multipart.MultipartFile> files =
            req instanceof org.springframework.web.multipart.MultipartHttpServletRequest multipart
                ? multipart.getFiles("files") : java.util.Collections.emptyList();
        String[] selected = req.getParameterValues("deleteAttachIds");
        java.util.List<String> deleted = create || selected == null
            ? java.util.Collections.emptyList() : java.util.Arrays.asList(selected);
        attachService.save(UserAttachments.target(item, loginUser, create), files, deleted, loginUser.getId(), req.getParameter("attachmentPurpose"));
    }



	private String validateRequiredFields(HttpServletRequest req, boolean isWrite) {
        for (String field : new String[] {"id", "loginId", "loginPw", "nm", "phone", "email", "rankCd", "roleCd", "typeCd"}) {
            String value = req.getParameter(field);
            if (value != null && value.codePointCount(0, value.length()) > 50) return "fieldTooLong";
        }
		String useYn = req.getParameter("useYn");
        if (useYn != null && !"Y".equals(useYn) && !"N".equals(useYn)) return "invalidUseYn";
		if (!isWrite && isBlank(req.getParameter("id"))) return "requiredId";
		if (isWrite && isBlank(req.getParameter("loginId"))) return "requiredLoginId";
		if (isWrite && isBlank(req.getParameter("loginPw"))) return "requiredLoginPw";
		if (isWrite && isBlank(req.getParameter("roleCd"))) return "requiredRoleCd";
		if (isBlank(req.getParameter("nm"))) return "requiredNm";
		return null;
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	@RequestMapping(value = "/user/checkIdUnique", method = RequestMethod.GET)
	public ResponseEntity<Map<String, Boolean>> checkIdUnique(HttpServletRequest req) {
		String loginId = req.getParameter("loginId");
		boolean isUnique = com.yesys.comm.IdPolicy.isValid(loginId) && userDAO.getByLoginId(loginId.trim()) == null;
		return ResponseEntity.ok(Map.of("isUnique", isUnique));
	}

    private UserDTO requireUser(String id) {
        if (isBlank(id) || id.codePointCount(0, id.length()) > 50) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        UserDTO user = userDAO.getDetail(id);
        if (user == null) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        }
        return user;
    }
	private String buildListQuery(HttpServletRequest req) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
        appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchLoginId", req.getParameter("searchLoginId"));
		appendQuery(query, "searchNm", req.getParameter("searchNm"));
		appendQuery(query, "searchPhone", req.getParameter("searchPhone"));
		appendQuery(query, "searchEmail", req.getParameter("searchEmail"));
		appendQuery(query, "searchRankCd", req.getParameter("searchRankCd"));
		appendQuery(query, "searchRoleCd", req.getParameter("searchRoleCd"));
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
		appendQuery(query, "searchLoginId", req.getParameter("searchLoginId"));
		appendQuery(query, "searchNm", req.getParameter("searchNm"));
		appendQuery(query, "searchPhone", req.getParameter("searchPhone"));
		appendQuery(query, "searchEmail", req.getParameter("searchEmail"));
		appendQuery(query, "searchRankCd", req.getParameter("searchRankCd"));
		appendQuery(query, "searchRoleCd", req.getParameter("searchRoleCd"));
		appendQuery(query, "searchUseYn", req.getParameter("searchUseYn"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private void appendQuery(StringBuilder query, String name, String value) throws UnsupportedEncodingException {
		if (value == null) return;
		if (query.length() > 0) query.append('&');
		query.append(name).append('=').append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
	}

    @RequestMapping(value = "/user/excel", method = RequestMethod.POST)
    public ResponseEntity<?> exportExcel(@ModelAttribute("userSearch") UserDTO search, HttpServletRequest req) throws java.io.IOException {
		search.setSearchUseYn(Objects.toString(search.getSearchUseYn(), "Y"));
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
        com.yesys.comm.ListExcelController.prepareAll(search);
        return com.yesys.comm.ListExcelController.exportList(userDAO.getList(search), "user");
    }
}
