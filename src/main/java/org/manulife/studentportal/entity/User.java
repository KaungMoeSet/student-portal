package org.manulife.studentportal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.manulife.studentportal.enums.Role;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"username", "deleted"}
                )
        }
)
@Getter
@Setter
@SQLDelete(sql = "UPDATE users SET deleted = true, version = version + 1 WHERE id = ? and version = ?")
@SQLRestriction("deleted = false")
public class User extends BaseEntity {

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private LocalDateTime lastLogin;

    private boolean passwordResetRequired = false;

    private LocalDateTime tempPasswordExpiry;
}
