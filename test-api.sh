#!/bin/bash
# 接口测试脚本

echo "==============================================="
echo "Spring Boot Context Path 绕过方案 - 接口测试"
echo "==============================================="
echo ""

echo "1. 测试普通接口（需要 context-path）"
echo "   URL: http://localhost:8080/test/user"
echo "   预期: 返回 200，需要通过 /test 前缀访问"
echo ""
curl -s http://localhost:8080/test/user | jq .
echo ""
echo "----------------------------------------------"
echo ""

echo "2. 测试绕过 context-path 的接口"
echo "   URL: http://localhost:8080/passer"
echo "   预期: 返回 200，直接访问，无需 /test 前缀"
echo ""
curl -s http://localhost:8080/passer | jq .
echo ""
echo "----------------------------------------------"
echo ""

echo "3. 测试 passer 接口的正常访问方式"
echo "   URL: http://localhost:8080/test/passer"
echo "   预期: 返回 200，通过 Controller 访问"
echo ""
curl -s http://localhost:8080/test/passer | jq .
echo ""
echo "----------------------------------------------"
echo ""

echo "4. 测试错误访问（不应该成功）"
echo "   URL: http://localhost:8080/user"
echo "   预期: 返回 404，因为缺少 context-path"
echo ""
curl -s -o /dev/null -w "HTTP Status: %{http_code}\n" http://localhost:8080/user
echo ""
echo "==============================================="
echo "测试完成！"
echo "==============================================="
