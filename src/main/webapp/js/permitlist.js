function goProjectList(page) {
    return loadPermitList(page === undefined ? 1 : page);
}

// Permit projects reuse the project filters, rendering and detail navigation.
let permitListRequest = null;

async function loadPermitList(page) {

    const searchForm = document.getElementById('searchParaForm');
    for (const field of ['searchPermitDeadline', 'searchInspectionDeadline']) {
        const from = searchForm.elements[field];
        const to = searchForm.elements[field + 'End'];
        if (from && to && from.value && to.value && from.value > to.value) {
            alert('검색 기간의 종료일은 시작일 이후여야 합니다.');
            to.focus();
            return;
        }
    }
    if (!searchForm.reportValidity()) return;
    const results = document.getElementById('permitListResults');
    const status = document.getElementById('permitListStatus');
    if (permitListRequest) permitListRequest.abort();
    const request = new AbortController();
    permitListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/project/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (permitListRequest !== request) return;
        if (!Array.isArray(data.projectList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderProjectList(results, data.projectList, data.pageInfo, [
            ['permitDeadline', '허가처리기한'],
            ['inspectionDeadline', '검사처리기한']
        ], false);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && permitListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (permitListRequest === request) {
            finishLoading();
            permitListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('permitListResults');
    if (!results) return;
    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        loadPermitList(1);
    });
    loadPermitList(Number(results.dataset.page) || 1);
});