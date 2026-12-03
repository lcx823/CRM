@echo off
chcp 65001 >nul
echo ============================================
echo   CRM 客户管理系统 · 开发环境一键启动
echo ============================================
if not exist "%~dp0crm-backend\target\crm-backend-1.0.0.jar" (
  echo [1/3] 未找到后端 jar，正在构建...
  pushd "%~dp0crm-backend"
  call mvn -DskipTests package
  popd
)
echo [2/3] 启动后端（H2 开发库，端口 8080）...
start "CRM Backend" cmd /k "cd /d %~dp0crm-backend && java -jar target\crm-backend-1.0.0.jar"
echo [3/3] 启动前端（Vite，端口 5173）...
start "CRM Frontend" cmd /k "cd /d %~dp0crm-frontend && npm run dev"
echo.
echo 启动完成后访问：http://localhost:5173
echo 演示账号：admin / manager / lij，密码均为 123456
pause
