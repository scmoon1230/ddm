package com.yesys.projectrun;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjectRunMapper {

	int selectProjectRunCount(ProjectRunDTO parameter);

	List<ProjectRunDTO> selectProjectRunList(ProjectRunDTO parameter);

	ProjectRunDTO selectProjectRunDetail(ProjectRunDTO parameter);

	int insertProjectRun(ProjectRunDTO parameter);

	int updateProjectRun(ProjectRunDTO parameter);

    int updateProjectRunsFromProject(@org.apache.ibatis.annotations.Param("projectId") String projectId,
        @org.apache.ibatis.annotations.Param("userId") String userId,
        @org.apache.ibatis.annotations.Param("runDate") String runDate,
        @org.apache.ibatis.annotations.Param("runCd") String runCd,
        @org.apache.ibatis.annotations.Param("updUserId") String updUserId);

	int deleteProjectRun(ProjectRunDTO parameter);
}
