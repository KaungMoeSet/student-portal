package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.student.ExamWithMarksDto;
import org.manulife.studentportal.dto.student.OverallGradeDto;
import org.manulife.studentportal.dto.student.StudentOverviewResponse;
import org.manulife.studentportal.dto.student.SubjectGradeDto;

import java.util.List;

public interface StudentResultService {

    List<ExamWithMarksDto> getExamsWithMarks();

    List<SubjectGradeDto> getSubjectGrades();

    OverallGradeDto getOverallGrade();

    StudentOverviewResponse getOverview();
}
