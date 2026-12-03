package com.qiaopi.controller;

import com.qiaopi.result.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/testException")
public class TestExceptionController {

    @PostMapping(value = "/uploadtest", consumes = "multipart/form-data")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件为空，请检查参数");
        }
        return Result.success("jojo");
    }
}
