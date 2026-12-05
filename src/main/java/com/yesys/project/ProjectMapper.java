package com.yesys.project;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjectMapper {

	int selectProjectCount(ProjectDTO parameter);

	List<ProjectDTO> selectProjectList(ProjectDTO parameter);

	ProjectDTO selectProjectDetail(ProjectDTO parameter);

	int insertProject(ProjectDTO parameter);

	int updateProject(ProjectDTO parameter);

	int deleteProject(ProjectDTO parameter);
}
