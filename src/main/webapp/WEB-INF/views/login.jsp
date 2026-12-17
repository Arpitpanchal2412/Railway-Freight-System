<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Portal Login - Railway Freight Wagon Tracking & Demurrage System</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
    <style>
        body {
            background: linear-gradient(135deg, #0b192e 0%, #0d1f3c 50%, #162b4d 100%);
            min-height: 100vh;
        }
        .login-card {
            border: none;
            border-radius: 1.25rem;
            box-shadow: 0 15px 35px rgba(0, 0, 0, 0.35);
            overflow: hidden;
        }
        .login-header {
            background-color: #0b192e;
            color: #ffffff;
            padding: 2.25rem 2rem 1.75rem;
            text-align: center;
            border-bottom: 3px solid #38bdf8;
        }
        .quick-fill-badge {
            cursor: pointer;
            transition: all 0.2s;
            font-size: 0.8rem;
        }
        .quick-fill-badge:hover {
            transform: scale(1.03);
            filter: brightness(1.1);
        }
    </style>
</head>
<body class="d-flex align-items-center justify-content-center py-5">

    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-7 col-lg-5 col-xl-4">
                
                <div class="card login-card bg-white">
                    <div class="login-header">
                        <div class="d-inline-flex p-3 rounded-circle bg-white bg-opacity-10 mb-3">
                            <i class="bi bi-train-front text-info display-5"></i>
                        </div>
                        <h4 class="fw-bold mb-1 text-white">Indian Railways Freight</h4>
                        <div class="small text-white-50">Tracking &amp; Demurrage Billing Portal</div>
                    </div>

                    <div class="card-body p-4 p-md-5">

                        <!-- Error Message Alert -->
                        <c:if test="${not empty errorMessage}">
                            <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center mb-4 py-2" role="alert">
                                <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                                <div class="small">${errorMessage}</div>
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <!-- Success Message Alert -->
                        <c:if test="${not empty successMessage}">
                            <div class="alert alert-success alert-dismissible fade show d-flex align-items-center mb-4 py-2" role="alert">
                                <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                                <div class="small">${successMessage}</div>
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <form action="${pageContext.request.contextPath}/login" method="post" id="loginForm">
                            <div class="mb-3">
                                <label for="username" class="form-label text-muted small fw-semibold">USERNAME</label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light text-muted border-end-0">
                                        <i class="bi bi-person-fill"></i>
                                    </span>
                                    <input type="text" 
                                           class="form-control border-start-0 ps-0" 
                                           id="username" 
                                           name="username" 
                                           value="${enteredUsername != null ? enteredUsername : ''}"
                                           placeholder="Enter username" 
                                           required 
                                           autofocus>
                                </div>
                            </div>

                            <div class="mb-4">
                                <label for="password" class="form-label text-muted small fw-semibold">PASSWORD</label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light text-muted border-end-0">
                                        <i class="bi bi-lock-fill"></i>
                                    </span>
                                    <input type="password" 
                                           class="form-control border-start-0 border-end-0 ps-0" 
                                           id="password" 
                                           name="password" 
                                           placeholder="Enter password" 
                                           required>
                                    <button class="btn btn-outline-secondary border-start-0" type="button" id="togglePasswordBtn">
                                        <i class="bi bi-eye" id="togglePasswordIcon"></i>
                                    </button>
                                </div>
                            </div>

                            <div class="d-grid mb-4">
                                <button type="submit" class="btn btn-primary btn-lg fw-semibold shadow-sm" style="background-color: #0b192e; border: none;">
                                    <i class="bi bi-box-arrow-in-right me-2"></i>Sign In
                                </button>
                            </div>

                            <!-- Quick Demo Logins Helper -->
                            <div class="card bg-light border-0 p-3 mb-2 rounded-3">
                                <div class="text-muted small fw-bold mb-2 text-center text-uppercase" style="letter-spacing: 0.05em;">
                                    Demo Credentials (Click to fill)
                                </div>
                                <div class="d-flex justify-content-center gap-2">
                                    <span class="badge bg-navy p-2 quick-fill-badge" onclick="fillCredentials('admin', 'admin123')">
                                        <i class="bi bi-shield-lock-fill me-1"></i> Admin: admin
                                    </span>
                                    <span class="badge bg-secondary p-2 quick-fill-badge" onclick="fillCredentials('operator1', 'operator123')">
                                        <i class="bi bi-person-badge-fill me-1"></i> Operator: operator1
                                    </span>
                                </div>
                            </div>
                        </form>

                    </div>
                    
                    <div class="card-footer bg-light border-0 text-center py-3 text-muted small">
                        Automated Demurrage &amp; Freight Tracking System &bull; MVC Architecture
                    </div>
                </div>

            </div>
        </div>
    </div>

    <!-- Bootstrap 5 JS Bundle -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Password toggle show/hide
        document.getElementById('togglePasswordBtn').addEventListener('click', function () {
            const pwdInput = document.getElementById('password');
            const icon = document.getElementById('togglePasswordIcon');
            if (pwdInput.type === 'password') {
                pwdInput.type = 'text';
                icon.classList.remove('bi-eye');
                icon.classList.add('bi-eye-slash');
            } else {
                pwdInput.type = 'password';
                icon.classList.remove('bi-eye-slash');
                icon.classList.add('bi-eye');
            }
        });

        // Demo credential filler
        function fillCredentials(u, p) {
            document.getElementById('username').value = u;
            document.getElementById('password').value = p;
        }
    </script>
</body>
</html>
