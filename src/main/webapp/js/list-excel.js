// Export all matching data; paging controls are deliberately excluded.
document.addEventListener('click', async event => {
    const button = event.target.closest('[data-export-list]');
    if (!button) return;
    const results = document.querySelector('.list-workspace > .list-results');
    const form = document.getElementById('searchParaForm');
    if (!form || !results || results.getAttribute('aria-busy') === 'true') {
        alert('목록 조회가 끝난 후 다시 시도해 주세요.');
        return;
    }
    const buttons = Array.from(document.querySelectorAll('[data-export-list]'));
    if (buttons.some(item => item.disabled)) return;
    const params = new URLSearchParams();
    for (const [name, value] of new FormData(form)) {
        if (name.startsWith('search') || name === 'sortField' || name === 'sortDirection') {
            params.append(name, value);
        }
    }
    const title = document.querySelector('.content-header h2')?.textContent.trim() || '목록';
    const now = new Date();
    const date = [now.getFullYear(), String(now.getMonth() + 1).padStart(2, '0'),
        String(now.getDate()).padStart(2, '0')].join('');
    const endpoint = new URL(form.action, location.href);
    endpoint.pathname = endpoint.pathname.replace(/\/(?:list|permitlist)$/, '/excel');
    endpoint.search = '';
    buttons.forEach(item => { item.disabled = true; });
    const hideSpinner = showScreenSpinner('검색 결과 전체를 엑셀로 내려받는 중...');
    try {
        const response = await fetch(endpoint.href, {
            method: 'POST',
            credentials: 'same-origin',
            headers: {'Accept': 'application/vnd.ms-excel'},
            body: params
        });
        if (!response.ok || !response.headers.get('Content-Type')?.includes('application/vnd.ms-excel')) {
            throw new Error('XLS download failed');
        }
        const url = URL.createObjectURL(await response.blob());
        const link = document.createElement('a');
        link.href = url;
        link.download = title.replace(/[\\/:*?"<>|]/g, '_') + '_' + date + '_전체.xls';
        link.hidden = true;
        document.body.appendChild(link);
        link.click();
        link.remove();
        setTimeout(() => URL.revokeObjectURL(url), 60000);
    } catch (error) {
        alert('엑셀 파일을 내려받지 못했습니다. 검색 조건을 확인하고 다시 시도해 주세요.');
    } finally {
        hideSpinner();
        buttons.forEach(item => { item.disabled = false; });
    }
});