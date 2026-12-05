package com.yesys.comm;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.yesys.prprt.PrprtCache;

/** Shared XLS writer. Each menu queries its own data with its normal search rules. */
public final class ListExcelController {
    private ListExcelController() {}

    public static void prepareAll(PageDTO search) {
        // Request page and recordPerPage never restrict an export.
        search.setPage(1);
        search.setRecordPerPage(Integer.MAX_VALUE);
    }

    private static String[][] columns(String menu) {
        String[][] columns = switch (menu) {
            case "apart" -> new String[][] {{"nm", "아파트명"}, {"phone", "전화"}, {"addr1", "주소"}, {"fax", "팩스"}, {"email", "이메일"}, {"officeLoc", "관리소위치"}, {"useYn", "사용"}, {"attachmentSummary", "첨부파일"}};
            case "board" -> new String[][] {{"id", "번호"}, {"title", "제목"}, {"regUserNm", "등록자"}, {"regDate", "등록일자"}, {"attachmentSummary", "첨부파일"}};
            case "code" -> new String[][] {{"grp", "그룹"}, {"cd", "코드"}, {"nm", "코드명"}, {"sort", "정렬순서"}, {"useYn", "사용"}};
            case "connect" -> new String[][] {{"path", "접속경로"}, {"userNm", "사용자"}, {"date", "접속일시"}};
            case "contractor" -> new String[][] {{"nm", "시공업체명"}, {"agencyNm", "발주처"}, {"presidentNm", "대표자"}, {"phone", "전화"}, {"fax", "팩스"}, {"email", "이메일"}, {"useYn", "사용"}, {"attachmentSummary", "첨부파일"}};
            case "agency" -> new String[][] {{"id", "발주처ID"}, {"nm", "발주처명"}, {"presidentNm", "대표자"}, {"phone", "전화"}, {"fax", "팩스"}, {"email", "이메일"}, {"useYn", "사용"}, {"attachmentSummary", "첨부파일"}};
            case "user" -> new String[][] {{"loginId", "로그인 ID"}, {"nm", "사용자명"}, {"phone", "전화"}, {"roleNm", "역할"}, {"useYn", "사용"}, {"attachmentSummary", "첨부파일"}};
            case "prprt" -> new String[][] {{"prprtKey", "설정키"}, {"prprtValue", "설정값"}, {"defaultValue", "기본값"}, {"comment", "설명"}, {"useYn", "사용"}};
            case "project" -> new String[][] {{"contractorNm", "시공업체"}, {"agencyNm", "발주처"}, {"apartNm", "아파트"}, {"addrDetail", "주소(동-호)"}, {"typeNm", "유형"}, {"processNm", "진행상태"}, {"constDateFr", "공사시작"}, {"constDateTo", "공사종료"}, {"constDays", "공사일수"}, {"workDays", "작업일수"}, {"attachmentSummary", "첨부파일"}};
            case "projectrun" -> new String[][] {{"contractorNm", "시공업체"}, {"apartNm", "아파트"}, {"addrDetail", "주소(동-호)"}, {"typeNm", "유형"}, {"runNm", "수행상태"}, {"runDate", "수행일자"}, {"constDateFr", "공사시작일"}, {"constDateTo", "공사종료일"}, {"userNm", "수행자"}, {"attachmentSummary", "첨부파일"}};
            default -> throw new IllegalArgumentException("Unknown export menu");
        };
        return Arrays.stream(columns)
            .filter(column -> !"agencyNm".equals(column[0]) || PrprtCache.isAgencyEnabled())
            .toArray(String[][]::new);
    }

    private static String text(BeanWrapperImpl bean, String field, String menu) {
        if ("attachmentSummary".equals(field)) {
            int count = ((Number) bean.getPropertyValue("attachmentCount")).intValue();
            long kb = ((Number) bean.getPropertyValue("attachmentTotalKb")).longValue();
            return count <= 0 ? "" : String.format(Locale.ROOT, "%d개 / %.2f MB", count, kb / 1024.0);
        }
        String value = Objects.toString(bean.getPropertyValue(field), "");
        if ("connect".equals(menu) && "userNm".equals(field)) {
            value += " (" + Objects.toString(bean.getPropertyValue("userId"), "") + ")";
        }
        return value;
    }

    public static ResponseEntity<byte[]> exportList(List<?> items, String menu) throws IOException {
        String[][] columns = columns(menu);
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.createInformationProperties();
            CellStyle header = workbook.createCellStyle();
            var font = workbook.createFont();
            font.setBold(true);
            header.setFont(font);
            header.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle body = workbook.createCellStyle();
            body.setWrapText(true);
            // XLS allows 65,536 rows per sheet, including the column header.
            int sheetCount = Math.max(1, (int) ((items.size() + 65534L) / 65535));
            for (int s = 0; s < sheetCount; s++) {
                var sheet = workbook.createSheet("목록" + (s + 1));
                var heading = sheet.createRow(0);
                for (int c = 0; c < columns.length; c++) {
                    var cell = heading.createCell(c);
                    cell.setCellValue(columns[c][1]);
                    cell.setCellStyle(header);
                    sheet.setColumnWidth(c, 24 * 256);
                }
                int start = s * 65535;
                int end = Math.min(items.size(), start + 65535);
                for (int i = start; i < end; i++) {
                    var row = sheet.createRow(i - start + 1);
                    var bean = new BeanWrapperImpl(items.get(i));
                    for (int c = 0; c < columns.length; c++) {
                        var cell = row.createCell(c);
                        // Strings preserve leading zeros and never execute formulas.
                        cell.setCellValue(text(bean, columns[c][0], menu));
                        cell.setCellStyle(body);
                    }
                }
                sheet.createFreezePane(0, 1);
                sheet.setAutoFilter(new CellRangeAddress(0, end - start, 0, columns.length - 1));
            }
            workbook.write(output);
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"list.xls\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(output.toByteArray());
        }
    }
}