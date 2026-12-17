<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="User & Operator Management - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">User &amp; Operator Accounts</h3>
            <p class="text-muted small mb-0">Control system access, assign roles, reset credentials, and configure operator permissions</p>
        </div>
        <div>
            <button class="btn btn-navy" data-bs-toggle="modal" data-bs-target="#addUserModal">
                <i class="bi bi-person-plus me-1"></i>Register New Account
            </button>
        </div>
    </div>

    <!-- Alert Notifications -->
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i>${sessionScope.flashSuccess}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashSuccess" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger alert-dismissible fade show shadow-sm" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>${sessionScope.flashError}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashError" scope="session" />
    </c:if>

    <!-- Top KPI Row -->
    <div class="row g-3 mb-4">
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Total Accounts</div>
                        <h3 class="fw-bold text-navy mt-1 mb-0">${users.size()}</h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-primary">
                        <i class="bi bi-people fs-3"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Active Operators</div>
                        <h3 class="fw-bold text-info mt-1 mb-0">${operatorCount}</h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-info">
                        <i class="bi bi-person-badge fs-3"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Administrators</div>
                        <h3 class="fw-bold text-danger mt-1 mb-0">${adminCount}</h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-danger">
                        <i class="bi bi-shield-lock fs-3"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Active Status</div>
                        <h3 class="fw-bold text-success mt-1 mb-0">${activeCount}</h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-success">
                        <i class="bi bi-check-circle fs-3"></i>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Users Table Card -->
    <div class="card border-0 shadow-sm rounded-3 bg-white">
        <div class="card-header bg-white border-bottom py-3 px-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <h5 class="fw-bold text-navy mb-0">System User Accounts</h5>
                <div class="text-muted small">Registered administrative officers and yard operators</div>
            </div>
            <div style="min-width: 280px;">
                <div class="input-group input-group-sm">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-search"></i></span>
                    <input type="text" class="form-control border-start-0" id="userSearchInput" placeholder="Search username, name, email...">
                </div>
            </div>
        </div>

        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" id="usersTable">
                    <thead class="table-light">
                        <tr>
                            <th style="width: 80px;">ID</th>
                            <th>USERNAME</th>
                            <th>FULL NAME</th>
                            <th>CONTACT DETAILS</th>
                            <th>ROLE</th>
                            <th>STATUS</th>
                            <th>REGISTERED ON</th>
                            <th class="text-end pe-4" style="width: 150px;">ACTIONS</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td class="text-secondary small">#${u.userId}</td>
                                <td>
                                    <span class="fw-bold text-navy font-monospace">${u.username}</span>
                                </td>
                                <td>
                                    <div class="fw-semibold text-dark">${u.fullName}</div>
                                </td>
                                <td>
                                    <div class="small"><i class="bi bi-envelope text-secondary me-1"></i>${u.email}</div>
                                    <c:if test="${not empty u.phone}">
                                        <div class="small text-muted"><i class="bi bi-telephone text-secondary me-1"></i>${u.phone}</div>
                                    </c:if>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.role == 'ADMIN'}">
                                            <span class="badge bg-danger-subtle text-danger border border-danger px-2 py-1">ADMIN</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-primary-subtle text-primary border border-primary px-2 py-1">OPERATOR</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.status == 'ACTIVE'}">
                                            <span class="badge bg-success-subtle text-success border border-success px-2 py-1">ACTIVE</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary-subtle text-secondary border border-secondary px-2 py-1">INACTIVE</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="small text-muted">
                                    <fmt:formatDate value="${u.createdAt}" pattern="dd-MMM-yyyy"/>
                                </td>
                                <td class="text-end pe-4">
                                    <div class="btn-group btn-group-sm">
                                        <button class="btn btn-outline-secondary" title="Edit Profile"
                                                onclick="openEditUserModal('${u.userId}', '${u.username}', '${u.fullName}', '${u.email}', '${u.phone}', '${u.role}', '${u.status}')">
                                            <i class="bi bi-pencil"></i>
                                        </button>
                                        <button class="btn btn-outline-warning" title="Reset Password"
                                                onclick="openResetPasswordModal('${u.userId}', '${u.username}')">
                                            <i class="bi bi-key"></i>
                                        </button>
                                        <c:if test="${sessionScope.user.userId != u.userId}">
                                            <button class="btn btn-outline-danger" title="Delete User"
                                                    onclick="openDeleteUserModal('${u.userId}', '${u.username}')">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<!-- Modal: Add User -->
