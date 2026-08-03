@echo off
mvn clean package
if errorlevel 1 exit /b 1
java -jar target\bank-management-system-2.0.0.jar
