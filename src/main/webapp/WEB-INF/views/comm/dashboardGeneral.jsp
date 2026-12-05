<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<main id="mainContent" class="workspace dashboard-workspace" data-dashboard-url="<c:url value='/dashboard/general/data'/>">
    <div class="dashboard-header">
        <div>
            <!-- <p class="dashboard-eyebrow">업무 현황</p> -->
            <h1>상황판</h1>
            <!-- <p class="dashboard-description">프로젝트와 수행 현황을 한눈에 확인하세요.</p> -->
        </div>
        <div class="dashboard-update">
            <p id="dashboardUpdated">통계를 불러오는 중입니다.</p>
            <button type="button" class="btn btn-secondary dashboard-refresh" id="dashboardRefresh">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><path d="M20 7v5h-5M4 17v-5h5"/><path d="M6.1 7a7 7 0 0 1 11.7-1L20 9M4 15l2.2 3A7 7 0 0 0 18 17"/></svg>
                새로고침
            </button>
        </div>
    </div>
    <div class="dashboard-projects" id="dashboardPanels" aria-busy="true">
        <c:forTokens items="projectRun,project" delims="," var="kind">
            <c:set var="sectionTitle" value="${kind eq 'projectRun' ? '프로젝트수행' : '프로젝트'}"/>
            <section class="dashboard-section" data-dashboard-section="${kind}" aria-labelledby="${kind}Heading">
                <div class="dashboard-section-header">
                    <div>
                    	<h2 id="${kind}Heading" class="dashboard-section-title">
                            <span class="dashboard-section-icon" aria-hidden="true">
                                <svg viewBox="0 0 32 32" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                                    <c:choose>
                                        <c:when test="${kind eq 'projectRun'}">
                                            <path d="M12 7H7v22h18V7h-5M12 4h8v6h-8zM11 17l3 3 7-7M11 25h10"/>
                                        </c:when>
                                        <c:otherwise>
                                            <path d="M3 10h11l3 4h12v13H3zM3 10V6h10l4 4h10v4M9 20h14M9 24h8"/>
                                        </c:otherwise>
                                    </c:choose>
                                </svg>
                            </span>
                            ${sectionTitle}
                        </h2>
                    </div>
                    <span class="dashboard-badge">전체 기간</span>
                </div>
                <dl class="dashboard-metrics">
                    <div><dt>전체개수</dt><dd><strong data-metric="totalCount">—</strong><span>건</span></dd></div>
                    <div><dt>첨부파일개수</dt><dd><strong data-metric="attachmentCount">—</strong><span>개</span></dd></div>
                    <div><dt>첨부파일용량</dt><dd><strong data-metric="attachmentTotalKb">—</strong><span data-size-unit>MB</span></dd></div>
                </dl>
                <div class="dashboard-status-heading"><h3>상태별 개수</h3></div>
                <dl class="dashboard-statuses" data-statuses><div><dt>불러오는 중</dt><dd>—</dd></div></dl>
                <div class="dashboard-chart-heading">
                    <div><h3>일별 등록건수</h3><p data-period>최근 3개월</p></div>
                    <p class="dashboard-period-total"><strong data-period-total>—</strong>건 등록</p>
                </div>
                <div class="dashboard-chart" data-chart aria-label="${sectionTitle} 최근 3개월 일별 등록 그래프"></div>
                <p class="dashboard-chart-readout" data-chart-readout>그래프에 마우스를 올리거나 아래 일별 내역을 확인하세요.</p>
                <details class="dashboard-daily-details">
                    <summary>일별 등록 내역 보기</summary>
                    <div class="dashboard-daily-scroll" tabindex="0" role="region" aria-label="${sectionTitle} 일별 등록 내역">
                        <table><caption class="dashboard-sr-only">${sectionTitle} 최근 3개월 일별 등록건수</caption><thead><tr><th scope="col">등록일</th><th scope="col">건수</th></tr></thead><tbody data-daily-rows></tbody></table>
                    </div>
                </details>
            </section>
        </c:forTokens>
    </div>
    <div class="dashboard-catalogs">
        <section class="dashboard-catalog" data-dashboard-catalog="apart" aria-labelledby="dashboardApartHeading">
            <div class="dashboard-catalog-icon" aria-hidden="true"><svg viewBox="0 0 32 32" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M5 28V8h14v20M19 14h8v14M2 28h28M9 12h2m3 0h2m-7 5h2m3 0h2m-7 5h2m3 0h2m7-4h2m-2 5h2"/></svg></div>
            <div><h2 id="dashboardApartHeading">아파트</h2></div>
            <dl class="dashboard-metrics">
                <div><dt>전체개수</dt><dd><strong id="dashboardApartCount" data-metric="totalCount">—</strong><span>개</span></dd></div>
                <div><dt>첨부파일개수</dt><dd><strong data-metric="attachmentCount">—</strong><span>개</span></dd></div>
                <div><dt>첨부파일용량</dt><dd><strong data-metric="attachmentTotalKb">—</strong><span data-size-unit>MB</span></dd></div>
            </dl>
        </section>
        <section class="dashboard-catalog" data-dashboard-catalog="contractor" aria-labelledby="dashboardContractorHeading">
            <div class="dashboard-catalog-icon" aria-hidden="true"><svg viewBox="0 0 32 32" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M5 12h22v15H5zM11 12V7h10v5M5 18h22M13 16v5h6v-5"/></svg></div>
            <div><h2 id="dashboardContractorHeading">시공업체</h2></div>
            <dl class="dashboard-metrics">
                <div><dt>전체개수</dt><dd><strong id="dashboardContractorCount" data-metric="totalCount">—</strong><span>개</span></dd></div>
                <div><dt>첨부파일개수</dt><dd><strong data-metric="attachmentCount">—</strong><span>개</span></dd></div>
                <div><dt>첨부파일용량</dt><dd><strong data-metric="attachmentTotalKb">—</strong><span data-size-unit>MB</span></dd></div>
            </dl>
        </section>
    </div>
    <p class="dashboard-footnote">삭제되지 않은 데이터를 집계합니다. 첨부 통계에는 일반 첨부와 도면을 모두 포함합니다. 등록 그래프는 오늘까지 최근 3개월이며, 등록이 없는 날짜는 0건으로 표시합니다.</p>
    <noscript><p class="dashboard-noscript">상황판을 표시하려면 브라우저에서 JavaScript를 활성화해 주세요.</p></noscript>
</main>