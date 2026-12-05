



function goProjectRunList(page) {
    if (document.getElementById('projectRunListResults')) {
        return loadProjectRunList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/projectRun/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	if (page != undefined ) {
		const fields = [
			{ name: 'page', value: page }
		];
		appendHiddenInputs(form, fields);
	}

	document.body.appendChild(form);
	form.submit();
}

function goProjectRunDetail(page, id, seq) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/projectRun/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'page', value: page }
		, { name: 'projectId', value: id }
		, { name: 'runSeq', value: seq }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

function goProjectRunWrite() {
    const target = new URL(contextPath + '/projectRun/write', location.href);
    for (const {name, value} of getSearchParaFormData()) {
        if (name.startsWith('search') || ['page', 'recordPerPage', 'sortField', 'sortDirection'].includes(name)) {
            target.searchParams.set(name, value);
        }
    }
    location.href = target.href;
}

async function submitProjectRunWrite() {
    if (document.getElementById('projectRunWriteForm').dataset.submitting === 'true') return;
    if (!validateProjectRunForm('projectRunWriteForm', true)) return;
    const form = document.getElementById('projectRunWriteForm');
    const files = form.elements['files'].files;
    if (!validateAttachmentFiles(files)) return;
    let total = 0;
    for (const file of files) {
        if (Array.from(file.name).length > 50 || file.size > 20 * 1024 * 1024) {
            alert('파일명은 50자 이내, 파일 크기는 각각 20MB 이하여야 합니다.');
            return;
        }
        total += file.size;
    }
    if (total > 95 * 1024 * 1024) {
        alert('한 번에 첨부하는 파일의 전체 크기는 95MB 이하여야 합니다.');
        return;
    }
    form.method = 'post';
    form.enctype = 'multipart/form-data';
    form.action = contextPath + '/projectRun/doWrite';
    form.querySelectorAll('[data-search-copy]').forEach(el => el.remove());
    for (const field of getSearchParaFormData()) {
        if (form.elements[field.name]) continue;
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = field.name;
        input.value = field.value;
        input.dataset.searchCopy = 'true';
        form.appendChild(input);
    }
    await saveFormAsync(form);
}
function cancelProjectRunWrite() {
    const projectId = document.getElementById('projectRunWriteForm').dataset.cancelProjectId;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath + (projectId ? '/project/detail' : '/projectRun/list');
    if (projectId) appendHiddenInputs(form, [{name: 'id', value: projectId}]);

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function deleteProjectRun() {
	if (!confirm('삭제하시겠습니까?')) return;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/projectRun/delete';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function goProjectRunUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/projectRun/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitProjectRunUpdate() {
    if (document.getElementById('projectRunUpdateForm').dataset.submitting === 'true') return;
    if (!validateProjectRunForm('projectRunUpdateForm', false)) return;
    const form = document.getElementById('projectRunUpdateForm');
    const files = form.elements['files'].files;
    if (!validateAttachmentFiles(files)) return;
    let total = 0;
    for (const file of files) {
        if (Array.from(file.name).length > 50 || file.size > 20 * 1024 * 1024) {
            alert('파일명은 50자 이내, 파일 크기는 각각 20MB 이하여야 합니다.');
            return;
        }
        total += file.size;
    }
    if (total > 95 * 1024 * 1024) {
        alert('한 번에 첨부하는 파일의 전체 크기는 95MB 이하여야 합니다.');
        return;
    }
    form.method = 'post';
    form.enctype = 'multipart/form-data';
    form.action = contextPath + '/projectRun/doUpdate';
    form.querySelectorAll('[data-search-copy]').forEach(el => el.remove());
    for (const field of getSearchParaFormData()) {
        if (form.elements[field.name]) continue;
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = field.name;
        input.value = field.value;
        input.dataset.searchCopy = 'true';
        form.appendChild(input);
    }
    await saveFormAsync(form);
}
function cancelProjectRunUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/projectRun/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		//{ name: 'contractorId', value: document.getElementById('projectRunUpdateForm').elements['contractorId'].value },
		//{ name: 'apartId'     , value: document.getElementById('projectRunUpdateForm').elements['apartId'].value },
		{ name: 'projectId'  , value: document.getElementById('projectRunUpdateForm').elements['projectId'].value },
		{ name: 'runSeq'      , value: document.getElementById('projectRunUpdateForm').elements['runSeq'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validateProjectRunForm(formId, isWrite) {
	const form = document.getElementById(formId);
	const fields = [
		...(isWrite ? [{name: 'contractorId', message: '시공업체를 선택하세요.'}] : []),
		...(isWrite ? [{name: 'apartId', message: '아파트를 선택하세요.'}] : []),
		...(isWrite ? [{name: 'projectId', message: '프로젝트를 선택하세요.'}] : []),
		{name: 'userId', message: '수행자를 선택하세요.'},
		{name: 'runCd', message: '수행상태를 선택하세요.'}
	];
	for (const field of fields) {
		const element = form.elements[field.name];
		if (!element || !element.value.trim()) {
			alert(field.message);
			if (element) element.focus();
			return false;
		}
	}
	return true;
}

function syncProjectRunStatusSearch() {
    const group = document.querySelector('#searchParaForm .project-run-options');
    if (!group) return;
    document.getElementById('searchRunCd').value = Array.from(
        group.querySelectorAll('.project-run-option:checked'), input => input.value
    ).join(',');
}

document.addEventListener('change', event => {
    if (event.target.matches('.project-run-option')) syncProjectRunStatusSearch();
});

function syncProjectRunListSort() {
    const select = document.getElementById('projectRunListSort');
    if (!select) return;
    const [field, direction] = select.value.split(':');
    if (!['regDate', 'constDateFr', 'apartNm', 'contractorNm'].includes(field)
            || !['asc', 'desc'].includes(direction)) return;
    const form = document.getElementById('searchParaForm');
    form.elements['sortField'].value = field;
    form.elements['sortDirection'].value = direction;
}
function getSearchParaFormData() {
    syncProjectRunListSort();
    syncProjectRunStatusSearch();
	const form = document.getElementById('searchParaForm');
	const formData = new FormData(form);
	return Array.from(formData.entries()).map(([name, value]) => ({
	    name,
	    value
	}));
}

//////////////////////////////////////////////////

// 아파트 조회
async function loadApartList() {
	try {
		const sourceForm = document.getElementById('projectRunWriteForm');
		sourceForm.elements['projectId'].innerHTML = '<option value="">-- 선택 --</option>';
		sourceForm.elements['projectId'].disabled = true;
		let contractorId = sourceForm.elements['contractorId'].value;
		sourceForm.elements['apartId'].innerHTML = '<option value="">-- 선택 --</option>';
		if ( !contractorId ) { return; }

		let url = contextPath + '/api/apartList';
		url += '?searchContractorId=' + encodeURIComponent(contractorId);
		url += '&searchProcessCd=WAITING,GOING';	// 대기 또는 진행 상태인 프로젝트만 조회

	    const response = await fetch(url);
	    if (!response.ok) {
	      throw new Error(`HTTP 에러! 상태 코드: ${response.status}`);
	    }
	    const data = await response.json();	    console.log(data);

		if (sourceForm.elements['contractorId'].value !== contractorId) return;
		const objSelect = sourceForm.elements['apartId'];
		objSelect.innerHTML = '<option value="">-- 선택 --</option>'; // 기존 옵션 제거

		const list = data.list;
		list.forEach(apart => {
			const option = document.createElement('option');
			option.value = apart.id;
			option.textContent = apart.nm;
			objSelect.appendChild(option);
        });
	  } catch (error) {
	    console.error('요청 실패:', error);
	  }
}

// 프로젝트 조회
async function loadProjectList() {
	try {
		const sourceForm = document.getElementById('projectRunWriteForm');
		sourceForm.elements['projectId'].innerHTML = '<option value="">-- 선택 --</option>';
		sourceForm.elements['projectId'].disabled = true;
		let contractorId = sourceForm.elements['contractorId'].value;
		let apartId   = sourceForm.elements['apartId'].value;
		if ( !contractorId || !apartId ) { return; }

		let url = contextPath + '/api/projectList';
		url += '?searchContractorId=' + encodeURIComponent(contractorId);
		url += '&searchApartId=' + encodeURIComponent(apartId);
		url += '&searchProcessCd=WAITING,GOING';	// 대기 또는 진행 상태인 프로젝트만 조회

	    const response = await fetch(url);
	    if (!response.ok) {
	      throw new Error(`HTTP 에러! 상태 코드: ${response.status}`);
	    }
	    const data = await response.json();	    console.log(data);

		if (sourceForm.elements['contractorId'].value !== contractorId || sourceForm.elements['apartId'].value !== apartId) return;
		const objSelect = sourceForm.elements['projectId'];
		objSelect.disabled = false;
		objSelect.innerHTML = '<option value="">-- 선택 --</option>'; // 기존 옵션 제거

		const list = data.list;
		list.forEach(project => {
			const option = document.createElement('option');
			option.value = project.id;
			option.textContent = project.addrDetail + ' / ' + project.typeNm;
			objSelect.appendChild(option);
        });
	  } catch (error) {
	    console.error('요청 실패:', error);
	  }
}

//////////////////////////////////////////////////

let projectRunListRequest = null;

function projectRunListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function projectRunDetailLink(projectRun, page) {
    const link = projectRunListElement('a', '', projectRun.addrDetail ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goProjectRunDetail(page, projectRun.projectId, projectRun.runSeq);
    });
    return link;
}

function renderProjectRunList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['contractorNm', '시공업체'], ['apartNm', '아파트'], ['addrDetail', '주소(동-호)'],
			['typeNm', '유형'], ['runNm', '수행상태'], ['userNm', '수행자'],
			['runDate', '수행일자'], ['constDateFr', '공사시작'], ['constDateTo', '공사종료']
        ];
        columns.push(['attachmentSummary', '첨부파일']);
        columns.push(['regDate', '등록일자']);
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = projectRunListElement('th');
            cell.scope = 'col';
            if (field === 'attachmentSummary') {
                cell.className = 'attachment-summary';
                cell.textContent = label;
                heading.appendChild(cell);
                return;
            }
            const active = pageInfo.sortField === field;
            const direction = active ? pageInfo.sortDirection : '';
            cell.setAttribute('aria-sort', active
                ? (direction === 'desc' ? 'descending' : 'ascending') : 'none');
            cell.className = 'projectRun-sort-header';
            cell.textContent = label + (active ? (direction === 'desc' ? ' ▼' : ' ▲') : '');
            cell.tabIndex = 0;
            cell.setAttribute('aria-label', label + ' ' +
                (active && direction === 'asc' ? '내림차순' : '오름차순') + ' 정렬');
            cell.addEventListener('click', function() {
                const form = document.getElementById('searchParaForm');
                const sortField = form.elements['sortField'];
                const sortDirection = form.elements['sortDirection'];
                sortDirection.value = sortField.value === field && sortDirection.value === 'asc'
                    ? 'desc' : 'asc';
                sortField.value = field;
                goProjectRunList(1);
            });
            cell.addEventListener('keydown', function(event) {
                if (event.key === 'Enter' || event.key === ' ') {
                    event.preventDefault();
                    cell.click();
                }
            });
            heading.appendChild(cell);
        });
        head.appendChild(heading);

        const body = document.createElement('tbody');
        items.forEach(projectRun => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'addrDetail') cell.appendChild(projectRunDetailLink(projectRun, pageInfo.page));
                else if (field === 'attachmentSummary') {
                    cell.className = 'attachment-summary';
                    cell.textContent = formatAttachmentSummary(projectRun);
                }
                else if (field === 'regDate') {
                    cell.className = 'list-registration-date';
                    cell.textContent = formatListRegistrationDate(projectRun[field]);
                }
                else cell.textContent = projectRun[field] ?? '';
                if (['constDateFr', 'constDateTo', 'userNm', 'runDate', 'runNm'].includes(field)) cell.className = 'table-center';
                if (field === 'runNm' && projectRun.runCd === 'WAITING') {
                    cell.classList.add('project-status-waiting');
                } else if (field === 'runNm' && projectRun.runCd === 'GOING') {
                    cell.classList.add('project-in-progress');
                }
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = projectRunListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(projectRun => {
            const card = projectRunListElement('div', 'content-card');
            const title = projectRunListElement('div', 'content-card-title');
            const link = projectRunDetailLink(projectRun, pageInfo.page);
            link.textContent = [projectRun.apartNm, projectRun.addrDetail, projectRun.contractorNm]
                .map(value => value ?? '').join(' / ') + ' / ';
            const status = projectRunListElement('span', '', projectRun.runNm ?? '');
            if (projectRun.runCd === 'WAITING') {
                status.classList.add('project-status-waiting');
            } else if (projectRun.runCd === 'GOING') {
                status.classList.add('project-in-progress');
            }
            link.appendChild(status);
            title.appendChild(link);
            const info = projectRunListElement('div', 'content-card-info');
			info.appendChild(projectRunListElement('span', '', '수행자: ' + (projectRun.userNm ?? '')));
			info.appendChild(projectRunListElement('span', '', '수행일자: ' + (projectRun.runDate ?? '')));
            info.appendChild(projectRunListElement('span', '', '공사시작일: ' + (projectRun.constDateFr ?? '')));
            info.appendChild(projectRunListElement('span', '', '공사종료일: ' + (projectRun.constDateTo ?? '')));
            card.appendChild(title);
            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(projectRunListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = projectRunListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goProjectRunList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = projectRunListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goProjectRunList);
}

async function loadProjectRunList(page) {
    const searchForm = document.getElementById('searchParaForm');
    for (const field of ['searchRunDate', 'searchConstDateFr', 'searchConstDateTo']) {
        const from = searchForm.elements[field];
        const to = searchForm.elements[field + 'End'];
        if (from && to && from.value && to.value && from.value > to.value) {
            alert('검색 기간의 종료일은 시작일 이후여야 합니다.');
            to.focus();
            return;
        }
    }
    if (!searchForm.reportValidity()) return;
    const results = document.getElementById('projectRunListResults');
    const status = document.getElementById('projectRunListStatus');
    if (projectRunListRequest) projectRunListRequest.abort();
    const request = new AbortController();
    projectRunListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/projectRun/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (projectRunListRequest !== request) return;
        if (!Array.isArray(data.projectRunList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderProjectRunList(results, data.projectRunList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && projectRunListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (projectRunListRequest === request) {
            finishLoading();
            projectRunListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('projectRunListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goProjectRunList();
    });
    loadProjectRunList(Number(results.dataset.page) || 1);
});

function openProjectRunDocument(button) {
    window.open(button.dataset.noticeUrl, '_blank', 'popup,width=900,height=1000,scrollbars=yes,resizable=yes,noopener');
}
