package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.manulife.studentportal.entity.Subject;
import org.manulife.studentportal.repository.projection.ClassroomAssignmentView;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SubjectMapper {

    public SubjectResponse toResponse(Subject subject) {
        return SubjectResponse.builder()
                .id(subject.getId())
                .name(subject.getName())
                .code(subject.getCode())
                .build();
    }

    public Set<SubjectResponse> toSubjectResponseSet(List<ClassroomAssignmentView> assignments) {
        if (assignments == null || assignments.isEmpty()) return Set.of();

        return assignments.stream()
                .map(a -> SubjectResponse.builder()
                        .id(a.getSubjectId())
                        .name(a.getSubjectName())
                        .code(a.getSubjectCode())
                        .build())
                .collect(Collectors.toSet());
    }
}
