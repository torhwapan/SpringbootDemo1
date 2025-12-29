package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 普通的用户控制器
 * 需要通过 /test/user 访问
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @GetMapping
    public Map<String, Object> getUser() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", "这是 user 接口，需要通过 /test/user 访问");
        result.put("accessPath", "http://localhost:8080/test/user");
        return result;
    }

    @GetMapping("/info")
    public Map<String, Object> getUserInfo() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", "这是 user/info 接口，需要通过 /test/user/info 访问");
        result.put("accessPath", "http://localhost:8080/test/user/info");
        return result;
    }
}
