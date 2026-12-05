
let isIdUnique = false;
let checkedId = '';

function goUserList(page) {
    if (document.getElementById('userListResults')) {
        return loadUserList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/user/list';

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

function goUserDetail(page, id) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/user/detail';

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

function goUserWrite() {
    const target = new URL(contextPath + '/user/write', location.href);
    for (const {name, value} of getSearchParaFormData()) {
        if (name.startsWith('search') || ['page', 'recordPerPage', 'sortField', 'sortDirection'].includes(name)) {
            target.searchParams.set(name, value);
        }
    }
    location.href = target.href;
}

async function submitUserWrite() {
    if (!validateRegistrationId(document.getElementById('userWriteForm').elements['loginId'])) return;
    if (document.getElementById('userWriteForm').dataset.submitting === 'true') return;
	if (!validateUserForm('userWriteForm', true)) return;
	if (!isIdUnique || checkedId !== document.getElementById('loginId').value.trim()) {
		alert('아이디 중복 확인을 완료하세요.');
		document.getElementById('loginId').focus();
		return;
	}
	const form = document.getElementById('userWriteForm');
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
    form.action = contextPath + '/user/doWrite';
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
function cancelUserWrite() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/user/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function deleteUser() {
	if (!confirm('삭제하시겠습니까?')) return;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/user/delete';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function goUserUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/user/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitUserUpdate() {
    if (document.getElementById('userUpdateForm').dataset.submitting === 'true') return;
	if (!validateUserForm('userUpdateForm', false)) return;
	const form = document.getElementById('userUpdateForm');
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
    form.action = contextPath + '/user/doUpdate';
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
function cancelUserUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/user/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'id', value: document.getElementById('userUpdateForm').elements['id'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validateUserForm(formId, isWrite) {
	const form = document.getElementById(formId);
	const requiredFields = [
		...(isWrite ? [{ name: 'loginId', message: '로그인 ID를 입력하세요.' }] : []),
		...(isWrite ? [{ name: 'loginPw', message: '로그인 PW를 입력하세요.' }] : []),
		...(isWrite ? [{ name: 'roleCd', message: '역할을 선택하세요.' }] : []),
		{ name: 'nm', message: '이름을 입력하세요.' }
	];

	for (const field of requiredFields) {
		const element = form.elements[field.name];
		if (!element || !element.value.trim()) {
			alert(field.message);
			if (element) element.focus();
			return false;
		}
	}
	return true;
}

// The mobile sort selector shares the existing list/navigation search fields.
function syncUserListSort() {
    const select = document.getElementById('userListSort');
    if (!select) return;
    const [field, direction] = select.value.split(':');
    if (!['regDate', 'nm', 'loginId'].includes(field) || !['asc', 'desc'].includes(direction)) return;
    const form = document.getElementById('searchParaForm');
    form.elements['sortField'].value = field;
    form.elements['sortDirection'].value = direction;
}

function getSearchParaFormData() {
    syncUserListSort();
	const form = document.getElementById('searchParaForm');
	const formData = new FormData(form);
	return Array.from(formData.entries()).map(([name, value]) => ({
	    name,
	    value
	}));
}

//////////////////////////////////////////////////

let userListRequest = null;

function userListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function userDetailLink(user, page) {
    const link = userListElement('a', '', user.nm ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goUserDetail(page, user.id);
    });
    return link;
}

function renderUserList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['loginId', '로그인 ID'], ['nm', '사용자명'], ['phone', '전화'],
            ['roleNm', '역할'], //['rankNm', '직급'],
			['useYn', '사용']
        ];
        columns.push(['attachmentSummary', '첨부파일']);
        columns.push(['regDate', '등록일자']);
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = userListElement('th');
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
            cell.className = 'user-sort-header';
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
                goUserList(1);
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
        items.forEach(user => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'nm') cell.appendChild(userDetailLink(user, pageInfo.page));
                else if (field === 'attachmentSummary') {
                    cell.className = 'attachment-summary';
                    cell.textContent = formatAttachmentSummary(user);
                }
                else if (field === 'regDate') {
                    cell.className = 'list-registration-date';
                    cell.textContent = formatListRegistrationDate(user[field]);
                }
                else cell.textContent = user[field] ?? '';
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = userListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(user => {
            const card = userListElement('div', 'content-card');
            const title = userListElement('div', 'content-card-title');
            const link = userDetailLink(user, pageInfo.page);
            const loginId = userListElement('span', 'user-list-id', '(' + (user.loginId ?? '') + ')');
            link.append(document.createTextNode(' '), loginId);
            title.appendChild(link);
            const info = userListElement('div', 'content-card-info');
            info.appendChild(userListElement('span', '', '전화: ' + (user.phone ?? '')));
            info.appendChild(userListElement('span', '', '직급: ' + (user.rankNm ?? '')));
            card.appendChild(title);
            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(userListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = userListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goUserList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = userListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goUserList);
}

async function loadUserList(page) {
    const results = document.getElementById('userListResults');
    const status = document.getElementById('userListStatus');
    if (userListRequest) userListRequest.abort();
    const request = new AbortController();
    userListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/user/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (userListRequest !== request) return;
        if (!Array.isArray(data.userList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderUserList(results, data.userList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && userListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (userListRequest === request) {
            finishLoading();
            userListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('userListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goUserList();
    });
    loadUserList(Number(results.dataset.page) || 1);
});


