package com.yesys.project;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.server.ResponseStatusException;

import com.yesys.comm.CommUtil;
import com.yesys.comm.SaveResponse;
import com.yesys.user.UserDTO;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ProjectController {
	private final ProjectDAO projectDAO = new ProjectDAO();
	private final com.yesys.attach.AttachService attachService = new com.yesys.attach.AttachService();

	@InitBinder("projectForm")
	public void initWriteBinder(WebDataBinder binder) {
		binder.setAllowedFields("id", "agencyId", "contractorId", "apartId", "addrDetail", "typeCd", "proprietorNm", "proprietorPhone", "chargerNm", "chargerPhone", "constDateFr", "constDateTo", "noisyDate", "completionDateRequest", "completionDateResult", "permitDeadline", "inspectionDeadline", "permitDate", "inspectionDate", "firesafetyDate", "actionCd", "inspectionTargetCd", "processCd", "comment", "runnerId", "runDate");
	}

	@RequestMapping(value = "/project/list", method = {RequestMethod.GET, RequestMethod.POST})
	public String list(@ModelAttribute("projectSearch") ProjectDTO search, HttpServletRequest req, Model model) {
        if (search.getSearchTypeCd() == null) {
            search.setSearchTypeCd(com.yesys.code.CodeCache.getCodeList().stream()
                .filter(code -> "PROJECT_TYPE".equals(code.getGrp()))
                .map(com.yesys.code.CodeDTO::getCd)
                .collect(java.util.stream.Collectors.joining(",")));
        }
		prepareListSearch(search);
        if (search.getSearchProcessCd() == null) search.setSearchProcessCd("WAITING,GOING");

		return CommUtil.getLoginUser(req).getContextSubPath()+"/project/list";
	}

    @RequestMapping(value = "/project/permitlist", method = {RequestMethod.GET, RequestMethod.POST})
    public String permitList(@ModelAttribute("projectSearch") ProjectDTO search, HttpServletRequest req, Model model) {
        prepareListSearch(search);
        if (search.getSearchProcessCd() == null) search.setSearchProcessCd("WAITING,GOING");
        if (search.getSearchTypeCd() == null) search.setSearchTypeCd("PERMIT,INSPECTION");
        return CommUtil.getLoginUser(req).getContextSubPath() + "/project/permitlist";
    }
	@RequestMapping(value = "/project/listContent", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> listContent(@ModelAttribute("projectSearch") ProjectDTO search, HttpServletRequest req) {
		prepareListSearch(search);

		String periodError = validateSearchPeriods(search);
        if (periodError != null) return ResponseEntity.badRequest().body(Map.of("message", periodError));
        com.yesys.comm.PageDTO pageInfo = new com.yesys.comm.PageDTO(search.getPage(), projectDAO.getCount(search), CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
		search.setPage(pageInfo.getPage());
		search.setRecordPerPage(pageInfo.getRecordPerPage());
		List<ProjectDTO> list = projectDAO.getList(search);

		return ResponseEntity.ok(Map.of(
			"projectList", list,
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

	@RequestMapping(value = "/project/detail", method = {RequestMethod.GET, RequestMethod.POST})
	public String detail(HttpServletRequest req, Model model) {
		ProjectDTO key = new ProjectDTO();
		key.setId(req.getParameter("id"));
		ProjectDTO project = projectDAO.getDetail(key);
		model.addAttribute("project", project);
		model.addAttribute("attachments", attachService.list("project", project == null ? null : project.getId(), "DEFAULT"));
        model.addAttribute("drawingAttachments", attachService.list("project", project == null ? null : project.getId(), "DRAWING"));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/project/detail";
	}

    @RequestMapping(value = {"/project/constructionNotice0", "/project/constructionNotice1", "/project/constructionNotice2", "/project/constructionNotice3", "/project/nonFaceConsent1", "/project/nonFaceConsent2"}, method = RequestMethod.GET)
    public String constructionNotice(HttpServletRequest req, Model model) {
        if (CommUtil.getLoginUser(req) == null) return "redirect:/login";
        String id = req.getParameter("id");
        if (id == null || id.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "프로젝트 ID가 필요합니다.");
        ProjectDTO key = new ProjectDTO();
        key.setId(id);
        ProjectDTO project = projectDAO.getDetail(key);
        if (project == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "프로젝트를 찾을 수 없습니다.");
        model.addAttribute("project", project);
        model.addAttribute("noticeAddressParts", noticeAddressParts(project.getAddrDetail()));
        model.addAttribute("consentCopies", "/project/nonFaceConsent2".equals(req.getServletPath()) ? 2 : 1);
        return switch (req.getServletPath()) {
            case "/project/nonFaceConsent1", "/project/nonFaceConsent2" -> "w/project/nonFaceConsent";
            case "/project/constructionNotice1" -> "w/project/constructionNotice1";
            case "/project/constructionNotice2" -> "w/project/constructionNotice2";
            case "/project/constructionNotice3" -> "w/project/constructionNotice3";
            default -> "w/project/constructionNotice0";
        };
    }

    static List<Map<String, Object>> noticeAddressParts(String address) {
        String value = address == null || address.isBlank() ? "-" : address;
        List<Map<String, Object>> parts = new java.util.ArrayList<>();
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("[0-9]+(?=\\s*[동호])").matcher(value);
        int position = 0;
        while (matcher.find()) {
            if (position < matcher.start()) parts.add(Map.of("text", value.substring(position, matcher.start()), "number", false));
            parts.add(Map.of("text", matcher.group(), "number", true));
            position = matcher.end();
        }
        if (position < value.length()) parts.add(Map.of("text", value.substring(position), "number", false));
        return parts;
    }

	@RequestMapping(value = "/project/write", method = RequestMethod.GET)
	public String writeForm(HttpServletRequest req, Model model) {
		return CommUtil.getLoginUser(req).getContextSubPath()+"/project/write";
	}

	@RequestMapping(value = "/project/doWrite", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doWrite(@ModelAttribute("projectForm") ProjectDTO project, HttpServletRequest req) throws IOException {
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		String validationError = validateRequiredFields(req, true);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}

		if (!com.yesys.prprt.PrprtCache.isAgencyEnabled()) project.setAgencyId("");
		normalizeProject(project, req);
		project.setDelYn("N");
        validateRunner(project);
		project.setRegUserId(loginUser.getId());
		try {
			saveAttachments(req, project, loginUser, true);
		} catch (IllegalArgumentException | java.io.IOException e) {
			return SaveResponse.failure(e);
		}
		return SaveResponse.success(req, projectListPath(req) + buildListQuery(req));
	}

	@RequestMapping(value = "/project/update", method = {RequestMethod.GET, RequestMethod.POST})
	public String updateForm(HttpServletRequest req, Model model) {
		ProjectDTO key = new ProjectDTO();
		key.setId(req.getParameter("id"));
		ProjectDTO project = projectDAO.getDetail(key);
		model.addAttribute("project", project);
		model.addAttribute("attachments", attachService.list("project", project == null ? null : project.getId(), "DEFAULT"));
        model.addAttribute("drawingAttachments", attachService.list("project", project == null ? null : project.getId(), "DRAWING"));
		return CommUtil.getLoginUser(req).getContextSubPath()+"/project/update";
	}

	@RequestMapping(value = "/project/doUpdate", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<Map<String, Object>> doUpdate(@ModelAttribute("projectForm") ProjectDTO project, HttpServletRequest req) throws IOException {
		//readKey(req);
		req.setCharacterEncoding("UTF-8");
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) {
			return SaveResponse.unauthorized();
		}
		ProjectDTO key = new ProjectDTO();
        key.setId(project.getId());
        ProjectDTO existing = projectDAO.getDetail(key);
        if (existing == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        String referenceError = validateProjectReferences(existing);
        if (referenceError != null) return SaveResponse.validation(referenceError);
        String validationError = validateRequiredFields(req, false);
		if (validationError != null) {
			return SaveResponse.validation(validationError);
		}
        // These three references are displayed read-only on the update form.
        project.setAgencyId(null);
        project.setContractorId(null);
        project.setApartId(null);
        normalizeProject(project, req);
		validateRunner(project);
        applyDeletionChange(project, loginUser, req.getParameter("delYn"));
        project.setUpdUserId(loginUser.getId());
		try {
			saveAttachments(req, project, loginUser, false);
		} catch (IllegalArgumentException | java.io.IOException e) {
			return SaveResponse.failure(e);
		}
		return SaveResponse.success(req, "/project/detail" + buildDetailQuery(req, project));
	}

	@RequestMapping(value = "/project/delete", method = {RequestMethod.POST})
	public String deleteProject(HttpServletRequest req) throws IOException {
		UserDTO loginUser = CommUtil.getLoginUser(req);
		if (loginUser == null) return "redirect:/login";

		ProjectDTO key = new ProjectDTO();
		key.setId(req.getParameter("id"));
		ProjectDTO project = key;
		project.setUpdUserId(loginUser.getId());
		project.setDelYn("Y");
		projectDAO.update(project);

		return "redirect:" + projectListPath(req) + buildListQuery(req);
	}

    private void validateRunner(ProjectDTO project) {
        String id = project.getRunnerId();
        if (id != null && !id.isBlank() && com.yesys.user.UserCache.getUserList().stream()
                .noneMatch(candidate -> "USER".equals(candidate.getTypeCd()) && id.equals(candidate.getId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수행자를 확인하세요.");
        }
    }
    private void saveAttachments(HttpServletRequest req, ProjectDTO project, UserDTO user, boolean create) throws IOException {
        var multipart = req instanceof org.springframework.web.multipart.MultipartHttpServletRequest value ? value : null;
        java.util.List<org.springframework.web.multipart.MultipartFile> files = multipart == null
            ? java.util.Collections.emptyList() : multipart.getFiles("files");
        java.util.List<org.springframework.web.multipart.MultipartFile> drawings = multipart == null
            ? java.util.Collections.emptyList() : multipart.getFiles("drawingFiles");
        boolean permit = java.util.Arrays.stream(Objects.toString(project.getTypeCd(), "").split(","))
            .anyMatch("PERMIT"::equals);
        String[] selected = req.getParameterValues("deleteAttachIds");
        String[] selectedDrawings = req.getParameterValues("deleteDrawingAttachIds");
        if (!permit && (drawings.stream().anyMatch(file -> file.getOriginalFilename() != null
                && !file.getOriginalFilename().isBlank()) || selectedDrawings != null)) {
            throw new IllegalArgumentException("도면파일은 행위허가 유형에서만 변경할 수 있습니다.");
        }
        java.util.List<String> deleted = create || selected == null
            ? java.util.Collections.emptyList() : java.util.Arrays.asList(selected);
        java.util.List<String> deletedDrawings = create || selectedDrawings == null
            ? java.util.Collections.emptyList() : java.util.Arrays.asList(selectedDrawings);
        String purpose = req.getParameter("attachmentPurpose");
        if (purpose != null && !purpose.isBlank() && !"DEFAULT".equals(purpose)) {
            throw new IllegalArgumentException("일반 첨부파일의 용도가 올바르지 않습니다.");
        }
        java.util.List<com.yesys.attach.AttachService.UploadGroup> groups = new java.util.ArrayList<>();
        groups.add(new com.yesys.attach.AttachService.UploadGroup("DEFAULT", files, deleted));
        if (permit) {
            String drawingPurpose = req.getParameter("drawingAttachmentPurpose");
            if (drawingPurpose == null || drawingPurpose.isBlank()) drawingPurpose = "DRAWING";
            if (!"DRAWING".equals(drawingPurpose)) {
                throw new IllegalArgumentException("도면파일의 용도가 올바르지 않습니다.");
            }
            groups.add(new com.yesys.attach.AttachService.UploadGroup(drawingPurpose, drawings, deletedDrawings));
        }
        attachService.saveGroups(ProjectAttachments.target(project, user, create), groups, user.getId());
    }
	private void normalizeProject(ProjectDTO project, HttpServletRequest req) {
        if (project.getInspectionTargetCd() != null && project.getInspectionTargetCd().codePointCount(0, project.getInspectionTargetCd().length()) > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사용검사대상 코드는 쉼표를 포함하여 50자 이내로 선택하세요.");
        }
        if (com.yesys.prprt.PrprtCache.isAgencyEnabled() && project.getAgencyId() != null) {
            com.yesys.agency.AgencyDTO agency = new com.yesys.agency.AgencyDAO().getDetail(project.getAgencyId());
            if (agency == null || !"Y".equals(agency.getUseYn()) || !"N".equals(agency.getDelYn())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사용 가능한 발주처를 발주처로 선택하세요.");
            }
        }
//		project.setId(project.getId());
//		project.setAgencyId(project.getAgencyId());
//		project.setContractorId(project.getContractorId());
//		project.setApartId(project.getApartId());
//		project.setAddrDetail(project.getAddrDetail());
//		project.setTypeCd(project.getTypeCd());
//		project.setProprietorNm(project.getProprietorNm());
//		project.setProprietorPhone(project.getProprietorPhone());
//		project.setChargerNm(project.getChargerNm());
//		project.setChargerPhone(project.getChargerPhone());
		project.setConstDateFr(Objects.toString(project.getConstDateFr(), "").replaceAll("[-T: ]", ""));
		project.setConstDateTo(Objects.toString(project.getConstDateTo(), "").replaceAll("[-T: ]", ""));
		if (req.getParameter("constDateFr") != null || req.getParameter("constDateTo") != null) {
			String from = constructionDateIso(project.getConstDateFr());
			String to = constructionDateIso(project.getConstDateTo());
			java.util.Map<String, Integer> days = ProjectDayCalculator.calculate(from, to);
			project.setConstDays(days.get("constDays"));
			project.setWorkDays(days.get("workDays"));
		}
//		project.setNoisyDate(project.getNoisyDate());
		project.setCompletionDateRequest(normalizeCompletionDate(project.getCompletionDateRequest()));
		project.setCompletionDateResult(normalizeCompletionDate(project.getCompletionDateResult()));
        project.setRunDate(normalizeDeadlineDate(project.getRunDate(), "수행일자"));
        project.setPermitDate(normalizeDeadlineDate(project.getPermitDate(), "허가처리일"));
        project.setFiresafetyDate(normalizeDeadlineDate(project.getFiresafetyDate(), "방화시설설치일"));
        project.setInspectionDate(normalizeDeadlineDate(project.getInspectionDate(), "검사처리일"));
        project.setPermitDeadline(normalizeDeadlineDate(project.getPermitDeadline(), "허가처리기한"));
        project.setInspectionDeadline(normalizeDeadlineDate(project.getInspectionDeadline(), "검사처리기한"));
//		project.setActionCd(project.getActionCd());
//		project.setProcessCd(project.getProcessCd());

	}

//	private String readLimitedField(HttpServletRequest req, String name, int maxLength) {
//		return normalizeLimitedField(req.getParameter(name), name, maxLength);
//	}

//	private String normalizeLimitedField(String value, String name, int maxLength) {
//		if (value == null) return null;
//		value = value.trim();
//		if (value.codePointCount(0, value.length()) > maxLength) {
//			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " must be at most " + maxLength + " characters");
//		}
//		return value;
//	}

	private String constructionDateIso(String value) {
		if (value == null || value.isEmpty()) return "";
		try {
			return java.time.LocalDate.parse(value, java.time.format.DateTimeFormatter.BASIC_ISO_DATE).toString();
		} catch (java.time.DateTimeException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "공사일자를 확인하세요.");
		}
	}
    private String normalizeDeadlineDate(String value, String label) {
        if (value == null) return null;
        value = value.trim();
        if (value.isEmpty()) return "";
        try {
            if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                throw new java.time.DateTimeException("Invalid date format");
            }
            return java.time.LocalDate.parse(value).format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        } catch (java.time.DateTimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + "을 올바른 날짜로 입력하세요.");
        }
    }
	private String normalizeCompletionDate(String value) {
		if (value == null) return null;
		value = value.trim();
		if (value.isEmpty()) return "";
		try {
			if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
				throw new java.time.DateTimeException("Invalid date format");
			}
			return java.time.LocalDate.parse(value).format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
		} catch (java.time.DateTimeException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid completion date (YYYY-MM-DD)");
		}
	}

	    private String validateProjectReferences(ProjectDTO project) {
        if (com.yesys.prprt.PrprtCache.isAgencyEnabled() && isBlank(project.getAgencyId())) return "requiredAgencyId";
        if (isBlank(project.getContractorId())) return "requiredContractorId";
        if (isBlank(project.getApartId())) return "requiredApartId";
        return null;
    }
    private String validateRequiredFields(HttpServletRequest req, boolean isWrite) {
		if ((isWrite || req.getParameter("contractorId") != null) && isBlank(req.getParameter("contractorId"))) return "requiredContractorId";
		if (com.yesys.prprt.PrprtCache.isAgencyEnabled() && (isWrite || req.getParameter("agencyId") != null) && isBlank(req.getParameter("agencyId"))) return "requiredAgencyId";
		if ((isWrite || req.getParameter("apartId") != null) && isBlank(req.getParameter("apartId"))) return "requiredApartId";
		if (isBlank(req.getParameter("runnerId"))) return "requiredRunnerId";
		if (isBlank(req.getParameter("addrDetail"))) return "requiredAddrDetail";
        if (isBlank(req.getParameter("typeCd")) || java.util.Arrays.stream(req.getParameter("typeCd").split(",")).allMatch(this::isBlank)) return "requiredTypeCd";
		return null;
	}

	    private void applyDeletionChange(ProjectDTO project, UserDTO loginUser, String delYn) {
        project.setDelYn(null);
        if (!"ADMIN".equals(loginUser.getRoleCd()) || delYn == null) return;
        if (!"Y".equals(delYn) && !"N".equals(delYn)) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "삭제여부는 Y 또는 N이어야 합니다.");
        }
        project.setDelYn(delYn);
    }
    private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

//	private String encode(String value) {
//		return java.net.URLEncoder.encode(value == null ? "" : value, java.nio.charset.StandardCharsets.UTF_8);
//	}

//	private ProjectDTO readKey(HttpServletRequest req) {
//		if (isBlank(req.getParameter("id"))) {
//			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing record key");
//		}
//		ProjectDTO key = new ProjectDTO();
//		key.setId(req.getParameter("id"));
//		return key;
//	}


    private String projectListPath(HttpServletRequest req) {
        return "Y".equals(req.getParameter("searchPermitList")) ? "/project/permitlist" : "/project/list";
    }
	private String buildListQuery(HttpServletRequest req) throws IOException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
		appendQuery(query, "searchPermitList", req.getParameter("searchPermitList"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
		appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchAgencyNm", req.getParameter("searchAgencyNm"));
		appendQuery(query, "searchContractorNm", req.getParameter("searchContractorNm"));
		appendQuery(query, "searchApartNm", req.getParameter("searchApartNm"));
		appendQuery(query, "searchRunnerId", req.getParameter("searchRunnerId"));
		appendQuery(query, "searchAgencyId", req.getParameter("searchAgencyId"));
		appendQuery(query, "searchContractorId", req.getParameter("searchContractorId"));
		appendQuery(query, "searchApartId", req.getParameter("searchApartId"));
		appendQuery(query, "searchAddrDetail", req.getParameter("searchAddrDetail"));
		appendQuery(query, "searchTypeCd", req.getParameter("searchTypeCd"));
		appendQuery(query, "searchConstDateFr", req.getParameter("searchConstDateFr"));
		appendQuery(query, "searchConstDateTo", req.getParameter("searchConstDateTo"));
		appendQuery(query, "searchConstDateFrEnd", req.getParameter("searchConstDateFrEnd"));
        appendQuery(query, "searchConstDateToEnd", req.getParameter("searchConstDateToEnd"));
        appendQuery(query, "searchPermitDeadline", req.getParameter("searchPermitDeadline"));
        appendQuery(query, "searchPermitDeadlineEnd", req.getParameter("searchPermitDeadlineEnd"));
        appendQuery(query, "searchInspectionDeadline", req.getParameter("searchInspectionDeadline"));
        appendQuery(query, "searchInspectionDeadlineEnd", req.getParameter("searchInspectionDeadlineEnd"));
        appendQuery(query, "searchNoisyDate", req.getParameter("searchNoisyDate"));
		appendQuery(query, "searchProcessCd", req.getParameter("searchProcessCd"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String buildDetailQuery(HttpServletRequest req, ProjectDTO project) throws IOException {
		StringBuilder query = new StringBuilder();
		appendQuery(query, "id", project.getId());
		appendQuery(query, "page", req.getParameter("page"));
        appendQuery(query, "recordPerPage", req.getParameter("recordPerPage"));
		appendQuery(query, "searchPermitList", req.getParameter("searchPermitList"));
        appendQuery(query, "sortField", req.getParameter("sortField"));
		appendQuery(query, "sortDirection", req.getParameter("sortDirection"));
		appendQuery(query, "searchAgencyNm", req.getParameter("searchAgencyNm"));
		appendQuery(query, "searchContractorNm", req.getParameter("searchContractorNm"));
		appendQuery(query, "searchApartNm", req.getParameter("searchApartNm"));
		appendQuery(query, "searchRunnerId", req.getParameter("searchRunnerId"));
		appendQuery(query, "searchAgencyId", req.getParameter("searchAgencyId"));
		appendQuery(query, "searchContractorId", req.getParameter("searchContractorId"));
		appendQuery(query, "searchApartId", req.getParameter("searchApartId"));
		appendQuery(query, "searchAddrDetail", req.getParameter("searchAddrDetail"));
		appendQuery(query, "searchTypeCd", req.getParameter("searchTypeCd"));
		appendQuery(query, "searchConstDateFr", req.getParameter("searchConstDateFr"));
		appendQuery(query, "searchConstDateTo", req.getParameter("searchConstDateTo"));
		appendQuery(query, "searchConstDateFrEnd", req.getParameter("searchConstDateFrEnd"));
        appendQuery(query, "searchConstDateToEnd", req.getParameter("searchConstDateToEnd"));
        appendQuery(query, "searchPermitDeadline", req.getParameter("searchPermitDeadline"));
        appendQuery(query, "searchPermitDeadlineEnd", req.getParameter("searchPermitDeadlineEnd"));
        appendQuery(query, "searchInspectionDeadline", req.getParameter("searchInspectionDeadline"));
        appendQuery(query, "searchInspectionDeadlineEnd", req.getParameter("searchInspectionDeadlineEnd"));
        appendQuery(query, "searchNoisyDate", req.getParameter("searchNoisyDate"));
		appendQuery(query, "searchProcessCd", req.getParameter("searchProcessCd"));
		appendQuery(query, "searchDelYn", req.getParameter("searchDelYn"));
		return query.length() == 0 ? "" : "?" + query;
	}

	private String validateSearchPeriods(ProjectDTO search) {
        String[][] periods = {
            {search.getSearchConstDateFr(), search.getSearchConstDateFrEnd()},
            {search.getSearchConstDateTo(), search.getSearchConstDateToEnd()},
            {search.getSearchPermitDeadline(), search.getSearchPermitDeadlineEnd()},
            {search.getSearchInspectionDeadline(), search.getSearchInspectionDeadlineEnd()}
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

    private void appendQuery(StringBuilder query, String name, String value) throws IOException {
		if (value == null) return;
		if (query.length() > 0) query.append('&');
		query.append(name).append('=').append(enc(value));
	}

	private String enc(String value) throws IOException {
		return java.net.URLEncoder.encode(value == null ? "" : value, java.nio.charset.StandardCharsets.UTF_8);
	}

    private void prepareListSearch(ProjectDTO search) {
        search.setSearchDelYn(Objects.toString(search.getSearchDelYn(), "N"));
        // Missing or empty status selections must remain empty for content and exports.
    }
    @RequestMapping(value = "/project/excel", method = RequestMethod.POST)
    public ResponseEntity<?> exportExcel(@ModelAttribute("projectSearch") ProjectDTO search, HttpServletRequest req) throws java.io.IOException {
		prepareListSearch(search);

		String periodError = validateSearchPeriods(search);
        if (periodError != null) return ResponseEntity.badRequest().body(Map.of("message", periodError));
        com.yesys.comm.ListExcelController.prepareAll(search);
        return com.yesys.comm.ListExcelController.exportList(projectDAO.getList(search), "project");
    }
}
