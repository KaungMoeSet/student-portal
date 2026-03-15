package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.teacher.ClassSubjectResponse;
import org.manulife.studentportal.entity.ClassSubject;
import org.springframework.stereotype.Component;

@Component
public class ClassSubjectMapper {

    public ClassSubjectResponse toResponse(ClassSubject cs) {
        return ClassSubjectResponse.builder()
                .id(cs.getId())
                .teacher(cs.getTeacher().getUser().getUsername())
                .classroom(cs.getClassroom().getName())
                .subject(cs.getSubject().getName())
                .createdAt(cs.getCreatedAt())
                .updatedAt(cs.getUpdatedAt())
                .build();
    }
}
