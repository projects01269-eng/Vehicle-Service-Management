(function () {
    const api = window.VSMS_API;
    const esc = api.escapeHtml;
    const fmt = api.formatCurrency;
    const fdate = api.formatDate;

    const user = api.getUser();
    if (!api.getToken() || !user) {
        api.redirectToLogin();
        return;
    }

    const ROLE = user.role;
    const isAdmin = ROLE === 'ROLE_ADMIN';
    const isReceptionist = ROLE === 'ROLE_RECEPTIONIST';
    const isMechanic = ROLE === 'ROLE_MECHANIC';
    const isManager = ROLE === 'ROLE_MANAGER';

    const canManageCustomers = isAdmin || isReceptionist;
    const canViewCustomers = isAdmin || isReceptionist || isManager;
    const canManageEmployees = isAdmin || isManager;
    const canManageCategories = isAdmin || isManager;
    const canManageBookings = isAdmin || isReceptionist;
    const canManageInventory = isAdmin || isManager;
    const canViewBilling = isAdmin || isReceptionist || isManager;
    const canViewReports = isAdmin || isManager;

    const NAV_ITEMS = [
        { section: 'Overview' },
        { id: 'dashboard', label: 'Dashboard', icon: 'bi-speedometer2', show: true },
        { section: 'Operations' },
        { id: 'customers', label: 'Customers', icon: 'bi-people', show: canViewCustomers },
        { id: 'vehicles', label: 'Vehicles', icon: 'bi-car-front', show: true },
        { id: 'bookings', label: 'Service Bookings', icon: 'bi-calendar-check', show: true },
        { id: 'jobcards', label: 'Job Cards', icon: 'bi-wrench-adjustable-circle', show: true },
        { id: 'history', label: 'Service History', icon: 'bi-clock-history', show: true },
        { section: 'Management' },
        { id: 'employees', label: 'Employees / Mechanics', icon: 'bi-person-badge', show: canViewCustomers },
        { id: 'categories', label: 'Service Categories', icon: 'bi-tags', show: true },
        { id: 'inventory', label: 'Spare Parts / Inventory', icon: 'bi-box-seam', show: true },
        { section: 'Finance & Analytics' },
        { id: 'invoices', label: 'Billing & Invoices', icon: 'bi-receipt', show: canViewBilling },
        { id: 'payments', label: 'Payments', icon: 'bi-credit-card', show: canViewBilling },
        { id: 'reports', label: 'Reports', icon: 'bi-bar-chart-line', show: canViewReports },
        { section: 'Administration', show: isAdmin },
        { id: 'users', label: 'User Accounts', icon: 'bi-shield-lock', show: isAdmin }
    ];

    // Header user info
    document.getElementById('headerUserName').textContent = user.fullName || user.username;
    document.getElementById('headerUserRole').textContent = ROLE.replace('ROLE_', '');
    document.getElementById('dropdownUserEmail').textContent = user.email || user.username;

    // Sidebar toggle (mobile)
    const sidebar = document.getElementById('sidebar');
    const backdrop = document.getElementById('sidebarBackdrop');
    document.getElementById('sidebarToggle').addEventListener('click', () => {
        sidebar.classList.toggle('show');
        backdrop.classList.toggle('show');
    });
    backdrop.addEventListener('click', () => {
        sidebar.classList.remove('show');
        backdrop.classList.remove('show');
    });

    // Logout & Change password
    document.getElementById('logoutBtn').addEventListener('click', async () => {
        try { await api.post('/auth/logout', {}); } catch {}
        api.redirectToLogin();
    });
    document.getElementById('openChangePwdBtn').addEventListener('click', () => {
        document.getElementById('changePwdForm').reset();
        bootstrap.Modal.getOrCreateInstance(document.getElementById('changePwdModal')).show();
    });
    document.getElementById('changePwdForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            await api.post('/auth/change-password', {
                currentPassword: document.getElementById('curPwd').value,
                newPassword: document.getElementById('newPwd').value
            });
            bootstrap.Modal.getInstance(document.getElementById('changePwdModal')).hide();
            api.showToast('Password updated successfully');
        } catch (err) {
            api.showToast(err.message, 'danger');
        }
    });

    // Modal helper
    const modalEl = document.getElementById('appModal');
    const appModal = () => bootstrap.Modal.getOrCreateInstance(modalEl);
    function openModal(title, bodyHtml, footerHtml = '') {
        document.getElementById('appModalTitle').textContent = title;
        document.getElementById('appModalBody').innerHTML = bodyHtml;
        document.getElementById('appModalFooter').innerHTML = footerHtml;
        appModal().show();
    }
    function closeModal() {
        const inst = bootstrap.Modal.getInstance(modalEl);
        if (inst) inst.hide();
    }

    // Build sidebar nav
    function buildNav(activeId) {
        const nav = document.getElementById('sidebarNav');
        let html = '';
        NAV_ITEMS.forEach(item => {
            if (item.section) {
                if (item.show === false) return;
                html += `<div class="sidebar-section-label">${esc(item.section)}</div>`;
            } else if (item.show) {
                html += `<a href="#" class="sidebar-link ${item.id === activeId ? 'active' : ''}" data-view="${item.id}">
                            <i class="bi ${item.icon}"></i>
                            <span>${esc(item.label)}</span>
                         </a>`;
            }
        });
        nav.innerHTML = html;
        nav.querySelectorAll('.sidebar-link').forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                sidebar.classList.remove('show');
                backdrop.classList.remove('show');
                navigate(link.dataset.view);
            });
        });
    }

    const mainContent = document.getElementById('mainContent');
    const pageTitle = document.getElementById('pageTitle');

    function setLoading() {
        mainContent.innerHTML = `<div class="text-center py-5 text-muted"><div class="spinner-border text-primary mb-2"></div><div>Loading data from database...</div></div>`;
    }

    function navigate(view) {
        buildNav(view);
        const titles = {
            dashboard: 'Dashboard',
            customers: 'Customer Management',
            vehicles: 'Vehicle Management',
            employees: 'Employee & Mechanic Management',
            categories: 'Service Categories',
            bookings: 'Service Bookings',
            jobcards: 'Job Card Management',
            inventory: 'Spare Parts & Inventory',
            invoices: 'Billing & Invoices',
            payments: 'Payment Management',
            history: 'Vehicle Service History',
            reports: 'Reports & Analytics',
            users: 'User Accounts'
        };
        pageTitle.textContent = titles[view] || 'Dashboard';
        const handlers = {
            dashboard: renderDashboard,
            customers: renderCustomers,
            vehicles: renderVehicles,
            employees: renderEmployees,
            categories: renderCategories,
            bookings: renderBookings,
            jobcards: renderJobCards,
            inventory: renderInventory,
            invoices: renderInvoices,
            payments: renderPayments,
            history: renderHistory,
            reports: renderReports,
            users: renderUsers
        };
        (handlers[view] || renderDashboard)();
    }

    // Helper: fetch small dropdown lists
    async function fetchAllCustomers() {
        const res = await api.get('/customers?page=0&size=200');
        return res.content || [];
    }
    async function fetchAllVehicles(customerId = '') {
        const url = customerId ? `/vehicles/customer/${customerId}` : '/vehicles?page=0&size=200';
        const res = await api.get(url);
        return Array.isArray(res) ? res : (res.content || []);
    }
    async function fetchMechanics() {
        return await api.get('/employees/mechanics');
    }
    async function fetchActiveCategories() {
        return await api.get('/service-categories/active');
    }
    async function fetchAllParts() {
        const res = await api.get('/spare-parts?page=0&size=200&active=true');
        return res.content || [];
    }

    // =========================================================================
    // 1. DASHBOARD
    // =========================================================================
    async function renderDashboard() {
        setLoading();
        try {
            const d = await api.get('/reports/dashboard');
            mainContent.innerHTML = `
                <div class="row g-3 mb-4">
                    ${statCard('Customers', d.totalCustomers, 'bi-people', 'bg-primary-subtle text-primary')}
                    ${statCard('Registered Vehicles', d.totalVehicles, 'bi-car-front', 'bg-info-subtle text-info')}
                    ${statCard('Active Staff', d.activeEmployees, 'bi-person-badge', 'bg-secondary-subtle text-secondary')}
                    ${statCard('Today Bookings', d.todayBookings, 'bi-calendar-event', 'bg-warning-subtle text-warning')}
                </div>
                <div class="row g-3 mb-4">
                    ${statCard('Pending Bookings', d.pendingBookings, 'bi-hourglass-split', 'bg-warning-subtle text-warning')}
                    ${statCard('Assigned / In Progress', `${d.assignedBookings} / ${d.inProgressJobs}`, 'bi-wrench-adjustable', 'bg-primary-subtle text-primary')}
                    ${statCard('Completed / Delivered', `${d.completedJobs} / ${d.deliveredJobs}`, 'bi-check2-circle', 'bg-success-subtle text-success')}
                    ${statCard('Low Stock Parts', d.lowStockPartsCount, 'bi-exclamation-triangle', d.lowStockPartsCount > 0 ? 'bg-danger-subtle text-danger' : 'bg-success-subtle text-success')}
                </div>
                ${canViewBilling ? `
                <div class="row g-3 mb-4">
                    <div class="col-md-4">
                        <div class="card stat-card p-3">
                            <div class="text-muted small">Today's Revenue</div>
                            <div class="fs-4 fw-bold text-success mt-1">${fmt(d.todayRevenue)}</div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card stat-card p-3">
                            <div class="text-muted small">This Month's Revenue</div>
                            <div class="fs-4 fw-bold text-primary mt-1">${fmt(d.monthRevenue)}</div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card stat-card p-3">
                            <div class="text-muted small">Outstanding Due (${d.unpaidInvoicesCount} unpaid/partial)</div>
                            <div class="fs-4 fw-bold text-danger mt-1">${fmt(d.outstandingAmount)}</div>
                        </div>
                    </div>
                </div>` : ''}
                <div class="card panel-card p-4">
                    <h6 class="fw-semibold mb-3">Quick Actions</h6>
                    <div class="d-flex flex-wrap gap-2">
                        ${canManageBookings ? `<button class="btn btn-primary btn-sm" id="qaBooking"><i class="bi bi-plus-lg me-1"></i>New Service Booking</button>` : ''}
                        ${canManageCustomers ? `<button class="btn btn-outline-primary btn-sm" id="qaCustomer"><i class="bi bi-person-plus me-1"></i>Add Customer</button>` : ''}
                        <button class="btn btn-outline-secondary btn-sm" id="qaJobCards"><i class="bi bi-wrench me-1"></i>View Job Cards</button>
                        <button class="btn btn-outline-secondary btn-sm" id="qaHistory"><i class="bi bi-clock-history me-1"></i>Service History</button>
                        ${canViewReports ? `<button class="btn btn-outline-dark btn-sm" id="qaReports"><i class="bi bi-bar-chart me-1"></i>Open Reports</button>` : ''}
                    </div>
                </div>`;
            document.getElementById('qaBooking')?.addEventListener('click', () => { navigate('bookings'); });
            document.getElementById('qaCustomer')?.addEventListener('click', () => { navigate('customers'); });
            document.getElementById('qaJobCards')?.addEventListener('click', () => { navigate('jobcards'); });
            document.getElementById('qaHistory')?.addEventListener('click', () => { navigate('history'); });
            document.getElementById('qaReports')?.addEventListener('click', () => { navigate('reports'); });
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    function statCard(label, value, icon, colorClass) {
        return `<div class="col-12 col-sm-6 col-xl-3">
                    <div class="card stat-card p-3 h-100">
                        <div class="d-flex align-items-center justify-content-between">
                            <div>
                                <div class="text-muted small">${esc(label)}</div>
                                <div class="fs-4 fw-bold mt-1">${esc(value)}</div>
                            </div>
                            <div class="stat-icon ${colorClass}"><i class="bi ${icon}"></i></div>
                        </div>
                    </div>
                </div>`;
    }

    // =========================================================================
    // 2. CUSTOMERS
    // =========================================================================
    const custState = { page: 0, search: '' };
    async function renderCustomers() {
        setLoading();
        try {
            const q = encodeURIComponent(custState.search);
            const data = await api.get(`/customers?page=${custState.page}&size=10&search=${q}`);
            const rows = (data.content || []).map(c => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(c.customerCode)}</span></td>
                    <td>${esc(c.fullName)}</td>
                    <td>${esc(c.phone)}</td>
                    <td>${esc(c.email || '-')}</td>
                    <td>${esc([c.city, c.state].filter(Boolean).join(', ') || '-')}</td>
                    <td><span class="badge bg-light text-dark border">${c.vehicleCount}</span></td>
                    <td class="text-end text-nowrap">
                        ${canManageCustomers ? `<button class="btn btn-sm btn-outline-primary me-1" data-edit="${c.id}"><i class="bi bi-pencil"></i></button>` : ''}
                        ${isAdmin ? `<button class="btn btn-sm btn-outline-danger" data-del="${c.id}" data-name="${esc(c.fullName)}"><i class="bi bi-trash"></i></button>` : ''}
                    </td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No customers found.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
                        <div class="input-group input-group-sm" style="max-width:320px;">
                            <input type="text" id="custSearch" class="form-control" placeholder="Search name, code, phone..." value="${esc(custState.search)}">
                            <button class="btn btn-outline-secondary" id="custSearchBtn"><i class="bi bi-search"></i></button>
                        </div>
                        ${canManageCustomers ? `<button class="btn btn-primary btn-sm" id="addCustBtn"><i class="bi bi-plus-lg me-1"></i>Add Customer</button>` : ''}
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Code</th><th>Full Name</th><th>Phone</th><th>Email</th><th>Location</th><th>Vehicles</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="custPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('custSearch', 'custSearchBtn', (v) => { custState.search = v; custState.page = 0; renderCustomers(); });
            bindPager('custPager', (p) => { custState.page = p; renderCustomers(); });
            document.getElementById('addCustBtn')?.addEventListener('click', () => openCustomerForm());
            mainContent.querySelectorAll('[data-edit]').forEach(btn =>
                btn.addEventListener('click', async () => openCustomerForm(await api.get(`/customers/${btn.dataset.edit}`))));
            mainContent.querySelectorAll('[data-del]').forEach(btn =>
                btn.addEventListener('click', async () => {
                    if (await api.confirmAction('Delete Customer', `Delete customer "${btn.dataset.name}"?`)) {
                        try { await api.del(`/customers/${btn.dataset.del}`); api.showToast('Customer deleted'); renderCustomers(); }
                        catch (e) { api.showToast(e.message, 'danger'); }
                    }
                }));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    function openCustomerForm(c = null) {
        openModal(c ? 'Edit Customer' : 'Add Customer', `
            <form id="custForm" class="row g-3">
                <div class="col-md-6"><label class="form-label small fw-semibold">Full Name *</label><input class="form-control" name="fullName" value="${esc(c?.fullName)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Phone *</label><input class="form-control" name="phone" value="${esc(c?.phone)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Email</label><input type="email" class="form-control" name="email" value="${esc(c?.email)}"></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Postal Code</label><input class="form-control" name="postalCode" value="${esc(c?.postalCode)}"></div>
                <div class="col-12"><label class="form-label small fw-semibold">Address</label><input class="form-control" name="address" value="${esc(c?.address)}"></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">City</label><input class="form-control" name="city" value="${esc(c?.city)}"></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">State</label><input class="form-control" name="state" value="${esc(c?.state)}"></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="saveCustBtn">${c ? 'Update' : 'Save'} Customer</button>`);

        document.getElementById('saveCustBtn').addEventListener('click', async () => {
            const data = formToObj('custForm');
            try {
                if (c) await api.put(`/customers/${c.id}`, data);
                else await api.post('/customers', data);
                closeModal();
                api.showToast(`Customer ${c ? 'updated' : 'created'}`);
                renderCustomers();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    // =========================================================================
    // 3. VEHICLES
    // =========================================================================
    const vehState = { page: 0, search: '' };
    async function renderVehicles() {
        setLoading();
        try {
            const q = encodeURIComponent(vehState.search);
            const data = await api.get(`/vehicles?page=${vehState.page}&size=10&search=${q}`);
            const rows = (data.content || []).map(v => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(v.vehicleCode)}</span></td>
                    <td class="fw-semibold">${esc(v.registrationNumber)}</td>
                    <td>${esc(v.make)} ${esc(v.model)} (${v.manufactureYear})</td>
                    <td>${esc(v.vehicleType)} / ${esc(v.fuelType)}</td>
                    <td>${esc(v.customerName)}<br><small class="text-muted">${esc(v.customerPhone)}</small></td>
                    <td>${Number(v.currentMileage || 0).toLocaleString()} km</td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-outline-info me-1" title="Service History" data-hist="${v.id}"><i class="bi bi-clock-history"></i></button>
                        ${canManageCustomers ? `<button class="btn btn-sm btn-outline-primary me-1" data-edit="${v.id}"><i class="bi bi-pencil"></i></button>` : ''}
                        ${isAdmin ? `<button class="btn btn-sm btn-outline-danger" data-del="${v.id}" data-name="${esc(v.registrationNumber)}"><i class="bi bi-trash"></i></button>` : ''}
                    </td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No vehicles found.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
                        <div class="input-group input-group-sm" style="max-width:320px;">
                            <input type="text" id="vehSearch" class="form-control" placeholder="Search reg no, make, customer..." value="${esc(vehState.search)}">
                            <button class="btn btn-outline-secondary" id="vehSearchBtn"><i class="bi bi-search"></i></button>
                        </div>
                        ${canManageCustomers ? `<button class="btn btn-primary btn-sm" id="addVehBtn"><i class="bi bi-plus-lg me-1"></i>Register Vehicle</button>` : ''}
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Code</th><th>Reg. Number</th><th>Vehicle</th><th>Type / Fuel</th><th>Owner</th><th>Mileage</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="vehPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('vehSearch', 'vehSearchBtn', (v) => { vehState.search = v; vehState.page = 0; renderVehicles(); });
            bindPager('vehPager', (p) => { vehState.page = p; renderVehicles(); });
            document.getElementById('addVehBtn')?.addEventListener('click', () => openVehicleForm());
            mainContent.querySelectorAll('[data-hist]').forEach(btn =>
                btn.addEventListener('click', () => { navigate('history'); setTimeout(() => loadVehicleHistory(btn.dataset.hist), 150); }));
            mainContent.querySelectorAll('[data-edit]').forEach(btn =>
                btn.addEventListener('click', async () => openVehicleForm(await api.get(`/vehicles/${btn.dataset.edit}`))));
            mainContent.querySelectorAll('[data-del]').forEach(btn =>
                btn.addEventListener('click', async () => {
                    if (await api.confirmAction('Delete Vehicle', `Delete vehicle "${btn.dataset.name}"?`)) {
                        try { await api.del(`/vehicles/${btn.dataset.del}`); api.showToast('Vehicle deleted'); renderVehicles(); }
                        catch (e) { api.showToast(e.message, 'danger'); }
                    }
                }));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    async function openVehicleForm(v = null) {
        const customers = await fetchAllCustomers();
        const opts = customers.map(c => `<option value="${c.id}" ${v?.customerId === c.id ? 'selected' : ''}>${esc(c.fullName)} (${esc(c.phone)})</option>`).join('');
        openModal(v ? 'Edit Vehicle' : 'Register Vehicle', `
            <form id="vehForm" class="row g-3">
                <div class="col-md-6"><label class="form-label small fw-semibold">Customer *</label><select class="form-select" name="customerId" required><option value="">Select Customer</option>${opts}</select></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Registration Number *</label><input class="form-control" name="registrationNumber" value="${esc(v?.registrationNumber)}" required></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Make *</label><input class="form-control" name="make" value="${esc(v?.make)}" required></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Model *</label><input class="form-control" name="model" value="${esc(v?.model)}" required></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Year *</label><input type="number" class="form-control" name="manufactureYear" min="1950" max="2100" value="${v?.manufactureYear || new Date().getFullYear()}" required></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Vehicle Type *</label>
                    <select class="form-select" name="vehicleType">
                        ${['Sedan','SUV','Hatchback','Two-Wheeler','Pickup','Van','Commercial'].map(t => `<option ${v?.vehicleType === t ? 'selected' : ''}>${t}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Fuel Type *</label>
                    <select class="form-select" name="fuelType">
                        ${['Petrol','Diesel','Electric','Hybrid','CNG'].map(t => `<option ${v?.fuelType === t ? 'selected' : ''}>${t}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Mileage (km)</label><input type="number" class="form-control" name="currentMileage" min="0" value="${v?.currentMileage ?? 0}"></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">VIN / Chassis Number</label><input class="form-control" name="vinChassisNumber" value="${esc(v?.vinChassisNumber)}"></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Color</label><input class="form-control" name="color" value="${esc(v?.color)}"></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="saveVehBtn">${v ? 'Update' : 'Register'} Vehicle</button>`);

        document.getElementById('saveVehBtn').addEventListener('click', async () => {
            const data = formToObj('vehForm');
            data.customerId = Number(data.customerId);
            data.manufactureYear = Number(data.manufactureYear);
            data.currentMileage = Number(data.currentMileage || 0);
            try {
                if (v) await api.put(`/vehicles/${v.id}`, data);
                else await api.post('/vehicles', data);
                closeModal();
                api.showToast(`Vehicle ${v ? 'updated' : 'registered'}`);
                renderVehicles();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    // =========================================================================
    // 4. EMPLOYEES / MECHANICS
    // =========================================================================
    const empState = { page: 0, search: '' };
    async function renderEmployees() {
        setLoading();
        try {
            const data = await api.get(`/employees?page=${empState.page}&size=10&search=${encodeURIComponent(empState.search)}`);
            const rows = (data.content || []).map(e => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(e.employeeCode)}</span></td>
                    <td>${esc(e.fullName)}</td>
                    <td>${esc(e.designation)}<br><small class="text-muted">${esc(e.specialization || '')}</small></td>
                    <td>${esc(e.phone)}<br><small class="text-muted">${esc(e.email)}</small></td>
                    <td>${fdate(e.hireDate)}</td>
                    <td>${e.active ? '<span class="badge badge-soft-success">Active</span>' : '<span class="badge badge-soft-secondary">Inactive</span>'}</td>
                    <td class="text-end text-nowrap">
                        ${canManageEmployees ? `<button class="btn btn-sm btn-outline-primary me-1" data-edit="${e.id}"><i class="bi bi-pencil"></i></button>` : ''}
                        ${isAdmin && e.active ? `<button class="btn btn-sm btn-outline-danger" data-del="${e.id}" data-name="${esc(e.fullName)}"><i class="bi bi-person-x"></i></button>` : ''}
                    </td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No employees found.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
                        <div class="input-group input-group-sm" style="max-width:300px;">
                            <input type="text" id="empSearch" class="form-control" placeholder="Search name, code, role..." value="${esc(empState.search)}">
                            <button class="btn btn-outline-secondary" id="empSearchBtn"><i class="bi bi-search"></i></button>
                        </div>
                        ${canManageEmployees ? `<button class="btn btn-primary btn-sm" id="addEmpBtn"><i class="bi bi-plus-lg me-1"></i>Add Employee</button>` : ''}
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Code</th><th>Name</th><th>Designation</th><th>Contact</th><th>Hire Date</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="empPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('empSearch', 'empSearchBtn', (v) => { empState.search = v; empState.page = 0; renderEmployees(); });
            bindPager('empPager', (p) => { empState.page = p; renderEmployees(); });
            document.getElementById('addEmpBtn')?.addEventListener('click', () => openEmployeeForm());
            mainContent.querySelectorAll('[data-edit]').forEach(btn =>
                btn.addEventListener('click', async () => openEmployeeForm(await api.get(`/employees/${btn.dataset.edit}`))));
            mainContent.querySelectorAll('[data-del]').forEach(btn =>
                btn.addEventListener('click', async () => {
                    if (await api.confirmAction('Deactivate Employee', `Deactivate "${btn.dataset.name}"?`)) {
                        try { await api.del(`/employees/${btn.dataset.del}`); api.showToast('Employee deactivated'); renderEmployees(); }
                        catch (e) { api.showToast(e.message, 'danger'); }
                    }
                }));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    async function openEmployeeForm(e = null) {
        let userOpts = '<option value="">None (No Login Account)</option>';
        if (isAdmin) {
            const users = await api.get('/users?page=0&size=200');
            userOpts += (users.content || []).map(u => `<option value="${u.id}" ${e?.userId === u.id ? 'selected' : ''}>${esc(u.username)} - ${esc(u.fullName)}</option>`).join('');
        }
        openModal(e ? 'Edit Employee' : 'Add Employee', `
            <form id="empForm" class="row g-3">
                <div class="col-md-6"><label class="form-label small fw-semibold">Full Name *</label><input class="form-control" name="fullName" value="${esc(e?.fullName)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Designation *</label><input class="form-control" name="designation" placeholder="e.g., Senior Mechanic" value="${esc(e?.designation)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Email *</label><input type="email" class="form-control" name="email" value="${esc(e?.email)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Phone *</label><input class="form-control" name="phone" value="${esc(e?.phone)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Specialization</label><input class="form-control" name="specialization" placeholder="Engine, Electrical, AC..." value="${esc(e?.specialization)}"></div>
                <div class="col-md-3"><label class="form-label small fw-semibold">Hire Date *</label><input type="date" class="form-control" name="hireDate" value="${esc(e?.hireDate || new Date().toISOString().slice(0,10))}" required></div>
                <div class="col-md-3"><label class="form-label small fw-semibold">Salary</label><input type="number" step="0.01" min="0" class="form-control" name="salary" value="${e?.salary ?? 0}"></div>
                ${isAdmin ? `<div class="col-md-6"><label class="form-label small fw-semibold">Linked User Account</label><select class="form-select" name="userId">${userOpts}</select></div>` : ''}
                <div class="col-md-6 d-flex align-items-end"><div class="form-check"><input class="form-check-input" type="checkbox" id="empActive" name="active" ${e?.active !== false ? 'checked' : ''}><label class="form-check-label" for="empActive">Active</label></div></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="saveEmpBtn">${e ? 'Update' : 'Save'} Employee</button>`);

        document.getElementById('saveEmpBtn').addEventListener('click', async () => {
            const data = formToObj('empForm');
            data.salary = Number(data.salary || 0);
            data.active = document.getElementById('empActive').checked;
            data.userId = data.userId ? Number(data.userId) : null;
            try {
                if (e) await api.put(`/employees/${e.id}`, data);
                else await api.post('/employees', data);
                closeModal();
                api.showToast(`Employee ${e ? 'updated' : 'created'}`);
                renderEmployees();
            } catch (err) { api.showToast(err.message, 'danger'); }
        });
    }

    // =========================================================================
    // 5. SERVICE CATEGORIES
    // =========================================================================
    const catState = { page: 0, search: '' };
    async function renderCategories() {
        setLoading();
        try {
            const data = await api.get(`/service-categories?page=${catState.page}&size=10&search=${encodeURIComponent(catState.search)}`);
            const rows = (data.content || []).map(c => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(c.code)}</span></td>
                    <td>${esc(c.name)}</td>
                    <td>${esc(c.description || '-')}</td>
                    <td>${fmt(c.baseCharge)}</td>
                    <td>${c.estimatedHours} hrs</td>
                    <td>${c.active ? '<span class="badge badge-soft-success">Active</span>' : '<span class="badge badge-soft-secondary">Inactive</span>'}</td>
                    <td class="text-end text-nowrap">
                        ${canManageCategories ? `<button class="btn btn-sm btn-outline-primary me-1" data-edit="${c.id}"><i class="bi bi-pencil"></i></button>` : ''}
                        ${isAdmin && c.active ? `<button class="btn btn-sm btn-outline-danger" data-del="${c.id}"><i class="bi bi-trash"></i></button>` : ''}
                    </td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No service categories found.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
                        <div class="input-group input-group-sm" style="max-width:300px;">
                            <input type="text" id="catSearch" class="form-control" placeholder="Search code or name..." value="${esc(catState.search)}">
                            <button class="btn btn-outline-secondary" id="catSearchBtn"><i class="bi bi-search"></i></button>
                        </div>
                        ${canManageCategories ? `<button class="btn btn-primary btn-sm" id="addCatBtn"><i class="bi bi-plus-lg me-1"></i>Add Category</button>` : ''}
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Code</th><th>Name</th><th>Description</th><th>Base Charge</th><th>Est. Hours</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="catPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('catSearch', 'catSearchBtn', (v) => { catState.search = v; catState.page = 0; renderCategories(); });
            bindPager('catPager', (p) => { catState.page = p; renderCategories(); });
            document.getElementById('addCatBtn')?.addEventListener('click', () => openCategoryForm());
            mainContent.querySelectorAll('[data-edit]').forEach(btn =>
                btn.addEventListener('click', async () => openCategoryForm(await api.get(`/service-categories/${btn.dataset.edit}`))));
            mainContent.querySelectorAll('[data-del]').forEach(btn =>
                btn.addEventListener('click', async () => {
                    if (await api.confirmAction('Deactivate Category', 'Deactivate this service category?')) {
                        try { await api.del(`/service-categories/${btn.dataset.del}`); api.showToast('Category deactivated'); renderCategories(); }
                        catch (e) { api.showToast(e.message, 'danger'); }
                    }
                }));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    function openCategoryForm(c = null) {
        openModal(c ? 'Edit Service Category' : 'Add Service Category', `
            <form id="catForm" class="row g-3">
                <div class="col-md-4"><label class="form-label small fw-semibold">Code *</label><input class="form-control" name="code" value="${esc(c?.code)}" required></div>
                <div class="col-md-8"><label class="form-label small fw-semibold">Name *</label><input class="form-control" name="name" value="${esc(c?.name)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Base Charge *</label><input type="number" step="0.01" min="0" class="form-control" name="baseCharge" value="${c?.baseCharge ?? 0}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Estimated Hours *</label><input type="number" step="0.25" min="0" class="form-control" name="estimatedHours" value="${c?.estimatedHours ?? 1}" required></div>
                <div class="col-12"><label class="form-label small fw-semibold">Description</label><textarea class="form-control" name="description" rows="2">${esc(c?.description)}</textarea></div>
                <div class="col-12"><div class="form-check"><input class="form-check-input" type="checkbox" id="catActive" ${c?.active !== false ? 'checked' : ''}><label class="form-check-label" for="catActive">Active</label></div></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="saveCatBtn">${c ? 'Update' : 'Save'}</button>`);
        document.getElementById('saveCatBtn').addEventListener('click', async () => {
            const data = formToObj('catForm');
            data.baseCharge = Number(data.baseCharge);
            data.estimatedHours = Number(data.estimatedHours);
            data.active = document.getElementById('catActive').checked;
            try {
                if (c) await api.put(`/service-categories/${c.id}`, data);
                else await api.post('/service-categories', data);
                closeModal(); api.showToast('Category saved'); renderCategories();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    // =========================================================================
    // 6. SERVICE BOOKINGS
    // =========================================================================
    const bkState = { page: 0, search: '', status: '' };
    async function renderBookings() {
        setLoading();
        try {
            const params = new URLSearchParams({ page: bkState.page, size: 10 });
            if (bkState.search) params.set('search', bkState.search);
            if (bkState.status) params.set('status', bkState.status);
            const data = await api.get(`/bookings?${params.toString()}`);

            const rows = (data.content || []).map(b => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(b.bookingCode)}</span><br><small class="text-muted">${fdate(b.bookingDate)}</small></td>
                    <td>${esc(b.customerName)}<br><small class="text-muted">${esc(b.customerPhone)}</small></td>
                    <td>${esc(b.vehicleLabel)}</td>
                    <td>${esc(b.serviceCategoryName)}</td>
                    <td>${esc(b.assignedMechanicName || 'Unassigned')}</td>
                    <td>${api.statusBadge(b.status)}</td>
                    <td class="text-end text-nowrap">
                        ${!b.jobCardId && (canManageBookings || isManager) ? `<button class="btn btn-sm btn-outline-success me-1" title="Create Job Card" data-jc="${b.id}"><i class="bi bi-wrench"></i></button>` : ''}
                        ${b.jobCardId ? `<button class="btn btn-sm btn-outline-info me-1" title="Open Job Card" data-openjc="${b.jobCardId}">${esc(b.jobCardNumber)}</button>` : ''}
                        ${(canManageBookings || isManager) ? `<button class="btn btn-sm btn-outline-secondary me-1" title="Assign Mechanic" data-assign="${b.id}"><i class="bi bi-person-plus"></i></button>` : ''}
                        ${canManageBookings && !b.jobCardId ? `<button class="btn btn-sm btn-outline-danger" data-del="${b.id}"><i class="bi bi-trash"></i></button>` : ''}
                    </td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No bookings found.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
                        <div class="d-flex flex-wrap gap-2">
                            <div class="input-group input-group-sm" style="width:240px;">
                                <input type="text" id="bkSearch" class="form-control" placeholder="Code, customer, reg..." value="${esc(bkState.search)}">
                                <button class="btn btn-outline-secondary" id="bkSearchBtn"><i class="bi bi-search"></i></button>
                            </div>
                            <select id="bkStatus" class="form-select form-select-sm" style="width:150px;">
                                <option value="">All Statuses</option>
                                ${['PENDING','ASSIGNED','IN_PROGRESS','COMPLETED','DELIVERED'].map(s => `<option value="${s}" ${bkState.status === s ? 'selected' : ''}>${s.replace('_',' ')}</option>`).join('')}
                            </select>
                        </div>
                        ${canManageBookings ? `<button class="btn btn-primary btn-sm" id="addBkBtn"><i class="bi bi-plus-lg me-1"></i>New Booking</button>` : ''}
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Booking / Date</th><th>Customer</th><th>Vehicle</th><th>Service</th><th>Mechanic</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="bkPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('bkSearch', 'bkSearchBtn', (v) => { bkState.search = v; bkState.page = 0; renderBookings(); });
            document.getElementById('bkStatus').addEventListener('change', (e) => { bkState.status = e.target.value; bkState.page = 0; renderBookings(); });
            bindPager('bkPager', (p) => { bkState.page = p; renderBookings(); });
            document.getElementById('addBkBtn')?.addEventListener('click', () => openBookingForm());
            mainContent.querySelectorAll('[data-assign]').forEach(btn => btn.addEventListener('click', () => openAssignMechanicModal(btn.dataset.assign)));
            mainContent.querySelectorAll('[data-jc]').forEach(btn => btn.addEventListener('click', async () => {
                try {
                    const jc = await api.post('/job-cards', { bookingId: Number(btn.dataset.jc) });
                    api.showToast(`Job Card ${jc.jobCardNumber} created`);
                    openJobCardDetail(jc.id);
                } catch (e) { api.showToast(e.message, 'danger'); }
            }));
            mainContent.querySelectorAll('[data-openjc]').forEach(btn => btn.addEventListener('click', () => openJobCardDetail(btn.dataset.openjc)));
            mainContent.querySelectorAll('[data-del]').forEach(btn => btn.addEventListener('click', async () => {
                if (await api.confirmAction('Delete Booking', 'Delete this service booking?')) {
                    try { await api.del(`/bookings/${btn.dataset.del}`); api.showToast('Booking deleted'); renderBookings(); }
                    catch (e) { api.showToast(e.message, 'danger'); }
                }
            }));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    async function openBookingForm() {
        const [customers, categories, mechanics] = await Promise.all([
            fetchAllCustomers(), fetchActiveCategories(), fetchMechanics()
        ]);
        openModal('New Service Booking', `
            <form id="bkForm" class="row g-3">
                <div class="col-md-6"><label class="form-label small fw-semibold">Customer *</label>
                    <select class="form-select" id="bkCustSel" name="customerId" required>
                        <option value="">Select Customer</option>
                        ${customers.map(c => `<option value="${c.id}">${esc(c.fullName)} (${esc(c.phone)})</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Vehicle *</label>
                    <select class="form-select" id="bkVehSel" name="vehicleId" required><option value="">Select customer first</option></select>
                </div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Service Category *</label>
                    <select class="form-select" name="serviceCategoryId" required>
                        <option value="">Select Service</option>
                        ${categories.map(c => `<option value="${c.id}">${esc(c.name)} (${fmt(c.baseCharge)})</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Assign Mechanic (Optional)</label>
                    <select class="form-select" name="assignedMechanicId">
                        <option value="">Unassigned</option>
                        ${mechanics.map(m => `<option value="${m.id}">${esc(m.fullName)} - ${esc(m.designation)}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Booking Date *</label><input type="date" class="form-control" name="bookingDate" value="${new Date().toISOString().slice(0,10)}" required></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Time Slot</label>
                    <select class="form-select" name="preferredTimeSlot"><option>09:00 AM - 11:00 AM</option><option>11:00 AM - 01:00 PM</option><option>02:00 PM - 04:00 PM</option><option>04:00 PM - 06:00 PM</option></select>
                </div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Odometer (km)</label><input type="number" min="0" class="form-control" name="odometerReading"></div>
                <div class="col-12"><label class="form-label small fw-semibold">Complaint / Notes</label><textarea class="form-control" name="complaintDescription" rows="2"></textarea></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="saveBkBtn">Create Booking</button>`);

        document.getElementById('bkCustSel').addEventListener('change', async (e) => {
            const cid = e.target.value;
            const vehSel = document.getElementById('bkVehSel');
            if (!cid) { vehSel.innerHTML = '<option value="">Select customer first</option>'; return; }
            const vehs = await fetchAllVehicles(cid);
            vehSel.innerHTML = vehs.length
                ? vehs.map(v => `<option value="${v.id}">${esc(v.make)} ${esc(v.model)} (${esc(v.registrationNumber)})</option>`).join('')
                : '<option value="">No vehicles registered for this customer</option>';
        });

        document.getElementById('saveBkBtn').addEventListener('click', async () => {
            const data = formToObj('bkForm');
            data.customerId = Number(data.customerId);
            data.vehicleId = Number(data.vehicleId);
            data.serviceCategoryId = Number(data.serviceCategoryId);
            data.assignedMechanicId = data.assignedMechanicId ? Number(data.assignedMechanicId) : null;
            data.odometerReading = data.odometerReading ? Number(data.odometerReading) : null;
            try {
                await api.post('/bookings', data);
                closeModal(); api.showToast('Booking created'); renderBookings();
            } catch (err) { api.showToast(err.message, 'danger'); }
        });
    }

    async function openAssignMechanicModal(bookingId) {
        const mechanics = await fetchMechanics();
        openModal('Assign Mechanic', `
            <select class="form-select" id="assignMechSel">
                <option value="">Select Mechanic</option>
                ${mechanics.map(m => `<option value="${m.id}">${esc(m.fullName)} (${esc(m.specialization || m.designation)})</option>`).join('')}
            </select>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="doAssignBtn">Assign</button>`);
        document.getElementById('doAssignBtn').addEventListener('click', async () => {
            const mid = document.getElementById('assignMechSel').value;
            if (!mid) { api.showToast('Please select a mechanic', 'warning'); return; }
            try {
                await api.patch(`/bookings/${bookingId}/assign`, { mechanicId: Number(mid) });
                closeModal(); api.showToast('Mechanic assigned'); renderBookings();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    // =========================================================================
    // 7. JOB CARDS
    // =========================================================================
    const jcState = { page: 0, search: '', status: '' };
    async function renderJobCards() {
        setLoading();
        try {
            const params = new URLSearchParams({ page: jcState.page, size: 10 });
            if (jcState.search) params.set('search', jcState.search);
            if (jcState.status) params.set('status', jcState.status);
            const data = await api.get(`/job-cards?${params.toString()}`);

            const rows = (data.content || []).map(jc => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(jc.jobCardNumber)}</span><br><small class="text-muted">${esc(jc.bookingCode)}</small></td>
                    <td>${esc(jc.customerName)}<br><small class="text-muted">${esc(jc.registrationNumber)} - ${esc(jc.vehicleLabel)}</small></td>
                    <td>${esc(jc.mechanicName || 'Unassigned')}</td>
                    <td>${fmt(jc.serviceCharge)}</td>
                    <td>${fmt(jc.partsTotal)}</td>
                    <td>${api.statusBadge(jc.status)}</td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-primary me-1" data-open="${jc.id}"><i class="bi bi-eye me-1"></i>Manage</button>
                    </td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No job cards found.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
                        <div class="d-flex flex-wrap gap-2">
                            <div class="input-group input-group-sm" style="width:240px;">
                                <input type="text" id="jcSearch" class="form-control" placeholder="Search JC#, booking, reg..." value="${esc(jcState.search)}">
                                <button class="btn btn-outline-secondary" id="jcSearchBtn"><i class="bi bi-search"></i></button>
                            </div>
                            <select id="jcStatus" class="form-select form-select-sm" style="width:150px;">
                                <option value="">All Statuses</option>
                                ${['PENDING','ASSIGNED','IN_PROGRESS','COMPLETED','DELIVERED'].map(s => `<option value="${s}" ${jcState.status === s ? 'selected' : ''}>${s.replace('_',' ')}</option>`).join('')}
                            </select>
                        </div>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Job Card</th><th>Customer / Vehicle</th><th>Mechanic</th><th>Service</th><th>Parts</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="jcPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('jcSearch', 'jcSearchBtn', (v) => { jcState.search = v; jcState.page = 0; renderJobCards(); });
            document.getElementById('jcStatus').addEventListener('change', (e) => { jcState.status = e.target.value; jcState.page = 0; renderJobCards(); });
            bindPager('jcPager', (p) => { jcState.page = p; renderJobCards(); });
            mainContent.querySelectorAll('[data-open]').forEach(btn => btn.addEventListener('click', () => openJobCardDetail(btn.dataset.open)));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    async function openJobCardDetail(jobCardId) {
        const [jc, parts] = await Promise.all([api.get(`/job-cards/${jobCardId}`), fetchAllParts()]);
        const partRows = (jc.parts || []).map(p => `
            <tr>
                <td>${esc(p.partCode)} - ${esc(p.partName)}</td>
                <td>${p.quantity}</td>
                <td>${fmt(p.unitPrice)}</td>
                <td>${fmt(p.totalPrice)}</td>
                <td class="text-end">${(isAdmin || isMechanic || isManager) && !jc.invoiceId ? `<button class="btn btn-sm btn-outline-danger" data-rmpart="${p.id}"><i class="bi bi-x-lg"></i></button>` : ''}</td>
            </tr>`).join('') || `<tr><td colspan="5" class="text-muted text-center small py-2">No spare parts added yet.</td></tr>`;

        openModal(`Job Card: ${jc.jobCardNumber}`, `
            <div class="mb-3 p-3 bg-light rounded-3 small">
                <div class="row g-2">
                    <div class="col-md-6"><strong>Customer:</strong> ${esc(jc.customerName)}</div>
                    <div class="col-md-6"><strong>Vehicle:</strong> ${esc(jc.vehicleLabel)} (${esc(jc.registrationNumber)})</div>
                    <div class="col-md-6"><strong>Service:</strong> ${esc(jc.serviceCategoryName)}</div>
                    <div class="col-md-6"><strong>Status:</strong> ${api.statusBadge(jc.status)}</div>
                </div>
            </div>
            <form id="jcUpdateForm" class="row g-3 mb-4">
                <div class="col-md-4"><label class="form-label small fw-semibold">Status</label>
                    <select class="form-select form-select-sm" name="status">
                        ${['PENDING','ASSIGNED','IN_PROGRESS','COMPLETED','DELIVERED'].map(s => `<option value="${s}" ${jc.status === s ? 'selected' : ''}>${s.replace('_',' ')}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Service Charge</label><input type="number" step="0.01" min="0" class="form-control form-control-sm" name="serviceCharge" value="${jc.serviceCharge}"></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Labor Hours</label><input type="number" step="0.25" min="0" class="form-control form-control-sm" name="laborHours" value="${jc.laborHours}"></div>
                <div class="col-12"><label class="form-label small fw-semibold">Diagnosis Notes</label><textarea class="form-control form-control-sm" name="diagnosisNotes" rows="2">${esc(jc.diagnosisNotes)}</textarea></div>
                <div class="col-12"><label class="form-label small fw-semibold">Work Performed</label><textarea class="form-control form-control-sm" name="workPerformed" rows="2">${esc(jc.workPerformed)}</textarea></div>
            </form>
            <h6 class="fw-semibold mb-2">Spare Parts Used (Auto-updates Inventory)</h6>
            <div class="table-responsive mb-2">
                <table class="table table-sm table-bordered mb-0">
                    <thead><tr><th>Part</th><th>Qty</th><th>Unit Price</th><th>Total</th><th></th></tr></thead>
                    <tbody>${partRows}</tbody>
                    <tfoot><tr><th colspan="3" class="text-end">Parts Total:</th><th colspan="2">${fmt(jc.partsTotal)}</th></tr></tfoot>
                </table>
            </div>
            ${!jc.invoiceId && (isAdmin || isMechanic || isManager) ? `
            <div class="row g-2 align-items-end mt-1">
                <div class="col-7">
                    <select id="jcPartSel" class="form-select form-select-sm">
                        <option value="">Select spare part...</option>
                        ${parts.map(p => `<option value="${p.id}">${esc(p.partCode)} - ${esc(p.name)} (Stock: ${p.stockQuantity}, ${fmt(p.unitPrice)})</option>`).join('')}
                    </select>
                </div>
                <div class="col-3"><input type="number" id="jcPartQty" min="1" value="1" class="form-control form-control-sm" placeholder="Qty"></div>
                <div class="col-2"><button type="button" class="btn btn-sm btn-outline-primary w-100" id="addJcPartBtn">Add</button></div>
            </div>` : ''}`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
             ${!jc.invoiceId && canViewBilling ? `<button class="btn btn-success" id="genInvFromJcBtn"><i class="bi bi-receipt me-1"></i>Generate Invoice</button>` : ''}
             <button class="btn btn-primary" id="saveJcBtn">Save Changes</button>`);

        document.getElementById('saveJcBtn').addEventListener('click', async () => {
            const data = formToObj('jcUpdateForm');
            data.serviceCharge = Number(data.serviceCharge || 0);
            data.laborHours = Number(data.laborHours || 0);
            try {
                await api.put(`/job-cards/${jc.id}`, data);
                api.showToast('Job card updated');
                openJobCardDetail(jc.id);
                if (pageTitle.textContent.includes('Job Card')) renderJobCards();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });

        document.getElementById('addJcPartBtn')?.addEventListener('click', async () => {
            const partId = document.getElementById('jcPartSel').value;
            const qty = Number(document.getElementById('jcPartQty').value || 1);
            if (!partId) { api.showToast('Select a spare part', 'warning'); return; }
            try {
                await api.post(`/job-cards/${jc.id}/parts`, { sparePartId: Number(partId), quantity: qty });
                api.showToast('Part added & inventory deducted');
                openJobCardDetail(jc.id);
            } catch (e) { api.showToast(e.message, 'danger'); }
        });

        document.querySelectorAll('[data-rmpart]').forEach(btn => btn.addEventListener('click', async () => {
            try {
                await api.del(`/job-cards/${jc.id}/parts/${btn.dataset.rmpart}`);
                api.showToast('Part removed & stock restored');
                openJobCardDetail(jc.id);
            } catch (e) { api.showToast(e.message, 'danger'); }
        }));

        document.getElementById('genInvFromJcBtn')?.addEventListener('click', () => {
            openGenerateInvoiceModal(jc.id);
        });
    }

    // =========================================================================
    // 8. SPARE PARTS / INVENTORY
    // =========================================================================
    const invState = { page: 0, search: '', lowStockOnly: false };
    async function renderInventory() {
        setLoading();
        try {
            const params = new URLSearchParams({ page: invState.page, size: 10, lowStockOnly: invState.lowStockOnly });
            if (invState.search) params.set('search', invState.search);
            const data = await api.get(`/spare-parts?${params.toString()}`);

            const rows = (data.content || []).map(p => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(p.partCode)}</span></td>
                    <td>${esc(p.name)}<br><small class="text-muted">${esc(p.brand || '')} ${esc(p.category || '')}</small></td>
                    <td>${fmt(p.unitPrice)}</td>
                    <td><span class="fw-bold ${p.lowStock ? 'text-danger' : 'text-success'}">${p.stockQuantity}</span> <small class="text-muted">(min ${p.reorderLevel})</small></td>
                    <td>${esc(p.locationBin || '-')}</td>
                    <td>${p.lowStock ? '<span class="badge badge-soft-danger">Low Stock</span>' : '<span class="badge badge-soft-success">In Stock</span>'}</td>
                    <td class="text-end text-nowrap">
                        ${canManageInventory ? `
                            <button class="btn btn-sm btn-outline-success me-1" title="Adjust Stock" data-stock="${p.id}" data-name="${esc(p.name)}"><i class="bi bi-arrow-left-right"></i></button>
                            <button class="btn btn-sm btn-outline-primary me-1" data-edit="${p.id}"><i class="bi bi-pencil"></i></button>
                        ` : ''}
                        ${isAdmin ? `<button class="btn btn-sm btn-outline-danger" data-del="${p.id}"><i class="bi bi-trash"></i></button>` : ''}
                    </td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No spare parts found.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
                        <div class="d-flex flex-wrap gap-2 align-items-center">
                            <div class="input-group input-group-sm" style="width:240px;">
                                <input type="text" id="partSearch" class="form-control" placeholder="Search code, name, brand..." value="${esc(invState.search)}">
                                <button class="btn btn-outline-secondary" id="partSearchBtn"><i class="bi bi-search"></i></button>
                            </div>
                            <div class="form-check form-check-inline mb-0 small">
                                <input class="form-check-input" type="checkbox" id="lowStockChk" ${invState.lowStockOnly ? 'checked' : ''}>
                                <label class="form-check-label" for="lowStockChk">Low stock only</label>
                            </div>
                        </div>
                        <div class="d-flex gap-2">
                            ${canManageInventory ? `<button class="btn btn-outline-secondary btn-sm" id="viewTxBtn"><i class="bi bi-journal-text me-1"></i>Stock Log</button>` : ''}
                            ${canManageInventory ? `<button class="btn btn-primary btn-sm" id="addPartBtn"><i class="bi bi-plus-lg me-1"></i>Add Spare Part</button>` : ''}
                        </div>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Code</th><th>Part</th><th>Unit Price</th><th>Stock</th><th>Bin</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="partPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('partSearch', 'partSearchBtn', (v) => { invState.search = v; invState.page = 0; renderInventory(); });
            document.getElementById('lowStockChk').addEventListener('change', (e) => { invState.lowStockOnly = e.target.checked; invState.page = 0; renderInventory(); });
            bindPager('partPager', (p) => { invState.page = p; renderInventory(); });
            document.getElementById('addPartBtn')?.addEventListener('click', () => openPartForm());
            document.getElementById('viewTxBtn')?.addEventListener('click', openStockTransactionsModal);
            mainContent.querySelectorAll('[data-stock]').forEach(btn => btn.addEventListener('click', () => openAdjustStockModal(btn.dataset.stock, btn.dataset.name)));
            mainContent.querySelectorAll('[data-edit]').forEach(btn => btn.addEventListener('click', async () => openPartForm(await api.get(`/spare-parts/${btn.dataset.edit}`))));
            mainContent.querySelectorAll('[data-del]').forEach(btn => btn.addEventListener('click', async () => {
                if (await api.confirmAction('Deactivate Part', 'Deactivate this spare part?')) {
                    try { await api.del(`/spare-parts/${btn.dataset.del}`); api.showToast('Part deactivated'); renderInventory(); }
                    catch (e) { api.showToast(e.message, 'danger'); }
                }
            }));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    function openPartForm(p = null) {
        openModal(p ? 'Edit Spare Part' : 'Add Spare Part', `
            <form id="partForm" class="row g-3">
                <div class="col-md-4"><label class="form-label small fw-semibold">Part Code *</label><input class="form-control" name="partCode" value="${esc(p?.partCode)}" required></div>
                <div class="col-md-8"><label class="form-label small fw-semibold">Name *</label><input class="form-control" name="name" value="${esc(p?.name)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Brand</label><input class="form-control" name="brand" value="${esc(p?.brand)}"></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Category</label><input class="form-control" name="category" value="${esc(p?.category)}"></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Unit Price *</label><input type="number" step="0.01" min="0" class="form-control" name="unitPrice" value="${p?.unitPrice ?? 0}" required></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Stock Qty *</label><input type="number" min="0" class="form-control" name="stockQuantity" value="${p?.stockQuantity ?? 0}" ${p ? 'readonly' : ''} required></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Reorder Level *</label><input type="number" min="0" class="form-control" name="reorderLevel" value="${p?.reorderLevel ?? 5}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Supplier</label><input class="form-control" name="supplierName" value="${esc(p?.supplierName)}"></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Location Bin</label><input class="form-control" name="locationBin" value="${esc(p?.locationBin)}"></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="savePartBtn">${p ? 'Update' : 'Save'}</button>`);

        document.getElementById('savePartBtn').addEventListener('click', async () => {
            const data = formToObj('partForm');
            data.unitPrice = Number(data.unitPrice);
            data.stockQuantity = Number(data.stockQuantity);
            data.reorderLevel = Number(data.reorderLevel);
            data.active = true;
            try {
                if (p) await api.put(`/spare-parts/${p.id}`, data);
                else await api.post('/spare-parts', data);
                closeModal(); api.showToast('Spare part saved'); renderInventory();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    function openAdjustStockModal(partId, name) {
        openModal(`Adjust Stock: ${name}`, `
            <form id="adjForm" class="row g-3">
                <div class="col-md-6"><label class="form-label small fw-semibold">Type</label>
                    <select class="form-select" name="transactionType"><option value="STOCK_IN">Stock In (+)</option><option value="STOCK_OUT">Stock Out (-)</option><option value="RETURN">Return (+)</option><option value="ADJUSTMENT">Set Exact Qty</option></select>
                </div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Quantity *</label><input type="number" min="1" class="form-control" name="quantity" value="1" required></div>
                <div class="col-12"><label class="form-label small fw-semibold">Reference Note</label><input class="form-control" name="referenceNote" placeholder="PO number, reason..."></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="saveAdjBtn">Apply</button>`);
        document.getElementById('saveAdjBtn').addEventListener('click', async () => {
            const data = formToObj('adjForm');
            data.quantity = Number(data.quantity);
            try {
                await api.post(`/spare-parts/${partId}/adjust-stock`, data);
                closeModal(); api.showToast('Stock adjusted'); renderInventory();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    async function openStockTransactionsModal() {
        const res = await api.get('/spare-parts/transactions?page=0&size=25');
        const rows = (res.content || []).map(t => `
            <tr>
                <td><small>${fdate(t.createdAt)}</small></td>
                <td>${esc(t.partCode)} - ${esc(t.partName)}</td>
                <td><span class="badge bg-light text-dark border">${esc(t.transactionType)}</span></td>
                <td>${t.quantity} (${t.quantityBefore} → ${t.quantityAfter})</td>
                <td><small>${esc(t.referenceNote || '-')} ${t.jobCardNumber ? `(${esc(t.jobCardNumber)})` : ''}</small></td>
            </tr>`).join('') || `<tr><td colspan="5" class="text-center text-muted py-3">No transactions recorded.</td></tr>`;
        openModal('Inventory Transaction Log', `
            <div class="table-responsive"><table class="table table-sm mb-0">
                <thead><tr><th>Date</th><th>Part</th><th>Type</th><th>Qty</th><th>Reference</th></tr></thead>
                <tbody>${rows}</tbody>
            </table></div>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Close</button>`);
    }

    // =========================================================================
    // 9. INVOICES
    // =========================================================================
    const invcState = { page: 0, search: '', status: '' };
    async function renderInvoices() {
        setLoading();
        try {
            const params = new URLSearchParams({ page: invcState.page, size: 10 });
            if (invcState.search) params.set('search', invcState.search);
            if (invcState.status) params.set('status', invcState.status);
            const data = await api.get(`/invoices?${params.toString()}`);

            const rows = (data.content || []).map(inv => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(inv.invoiceNumber)}</span><br><small class="text-muted">${fdate(inv.issuedAt)}</small></td>
                    <td>${esc(inv.customerName)}<br><small class="text-muted">${esc(inv.registrationNumber)}</small></td>
                    <td>${fmt(inv.serviceCharges)} / ${fmt(inv.partsCharges)}</td>
                    <td class="fw-semibold">${fmt(inv.totalAmount)}</td>
                    <td>${fmt(inv.paidAmount)}<br><small class="text-danger">Due: ${fmt(inv.balanceDue)}</small></td>
                    <td>${api.statusBadge(inv.paymentStatus)}</td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-outline-dark me-1" title="View / Print" data-view="${inv.id}"><i class="bi bi-printer"></i></button>
                        ${inv.paymentStatus !== 'PAID' ? `<button class="btn btn-sm btn-success" title="Record Payment" data-pay="${inv.id}" data-due="${inv.balanceDue}" data-num="${esc(inv.invoiceNumber)}"><i class="bi bi-cash"></i></button>` : ''}
                    </td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No invoices found.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex flex-wrap gap-2 justify-content-between align-items-center">
                        <div class="d-flex gap-2">
                            <div class="input-group input-group-sm" style="width:240px;">
                                <input type="text" id="invcSearch" class="form-control" placeholder="Invoice#, customer, reg..." value="${esc(invcState.search)}">
                                <button class="btn btn-outline-secondary" id="invcSearchBtn"><i class="bi bi-search"></i></button>
                            </div>
                            <select id="invcStatus" class="form-select form-select-sm" style="width:140px;">
                                <option value="">All Status</option>
                                <option value="UNPAID" ${invcState.status === 'UNPAID' ? 'selected' : ''}>Unpaid</option>
                                <option value="PARTIAL" ${invcState.status === 'PARTIAL' ? 'selected' : ''}>Partial</option>
                                <option value="PAID" ${invcState.status === 'PAID' ? 'selected' : ''}>Paid</option>
                            </select>
                        </div>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Invoice</th><th>Customer / Vehicle</th><th>Service / Parts</th><th>Total</th><th>Paid / Due</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="invcPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('invcSearch', 'invcSearchBtn', (v) => { invcState.search = v; invcState.page = 0; renderInvoices(); });
            document.getElementById('invcStatus').addEventListener('change', (e) => { invcState.status = e.target.value; invcState.page = 0; renderInvoices(); });
            bindPager('invcPager', (p) => { invcState.page = p; renderInvoices(); });
            mainContent.querySelectorAll('[data-view]').forEach(btn => btn.addEventListener('click', () => openInvoiceView(btn.dataset.view)));
            mainContent.querySelectorAll('[data-pay]').forEach(btn => btn.addEventListener('click', () => openRecordPaymentModal(btn.dataset.pay, btn.dataset.num, btn.dataset.due)));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    function openGenerateInvoiceModal(jobCardId) {
        openModal('Generate Invoice', `
            <form id="genInvForm" class="row g-3">
                <div class="col-md-4"><label class="form-label small fw-semibold">Discount Amount</label><input type="number" step="0.01" min="0" class="form-control" name="discountAmount" value="0"></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Tax Rate (%)</label><input type="number" step="0.01" min="0" class="form-control" name="taxRate" value="18"></div>
                <div class="col-md-4"><label class="form-label small fw-semibold">Due Date</label><input type="date" class="form-control" name="dueDate" value="${new Date().toISOString().slice(0,10)}"></div>
                <div class="col-12"><label class="form-label small fw-semibold">Notes</label><textarea class="form-control" name="notes" rows="2"></textarea></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-success" id="doGenInvBtn">Generate Invoice</button>`);
        document.getElementById('doGenInvBtn').addEventListener('click', async () => {
            const data = formToObj('genInvForm');
            data.jobCardId = Number(jobCardId);
            data.discountAmount = Number(data.discountAmount || 0);
            data.taxRate = Number(data.taxRate || 0);
            try {
                const inv = await api.post('/invoices', data);
                api.showToast(`Invoice ${inv.invoiceNumber} generated`);
                openInvoiceView(inv.id);
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    async function openInvoiceView(id) {
        const inv = await api.get(`/invoices/${id}`);
        const partsHtml = (inv.partItems || []).map(p => `
            <tr><td>${esc(p.partCode)} - ${esc(p.partName)}</td><td>${p.quantity}</td><td class="text-end">${fmt(p.unitPrice)}</td><td class="text-end">${fmt(p.totalPrice)}</td></tr>`).join('');
        openModal(`Invoice ${inv.invoiceNumber}`, `
            <div class="p-2">
                <div class="d-flex justify-content-between mb-3">
                    <div>
                        <h5 class="fw-bold mb-0">AutoCare VSMS</h5>
                        <small class="text-muted">Vehicle Service Invoice</small>
                    </div>
                    <div class="text-end small">
                        <div><strong>Invoice:</strong> ${esc(inv.invoiceNumber)}</div>
                        <div><strong>Date:</strong> ${fdate(inv.issuedAt)}</div>
                        <div><strong>Status:</strong> ${api.statusBadge(inv.paymentStatus)}</div>
                    </div>
                </div>
                <div class="row small mb-3 bg-light p-2 rounded">
                    <div class="col-6"><strong>Customer:</strong> ${esc(inv.customerName)}<br>${esc(inv.customerPhone)}</div>
                    <div class="col-6"><strong>Vehicle:</strong> ${esc(inv.vehicleLabel)}<br>${esc(inv.registrationNumber)}</div>
                </div>
                <table class="table table-sm table-bordered">
                    <thead><tr><th>Description</th><th>Qty</th><th class="text-end">Rate</th><th class="text-end">Amount</th></tr></thead>
                    <tbody>
                        <tr><td>Service / Labor Charges (${esc(inv.jobCardNumber)})</td><td>1</td><td class="text-end">${fmt(inv.serviceCharges)}</td><td class="text-end">${fmt(inv.serviceCharges)}</td></tr>
                        ${partsHtml}
                    </tbody>
                    <tfoot>
                        <tr><th colspan="3" class="text-end">Subtotal</th><th class="text-end">${fmt(inv.subtotal)}</th></tr>
                        <tr><td colspan="3" class="text-end">Discount</td><td class="text-end">-${fmt(inv.discountAmount)}</td></tr>
                        <tr><td colspan="3" class="text-end">Tax (${inv.taxRate}%)</td><td class="text-end">${fmt(inv.taxAmount)}</td></tr>
                        <tr class="table-primary"><th colspan="3" class="text-end">Grand Total</th><th class="text-end">${fmt(inv.totalAmount)}</th></tr>
                        <tr><td colspan="3" class="text-end">Paid</td><td class="text-end text-success">${fmt(inv.paidAmount)}</td></tr>
                        <tr><th colspan="3" class="text-end">Balance Due</th><th class="text-end text-danger">${fmt(inv.balanceDue)}</th></tr>
                    </tfoot>
                </table>
            </div>`,
            `<button class="btn btn-secondary no-print" data-bs-dismiss="modal">Close</button>
             <button class="btn btn-outline-dark no-print" onclick="window.print()"><i class="bi bi-printer me-1"></i>Print</button>`);
    }

    // =========================================================================
    // 10. PAYMENTS
    // =========================================================================
    const payState = { page: 0, search: '' };
    async function renderPayments() {
        setLoading();
        try {
            const data = await api.get(`/payments?page=${payState.page}&size=10&search=${encodeURIComponent(payState.search)}`);
            const rows = (data.content || []).map(p => `
                <tr>
                    <td><span class="fw-semibold text-primary">${esc(p.paymentReference)}</span></td>
                    <td>${esc(p.invoiceNumber)}</td>
                    <td>${esc(p.customerName)}</td>
                    <td class="fw-semibold text-success">${fmt(p.amount)}</td>
                    <td><span class="badge bg-light text-dark border">${esc(p.paymentMethod)}</span></td>
                    <td>${fdate(p.paymentDate)}</td>
                    <td>${esc(p.recordedBy)}</td>
                </tr>`).join('') || `<tr><td colspan="7" class="text-center text-muted py-4">No payments recorded.</td></tr>`;

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                        <div class="input-group input-group-sm" style="max-width:300px;">
                            <input type="text" id="paySearch" class="form-control" placeholder="Ref, invoice#, customer..." value="${esc(payState.search)}">
                            <button class="btn btn-outline-secondary" id="paySearchBtn"><i class="bi bi-search"></i></button>
                        </div>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Reference</th><th>Invoice</th><th>Customer</th><th>Amount</th><th>Method</th><th>Date</th><th>Recorded By</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="payPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('paySearch', 'paySearchBtn', (v) => { payState.search = v; payState.page = 0; renderPayments(); });
            bindPager('payPager', (p) => { payState.page = p; renderPayments(); });
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    function openRecordPaymentModal(invoiceId, invoiceNumber, balanceDue) {
        openModal(`Record Payment: ${invoiceNumber}`, `
            <form id="payForm" class="row g-3">
                <div class="col-md-6"><label class="form-label small fw-semibold">Amount (Due: ${fmt(balanceDue)}) *</label><input type="number" step="0.01" min="0.01" max="${balanceDue}" class="form-control" name="amount" value="${balanceDue}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Payment Method *</label>
                    <select class="form-select" name="paymentMethod"><option value="CASH">Cash</option><option value="CARD">Card</option><option value="UPI">UPI</option><option value="BANK_TRANSFER">Bank Transfer</option></select>
                </div>
                <div class="col-12"><label class="form-label small fw-semibold">Transaction ID</label><input class="form-control" name="transactionId"></div>
                <div class="col-12"><label class="form-label small fw-semibold">Notes</label><input class="form-control" name="notes"></div>
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-success" id="savePayBtn">Record Payment</button>`);
        document.getElementById('savePayBtn').addEventListener('click', async () => {
            const data = formToObj('payForm');
            data.invoiceId = Number(invoiceId);
            data.amount = Number(data.amount);
            try {
                await api.post('/payments', data);
                closeModal(); api.showToast('Payment recorded'); renderInvoices();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    // =========================================================================
    // 11. SERVICE HISTORY
    // =========================================================================
    async function renderHistory() {
        setLoading();
        try {
            const vehicles = await fetchAllVehicles();
            mainContent.innerHTML = `
                <div class="card panel-card p-3 mb-3">
                    <div class="row g-2 align-items-end">
                        <div class="col-md-8">
                            <label class="form-label small fw-semibold">Select Vehicle to View Complete Service History</label>
                            <select id="histVehSel" class="form-select">
                                <option value="">Choose a vehicle...</option>
                                ${vehicles.map(v => `<option value="${v.id}">${esc(v.registrationNumber)} - ${esc(v.make)} ${esc(v.model)} (${esc(v.customerName)})</option>`).join('')}
                            </select>
                        </div>
                        <div class="col-md-4"><button id="loadHistBtn" class="btn btn-primary w-100"><i class="bi bi-search me-1"></i>Load History</button></div>
                    </div>
                </div>
                <div id="histResult"></div>`;
            document.getElementById('loadHistBtn').addEventListener('click', () => {
                const vid = document.getElementById('histVehSel').value;
                if (vid) loadVehicleHistory(vid);
            });
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    async function loadVehicleHistory(vehicleId) {
        const sel = document.getElementById('histVehSel');
        if (sel) sel.value = String(vehicleId);
        const box = document.getElementById('histResult');
        if (!box) return;
        box.innerHTML = `<div class="text-center py-4 text-muted"><div class="spinner-border spinner-border-sm me-2"></div>Loading history...</div>`;
        try {
            const items = await api.get(`/reports/vehicle-history/${vehicleId}`);
            if (!items.length) {
                box.innerHTML = `<div class="alert alert-info">No service records found for this vehicle yet.</div>`;
                return;
            }
            box.innerHTML = `
                <div class="card panel-card">
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Date</th><th>Booking / JC</th><th>Service</th><th>Work Performed</th><th>Mechanic</th><th>Status</th><th>Invoice</th></tr></thead>
                            <tbody>
                                ${items.map(i => `
                                    <tr>
                                        <td>${fdate(i.bookingDate)}</td>
                                        <td>${esc(i.bookingCode)}<br><small class="text-muted">${esc(i.jobCardNumber || '-')}</small></td>
                                        <td>${esc(i.serviceCategoryName)}</td>
                                        <td><small>${esc(i.workPerformed || i.complaintDescription || '-')}</small></td>
                                        <td>${esc(i.mechanicName || '-')}</td>
                                        <td>${api.statusBadge(i.status)}</td>
                                        <td>${i.invoiceTotal != null ? `${fmt(i.invoiceTotal)}<br>${api.statusBadge(i.paymentStatus)}` : '-'}</td>
                                    </tr>`).join('')}
                            </tbody>
                        </table>
                    </div>
                </div>`;
        } catch (err) {
            box.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    // =========================================================================
    // 12. REPORTS
    // =========================================================================
    let currentPeriod = 'MONTHLY';
    async function renderReports() {
        setLoading();
        try {
            const r = await api.get(`/reports/summary?period=${currentPeriod}`);
            const statusRows = Object.entries(r.statusBreakdown || {}).map(([k, v]) =>
                `<li class="list-group-item d-flex justify-content-between align-items-center">${api.statusBadge(k)}<span class="fw-bold">${v}</span></li>`
            ).join('');
            const lowStockRows = (r.lowStockParts || []).map(p =>
                `<tr><td>${esc(p.partCode)}</td><td>${esc(p.name)}</td><td class="text-danger fw-bold">${p.stockQuantity}</td><td>${p.reorderLevel}</td></tr>`
            ).join('') || `<tr><td colspan="4" class="text-center text-muted py-3">All spare parts are adequately stocked.</td></tr>`;

            mainContent.innerHTML = `
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                    <div class="btn-group btn-group-sm">
                        ${['DAILY','WEEKLY','MONTHLY'].map(p => `<button class="btn ${currentPeriod === p ? 'btn-primary' : 'btn-outline-primary'}" data-period="${p}">${p}</button>`).join('')}
                    </div>
                    <small class="text-muted">Period: ${r.startDate} to ${r.endDate}</small>
                </div>
                <div class="row g-3 mb-4">
                    ${statCard('Total Bookings', r.totalBookings, 'bi-calendar-check', 'bg-primary-subtle text-primary')}
                    ${statCard('Completed / Delivered', `${r.completedBookings} / ${r.deliveredBookings}`, 'bi-check-circle', 'bg-success-subtle text-success')}
                    ${statCard('Total Invoiced', fmt(r.invoicedTotal), 'bi-receipt', 'bg-info-subtle text-info')}
                    ${statCard('Total Collected', fmt(r.collectedTotal), 'bi-cash-stack', 'bg-success-subtle text-success')}
                </div>
                <div class="row g-3">
                    <div class="col-md-5">
                        <div class="card panel-card">
                            <div class="card-header bg-white fw-semibold">Booking Status Breakdown</div>
                            <ul class="list-group list-group-flush">${statusRows}</ul>
                        </div>
                    </div>
                    <div class="col-md-7">
                        <div class="card panel-card">
                            <div class="card-header bg-white fw-semibold">Low Stock Alert</div>
                            <div class="table-responsive">
                                <table class="table table-sm mb-0">
                                    <thead><tr><th>Code</th><th>Part Name</th><th>Stock</th><th>Reorder Level</th></tr></thead>
                                    <tbody>${lowStockRows}</tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>`;
            mainContent.querySelectorAll('[data-period]').forEach(btn => btn.addEventListener('click', () => {
                currentPeriod = btn.dataset.period;
                renderReports();
            }));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    // =========================================================================
    // 13. USER ACCOUNTS (ADMIN ONLY)
    // =========================================================================
    const usrState = { page: 0, search: '' };
    async function renderUsers() {
        setLoading();
        try {
            const data = await api.get(`/users?page=${usrState.page}&size=10&search=${encodeURIComponent(usrState.search)}`);
            const rows = (data.content || []).map(u => `
                <tr>
                    <td class="fw-semibold">${esc(u.username)}</td>
                    <td>${esc(u.fullName)}</td>
                    <td>${esc(u.email)}</td>
                    <td><span class="badge badge-soft-primary">${esc(u.role.replace('ROLE_',''))}</span></td>
                    <td>${u.active ? '<span class="badge badge-soft-success">Active</span>' : '<span class="badge badge-soft-secondary">Disabled</span>'}</td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-outline-primary me-1" data-edit="${u.id}"><i class="bi bi-pencil"></i></button>
                        ${u.active && u.id !== user.userId ? `<button class="btn btn-sm btn-outline-danger" data-del="${u.id}"><i class="bi bi-person-x"></i></button>` : ''}
                    </td>
                </tr>`).join('');

            mainContent.innerHTML = `
                <div class="card panel-card">
                    <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                        <div class="input-group input-group-sm" style="max-width:280px;">
                            <input type="text" id="usrSearch" class="form-control" placeholder="Search users..." value="${esc(usrState.search)}">
                            <button class="btn btn-outline-secondary" id="usrSearchBtn"><i class="bi bi-search"></i></button>
                        </div>
                        <button class="btn btn-primary btn-sm" id="addUsrBtn"><i class="bi bi-plus-lg me-1"></i>Create User</button>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead><tr><th>Username</th><th>Full Name</th><th>Email</th><th>Role</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                            <tbody>${rows}</tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                        <small class="text-muted">Total: ${data.totalElements}</small>
                        <div id="usrPager">${api.renderPagination(data)}</div>
                    </div>
                </div>`;

            bindSearch('usrSearch', 'usrSearchBtn', (v) => { usrState.search = v; usrState.page = 0; renderUsers(); });
            bindPager('usrPager', (p) => { usrState.page = p; renderUsers(); });
            document.getElementById('addUsrBtn').addEventListener('click', () => openUserForm());
            mainContent.querySelectorAll('[data-edit]').forEach(btn => btn.addEventListener('click', async () => openUserForm(await api.get(`/users/${btn.dataset.edit}`))));
            mainContent.querySelectorAll('[data-del]').forEach(btn => btn.addEventListener('click', async () => {
                if (await api.confirmAction('Deactivate User', 'Disable this user account?')) {
                    try { await api.del(`/users/${btn.dataset.del}`); api.showToast('User deactivated'); renderUsers(); }
                    catch (e) { api.showToast(e.message, 'danger'); }
                }
            }));
        } catch (err) {
            mainContent.innerHTML = `<div class="alert alert-danger">${esc(err.message)}</div>`;
        }
    }

    function openUserForm(u = null) {
        openModal(u ? 'Edit User Account' : 'Create User Account', `
            <form id="usrForm" class="row g-3">
                ${!u ? `<div class="col-md-6"><label class="form-label small fw-semibold">Username *</label><input class="form-control" name="username" required></div>
                        <div class="col-md-6"><label class="form-label small fw-semibold">Password (min 6) *</label><input type="password" class="form-control" name="password" minlength="6" required></div>` : ''}
                <div class="col-md-6"><label class="form-label small fw-semibold">Full Name *</label><input class="form-control" name="fullName" value="${esc(u?.fullName)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Email *</label><input type="email" class="form-control" name="email" value="${esc(u?.email)}" required></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Phone</label><input class="form-control" name="phone" value="${esc(u?.phone)}"></div>
                <div class="col-md-6"><label class="form-label small fw-semibold">Role *</label>
                    <select class="form-select" name="roleName">
                        ${['ROLE_ADMIN','ROLE_RECEPTIONIST','ROLE_MECHANIC','ROLE_MANAGER'].map(r => `<option value="${r}" ${u?.role === r ? 'selected' : ''}>${r.replace('ROLE_','')}</option>`).join('')}
                    </select>
                </div>
                ${u ? `<div class="col-12"><div class="form-check"><input class="form-check-input" type="checkbox" id="usrActive" ${u.active ? 'checked' : ''}><label class="form-check-label" for="usrActive">Active</label></div></div>` : ''}
            </form>`,
            `<button class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
             <button class="btn btn-primary" id="saveUsrBtn">${u ? 'Update' : 'Create'}</button>`);

        document.getElementById('saveUsrBtn').addEventListener('click', async () => {
            const data = formToObj('usrForm');
            if (u) data.active = document.getElementById('usrActive').checked;
            try {
                if (u) await api.put(`/users/${u.id}`, data);
                else await api.post('/users', data);
                closeModal(); api.showToast(`User ${u ? 'updated' : 'created'}`); renderUsers();
            } catch (e) { api.showToast(e.message, 'danger'); }
        });
    }

    // =========================================================================
    // SHARED DOM HELPERS
    // =========================================================================
    function formToObj(formId) {
        const fd = new FormData(document.getElementById(formId));
        const obj = {};
        fd.forEach((v, k) => { obj[k] = v; });
        return obj;
    }

    function bindSearch(inputId, btnId, cb) {
        const input = document.getElementById(inputId);
        const btn = document.getElementById(btnId);
        if (!input || !btn) return;
        btn.addEventListener('click', () => cb(input.value.trim()));
        input.addEventListener('keydown', (e) => { if (e.key === 'Enter') cb(input.value.trim()); });
    }

    function bindPager(containerId, cb) {
        const el = document.getElementById(containerId);
        if (!el) return;
        el.querySelectorAll('button[data-page]').forEach(btn => {
            btn.addEventListener('click', () => cb(Number(btn.dataset.page)));
        });
    }

    // Start app
    navigate('dashboard');
})();
