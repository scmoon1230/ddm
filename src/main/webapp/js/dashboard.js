(() => {
    'use strict';
    const root = document.querySelector('[data-dashboard-url]');
    if (!root) return;
    const refresh = document.getElementById('dashboardRefresh');
    const panels = document.getElementById('dashboardPanels');
    const number = new Intl.NumberFormat('ko-KR');
    const capacity = new Intl.NumberFormat('ko-KR', {maximumFractionDigits: 0});
    const charts = new Map();
    let request;

    function element(tag, className, text) {
        const node = document.createElement(tag);
        if (className) node.className = className;
        if (text !== undefined) node.textContent = text;
        return node;
    }
    function svgElement(tag, attributes = {}) {
        const node = document.createElementNS('http://www.w3.org/2000/svg', tag);
        for (const [name, value] of Object.entries(attributes)) node.setAttribute(name, String(value));
        return node;
    }
    function size(kb) {
        if (kb >= 1024 * 1024 * 1024) return [capacity.format(kb / (1024 * 1024 * 1024)), 'TB'];
        if (kb >= 1024 * 1024) return [capacity.format(kb / (1024 * 1024)), 'GB'];
        if (kb >= 1024) return [capacity.format(kb / 1024), 'MB'];
        return [capacity.format(kb), 'KB'];
    }
    function drawChart(container, points, title) {
        const width = Math.max(240, container.clientWidth);
        const height = 246;
        const pad = {left: 46, right: 12, top: 16, bottom: 30};
        const plotWidth = width - pad.left - pad.right;
        const plotHeight = height - pad.top - pad.bottom;
        const max = Math.max(0, ...points.map(point => point.count));
        const rawStep = Math.max(1, max / 4);
        const power = 10 ** Math.floor(Math.log10(rawStep));
        const step = [1, 2, 5, 10].find(value => value * power >= rawStep) * power;
        const top = Math.max(4 * step, Math.ceil(max / step) * step);
        const x = index => pad.left + index / Math.max(1, points.length - 1) * plotWidth;
        const y = count => pad.top + plotHeight * (1 - count / top);
        const svg = svgElement('svg', {viewBox: `0 0 ${width} ${height}`, role: 'img',
            'aria-label': `${title} 일별 등록건수, ${points[0].date}부터 ${points[points.length - 1].date}까지`});
        for (let tick = 0; tick <= top; tick += step) {
            svg.append(svgElement('line', {x1: pad.left, x2: width - pad.right, y1: y(tick), y2: y(tick), class: 'dashboard-chart-grid'}));
            const label = svgElement('text', {x: pad.left - 8, y: y(tick) + 3, 'text-anchor': 'end', class: 'dashboard-chart-label'});
            label.textContent = number.format(tick); svg.append(label);
        }
        const tickCount = Math.min(6, Math.max(2, Math.floor(plotWidth / 80) + 1));
        for (let tick = 0; tick < tickCount; tick++) {
            const index = Math.round(tick / (tickCount - 1) * (points.length - 1));
            const label = svgElement('text', {x: x(index), y: height - 8, class: 'dashboard-chart-label',
                'text-anchor': tick === 0 ? 'start' : tick === tickCount - 1 ? 'end' : 'middle'});
            label.textContent = points[index].date.slice(5).replace('-', '/'); svg.append(label);
        }
        const coordinates = points.map((point, index) => `${x(index)},${y(point.count)}`);
        svg.append(svgElement('polygon', {points: `${x(0)},${y(0)} ${coordinates.join(' ')} ${x(points.length - 1)},${y(0)}`, class: 'dashboard-chart-area'}));
        svg.append(svgElement('polyline', {points: coordinates.join(' '), class: 'dashboard-chart-line'}));
        const guide = svgElement('line', {y1: pad.top, y2: height - pad.bottom, class: 'dashboard-chart-guide', visibility: 'hidden'});
        const marker = svgElement('circle', {r: 4, class: 'dashboard-chart-marker', visibility: 'hidden'});
        svg.append(guide, marker);
        const hit = svgElement('rect', {x: pad.left, y: pad.top, width: plotWidth, height: plotHeight, fill: 'transparent'});
        const readout = container.parentElement.querySelector('[data-chart-readout]');
        hit.addEventListener('pointermove', event => {
            const bounds = svg.getBoundingClientRect();
            const localX = (event.clientX - bounds.left) / bounds.width * width;
            const index = Math.max(0, Math.min(points.length - 1, Math.round((localX - pad.left) / plotWidth * (points.length - 1))));
            guide.setAttribute('x1', x(index)); guide.setAttribute('x2', x(index)); guide.setAttribute('visibility', 'visible');
            marker.setAttribute('cx', x(index)); marker.setAttribute('cy', y(points[index].count)); marker.setAttribute('visibility', 'visible');
            readout.textContent = `${points[index].date} · ${number.format(points[index].count)}건 등록`;
        });
        hit.addEventListener('pointerleave', () => {
            guide.setAttribute('visibility', 'hidden'); marker.setAttribute('visibility', 'hidden');
            readout.textContent = '그래프에 마우스를 올리거나 아래 일별 내역을 확인하세요.';
        });
        svg.append(hit);
        container.replaceChildren(svg);
    }
    function updateChart(container, points, title) {
        let chart = charts.get(container);
        if (!chart) {
            chart = {points, title};
            if (typeof ResizeObserver !== 'undefined') {
                chart.observer = new ResizeObserver(() => drawChart(container, chart.points, chart.title));
                chart.observer.observe(container);
            }
            charts.set(container, chart);
        }
        chart.points = points; chart.title = title;
        drawChart(container, points, title);
    }
    function renderAttachments(section, data) {
        section.querySelector('[data-metric="attachmentCount"]').textContent = number.format(data.attachmentCount);
        const [value, unit] = size(data.attachmentTotalKb);
        const sizeNode = section.querySelector('[data-metric="attachmentTotalKb"]');
        sizeNode.textContent = value; sizeNode.parentElement.title = `${capacity.format(data.attachmentTotalKb)} KB`;
        section.querySelector('[data-size-unit]').textContent = unit;
    }
    function renderMetrics(section, data) {
        section.querySelector('[data-metric="totalCount"]').textContent = number.format(data.totalCount);
        renderAttachments(section, data);
    }
    function renderSection(section, data, period) {
        renderMetrics(section, data);
        const states = document.createDocumentFragment();
        for (const state of data.statuses) {
            const item = element('div'); item.dataset.state = state.code;
            item.append(element('dt', '', state.name), element('dd', '', number.format(state.count)));
            states.append(item);
        }
        if (!data.statuses.length) {
            const item = element('div'); item.append(element('dt', '', '등록된 상태 없음'), element('dd', '', '0')); states.append(item);
        }
        section.querySelector('[data-statuses]').replaceChildren(states);
        section.querySelector('[data-period]').textContent = period;
        section.querySelector('[data-period-total]').textContent = number.format(data.dailyRegistrations.reduce((sum, point) => sum + point.count, 0));
        const rows = document.createDocumentFragment();
        for (const point of data.dailyRegistrations) {
            const row = element('tr'); row.append(element('td', '', point.date), element('td', '', `${number.format(point.count)}건`)); rows.append(row);
        }
        section.querySelector('[data-daily-rows]').replaceChildren(rows);
        updateChart(section.querySelector('[data-chart]'), data.dailyRegistrations, section.querySelector('h2').textContent);
    }
    async function load() {
        if (refresh.disabled) return;
        refresh.disabled = true; panels.setAttribute('aria-busy', 'true');
        request = new AbortController();
        try {
            const response = await fetch(root.dataset.dashboardUrl, {credentials: 'same-origin', cache: 'no-store', headers: {'Accept': 'application/json'}, signal: request.signal});
            if (response.status === 401 || response.redirected) throw new Error('로그인 상태를 확인한 후 다시 이용해 주세요.');
            if (response.status === 403) throw new Error('상황판 조회 권한이 없습니다.');
            if (!response.ok || !(response.headers.get('Content-Type') || '').includes('application/json')) throw new Error('현황을 불러오지 못했습니다. 새로고침을 눌러 다시 시도해 주세요.');
            const data = await response.json();

            const period = `${data.fromDate} ~ ${data.toDate}`;
            for (const section of root.querySelectorAll('[data-dashboard-section]')) renderSection(section, data[section.dataset.dashboardSection], period);
            for (const catalog of root.querySelectorAll('[data-dashboard-catalog]')) {
                const kind = catalog.dataset.dashboardCatalog;
                renderMetrics(catalog, {totalCount: data[kind + 'Count'], ...data[kind + 'Attachments']});
            }
            document.getElementById('dashboardUpdated').textContent = `${data.generatedAt} 기준`;
            if (data.storageWarning) window.alert("스토리지 용량이 부족하니 필요없는 파일은 삭제하십시오.");
        } catch (error) {
            if (error.name !== 'AbortError') {
                document.getElementById('dashboardUpdated').textContent = error.message || '현황을 불러오지 못했습니다.';
            }
        } finally {
            refresh.disabled = false; panels.setAttribute('aria-busy', 'false');
        }
    }
    if (typeof ResizeObserver === 'undefined') window.addEventListener('resize', () => {
        for (const [container, chart] of charts) drawChart(container, chart.points, chart.title);
    });
    refresh.addEventListener('click', load);
    window.addEventListener('pagehide', () => { if (request) request.abort(); });
    load();
})();