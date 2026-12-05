package com.yesys.projectrun;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.yesys.comm.CommUtil;
import com.yesys.comm.SaveResponse;
import com.yesys.project.ProjectDAO;
import com.yesys.project.ProjectDTO;
import com.yesys.user.UserDTO;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ProjectRunController {
	private final ProjectDAO projectDAO = new ProjectDAO();
	private final ProjectRunDAO projectRunDAO = new ProjectRunDAO();
	private final com.yesys.attach.AttachService attachService = new com.yesys.attach.AttachService();

	@InitBinder("projectRunForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("projectId", "runSeq", "runDate", "userId", "runCd", "comment");
	}

	@RequestMapping(value = "/projectRun/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("projectRunSearch") ProjectRunDTO search, HttpServletRequest req, Model model) {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";
		prepareListSearch(search, loginUser);
        if (search.getSearchRunCd() == null) search.setSearchRunCd("WAITING,GOING");
		return loginUser.getContextSubPath() + "/projectrun/list";
	}

	@RequestMapping(value = "/projectRun/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("projectRunSearch") ProjectRunDTO search, HttpServletRequest req) {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		prepareListSearch(search, loginUser);
		String periodError = validateSearchPeriods(search);
        if (periodError != null) return ResponseEntity.badRequest().body(Map.of("message", periodError));
        com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), projectRunDAO.getCount(search), loginUser.getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<ProjectRunDTO> list = projectRunDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"projectRunList", list,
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

	private void prepareListSearch(ProjectRunDTO search, UserDTO loginUser) {
		if ("RUNNER".equalsIgnoreCase(loginUser.getRoleCd())) search.setSearchUserId(loginUser.getId());
		search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
	}

	@RequestMapping(value = "/projectRun/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {

		ProjectRunDTO key = new ProjectRunDTO();
		key.setProjectId(req.getParameter("projectId"));
		key.setRunSeq(req.getParameter("runSeq"));
		ProjectRunDTO projectRun = projectRunDAO.getDetail(key);
		model.addAttribute("projectRun", projectRun);
		model.addAttribute("attachments", attachService.list("project_run", projectRun == null ? null : projectRun.getProjectId() + ":" + projectRun.getRunSeq()));

		ProjectDTO key2 = new ProjectDTO();
		key2.setId(req.getParameter("projectId"));
		ProjectDTO project = projectDAO.getDetail(key2);
		model.addAttribute("project", project);
		model.addAttribute("attachmentsPrjt", attachService.list("project", project == null ? null : project.getId(), "DEFAULT"));

		return CommUtil.getLoginUser(req).getContextSubPath() + "/projectrun/detail";
	}

	@RequestMapping(value = "/projectRun/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
        model.addAttribute("projectRunContractorList", new com.yesys.contractor.ContractorDAO().getProjectRunContractorList());
        if (!isBlank(req.getParameter("projectId"))) {
            com.yesys.project.ProjectDTO key = new com.yesys.project.ProjectDTO();
            key.setId(req.getParameter("projectId"));
            com.yesys.project.ProjectDTO project = new com.yesys.project.ProjectDAO().getDetail(key);
            if (project == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
            model.addAttribute("selectedProject", project);
        }
		return CommUtil.getLoginUser(req).getContextSubPath() + "/projectrun/write";
	}

	@RequestMapping(value = "/projectRun/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("projectRunForm") ProjectRunDTO projectRun, HttpServletRequest req) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req, true);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		normalizeProjectRun(projectRun, req);
		projectRun.setDelYn("N");
		projectRun.setRegUserId(loginUser.getId());
		try {
			saveAttachments(req, projectRun, loginUser, true);
		} catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		return SaveResponse.success(req, "/projectRun/list" + buildListQuery(req));
	}

	@RequestMapping(value = "/projectRun/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		ProjectRunDTO key = new ProjectRunDTO();
		key.setProjectId(req.getParameter("projectId"));
		key.setRunSeq(req.getParameter("runSeq"));
		ProjectRunDTO projectRun = projectRunDAO.getDetail(key);
		model.addAttribute("projectRun", projectRun);
		model.addAttribute("attachments", attachService.list("project_run", projectRun == null ? null : projectRun.getProjectId() + ":" + projectRun.getRunSeq()));
		return CommUtil.getLoginUser(req).getContextSubPath() + "/projectrun/update";
	}

	@RequestMapping(value = "/projectRun/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("projectRunForm") ProjectRunDTO projectRun, HttpServletRequest req) throws IOException {
		//readKey(req);
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req, false);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		normalizeProjectRun(projectRun, req);
		applyDeletionChange(projectRun, loginUser, req.getParameter("delYn"));
        projectRun.setUpdUserId(loginUser.getId());
		try {
			saveAttachments(req, projectRun, loginUser, false);
		} catch (IllegalArgumentException | java.io.IOException e) {
            return SaveResponse.failure(e);
        }
		return SaveResponse.success(req, "/projectRun/detail" + buildDetailQuery(req, projectRun));
	}

	@RequestMapping(value = "/projectRun/delete", method = {RequestMethod.POST})
	public String deleteProjectRun(HttpServletRequest req) throws UnsupportedEncodingException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		ProjectRunDTO key = new ProjectRunDTO();
		key.setProjectId(req.getParameter("projectId"));
		key.setRunSeq(req.getParameter("runSeq"));
		ProjectRunDTO projectRun = key;
		projectRun.setUpdUserId(loginUser.getId());
		projectRun.setDelYn("Y");
		projectRunDAO.update(projectRun);

		return "redirect:/projectRun/list" + buildListQuery(req);
	}

	private void saveAttachments(HttpServletRequest req, ProjectRunDTO projectRun, UserDTO user, boolean create) throws IOException {
		java.util.List<org.springframework.web.multipart.MultipartFile> files =
			req instanceof org.springframework.web.multipart.MultipartHttpServletRequest multipart
				? multipart.getFiles("files") : java.util.Collections.emptyList();
		String[] selected = req.getParameterValues("deleteAttachIds");
		java.util.List<String> deleted = create || selected == null
			? java.util.Collections.emptyList() : java.util.Arrays.asList(selected);
		attachService.save(ProjectRunAttachments.target(projectRun, user, create), files, deleted, user.getId(), req.getParameter("attachmentPurpose"));
	}

	private void normalizeProjectRun(ProjectRunDTO projectRun, HttpServletRequest req) {
		projectRun.setRunDate(Objects.toString(projectRun.getRunDate(),"").replaceAll("[-T: ]", ""));
		projectRun.setRunCd(Objects.toString(projectRun.getRunCd(), ""));
	}

	private String validateRequiredFields(HttpServletRequest req, boolean isWrite) {
		if ((isWrite || req.getParameter("contractorId") != null) && isBlank(req.getParameter("contractorId"))) return "requiredContractorId";
		if ((isWrite || req.getParameter("apartId") != null) && isBlank(req.getParameter("apartId"))) return "requiredApartId";
		if ((isWrite || req.getParameter("projectId") != null) && isBlank(req.getParameter("projectId"))) return "requiredProjectId";
		if (isBlank(req.getParameter("userId"))) return "requiredUserId";
		//if (isBlank(req.getParameter("userId"))) return "requiredUserId";
		return null;
	}

	    private void applyDeletionChange(ProjectRunDTO projectRun, UserDTO loginUser, String delYn) {
        projectRun.setDelYn(null);
        if (!"ADMIN".equals(loginUser.getRoleCd()) || delYn == null) return;
        if (!"Y".equals(delYn) && !"N".equals(delYn)) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "삭제여부는 Y 또는 N이어야 합니다.");
        }
        projectRun.setDelYn(delYn);
    }
    private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

