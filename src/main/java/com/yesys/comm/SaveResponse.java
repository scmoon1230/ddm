package com.yesys.comm;

import java.util.Map;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;

public final class SaveResponse {
    private SaveResponse() {}

    public static ResponseEntity<Map<String, Object>> success(HttpServletRequest req, String path) {
        return ResponseEntity.ok(Map.of("redirectUrl", req.getContextPath() + path));
    }

    public static ResponseEntity<Map<String, Object>> unauthorized() {
        return ResponseEntity.status(401).body(Map.of("message", "로그인 후 다시 시도하세요."));
    }

    public static ResponseEntity<Map<String, Object>> validation(String code) {
        String message = switch (code) {
            case "duplicateId" -> "이미 사용 중인 아이디입니다.";
            case "invalidId" -> "ID는 영문 소문자와 숫자만 입력하세요.";
            case "requiredId" -> "아이디를 입력하세요.";
            case "requiredNm" -> "이름을 입력하세요.";
            case "requiredTitle" -> "제목을 입력하세요.";
            case "requiredGrp" -> "코드 그룹을 입력하세요.";
            case "requiredPrprtKey" -> "설정키를 입력하세요.";
            case "duplicatePrprtKey" -> "이미 등록된 설정키입니다. 삭제된 항목도 확인하세요.";
            case "invalidUseYn" -> "사용여부를 선택하세요.";
            case "requiredCd" -> "코드를 입력하세요.";
            case "requiredAgencyId" -> "발주처를 선택하세요.";
            case "requiredContractorId" -> "시공업체를 선택하세요.";
            case "requiredApartId" -> "아파트를 선택하세요.";
            case "requiredProjectId" -> "프로젝트를 선택하세요.";
            case "requiredRunnerId" -> "수행자를 선택하세요.";
            case "requiredUserId" -> "작업자를 선택하세요.";
            case "requiredAddrDetail" -> "주소를 입력하세요.";
            case "requiredTypeCd" -> "유형을 하나 이상 선택하세요.";
            case "fieldTooLong" -> "입력 항목은 각각 50자 이내로 입력하세요.";
            default -> "입력 내용을 확인하세요.";
        };
        return ResponseEntity.status(("duplicateId".equals(code) || "duplicatePrprtKey".equals(code)) ? 409 : 400).body(Map.of("message", message));
    }

    public static ResponseEntity<Map<String, Object>> failure(Exception error) {
        return ResponseEntity.status(error instanceof IllegalArgumentException ? 400 : 500)
            .body(Map.of("message", Objects.toString(error.getMessage(), "저장에 실패했습니다.")));
    }
}
