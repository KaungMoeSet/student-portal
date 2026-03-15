package org.manulife.studentportal.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "exam_subjects",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"exam_cycle_id", "class_subject_id", "deleted"}
                )
        }
)
@Getter
@Setter
@SQLDelete(sql = "UPDATE exam_subjects SET deleted = true, version = version + 1 WHERE id = ? and version = ?")
@SQLRestriction("deleted = false")
public class ExamSubject extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_cycle_id")
    private ExamCycle examCycle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_subject_id")
    private ClassSubject classSubject;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer maxMarks;
}
