package ru.kirich.musicservice.models.entities;

import jakarta.persistence.*;
import ru.kirich.musicservice.models.enums.UserRoles;

@Entity
@Table(name = "roles")
public class Role extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(length = 30, unique = true, nullable = false)
    private UserRoles name;

    public Role(UserRoles name) {
        this.name = name;
    }

    public Role() {

    }

    public UserRoles getName() {
        return name;
    }

    public void setName(UserRoles name) {
        this.name = name;
    }
}
