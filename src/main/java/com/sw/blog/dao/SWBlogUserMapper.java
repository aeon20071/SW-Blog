package com.sw.blog.dao;

import com.sw.blog.entity.Admin;
import com.sw.blog.entity.SWBlogUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SWBlogUserMapper {
    int deleteByPrimaryKey(Long userId);

    int insert(SWBlogUser record);

    int insertSelective(SWBlogUser record);

    SWBlogUser selectByPrimaryKey(Long userId);

    List<SWBlogUser> selectByPrimaryKeys(@Param("userIds") List<Long> userIds);

    SWBlogUser selectByLoginName(String loginName);

    SWBlogUser selectByLoginNameAndPasswd(@Param("loginName") String loginName, @Param("password") String password);

    int updateByPrimaryKeySelective(SWBlogUser record);

    int updateByPrimaryKey(SWBlogUser record);

    Admin getAdmin(@Param("aname") String aname);

    List<SWBlogUser> getAllUser();

    int changeUserState(@Param("userId") Long userId,@Param("state") int state);

    int delUser(Long userId);

    List<SWBlogUser> getUserBySearch(@Param("value") String value);
}