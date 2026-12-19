window.VSMS_API = (function () {
    const BASE = window.VSMS_CONFIG.API_BASE_URL;

    function getToken() {
        return localStorage.getItem('vsms_token');
    }

    function getUser() {
        try {
            return JSON.parse(localStorage.getItem('vsms_user') || 'null');
        } catch {
            return null;
        }
    }

    function clearSession() {
        localStorage.removeItem('vsms_token');
        localStorage.removeItem('vsms_user');
    }

    function redirectToLogin() {
        clearSession();
        window.location.href = 'login.html';
    }

    async function request(path, options = {}) {
        const token = getToken();
        const headers = Object.assign(
            { 'Content-Type': 'application/json' },
            options.headers || {}
        );
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        const res = await fetch(`${BASE}${path}`, {
            ...options,
            headers
        });

        if (res.status === 401) {
            redirectToLogin();
            throw new Error('Session expired. Please sign in again.');
        }

        let payload = null;
        try {
            payload = await res.json();
        } catch {
            payload = null;
        }

        if (!res.ok || (payload && payload.success === false)) {
            let msg = payload && payload.message ? payload.message : `Request failed (${res.status})`;
            if (payload && payload.data && typeof payload.data === 'object' && !Array.isArray(payload.data)) {
                const details = Object.values(payload.data).join('; ');
                if (details) msg = `${msg}: ${details}`;
            }
            throw new Error(msg);
        }

        return payload ? payload.data : null;
    }

    function get(path) { return request(path, { method: 'GET' }); }
    function post(path, body) { return request(path, { method: 'POST', body: JSON.stringify(body) }); }
    function put(path, body) { return request(path, { method: 'PUT', body: JSON.stringify(body) }); }
    function patch(path, body) { return request(path, { method: 'PATCH', body: JSON.stringify(body) }); }
    function del(path) { return request(path, { method: 'DELETE' }); }

    function showToast(message, type = 'success') {
        const container = document.getElementById('toastContainer');
        if (!container) return;
        const id = 'toast-' + Date.now() + Math.floor(Math.random() * 1000);
        const bgClass = type === 'danger' ? 'text-bg-danger' : type === 'warning' ? 'text-bg-warning' : 'text-bg-success';
        const icon = type === 'danger' ? 'bi-exclamation-circle' : type === 'warning' ? 'bi-exclamation-triangle' : 'bi-check-circle';
        const html = `
            <div id="${id}" class="toast align-items-center ${bgClass} border-0" role="alert" aria-live="assertive" aria-atomic="true">
                <div class="d-flex">
                    <div class="toast-body"><i class="bi ${icon} me-2"></i>${escapeHtml(message)}</div>
                    <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
                </div>
            </div>`;
        container.insertAdjacentHTML('beforeend', html);
        const el = document.getElementById(id);
        const bsToast = new bootstrap.Toast(el, { delay: 4000 });
        el.addEventListener('hidden.bs.toast', () => el.remove());
        bsToast.show();
    }

    function confirmAction(title, message) {
        return new Promise((resolve) => {
            const modalEl = document.getElementById('confirmModal');
            document.getElementById('confirmModalTitle').textContent = title;
            document.getElementById('confirmModalBody').textContent = message;
            const confirmBtn = document.getElementById('confirmModalBtn');
            const modal = bootstrap.Modal.getOrCreateInstance(modalEl);

            let resolved = false;
            const onConfirm = () => {
                resolved = true;
                cleanup();
                modal.hide();
                resolve(true);
            };
            const onHide = () => {
                cleanup();
                if (!resolved) resolve(false);
            };
            const cleanup = () => {
                confirmBtn.removeEventListener('click', onConfirm);
                modalEl.removeEventListener('hidden.bs.modal', onHide);
            };
            confirmBtn.addEventListener('click', onConfirm);
            modalEl.addEventListener('hidden.bs.modal', onHide);
            modal.show();
        });
    }

    function escapeHtml(value) {
        if (value === null || value === undefined) return '';
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function formatCurrency(amount) {
        const num = Number(amount || 0);
        return new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR',
            minimumFractionDigits: 2
        }).format(num);
    }

    function formatDate(val) {
        if (!val) return '-';
        try {
            const d = new Date(val);
            if (isNaN(d.getTime())) return String(val);
            return d.toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: '2-digit' });
        } catch {
            return String(val);
        }
    }

    function statusBadge(status) {
        const map = {
            PENDING: 'badge-soft-warning',
            ASSIGNED: 'badge-soft-info',
            IN_PROGRESS: 'badge-soft-primary',
            COMPLETED: 'badge-soft-success',
            DELIVERED: 'badge-soft-secondary',
            UNPAID: 'badge-soft-danger',
            PARTIAL: 'badge-soft-warning',
            PAID: 'badge-soft-success'
        };
        const cls = map[status] || 'badge-soft-secondary';
        const label = String(status || '').replace('_', ' ');
        return `<span class="badge ${cls} px-2 py-1 fw-semibold">${escapeHtml(label)}</span>`;
    }

    function renderPagination(pageData, onPageChange) {
        if (!pageData || pageData.totalPages <= 1) return '';
        const current = pageData.page;
        const total = pageData.totalPages;
        let items = '';
        items += `<li class="page-item ${current === 0 ? 'disabled' : ''}">
                    <button class="page-link" data-page="${current - 1}">Prev</button>
                  </li>`;
        const start = Math.max(0, current - 2);
        const end = Math.min(total - 1, current + 2);
        for (let i = start; i <= end; i++) {
            items += `<li class="page-item ${i === current ? 'active' : ''}">
                        <button class="page-link" data-page="${i}">${i + 1}</button>
                      </li>`;
        }
        items += `<li class="page-item ${current >= total - 1 ? 'disabled' : ''}">
                    <button class="page-link" data-page="${current + 1}">Next</button>
                  </li>`;
        return `<nav aria-label="Page navigation">
                    <ul class="pagination pagination-sm mb-0">${items}</ul>
                </nav>`;
    }

    return {
        getToken, getUser, clearSession, redirectToLogin,
        get, post, put, patch, del,
        showToast, confirmAction, escapeHtml, formatCurrency, formatDate, statusBadge, renderPagination
    };
})();
