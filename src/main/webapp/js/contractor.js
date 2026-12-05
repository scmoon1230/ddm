
let isIdUnique = false;
let checkedId = '';

function goContractorList(page) {
    if (document.getElementById('contractorListResults')) {
        return loadContractorList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/contractor/list';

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

function goContractorDetail(page, id) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/contractor/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'page', value: page }
		, { name: 'id', value: id }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

function goContractorWrite() {
    const target = new URL(contextPath + '/contractor/write', location.href);
    for (const {name, value} of getSearchParaFormData()) {
        if (name.startsWith('search') || ['page', 'recordPerPage', 'sortField', 'sortDirection'].includes(name)) {
            target.searchParams.set(name, value);
        }
    }
    location.href = target.href;
}

async function submitContractorWrite() {
    if (!validateRegistrationId(document.getElementById('contractorWriteForm').elements['id'])) return;
    if (document.getElementById('contractorWriteForm').dataset.submitting === 'true') return;
	if (!validateContractorForm('contractorWriteForm') || !prepareContractorAgencies('contractorWriteForm')) return;
	if (!isIdUnique || checkedId !== document.getElementById('id').value.trim()) {
		alert('아이디 중복 확인을 완료하세요.');
		document.getElementById('id').focus();
		return;
	}
	const form = document.getElementById('contractorWriteForm');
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
    form.action = contextPath + '/contractor/doWrite';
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
function cancelContractorWrite() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/contractor/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function deleteContractor() {
	if (!confirm('삭제하시겠습니까?')) return;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/contractor/delete';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function goContractorUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/contractor/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitContractorUpdate() {
    if (document.getElementById('contractorUpdateForm').dataset.submitting === 'true') return;
	if (!validateContractorForm('contractorUpdateForm') || !prepareContractorAgencies('contractorUpdateForm')) return;
	const form = document.getElementById('contractorUpdateForm');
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
    form.action = contextPath + '/contractor/doUpdate';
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
function cancelContractorUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/contractor/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'id', value: document.getElementById('contractorUpdateForm').elements['id'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validateContractorForm(formId) {
	const form = document.getElementById(formId);
	const fields = [
		{name: 'id', message: '아이디를 입력하세요.'},
		{name: 'nm', message: '시공업체명을 입력하세요.'}
	];
	for (const field of fields) {
		const element = form.elements[field.name];
		if (!element || !element.value.trim()) {
			alert(field.message);
			if (element) element.focus();
			return false;
		}
	}
    for (const name of ['id', 'nm', 'phone', 'fax', 'email', 'presidentNm', 'presidentPhone', 'addr1', 'addr2', 'addr3']) {
        const element = form.elements[name];
        const value = element && (name === 'presidentNm' || name === 'presidentPhone' ? element.value.trim() : element.value);
        if (element && Array.from(value).length > 50) {
            alert('시공업체 ID, 이름, 연락처, 대표자 정보, 주소는 각 50자 이내로 입력하세요.');
            element.focus();
            return false;
        }
    }
    const idElement = form.elements['id'];
	const id = idElement.value.trim().toLowerCase();
	idElement.value = id;
	if (id.startsWith('c0') && id.length !== 6) {
		alert('아이디가 c0 로 시작하는 경우 아이디는 6자리이어야 합니다.');
		idElement.focus();
		return false;
	}
	if (id.startsWith('c0') && !/^c[0-9]+$/.test(id)) {
		alert('아이디가 c0로 시작하는 경우 c 뒤에는 숫자만 입력해야 합니다.');
		idElement.focus();
		return false;
	}
	return true;
}

function syncContractorListSort() {
    const select = document.getElementById('contractorListSort');
    if (!select) return;
    const [field, direction] = select.value.split(':');
    if (!['regDate', 'nm', 'phone', 'agencyNm'].includes(field) || !['asc', 'desc'].includes(direction)) return;
    if (field === 'agencyNm' && (typeof useAgency === 'undefined' || useAgency !== true)) return;
    const form = document.getElementById('searchParaForm');
    form.elements['sortField'].value = field;
    form.elements['sortDirection'].value = direction;
}
function getSearchParaFormData() {
    syncContractorListSort();
	const form = document.getElementById('searchParaForm');
	const formData = new FormData(form);
	return Array.from(formData.entries()).map(([name, value]) => ({
	    name,
	    value
	}));
}

//////////////////////////////////////////////////

let agencyLoadVersion = 0;
let agencyListReady = false;

function prepareContractorAgencies(formId) {
    if (typeof useAgency === 'undefined' || useAgency !== true) return true;

    const form = document.getElementById(formId);
    if (!agencyListReady) { alert('발주처 목록을 불러온 후 저장하세요.'); return false; }
    const ids = Array.from(form.querySelectorAll('input[name="agencyIdOption"]:checked')).map(el => el.value).join(',');
    if (!ids) { alert('발주처를 하나 이상 선택하세요.'); return false; }
    if (Array.from(ids).length > 50) { alert('선택한 발주처 ID의 합계는 쉼표를 포함하여 50자 이하여야 합니다.'); return false; }
    form.elements.agencyId.value = ids;
    return true;
}

// 발주처 조회
async function loadAgencyList() {
    if (typeof useAgency === 'undefined' || useAgency !== true) return;
	//console.log('loadAgencyList() called');

    const version = ++agencyLoadVersion;
    const form = document.getElementById('contractorWriteForm') || document.getElementById('contractorUpdateForm');
    if (!form) return;
	//console.log('loadAgencyList() Form found:', form ? 'Yes' : 'No', 'Form ID:', form ? form.getAttribute('id') : 'N/A');

    const options = document.getElementById('agencyOptions');
    const status = document.getElementById('agencyStatus');
    const selected = new Set(form.elements.agencyId.value.split(',').map(id => id.trim()).filter(Boolean));
    agencyListReady = false;
    options.replaceChildren();
    // status.textContent = '';


    status.textContent = '발주처 목록을 불러오는 중입니다.';
    try {
        const response = await fetch(contextPath + '/api/agencyList');
        if (!response.ok) throw new Error('HTTP ' + response.status);
        const data = await response.json();
        if (version !== agencyLoadVersion) return;
        if (!Array.isArray(data.list)) throw new Error('Invalid agency list');
        const agencies = new Map(data.list.map(item => [item.id, item.nm]));
        agencies.forEach((name, id) => {
            const label = document.createElement('label');
            const checkbox = document.createElement('input');
            checkbox.type = 'checkbox';
            checkbox.name = 'agencyIdOption';
            checkbox.value = id;
            checkbox.checked = selected.has(id);
            label.append(checkbox, document.createTextNode(' ' + name));
            options.appendChild(label);
        });
        status.textContent = agencies.size ? '' : '선택할 발주처가 없습니다.';
        agencyListReady = true;
    } catch (error) {
        if (version !== agencyLoadVersion) return;
        status.textContent = '발주처 목록을 불러오지 못했습니다. 다시 시도하세요.';
        const retry = document.createElement('button');
        retry.type = 'button';
        retry.textContent = '다시 시도';
        retry.addEventListener('click', loadAgencyList);
        options.appendChild(retry);
    }
}
document.addEventListener('DOMContentLoaded', loadAgencyList);

//////////////////////////////////////////////////

let contractorListRequest = null;

function contractorListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function contractorDetailLink(contractor, page) {
    const link = contractorListElement('a', '', contractor.nm ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goContractorDetail(page, contractor.id);
    });
    return link;
}

function renderContractorList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['nm', '시공업체명'], ...(typeof useAgency !== 'undefined' && useAgency === true ? [['agencyNm', '발주처']] : []),
            ['presidentNm', '대표자'], ['phone', '전화'],
            ['fax', '팩스'], ['email', '이메일'],
            ['useYn', '사용']
        ];
        columns.push(['attachmentSummary', '첨부파일']);

        columns.push(['regDate', '등록일자']);
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = contractorListElement('th');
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
            cell.className = 'contractor-sort-header';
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
                goContractorList(1);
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
        items.forEach(contractor => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'nm') cell.appendChild(contractorDetailLink(contractor, pageInfo.page));
                else if (field === 'attachmentSummary') {
                    cell.className = 'attachment-summary';
                    cell.textContent = formatAttachmentSummary(contractor);
                }
                else if (field === 'regDate') {
                    cell.className = 'list-registration-date';
                    cell.textContent = formatListRegistrationDate(contractor[field]);
                }
                else cell.textContent = contractor[field] ?? '';
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = contractorListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(contractor => {
            const card = contractorListElement('div', 'content-card');
            const title = contractorListElement('div', 'content-card-title');
            title.appendChild(contractorDetailLink(contractor, pageInfo.page));
            const info = contractorListElement('div', 'content-card-info');
            info.appendChild(contractorListElement('span', '', '전화: ' + (contractor.phone ?? '')));
            if (typeof useAgency !== 'undefined' && useAgency === true) info.appendChild(contractorListElement('span', '', '발주처: ' + (contractor.agencyNm ?? '')));
            card.appendChild(title);
            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(contractorListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = contractorListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goContractorList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = contractorListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goContractorList);
}

async function loadContractorList(page) {
    const results = document.getElementById('contractorListResults');
    const status = document.getElementById('contractorListStatus');
    if (contractorListRequest) contractorListRequest.abort();
    const request = new AbortController();
    contractorListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/contractor/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (contractorListRequest !== request) return;
        if (!Array.isArray(data.contractorList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderContractorList(results, data.contractorList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && contractorListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (contractorListRequest === request) {
            finishLoading();
            contractorListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('contractorListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goContractorList();
    });
    loadContractorList(Number(results.dataset.page) || 1);
});
