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
    const response = await request(url, {
        method: 'GET'
    });
    return response.json();
}

async function sendJson(url, method, data) {
    const options = {
        method: method,
        headers: {
            'Content-Type': 'application/json;charset=UTF-8'
        }
    };
    if (data !== undefined) {
        options.body = JSON.stringify(data);
    }
    const response = await request(url, options);
    const text = await response.text();
    if (!text) {
        return null;
    }
    try {
        return JSON.parse(text);
    } catch (error) {
        return text;
    }
}

async function request(url, options) {
    const controller = new AbortController();
    const timeout = setTimeout(function () {
        controller.abort();
    }, 6000);
    try {
        const headers = options.headers || {};
        const token = getToken();
        if (token) {
            headers.token = token;
        }
        const response = await fetch(url, {
            ...options,
            signal: controller.signal,
            headers: headers
        });
        if (response.status === 401) {
            clearToken();
            location.href = 'login.html';
            throw new Error('登录已失效');
        }
        if (!response.ok) {
            const message = await response.text();
            throw new Error(message || ('请求失败: ' + url));
        }
        return response;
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
