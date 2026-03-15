package org.manulife.studentportal.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "classrooms",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"name", "deleted"}
                )
        }
)
@Getter
@Setter
@SQLDelete(sql = "UPDATE classrooms SET deleted = true, version = version + 1 WHERE id = ? and version = ?")
@SQLRestriction("deleted = false")
public class Classroom extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "classroom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Student> students = new ArrayList<>();
}
