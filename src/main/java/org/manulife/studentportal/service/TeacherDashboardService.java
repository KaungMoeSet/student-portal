package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.dto.exam.ExamResponse;
import org.manulife.studentportal.dto.marks.MarkActionResponse;
import org.manulife.studentportal.dto.marks.MarkRequest;
import org.manulife.studentportal.dto.student.StudentResponse;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.manulife.studentportal.dto.teacher.TeacherOverviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Set;

public interface TeacherDashboardService {

    TeacherOverviewResponse getOverview();

    Set<ClassroomResponse> getAssignedClasses();

    Set<SubjectResponse> getAssignedSubjects();

    Page<StudentResponse> getStudentsInClassroom(Long classroomId, Pageable pageable);

    List<ExamResponse> getClassroomExams(Long classroomId);

    MarkActionResponse submitMarks(Long examId, List<MarkRequest> marks);

    MarkActionResponse updateMarks(Long examId, List<MarkRequest> marks);

    MarkActionResponse deleteMark(Long examId, Long studentId);
}
