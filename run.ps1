# ================================================================================
# Railway Freight System - Quick Start PowerShell Script
# ================================================================================

Write-Host "================================================================================" -ForegroundColor Cyan
Write-Host " Starting Railway Freight Management System on Apache Tomcat 10..." -ForegroundColor Cyan
Write-Host "================================================================================" -ForegroundColor Cyan

$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

.\mvnw.cmd compile exec:java -Dexec.mainClass="com.railway.ServerRunner"
