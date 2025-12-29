package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Passer 控制器
 * 这个接口希望能够绕过 context-path
 * 可以通过 /passer 直接访问（绕过 /test）
 * 同时也可以通过 /test/passer 访问（保留原有访问方式）
 */
@RestController
@RequestMapping("/passer")
public class PasserController {

    @GetMapping
    public Map<String, Object> passer() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", "这是 passer 接口，可以通过 /passer 或 /test/passer 访问");
        result.put("accessPath1", "http://localhost:8080/passer (绕过 context-path)");
        result.put("accessPath2", "http://localhost:8080/test/passer (正常访问)");
        return result;
    }
}
