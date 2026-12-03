package com.qiaopi.controller;

import com.qiaopi.service.QiaopiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/qiaopi")
public class QiaoPiData {
    @Autowired
    private QiaopiService qiaopiService;

    @GetMapping("/search")
    public List<String> search(@RequestParam String keyword) {
        return qiaopiService.search(keyword);
    }
}
