package org.manulife.studentportal.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "subject_exams",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"exam_cycle_id", "class_subject_id"}
                )
        },
        indexes = {
                @Index(name = "idx_subject_exam_subject", columnList = "subject_id")
        }
)
@Getter
@Setter
@SQLDelete(sql = "UPDATE subject_exams SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class SubjectExam extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exam_cycle_id")
    private ExamCycle examCycle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_subject_id")
    private ClassSubject classSubject;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @Column(nullable = false)
    private LocalDateTime endDateTime;

    @Column(nullable = false)
    private Double maxMarks = 100.0;
}