<div class="modal fade" id="addUserModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold text-navy">Register New System Account</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/users" method="POST">
                <input type="hidden" name="action" value="add">

                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">USERNAME <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="username" placeholder="e.g. operator_ndls" required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">INITIAL PASSWORD <span class="text-danger">*</span></label>
                        <input type="password" class="form-control" name="password" placeholder="Secure password" required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">FULL NAME <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="fullName" placeholder="e.g. Amit Kumar (Yard Master)" required>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-7">
                            <label class="form-label text-secondary small fw-semibold">OFFICIAL EMAIL</label>
                            <input type="email" class="form-control" name="email" placeholder="amit@indianrailways.gov.in">
                        </div>
                        <div class="col-md-5">
                            <label class="form-label text-secondary small fw-semibold">PHONE</label>
                            <input type="text" class="form-control" name="phone" placeholder="98XXXXXXXX">
                        </div>
                    </div>

                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label text-secondary small fw-semibold">ASSIGNED ROLE <span class="text-danger">*</span></label>
                            <select class="form-select" name="role" required>
                                <option value="OPERATOR" selected>Operator (Yard / Station)</option>
                                <option value="ADMIN">Administrator (Executive)</option>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label text-secondary small fw-semibold">STATUS <span class="text-danger">*</span></label>
                            <select class="form-select" name="status" required>
                                <option value="ACTIVE" selected>Active</option>
                                <option value="INACTIVE">Inactive</option>
                            </select>
                        </div>
                    </div>
                </div>

                <div class="modal-footer">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-navy">Create Account</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal: Edit User -->
<div class="modal fade" id="editUserModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold text-navy">Edit User Profile</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/users" method="POST">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="userId" id="editUserId">

                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">USERNAME</label>
                        <input type="text" class="form-control font-monospace" id="editUsername" readonly>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">FULL NAME <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="fullName" id="editFullName" required>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-7">
                            <label class="form-label text-secondary small fw-semibold">OFFICIAL EMAIL</label>
                            <input type="email" class="form-control" name="email" id="editEmail">
                        </div>
                        <div class="col-md-5">
                            <label class="form-label text-secondary small fw-semibold">PHONE</label>
                            <input type="text" class="form-control" name="phone" id="editPhone">
                        </div>
                    </div>

                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label text-secondary small fw-semibold">ROLE <span class="text-danger">*</span></label>
                            <select class="form-select" name="role" id="editRole" required>
                                <option value="OPERATOR">Operator</option>
                                <option value="ADMIN">Administrator</option>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label text-secondary small fw-semibold">STATUS <span class="text-danger">*</span></label>
                            <select class="form-select" name="status" id="editStatus" required>
                                <option value="ACTIVE">Active</option>
                                <option value="INACTIVE">Inactive</option>
                            </select>
                        </div>
                    </div>
                </div>

                <div class="modal-footer">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-navy">Save Changes</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal: Reset Password -->
<div class="modal fade" id="resetPasswordModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold text-navy">Reset User Password</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/users" method="POST">
                <input type="hidden" name="action" value="reset_password">
                <input type="hidden" name="userId" id="resetUserId">

                <div class="modal-body">
                    <p class="small text-muted mb-3">
                        Set a new password for account <strong id="resetUsername" class="text-navy"></strong>. The user will use this new password on their next login.
                    </p>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">NEW PASSWORD <span class="text-danger">*</span></label>
                        <input type="password" class="form-control" name="newPassword" placeholder="Enter new password" required>
                    </div>
                </div>

                <div class="modal-footer">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-warning">Reset Password</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal: Delete User -->
<div class="modal fade" id="deleteUserModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold text-danger">Confirm Account Deletion</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/users" method="POST">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="userId" id="deleteUserId">

                <div class="modal-body">
                    <p class="mb-0">
                        Are you sure you want to permanently delete user account <strong id="deleteUsername" class="text-danger"></strong>?
                    </p>
                    <div class="form-text text-danger mt-2">
                        <i class="bi bi-exclamation-triangle me-1"></i>This action cannot be undone.
                    </div>
                </div>

                <div class="modal-footer">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-danger">Delete User</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
function openEditUserModal(id, username, fullName, email, phone, role, status) {
    document.getElementById("editUserId").value = id;
    document.getElementById("editUsername").value = username;
    document.getElementById("editFullName").value = fullName;
    document.getElementById("editEmail").value = email || "";
    document.getElementById("editPhone").value = phone || "";
    document.getElementById("editRole").value = role;
    document.getElementById("editStatus").value = status;
    new bootstrap.Modal(document.getElementById("editUserModal")).show();
}

function openResetPasswordModal(id, username) {
    document.getElementById("resetUserId").value = id;
    document.getElementById("resetUsername").textContent = username;
    new bootstrap.Modal(document.getElementById("resetPasswordModal")).show();
}

function openDeleteUserModal(id, username) {
    document.getElementById("deleteUserId").value = id;
    document.getElementById("deleteUsername").textContent = username;
    new bootstrap.Modal(document.getElementById("deleteUserModal")).show();
}

document.addEventListener("DOMContentLoaded", function () {
    const searchInput = document.getElementById("userSearchInput");
    const table = document.getElementById("usersTable");
    if (searchInput && table) {
        searchInput.addEventListener("keyup", function () {
            const query = this.value.toLowerCase();
            const rows = table.querySelectorAll("tbody tr");
            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(query) ? "" : "none";
            });
        });
    }
});
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
