@echo off
title Railway Freight Management System - Tomcat 10
echo ================================================================================
echo  Starting Railway Freight Wagon Tracking & Demurrage Billing System
echo ================================================================================

set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.2"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo Compiling and starting Embedded Apache Tomcat 10 on port 8080...
echo.

call mvnw.cmd compile exec:java -Dexec.mainClass="com.railway.ServerRunner"

pause
