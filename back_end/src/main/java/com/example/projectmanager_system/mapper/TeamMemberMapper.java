package com.example.projectmanager_system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.example.projectmanager_system.entity.TeamMember;

import java.util.List;

@Mapper
public interface TeamMemberMapper {
    List<TeamMember> findByTeamId(Integer teamId);
    List<TeamMember> findByUserId(Integer userId);
    TeamMember findByTeamIdAndUserId(@Param("teamId") Integer teamId, @Param("userId") Integer userId);
    int insert(TeamMember teamMember);
    int updateRole(@Param("teamId") Integer teamId, @Param("userId") Integer userId, @Param("role") String role);
    int deleteByTeamIdAndUserId(@Param("teamId") Integer teamId, @Param("userId") Integer userId);
    int deleteByTeamId(Integer teamId);
}
