
let isIdUnique = false;
let checkedId = '';

function goAgencyList(page) {
    if (document.getElementById('agencyListResults')) {
        return loadAgencyList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/agency/list';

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

function goAgencyDetail(page, id) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/agency/detail';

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

function goAgencyWrite() {
    const target = new URL(contextPath + '/agency/write', location.href);
    for (const {name, value} of getSearchParaFormData()) {
        if (name.startsWith('search') || ['page', 'recordPerPage', 'sortField', 'sortDirection'].includes(name)) {
            target.searchParams.set(name, value);
        }
    }
    location.href = target.href;
}

async function submitAgencyWrite() {
    if (!validateRegistrationId(document.getElementById('agencyWriteForm').elements['id'])) return;
    if (document.getElementById('agencyWriteForm').dataset.submitting === 'true') return;
	if (!validateAgencyForm('agencyWriteForm')) return;
	if (!isIdUnique || checkedId !== document.getElementById('id').value.trim()) {
		alert('아이디 중복 확인을 완료하세요.');
		document.getElementById('id').focus();
		return;
	}
	const form = document.getElementById('agencyWriteForm');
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
    form.action = contextPath + '/agency/doWrite';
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
function cancelAgencyWrite() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/agency/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function deleteAgency() {
	if (!confirm('삭제하시겠습니까?')) return;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/agency/delete';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function goAgencyUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/agency/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitAgencyUpdate() {
    if (document.getElementById('agencyUpdateForm').dataset.submitting === 'true') return;
	if (!validateAgencyForm('agencyUpdateForm')) return;
	const form = document.getElementById('agencyUpdateForm');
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
    form.action = contextPath + '/agency/doUpdate';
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
function cancelAgencyUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/agency/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'id', value: document.getElementById('agencyUpdateForm').elements['id'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validateAgencyForm(formId) {
	const form = document.getElementById(formId);
	const fields = [
		{name: 'id', message: '아이디를 입력하세요.'},
		{name: 'nm', message: '발주처명을 입력하세요.'}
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
            alert('발주처 아이디, 이름, 연락처, 대표자 정보, 주소는 각 50자 이내로 입력하세요.');
            element.focus();
            return false;
        }
    }
    const idElement = form.elements['id'];
	const id = idElement.value.trim().toLowerCase();
	idElement.value = id;
	if (id.startsWith('a0') && id.length !== 6) {
		alert('아이디가 a0 로 시작하는 경우 아이디는 6자리이어야 합니다.');
		idElement.focus();
		return false;
	}
	if (id.startsWith('a0') && !/^a[0-9]+$/.test(id)) {
		alert('아이디가 a0로 시작하는 경우 a 뒤에는 숫자만 입력해야 합니다.');
		idElement.focus();
		return false;
	}
	return true;
}

function syncAgencyListSort() {
    const select = document.getElementById('agencyListSort');
    if (!select) return;
    const [field, direction] = select.value.split(':');
    if (!['regDate', 'nm', 'phone'].includes(field) || !['asc', 'desc'].includes(direction)) return;
    const form = document.getElementById('searchParaForm');
    form.elements['sortField'].value = field;
    form.elements['sortDirection'].value = direction;
}
function getSearchParaFormData() {
    syncAgencyListSort();
	const form = document.getElementById('searchParaForm');
	const formData = new FormData(form);
	return Array.from(formData.entries()).map(([name, value]) => ({
	    name,
	    value
	}));
}

//////////////////////////////////////////////////

let agencyListRequest = null;

function agencyListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function agencyDetailLink(agency, page) {
    const link = agencyListElement('a', '', agency.nm ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goAgencyDetail(page, agency.id);
    });
    return link;
}

function renderAgencyList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['id', '발주처ID'],['nm', '발주처명'],
            ['presidentNm', '대표자'], ['phone', '전화'],
            ['fax', '팩스'], ['email', '이메일'],
            ['useYn', '사용']
        ];
        columns.push(['attachmentSummary', '첨부파일']);

        columns.push(['regDate', '등록일자']);
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = agencyListElement('th');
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
                goAgencyList(1);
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
        items.forEach(agency => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'nm') cell.appendChild(agencyDetailLink(agency, pageInfo.page));
                else if (field === 'attachmentSummary') {
                    cell.className = 'attachment-summary';
                    cell.textContent = formatAttachmentSummary(agency);
                }
                else if (field === 'regDate') {
                    cell.className = 'list-registration-date';
                    cell.textContent = formatListRegistrationDate(agency[field]);
                }
                else cell.textContent = agency[field] ?? '';
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = agencyListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(agency => {
            const card = agencyListElement('div', 'content-card');
            const title = agencyListElement('div', 'content-card-title');
            title.appendChild(agencyDetailLink(agency, pageInfo.page));
            const info = agencyListElement('div', 'content-card-info');
            info.appendChild(agencyListElement('span', '', '전화: ' + (agency.phone ?? '')));
            card.appendChild(title);
            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(agencyListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = agencyListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goAgencyList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = agencyListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goAgencyList);
}

async function loadAgencyList(page) {
    const results = document.getElementById('agencyListResults');
    const status = document.getElementById('agencyListStatus');
    if (agencyListRequest) agencyListRequest.abort();
    const request = new AbortController();
    agencyListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/agency/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (agencyListRequest !== request) return;
        if (!Array.isArray(data.agencyList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderAgencyList(results, data.agencyList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && agencyListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (agencyListRequest === request) {
            finishLoading();
            agencyListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('agencyListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goAgencyList();
    });
    loadAgencyList(Number(results.dataset.page) || 1);
});