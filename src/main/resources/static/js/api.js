const TOKEN_KEY = 'bigdata_demo_token';

function saveToken(token) {
    localStorage.setItem(TOKEN_KEY, String(token || '').trim());
}

function getToken() {
    return localStorage.getItem(TOKEN_KEY) || '';
}

function clearToken() {
    localStorage.removeItem(TOKEN_KEY);
}

function requireToken() {
    if (!getToken()) {
        location.href = 'login.html';
        return false;
    }
    return true;
}

async function login(username, password) {
    const body = new URLSearchParams();
    body.append('username', username);
    body.append('password', password);
    const response = await fetch('/api/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
        },
        body: body
    });
    if (!response.ok) {
        throw new Error('登录接口响应异常: ' + response.status);
    }
    return (await response.text()).trim();
}

async function fetchJson(url) {
    const controller = new AbortController();
    const timeout = setTimeout(function () {
        controller.abort();
    }, 6000);
    try {
        const token = getToken();
        const headers = {};
        if (token) {
            headers.token = token;
        }
        const response = await fetch(url, {
            signal: controller.signal,
            headers: headers
        });
        if (response.status === 401) {
            clearToken();
            location.href = 'login.html';
            throw new Error('登录已失效');
        }
        if (!response.ok) {
            throw new Error('请求失败: ' + url);
        }
        return response.json();
    } finally {
        clearTimeout(timeout);
    }
}

function safeText(value) {
    if (value === null || value === undefined) {
        return '';
    }
    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

function formatMoney(value) {
    return Number(value || 0).toLocaleString('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

function setText(id, value) {
    const element = document.getElementById(id);
    if (element) {
        element.textContent = value;
    }
}

function renderRows(tbody, rows, columns, emptyText) {
    tbody.innerHTML = '';
    if (!rows || rows.length === 0) {
        const tr = document.createElement('tr');
        tr.innerHTML = '<td class="empty-cell" colspan="' + columns.length + '">' + safeText(emptyText || '暂无数据') + '</td>';
        tbody.appendChild(tr);
        return;
    }
    rows.forEach(function (row) {
        const tr = document.createElement('tr');
        tr.innerHTML = columns.map(function (column) {
            return '<td>' + column(row) + '</td>';
        }).join('');
        tbody.appendChild(tr);
    });
}
