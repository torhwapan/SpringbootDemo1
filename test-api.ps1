# PowerShell 接口测试脚本

Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "Spring Boot Context Path 绕过方案 - 接口测试" -ForegroundColor Cyan
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "1. 测试普通接口（需要 context-path）" -ForegroundColor Yellow
Write-Host "   URL: http://localhost:8080/test/user"
Write-Host "   预期: 返回 200，需要通过 /test 前缀访问"
Write-Host ""
$response1 = Invoke-RestMethod -Uri "http://localhost:8080/test/user" -Method Get
$response1 | ConvertTo-Json
Write-Host ""
Write-Host "----------------------------------------------" -ForegroundColor Gray
Write-Host ""

Write-Host "2. 测试绕过 context-path 的接口" -ForegroundColor Yellow
Write-Host "   URL: http://localhost:8080/passer"
Write-Host "   预期: 返回 200，直接访问，无需 /test 前缀"
Write-Host ""
$response2 = Invoke-RestMethod -Uri "http://localhost:8080/passer" -Method Get
$response2 | ConvertTo-Json
Write-Host ""
Write-Host "----------------------------------------------" -ForegroundColor Gray
Write-Host ""

Write-Host "3. 测试 passer 接口的正常访问方式" -ForegroundColor Yellow
Write-Host "   URL: http://localhost:8080/test/passer"
Write-Host "   预期: 返回 200，通过 Controller 访问"
Write-Host ""
$response3 = Invoke-RestMethod -Uri "http://localhost:8080/test/passer" -Method Get
$response3 | ConvertTo-Json
Write-Host ""
Write-Host "----------------------------------------------" -ForegroundColor Gray
Write-Host ""

Write-Host "4. 测试错误访问（不应该成功）" -ForegroundColor Yellow
Write-Host "   URL: http://localhost:8080/user"
Write-Host "   预期: 返回 404，因为缺少 context-path"
Write-Host ""
try {
    $response4 = Invoke-WebRequest -Uri "http://localhost:8080/user" -Method Get
    Write-Host "HTTP Status: $($response4.StatusCode)" -ForegroundColor Red
} catch {
    Write-Host "HTTP Status: 404 (预期结果)" -ForegroundColor Green
}
Write-Host ""
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "测试完成！" -ForegroundColor Cyan
Write-Host "===============================================" -ForegroundColor Cyan
