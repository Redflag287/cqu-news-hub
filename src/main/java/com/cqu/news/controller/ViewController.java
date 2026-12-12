package com.cqu.news.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** SPA 路由回退：刷新 /news/123 等前端路由时仍返回首页入口。 */
@Controller
public class ViewController {
    @GetMapping({"/", "/news", "/news/{id}", "/search", "/stats",
            "/favorites", "/history", "/admin"})
    public String index() {
        return "forward:/index.html";
    }
}
