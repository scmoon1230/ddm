



function goProjectList(page) {
    if (document.getElementById('projectListResults')) {
        return loadProjectList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath + (document.getElementById('searchParaForm')?.elements['searchPermitList']?.value === 'Y'
        ? '/project/permitlist' : '/project/list');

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

async function submitProjectWrite() {
    if (document.getElementById('projectWriteForm').dataset.submitting === 'true') return;
    if (!validateProjectForm('projectWriteForm', true)) return;


    const form = document.getElementById('projectWriteForm');
    const fileInputs = Array.from(form.querySelectorAll('input[type="file"]:not(:disabled)'));
    for (const input of fileInputs) {
        if (!validateAttachmentFiles(input.files)) return;
    }
    const files = fileInputs.flatMap(input => Array.from(input.files));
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
    form.action = contextPath + '/project/doWrite';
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
    let typeCd = form.querySelector('input[name="typeCd"]');
    if (!typeCd) {
        typeCd = document.createElement('input');
        typeCd.type = 'hidden';
        typeCd.name = 'typeCd';
        form.appendChild(typeCd);
    }
    typeCd.value = Array.from(form.querySelectorAll('input[name="typeCdOption"]:checked'))
        .map(element => element.value).join(',');
    let actionCd = form.querySelector('input[name="actionCd"]');
    if (!actionCd) {
        actionCd = document.createElement('input');
        actionCd.type = 'hidden';
        actionCd.name = 'actionCd';
        form.appendChild(actionCd);
    }
    actionCd.value = Array.from(form.querySelectorAll('input[name="actionCdOption"]:checked'))
        .map(element => element.value).join(',');
    let inspectionTargetCd = form.querySelector('input[name="inspectionTargetCd"]');
    if (!inspectionTargetCd) {
        inspectionTargetCd = document.createElement('input');
        inspectionTargetCd.type = 'hidden';
        inspectionTargetCd.name = 'inspectionTargetCd';
        form.appendChild(inspectionTargetCd);
    }
    inspectionTargetCd.value = Array.from(form.querySelectorAll('input[name="inspectionTargetCdOption"]:checked'))
        .map(element => element.value).join(',');
    await saveFormAsync(form, async () => {
        if (!await updateProjectDays(form)) return false;
        return validateProjectForm('projectWriteForm', true);
    });
}
function cancelProjectWrite() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath + (document.getElementById('searchParaForm')?.elements['searchPermitList']?.value === 'Y'
        ? '/project/permitlist' : '/project/list');

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function deleteProject() {
	if (!confirm('삭제하시겠습니까?')) return;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/project/delete';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function goProjectUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/project/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitProjectUpdate() {
    if (document.getElementById('projectUpdateForm').dataset.submitting === 'true') return;
    if (!validateProjectForm('projectUpdateForm', false)) return;


    const form = document.getElementById('projectUpdateForm');
    const fileInputs = Array.from(form.querySelectorAll('input[type="file"]:not(:disabled)'));
    for (const input of fileInputs) {
        if (!validateAttachmentFiles(input.files)) return;
    }
    const files = fileInputs.flatMap(input => Array.from(input.files));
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
    form.action = contextPath + '/project/doUpdate';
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
    let typeCd = form.querySelector('input[name="typeCd"]');
    if (!typeCd) {
        typeCd = document.createElement('input');
        typeCd.type = 'hidden';
        typeCd.name = 'typeCd';
        form.appendChild(typeCd);
    }
    typeCd.value = Array.from(form.querySelectorAll('input[name="typeCdOption"]:checked'))
        .map(element => element.value).join(',');
    let actionCd = form.querySelector('input[name="actionCd"]');
    if (!actionCd) {
        actionCd = document.createElement('input');
        actionCd.type = 'hidden';
        actionCd.name = 'actionCd';
        form.appendChild(actionCd);
    }
    actionCd.value = Array.from(form.querySelectorAll('input[name="actionCdOption"]:checked'))
        .map(element => element.value).join(',');
    let inspectionTargetCd = form.querySelector('input[name="inspectionTargetCd"]');
    if (!inspectionTargetCd) {
        inspectionTargetCd = document.createElement('input');
        inspectionTargetCd.type = 'hidden';
        inspectionTargetCd.name = 'inspectionTargetCd';
        form.appendChild(inspectionTargetCd);
    }
    inspectionTargetCd.value = Array.from(form.querySelectorAll('input[name="inspectionTargetCdOption"]:checked'))
        .map(element => element.value).join(',');
    await saveFormAsync(form, async () => {
        if (!await updateProjectDays(form)) return false;
        return validateProjectForm('projectUpdateForm', false);
    });
}
function cancelProjectUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/project/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'id'  , value: document.getElementById('projectUpdateForm').elements['id'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validateProjectForm(formId, isWrite) {
    const form = document.getElementById(formId);
    const fields = [
		...(isWrite ? [{name: 'contractorId', message: '시공업체를 선택하세요.'}] : []),
		...(isWrite && (typeof useAgency !== 'undefined' && useAgency === true) ? [{name: 'agencyId', message: '발주처를 선택하세요.'}] : []),
		...(isWrite ? [{name: 'apartId', message: '아파트를 선택하세요.'}] : []),
		{name: 'addrDetail', message: '주소를 입력하세요.'},
        {name: 'runnerId', message: '수행자를 선택하세요.'}
	];
	for (const field of fields) {
		const element = form.elements[field.name];
		if (!element || !element.value.trim()) {
			alert(field.message);
			if (element) { revealProjectField(element); element.focus(); }
			return false;
		}
	}
	    const selectedTypes = Array.from(form.querySelectorAll('input[name="typeCdOption"]:checked'));
    if (!selectedTypes.some(element => element.value.trim())) {
        alert('유형을 하나 이상 선택하세요.');
        const firstOption = form.querySelector('input[name="typeCdOption"]');
        if (firstOption) firstOption.focus();
        return false;
    }
    for (const [name, label] of [['permitDeadline', '허가처리기한'], ['inspectionDeadline', '검사처리기한'], ['permitDate', '허가처리일'], ['inspectionDate', '검사처리일'], ['firesafetyDate', '방화시설설치일']]) {
        const element = form.elements[name];
        if (element && (!element.validity.valid || (element.value && !/^\d{4}-\d{2}-\d{2}$/.test(element.value)))) {
            alert(label + '을 올바른 날짜로 입력하세요.');
            revealProjectField(element); element.focus();
            return false;
        }
    }
    for (const name of ['constDays', 'workDays']) {
        const element = document.getElementById(formId).elements[name];
        if (element && element.value !== '' && (!element.validity.valid || !Number.isInteger(Number(element.value)) || Number(element.value) < -2147483648 || Number(element.value) > 2147483647)) {
            alert('공사일수와 작업일수는 정수로 입력하세요.');
            revealProjectField(element); element.focus();
            return false;
        }
    }
    const limits = [
        {name: 'id', label: '아이디', max: 50},
        {name: 'contractorId', label: '시공업체', max: 50},
        {name: 'agencyId', label: '발주처', max: 50},
        {name: 'apartId', label: '아파트', max: 50},
        {name: 'chargerNm', label: '책임자이름', max: 50},
        {name: 'chargerPhone', label: '책임자전화', max: 50},
        {name: 'processCd', label: '절차코드', max: 50},
        {name: 'constDateFr', label: '공사시작일', max: 50},
        {name: 'constDateTo', label: '공사종료일', max: 50},
        {name: 'completionDateRequest', label: '완료요청일', max: 50},
        {name: 'completionDateResult', label: '완료결과일', max: 50},
        {name: 'proprietorNm', label: '집주인이름', max: 50},
        {name: 'proprietorPhone', label: '집주인연락처', max: 50},
        {name: 'addrDetail', label: '주소', max: 50},
        {name: 'noisyDate', label: '소음일', max: 500}
    ];
    for (const field of limits) {
        const element = document.getElementById(formId).elements[field.name];
        if (element && Array.from(element.value.trim()).length > field.max) {
            alert(field.label + '은(는) ' + field.max + '자 이내로 입력하세요.');
            revealProjectField(element); element.focus();
            return false;
        }
    }
    for (const [name, label, max] of [['typeCd', '유형', 50], ['actionCd', '작업내역', 500], ['inspectionTargetCd', '사용검사대상', 50]]) {
        const selected = Array.from(form.querySelectorAll('input[name="' + name + 'Option"]:checked'));
        if (Array.from(selected.map(element => element.value).join(',')).length > max) {
            alert(label + ' 코드는 쉼표를 포함하여 ' + max + '자 이내로 선택하세요.');
            if (selected.length) selected[0].focus();
            return false;
        }
    }

    return true;
}

function activateProjectTab(kind) {
    document.querySelectorAll('[data-project-tab]').forEach((tab, index) => {
        const selected = tab.dataset.projectTab === kind;
        tab.setAttribute('aria-selected', String(selected));
        tab.tabIndex = selected || (kind == null && index === 0) ? 0 : -1;
    });
    document.querySelectorAll('[data-project-panel]').forEach(panel => {
        panel.hidden = panel.dataset.projectPanel !== kind;
    });
}
function revealProjectField(element) {
    const panel = element.closest('[data-project-panel]');
    if (panel) activateProjectTab(panel.dataset.projectPanel);
}
document.addEventListener('DOMContentLoaded', () => {
    const tabs = Array.from(document.querySelectorAll('[data-project-tab]'));
    if (!tabs.length) return;
    const selectedTypes = new Set((document.querySelector('.project-type-tabs').dataset.projectTypes || '')
        .split(',').map(code => code.trim()));
    const initialTab = document.getElementById('projectWriteForm') ? null
        : tabs.find(tab => selectedTypes.has(tab.dataset.projectTab.toUpperCase()));
    activateProjectTab(initialTab ? initialTab.dataset.projectTab : null);
    tabs.forEach((tab, index) => {
        tab.addEventListener('click', () => activateProjectTab(tab.dataset.projectTab));
        tab.addEventListener('keydown', event => {
            let next;
            if (event.key === 'ArrowRight') next = (index + 1) % tabs.length;
            else if (event.key === 'ArrowLeft') next = (index + tabs.length - 1) % tabs.length;
            else if (event.key === 'Home') next = 0;
            else if (event.key === 'End') next = tabs.length - 1;
            else return;
            event.preventDefault();
            activateProjectTab(tabs[next].dataset.projectTab);
            tabs[next].focus();
        });
    });
    const form = document.getElementById('projectWriteForm') || document.getElementById('projectUpdateForm');
    if (!form) return;
    form.addEventListener('invalid', event => revealProjectField(event.target), true);
    // Drawing uploads still follow the server's PERMIT authorization rule.
    const syncDrawingInputs = () => {
        const permit = Array.from(form.querySelectorAll('input[name="typeCdOption"]:checked'))
            .some(option => option.value === 'PERMIT');
        form.querySelectorAll('[data-permit-attachment] input').forEach(input => { input.disabled = !permit; });
    };
    syncDrawingInputs();
    form.addEventListener('change', event => {
        if (event.target.matches('input[name="typeCdOption"]')) syncDrawingInputs();
    });
});
// 선택한 시공업체에 연결된 발주처만 표시한다.
function loadProjectAgencyList(restoreSelection = false) {
    if (typeof useAgency === 'undefined' || useAgency !== true) return;
    const form = document.getElementById('projectWriteForm');
    const template = document.getElementById('projectAgencyOptions');
    if (!form || !template) return;
    const contractor = form.elements['contractorId'];
    const agency = form.elements['agencyId'];
    const selected = contractor.options[contractor.selectedIndex];
    const ids = new Set((selected?.dataset.agencyIds || '').split(',').map(id => id.trim()).filter(Boolean));
    agency.replaceChildren(new Option(contractor.value ? '-- 선택 --' : '-- 시공업체를 먼저 선택하세요 --', ''));
    if (contractor.value) {
        template.content.querySelectorAll('option').forEach(option => {
            if (ids.has(option.value)) agency.appendChild(option.cloneNode(true));
        });
    }
    agency.disabled = !contractor.value;
    if (restoreSelection) agency.value = agency.dataset.selectedId || '';
    if (!agency.value) agency.value = '';
}

document.addEventListener('DOMContentLoaded', () => loadProjectAgencyList(true));
// Both dates are included. The server supplies the same calculation when saving.
async function updateProjectDays(form) {
    const from = form.elements.constDateFr;
    const to = form.elements.constDateTo;
    const total = form.elements.constDays;
    const working = form.elements.workDays;
    const status = form.querySelector('[data-project-days-status]');
    const version = (form.projectDaysVersion || 0) + 1;
    form.projectDaysVersion = version;
    total.value = '';
    working.value = '';
    to.setCustomValidity('');
    working.setCustomValidity('');
    // status.textContent = '';
    if (!from.value || !to.value) return true;
    if (!from.validity.valid || !to.validity.valid || to.value < from.value) {
        status.textContent = '공사종료일은 공사시작일 이후여야 합니다.';
        to.setCustomValidity(status.textContent);
        return false;
    }
    const days = (Date.parse(to.value + 'T00:00:00Z') - Date.parse(from.value + 'T00:00:00Z')) / 86400000 + 1;
    total.value = days;
    working.setCustomValidity('작업일수를 계산하고 있습니다.');
    status.textContent = '작업일수를 계산하고 있습니다.';
    try {
        const response = await fetch(contextPath + '/api/projectDays?' + new URLSearchParams({from: from.value, to: to.value}));
        const data = await response.json();
        if (version !== form.projectDaysVersion) return false;
        if (!response.ok) throw new Error(data.message || '작업일수를 계산하지 못했습니다.');
        if (!Number.isInteger(data.constDays) || !Number.isInteger(data.workDays)) throw new Error('일수 계산 결과를 확인하지 못했습니다.');
        total.value = data.constDays;
        working.value = data.workDays;
        working.setCustomValidity('');
        // status.textContent = '';
        return true;
    } catch (error) {
        if (version !== form.projectDaysVersion) return false;
        working.value = '';
        working.setCustomValidity(error.message);
        status.textContent = error.message + ' 날짜를 다시 변경하거나 저장 버튼으로 재시도하세요.';
        return false;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('projectWriteForm') || document.getElementById('projectUpdateForm');
    if (!form) return;
    const status = document.createElement('p');
    status.dataset.projectDaysStatus = 'true';
    status.id = 'projectDaysStatus';
    status.setAttribute('role', 'status');
    form.elements.workDays.parentElement.appendChild(status);
    for (const name of ['constDays', 'workDays']) {
        form.elements[name].readOnly = true;
        form.elements[name].setAttribute('aria-describedby', status.id);
    }
    for (const name of ['constDateFr', 'constDateTo']) {
        form.elements[name].addEventListener('change', () => updateProjectDays(form));
    }
    updateProjectDays(form);
});

//////////////////////////////////////////////////

let projectListRequest = null;

async function loadProjectList(page) {

    const searchForm = document.getElementById('searchParaForm');
    for (const field of ['searchConstDateFr', 'searchConstDateTo']) {
        const from = searchForm.elements[field];
        const to = searchForm.elements[field + 'End'];
        if (from && to && from.value && to.value && from.value > to.value) {
            alert('검색 기간의 종료일은 시작일 이후여야 합니다.');
            to.focus();
            return;
        }
    }
    if (!searchForm.reportValidity()) return;
    const results = document.getElementById('projectListResults');
    const status = document.getElementById('projectListStatus');
    if (projectListRequest) projectListRequest.abort();
    const request = new AbortController();
    projectListRequest = request;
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
        if (projectListRequest !== request) return;
        if (!Array.isArray(data.projectList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderProjectList(results, data.projectList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && projectListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (projectListRequest === request) {
            finishLoading();
            projectListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const detailStatus = document.getElementById('projectDetailStatus');
    if (detailStatus && detailStatus.dataset.processCd === 'GOING'
            && projectIsPastStartReminder({ constDateFr: detailStatus.dataset.constDateFr })) {
        detailStatus.classList.add('project-start-reminder');
    }
    const results = document.getElementById('projectListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goProjectList();
    });
    loadProjectList(Number(results.dataset.page) || 1);
});

function openProjectConstructionNotice(button) {
    window.open(button.dataset.noticeUrl, '_blank', 'popup,width=900,height=1000,scrollbars=yes,resizable=yes,noopener');
}