package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.classroom.ClassroomDetailResponse;
import org.manulife.studentportal.dto.classroom.ClassroomRequest;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClassroomService {

    Page<ClassroomResponse> getAllClassrooms(Pageable pageable);

    ClassroomDetailResponse getClassroomDetail(Long classroomId);

    ClassroomResponse createClassroom(ClassroomRequest request);

    ClassroomResponse updateClassroom(Long classroomId, ClassroomRequest request);

    void deleteClassroom(Long classroomId);
}
