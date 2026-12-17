<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Railway Freight Wagon Tracking & Demurrage Billing System</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center min-vh-100">
    <div class="container text-center">
        <div class="card shadow-lg mx-auto" style="max-width: 650px; border-radius: 1rem; border: none;">
            <div class="card-body p-5">
                <div class="mb-4">
                    <i class="bi bi-train-front-fill text-primary display-1"></i>
                </div>
                <h2 class="card-title fw-bold text-navy mb-2">Railway Freight Wagon Tracking</h2>
                <h5 class="text-secondary mb-4">&amp; Demurrage Billing System</h5>
                <p class="text-muted mb-4">
                    Automated tracking, dwell-time monitoring, and automatic demurrage billing engine.
                </p>
                <div class="d-grid gap-2 col-md-8 mx-auto">
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg px-4 shadow-sm">
                        <i class="bi bi-box-arrow-in-right me-2"></i>Access Portal Login
                    </a>
                </div>
            </div>
            <div class="card-footer bg-white border-0 pb-4 text-muted small">
                Enterprise Freight Logistics System &bull; Jakarta EE &amp; Apache Tomcat 10
            </div>
        </div>
    </div>
    <!-- Bootstrap 5 JS Bundle -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
