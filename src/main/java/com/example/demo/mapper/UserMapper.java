package com.example.demo.mapper;

import com.example.demo.model.User;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    List<User> selectByName(@Param("name") String name);
}
