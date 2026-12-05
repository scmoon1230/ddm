package com.yesys.api;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.yesys.apart.ApartDAO;
import com.yesys.apart.ApartDTO;
import com.yesys.contractor.ContractorDAO;
import com.yesys.contractor.ContractorDTO;
import com.yesys.project.ProjectDAO;
import com.yesys.project.ProjectDTO;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin(origins = "*") // 프론트엔드(Vanilla JS)와의 CORS 이슈 방지
public class ApiController {
    @RequestMapping(value = "/api/projectDays", method = RequestMethod.GET)
    public ResponseEntity<Map<String, Object>> projectDays(HttpServletRequest req) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.putAll(com.yesys.project.ProjectDayCalculator.calculate(req.getParameter("from"), req.getParameter("to")));
            return ResponseEntity.ok(response);
        } catch (org.springframework.web.server.ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        }
    }

	    @RequestMapping(value = "/api/agencyList", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Map<String, Object>> agencyList() {
        return ResponseEntity.ok(Map.of("message", "success",
            "list", com.yesys.agency.AgencyCache.getAgencyList()));
    }
    private final ContractorDAO contractorDAO = new ContractorDAO();
	private final ApartDAO apartDAO = new ApartDAO();
	private final ProjectDAO projectDAO = new ProjectDAO();

	@RequestMapping(value = "/api/contractorList", method = {RequestMethod.GET, RequestMethod.POST})
	public ResponseEntity<Map<String, Object>> contractorList(HttpServletRequest req, Model model) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");

		ContractorDTO contractorDTO = new ContractorDTO();
		contractorDTO.setPage(1);
		contractorDTO.setRecordPerPage(9999);
		//contractorDTO.setOrderBy("cmpn.nm");
		contractorDTO.setSortField("nm");
		contractorDTO.setSearchAgencyId(req.getParameter("searchAgencyId"));
		contractorDTO.setSearchUseYn("Y");
		contractorDTO.setSearchDelYn("N");
		List<ContractorDTO> list = contractorDAO.getList(contractorDTO);

		Map<String, Object> response = new HashMap<>();
        response.put("message", "success");
        response.put("list", list);

        return ResponseEntity.ok(response); // 200 OK
	}

	@RequestMapping(value = "/api/apartList", method = {RequestMethod.GET, RequestMethod.POST})
	public ResponseEntity<Map<String, Object>> apartList(HttpServletRequest req, Model model) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");

		ApartDTO apartDTO = new ApartDTO();
		apartDTO.setPage(1);
		apartDTO.setRecordPerPage(9999);
		//apartDTO.setOrderBy("apt.nm");
		apartDTO.setSortField("nm");
		apartDTO.setSearchContractorId(req.getParameter("searchContractorId"));
		apartDTO.setSearchProcessCd(req.getParameter("searchProcessCd"));
		apartDTO.setSearchUseYn("Y");
		apartDTO.setSearchDelYn("N");
		List<ApartDTO> list = apartDAO.getList(apartDTO);

		Map<String, Object> response = new HashMap<>();
        response.put("message", "success");
        response.put("list", list);

        return ResponseEntity.ok(response); // 200 OK
	}

	@RequestMapping(value = "/api/projectList", method = {RequestMethod.GET, RequestMethod.POST})
	public ResponseEntity<Map<String, Object>> projectList(HttpServletRequest req, Model model) throws UnsupportedEncodingException {
		req.setCharacterEncoding("UTF-8");

		ProjectDTO projectDTO = new ProjectDTO();
		projectDTO.setPage(1);
		projectDTO.setRecordPerPage(9999);
		//projectDTO.setOrderBy("pjt.reg_date desc");
		projectDTO.setSortField("regDate");
		projectDTO.setSortDirection("desc");
		//projectDTO.setSearchAgencyId(req.getParameter("searchAgencyId"));
		projectDTO.setSearchContractorId(req.getParameter("searchContractorId"));
		projectDTO.setSearchApartId(req.getParameter("searchApartId"));
		projectDTO.setSearchProcessCd(req.getParameter("searchProcessCd"));
		projectDTO.setUseYn("Y");
		projectDTO.setSearchDelYn("N");
		List<ProjectDTO> list = projectDAO.getList(projectDTO);

		Map<String, Object> response = new HashMap<>();
        response.put("message", "success");
        response.put("list", list);

        return ResponseEntity.ok(response); // 200 OK
	}

}