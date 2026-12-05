// Shared project search, navigation and list rendering.
function goProjectDetail(page, id) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/project/detail';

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

function goProjectWrite() {
    const target = new URL(contextPath + '/project/write', location.href);
    for (const {name, value} of getSearchParaFormData()) {
        if (name.startsWith('search') || ['page', 'recordPerPage', 'sortField', 'sortDirection'].includes(name)) {
            target.searchParams.set(name, value);
        }
    }
    location.href = target.href;
}


function syncProjectTypeSearch() {
    const group = document.querySelector('#searchParaForm .project-type-options');
    if (!group) return;
    document.getElementById('searchTypeCd').value = Array.from(
        group.querySelectorAll('.project-type-option:checked'), input => input.value
    ).join(',');
}
function syncProjectProcessSearch() {
    const group = document.querySelector('#searchParaForm [aria-labelledby="searchProcessLabel"]');
    if (!group) return;
    document.getElementById('searchProcessCd').value = Array.from(
        group.querySelectorAll('.project-process-option:checked'), input => input.value
    ).join(',');
}

document.addEventListener('change', event => {
    if (event.target.matches('.project-process-option')) syncProjectProcessSearch();
    if (event.target.matches('.project-type-option')) syncProjectTypeSearch();
});

function syncProjectListSort() {
    const select = document.getElementById('projectListSort');
    if (!select) return;
    const [field, direction] = select.value.split(':');
    if (!['regDate', 'constDateFr', 'apartNm', 'contractorNm', 'agencyNm'].includes(field)
            || !['asc', 'desc'].includes(direction)) return;
    if (field === 'agencyNm' && (typeof useAgency === 'undefined' || useAgency !== true)) return;
    const form = document.getElementById('searchParaForm');
    form.elements['sortField'].value = field;
    form.elements['sortDirection'].value = direction;
}
function getSearchParaFormData() {
    syncProjectListSort();
    syncProjectProcessSearch();
    syncProjectTypeSearch();
	const form = document.getElementById('searchParaForm');
	const formData = new FormData(form);
	return Array.from(formData.entries()).map(([name, value]) => ({
	    name,
	    value
	}));
}

//////////////////////////////////////////////////


function projectListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function projectDetailLink(project, page) {
    const link = projectListElement('a', '', project.addrDetail ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goProjectDetail(page, project.id);
    });
    return link;
}

// Compare calendar dates, excluding the threshold day itself.
function projectIsPastStartReminder(project, today = new Date()) {
    const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(project.constDateFr ?? '');
    if (!match) return false;
    const year = Number(match[1]);
    const month = Number(match[2]) - 1;
    const day = Number(match[3]);
    const threshold = new Date(year, month, day);
    if (threshold.getFullYear() !== year || threshold.getMonth() !== month || threshold.getDate() !== day) {
        return false;
    }
    threshold.setDate(threshold.getDate() - 2);
    const currentDate = new Date(today.getFullYear(), today.getMonth(), today.getDate());
    return currentDate > threshold;
}

function renderProjectList(results, items, pageInfo, deadlineColumns = [], showConstruction = true) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['contractorNm', '시공업체'], ...(typeof useAgency !== 'undefined' && useAgency === true ? [['agencyNm', '발주처']] : []), ['apartNm', '아파트'],
            ['addrDetail', '주소(동-호)'], ['typeNm', '유형'], ['processNm', '진행상태'], ['runnerNm', '수행자'], ['runDate', '수행일자'],
            ...deadlineColumns,
            ...(showConstruction ? [ ['constDateFr', '공사시작'], ['constDateTo', '공사종료'], ['constDays', '공사/작업일수']] : [])
        ];
        columns.push(['attachmentSummary', '첨부파일']);
        columns.push(['regDate', '등록일자']);
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = projectListElement('th');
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
            cell.className = 'project-sort-header';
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
                goProjectList(1);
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
        items.forEach(project => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'addrDetail') cell.appendChild(projectDetailLink(project, pageInfo.page));
                else if (field === 'attachmentSummary') {
                    cell.className = 'attachment-summary';
                    cell.textContent = formatAttachmentSummary(project);
                }
                else if (field === 'constDays') {
                    cell.className = 'table-center';
                    cell.textContent = project.constDays == null && project.workDays == null
                        ? '' : (project.constDays ?? '') + ' / ' + (project.workDays ?? '');
                }
                else if (field === 'regDate') {
                    cell.className = 'list-registration-date';
                    cell.textContent = formatListRegistrationDate(project[field]);
                }
                else cell.textContent = project[field] ?? '';
                if (field === 'processNm' && project.processCd === 'WAITING') {
                    cell.classList.add('project-status-waiting');
                } else if (field === 'processNm' && project.processCd === 'GOING') {
                    cell.classList.add('project-in-progress');
                }
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = projectListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(project => {
            const card = projectListElement('div', 'content-card');
            const title = projectListElement('div', 'content-card-title');
			const link = projectDetailLink(project, pageInfo.page);
			link.textContent = [project.apartNm, project.addrDetail, project.contractorNm]
			                .map(value => value ?? '').join(' / ');
            title.appendChild(link);
            const info = projectListElement('div', 'content-card-info');
            if (results.id !== 'projectListResults' && typeof useAgency !== 'undefined' && useAgency === true) info.appendChild(projectListElement('span', '', '발주처: ' + (project.agencyNm ?? '')));
            const typeAndStatus = projectListElement('span', '', (project.typeNm ?? '') + ' / ');
            const status = projectListElement('span', '', project.processNm ?? '');
            if (project.processCd === 'WAITING') {
                status.classList.add('project-status-waiting');
            } else if (project.processCd === 'GOING') {
                status.classList.add('project-in-progress');
            }
            typeAndStatus.appendChild(status);
            info.appendChild(typeAndStatus);
            info.appendChild(projectListElement('span', '', '수행자: ' + (project.runnerNm ?? '')));
            info.appendChild(projectListElement('span', '', '수행일자: ' + (project.runDate ?? '')));
            if (showConstruction) info.appendChild(projectListElement('span', '', '공사시작: ' + (project.constDateFr ?? '')));
            if (showConstruction) info.appendChild(projectListElement('span', '', '공사종료: ' + (project.constDateTo ?? '')));
            card.appendChild(title);
            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(projectListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = projectListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goProjectList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = projectListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goProjectList);
}


