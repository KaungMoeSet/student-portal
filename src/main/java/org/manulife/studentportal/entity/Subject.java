package org.manulife.studentportal.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(
        name = "subjects",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"code", "deleted"}
                )
        }
)
@Getter
@Setter
@SQLDelete(sql = "UPDATE subjects SET deleted = true, version = version + 1 WHERE id = ? and version = ?")
@SQLRestriction("deleted = false")
public class Subject extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String code;
}