//	private String encode(String value) {
//		return java.net.URLEncoder.encode(value == null ? "" : value, java.nio.charset.StandardCharsets.UTF_8);
//	}

//	private ProjectRunDTO readKey(HttpServletRequest req) {
//		if (isBlank(req.getParameter("projectId")) || isBlank(req.getParameter("runSeq"))) {
//			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing record key");
//		}
//		ProjectRunDTO key = new ProjectRunDTO();
//		key.setProjectId(req.getParameter("projectId"));
//		key.setRunSeq(req.getParameter("runSeq"));
//		return key;
//	}

//	}

	private String buildListQuery(HttpServletRequest req) throws UnsupportedEncodingException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
		appendQuery(query, "sortField", req.getParameter("sortField"));
		appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchApartId", req.getParameter("searchApartId"));
		appendQuery(query, "searchApartNm", req.getParameter("searchApartNm"));
		appendQuery(query, "searchContractorNm", req.getParameter("searchContractorNm"));
		appendQuery(query, "searchContractorId", req.getParameter("searchContractorId"));
		appendQuery(query, "searchRunDate", req.getParameter("searchRunDate"));
		appendQuery(query, "searchRunDateEnd", req.getParameter("searchRunDateEnd"));
        appendQuery(query, "searchConstDateFr", req.getParameter("searchConstDateFr"));
        appendQuery(query, "searchConstDateFrEnd", req.getParameter("searchConstDateFrEnd"));
        appendQuery(query, "searchConstDateTo", req.getParameter("searchConstDateTo"));
        appendQuery(query, "searchConstDateToEnd", req.getParameter("searchConstDateToEnd"));
        appendQuery(query, "searchUserId", req.getParameter("searchUserId"));
		appendQuery(query, "searchRunCd", req.getParameter("searchRunCd"));
		appendQuery(query, "searchComment", req.getParameter("searchComment"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String buildDetailQuery(HttpServletRequest req, ProjectRunDTO projectRun) throws IOException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "projectId", projectRun.getProjectId());
		appendQuery(query, "runSeq", projectRun.getRunSeq());
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
		appendQuery(query, "sortField", req.getParameter("sortField"));
		appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchApartId", req.getParameter("searchApartId"));
		appendQuery(query, "searchApartNm", req.getParameter("searchApartNm"));
		appendQuery(query, "searchContractorNm", req.getParameter("searchContractorNm"));
		appendQuery(query, "searchContractorId", req.getParameter("searchContractorId"));
		appendQuery(query, "searchRunDate", req.getParameter("searchRunDate"));
		appendQuery(query, "searchRunDateEnd", req.getParameter("searchRunDateEnd"));
        appendQuery(query, "searchConstDateFr", req.getParameter("searchConstDateFr"));
        appendQuery(query, "searchConstDateFrEnd", req.getParameter("searchConstDateFrEnd"));
        appendQuery(query, "searchConstDateTo", req.getParameter("searchConstDateTo"));
        appendQuery(query, "searchConstDateToEnd", req.getParameter("searchConstDateToEnd"));
        appendQuery(query, "searchUserId", req.getParameter("searchUserId"));
		appendQuery(query, "searchRunCd", req.getParameter("searchRunCd"));
		appendQuery(query, "searchComment", req.getParameter("searchComment"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String validateSearchPeriods(ProjectRunDTO search) {
        String[][] periods = {
            {search.getSearchRunDate(), search.getSearchRunDateEnd()},
            {search.getSearchConstDateFr(), search.getSearchConstDateFrEnd()},
            {search.getSearchConstDateTo(), search.getSearchConstDateToEnd()}
        };
        for (String[] period : periods) {
            try {
                for (String date : period) {
                    if (date != null && !date.isEmpty()) java.time.LocalDate.parse(date);
                }
            } catch (java.time.format.DateTimeParseException error) {
                return "검색 날짜를 올바르게 입력하세요.";
            }
            if (period[0] != null && !period[0].isEmpty() && period[1] != null && !period[1].isEmpty()
                    && period[0].compareTo(period[1]) > 0) return "검색 기간의 종료일은 시작일 이후여야 합니다.";
        }
        return null;
    }

    private void appendQuery(StringBuilder query, String name, String value) throws UnsupportedEncodingException {
		if (value == null) return;
		if (query.length() > 0) query.append('&');
		query.append(name).append('=').append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
	}

    @RequestMapping(value = "/projectRun/excel", method = RequestMethod.POST)
    public ResponseEntity<?> exportExcel(@ModelAttribute("projectRunSearch") ProjectRunDTO search, HttpServletRequest req) throws java.io.IOException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		prepareListSearch(search, loginUser);
		String periodError = validateSearchPeriods(search);
        if (periodError != null) return ResponseEntity.badRequest().body(Map.of("message", periodError));
        com.yesys.comm.ListExcelController.prepareAll(search);
        return com.yesys.comm.ListExcelController.exportList(projectRunDAO.getList(search), "projectrun");
    }
}
