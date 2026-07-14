package com.demo.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户表数据访问
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 按创建时间倒序查询用户列表
     *
     * @param minId 最小用户 ID（不含），传 0 表示不限制
     * @param limit 返回条数
     */
    @Select("SELECT id, username, password, nickname, create_time " +
            "FROM `user` " +
            "WHERE id > #{minId} " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit}")
    List<User> selectLatest(@Param("minId") Long minId, @Param("limit") int limit);
}
