package com.qiaopi.service;
import com.qiaopi.Mapper.QiaopiMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QiaopiService {

    @Autowired
    private QiaopiMapper qiaopiMapper;

    public List<String> search(String keyword) {
        return qiaopiMapper.search(keyword);
    }
}