package ru.AlexProgrammer.ResourceServer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ERole roleName;

    public enum ERole {
        ROLE_USER("Пользователь"),
        ROLE_ADMIN("Администратор"),
        ROLE_MODERATOR("Модератор");

        private final String displayName;

        ERole(String displayName) {
            this.displayName = displayName;
        }
    }

    @Override
    public String toString() {
        return roleName.displayName;
    }
}
