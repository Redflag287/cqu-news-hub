package com.cqu.news.controller;

import com.cqu.news.dto.ApiResponse;
import com.cqu.news.dto.StatsDTO;
import com.cqu.news.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {
    private final StatsService statsService;

    @GetMapping("/overview")
    public ApiResponse<StatsDTO> overview() {
        return ApiResponse.ok(statsService.overview());
    }
}
