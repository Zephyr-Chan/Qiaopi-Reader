package com.qiaopi.Mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface QiaopiMapper {

    @Select("SELECT oss_url FROM qiaopi.qiaopi_image WHERE year = #{year}")
    List<String> search(String year);
}