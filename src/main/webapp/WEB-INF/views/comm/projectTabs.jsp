<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="project-type-tabs" data-project-types="<c:out value='${project.typeCd}'/>" role="tablist" aria-label="프로젝트 유형별 정보">
    <button type="button" id="projectAgreeTab" role="tab" aria-controls="projectAgreePanel" aria-selected="${param.initialProjectTab eq 'none' ? 'false' : 'true'}" tabindex="0" data-project-tab="agree">동의</button>
    <button type="button" id="projectPermitTab" role="tab" aria-controls="projectPermitPanel" aria-selected="false" tabindex="-1" data-project-tab="permit">행위허가</button>
    <button type="button" id="projectInspectionTab" role="tab" aria-controls="projectInspectionPanel" aria-selected="false" tabindex="-1" data-project-tab="inspection">사용검사</button>
</div>