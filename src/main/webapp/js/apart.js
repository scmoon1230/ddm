
let isIdUnique = false;
let checkedId = '';

function goApartList(page) {
    if (document.getElementById('apartListResults')) {
        return loadApartList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/apart/list';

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

function goApartDetail(page, id) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/apart/detail';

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

function goApartWrite() {
    const target = new URL(contextPath + '/apart/write', location.href);
    for (const {name, value} of getSearchParaFormData()) {
        if (name.startsWith('search') || ['page', 'recordPerPage', 'sortField', 'sortDirection'].includes(name)) {
            target.searchParams.set(name, value);
        }
    }
    location.href = target.href;
}

async function submitApartWrite() {
    if (!validateRegistrationId(document.getElementById('apartWriteForm').elements['id'])) return;
    if (document.getElementById('apartWriteForm').dataset.submitting === 'true') return;
	if (!validateApartForm('apartWriteForm')) return;
	if (!isIdUnique || checkedId !== document.getElementById('id').value.trim()) {
		alert('아이디 중복 확인을 완료하세요.');
		document.getElementById('id').focus();
		return;
	}
	const form = document.getElementById('apartWriteForm');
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
    form.action = contextPath + '/apart/doWrite';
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

function cancelApartWrite() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/apart/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function deleteApart() {
	if (!confirm('삭제하시겠습니까?')) return;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/apart/delete';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function goApartUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/apart/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitApartUpdate() {
    if (document.getElementById('apartUpdateForm').dataset.submitting === 'true') return;
	if (!validateApartForm('apartUpdateForm')) return;
	const form = document.getElementById('apartUpdateForm');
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
    form.action = contextPath + '/apart/doUpdate';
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

function cancelApartUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/apart/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'id', value: document.getElementById('apartUpdateForm').elements['id'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validateApartForm(formId) {
	const form = document.getElementById(formId);
	const fields = [
		{name: 'id', message: '아이디를 입력하세요.'},
		{name: 'nm', message: '아파트명을 입력하세요.'}
	];
	for (const field of fields) {
		const element = form.elements[field.name];
		if (!element || !element.value.trim()) {
			alert(field.message);
			if (element) element.focus();
			return false;
		}
	}
	for (const name of ['id', 'nm', 'phone', 'fax', 'email', 'officeLoc', 'addr1', 'addr2', 'addr3']) {
		const element = form.elements[name];
		if (element && Array.from(element.value).length > 50) {
			alert('아이디, 이름, 연락처, 관리소위치와 주소는 각 50자 이내로 입력하세요.');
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

function syncApartListSort() {
    const select = document.getElementById('apartListSort');
    if (!select) return;
    const [field, direction] = select.value.split(':');
    if (!['regDate', 'nm', 'phone', 'addr1'].includes(field) || !['asc', 'desc'].includes(direction)) return;
    const form = document.getElementById('searchParaForm');
    form.elements['sortField'].value = field;
    form.elements['sortDirection'].value = direction;
}
function getSearchParaFormData() {
    syncApartListSort();
	const form = document.getElementById('searchParaForm');
	const formData = new FormData(form);
	return Array.from(formData.entries()).map(([name, value]) => ({
	    name,
	    value
	}));
}

//////////////////////////////////////////////////

let apartListRequest = null;

function apartListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function apartDetailLink(apart, page) {
    const link = apartListElement('a', '', apart.nm ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goApartDetail(page, apart.id);
    });
    return link;
}

function renderApartList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['nm', '아파트명'], ['phone', '전화'], ['addr1', '주소'],
            ['fax', '팩스'], ['email', '이메일'],
            ['officeLoc', '관리소위치'], ['useYn', '사용']
        ];
        columns.push(['attachmentSummary', '첨부파일']);

        columns.push(['regDate', '등록일자']);
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = apartListElement('th');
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
            cell.className = 'apart-sort-header';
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
                goApartList(1);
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
        items.forEach(apart => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'nm') cell.appendChild(apartDetailLink(apart, pageInfo.page));
                else if (field === 'attachmentSummary') {
                    cell.className = 'attachment-summary';
                    cell.textContent = formatAttachmentSummary(apart);
                }
                else if (field === 'regDate') {
                    cell.className = 'list-registration-date';
                    cell.textContent = formatListRegistrationDate(apart[field]);
                }
                else cell.textContent = apart[field] ?? '';
                if (['addr1', 'officeLoc'].includes(field)) cell.className = 'apart-location';
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = apartListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(apart => {
            const card = apartListElement('div', 'content-card');
            const title = apartListElement('div', 'content-card-title');
            title.appendChild(apartDetailLink(apart, pageInfo.page));
            const info = apartListElement('div', 'content-card-info');
            info.appendChild(apartListElement('span', '', '전화: ' + (apart.phone ?? '')));
            info.appendChild(apartListElement('span', '', '주소: ' + (apart.addr1 ?? '')));
            card.appendChild(title);
            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(apartListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = apartListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goApartList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = apartListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goApartList);
}

async function loadApartList(page) {
    const results = document.getElementById('apartListResults');
    const status = document.getElementById('apartListStatus');
    if (apartListRequest) apartListRequest.abort();
    const request = new AbortController();
    apartListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/apart/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (apartListRequest !== request) return;
        if (!Array.isArray(data.apartList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderApartList(results, data.apartList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && apartListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (apartListRequest === request) {
            finishLoading();
            apartListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('apartListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goApartList();
    });
    loadApartList(Number(results.dataset.page) || 1);
});
