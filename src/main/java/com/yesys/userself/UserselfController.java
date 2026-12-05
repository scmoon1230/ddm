package com.yesys.userself;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import com.yesys.comm.CommUtil;
import com.yesys.comm.SaveResponse;
import com.yesys.user.UserCache;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class UserselfController {
    private static final Logger logger = LogManager.getLogger(UserselfController.class);
    private static final String TOKEN_KEY = "userselfCsrfToken";
    private final UserselfDAO userselfDAO = new UserselfDAO();

    @InitBinder("userselfForm")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields("loginPw", "phone", "email");
    }

    @RequestMapping(value = "/userself/update", method = RequestMethod.GET)
    public String updateForm(HttpServletRequest req, HttpServletResponse response, Model model) {
        response.setHeader("Cache-Control", "no-store");
        UserDTO loginUser = CommUtil.getLoginUser(req);
        if (loginUser == null) return "redirect:/login";
        UserselfDTO user = userselfDAO.getDetail(loginUser.getId());
        if (user == null) {
            CommUtil.invalidateSession(req);
            return "redirect:/login";
        }
        HttpSession session = req.getSession(false);
        Object token = session.getAttribute(TOKEN_KEY);
        if (!(token instanceof String)) {
            token = UUID.randomUUID().toString();
            session.setAttribute(TOKEN_KEY, token);
        }
        user.setLoginPw(null);
        model.addAttribute("userself", user);
        model.addAttribute("userselfToken", token);
        model.addAttribute("userselfHome", "RUNNER".equals(loginUser.getRoleCd())
            ? "/projectRun/list" : "/project/list");
        return ("m".equals(loginUser.getContextSubPath()) ? "m" : "w") + "/userself/update";
    }

    @RequestMapping(value = "/userself/doUpdate", method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<Map<String, Object>> doUpdate(
            @ModelAttribute("userselfForm") UserselfDTO form,
            HttpServletRequest req, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        UserDTO loginUser = CommUtil.getLoginUser(req);
        if (loginUser == null) return SaveResponse.unauthorized();
        Object token = req.getSession(false).getAttribute(TOKEN_KEY);
        if (!(token instanceof String) || !token.equals(req.getParameter("userselfToken"))) {
            return ResponseEntity.status(403).body(Map.of("message", "화면을 새로 연 뒤 다시 저장하세요."));
        }
        String error = validate(form);
        if (error != null) return ResponseEntity.badRequest().body(Map.of("message", error));
        // 대상 ID는 요청값을 사용하지 않고 로그인 세션에서만 결정한다.
        form.setId(loginUser.getId());
        form.setPhone(Objects.toString(form.getPhone(), "").trim());
        form.setEmail(Objects.toString(form.getEmail(), "").trim());
        if (form.getLoginPw() != null && form.getLoginPw().isEmpty()) form.setLoginPw(null);
        try {
            if (userselfDAO.update(form) != 1) {
                CommUtil.invalidateSession(req);
                return SaveResponse.unauthorized();
            }
        } catch (RuntimeException e) {
            logger.error("본인 정보 저장 실패", e);
            return ResponseEntity.status(500).body(Map.of("message", "저장하지 못했습니다. 다시 시도하세요."));
        }
        loginUser.setPhone(form.getPhone());
        loginUser.setEmail(form.getEmail());
        loginUser.setLoginPw(null);
        refreshUserCache();
        return SaveResponse.success(req, "/userself/update?saved=Y");
    }

    private String validate(UserselfDTO form) {
        for (String value : new String[] {form.getLoginPw(), form.getPhone(), form.getEmail()}) {
            if (value != null && value.codePointCount(0, value.length()) > 50) {
                return "패스워드, 전화, 이메일은 각각 50자 이내로 입력하세요.";
            }
        }
        if (form.getLoginPw() != null && !form.getLoginPw().isEmpty() && form.getLoginPw().isBlank()) {
            return "패스워드는 공백만으로 설정할 수 없습니다.";
        }
        String email = Objects.toString(form.getEmail(), "").trim();
        if (!email.isEmpty() && !email.matches("[^\\s@]+@[^\\s@]+")) {
            return "이메일 형식을 확인하세요.";
        }
        return null;
    }

    protected void refreshUserCache() {
        UserCache.refresh();
    }
}