package com.digital.library.entity;

import com.digital.library.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name ="users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //@Column(unique=true)	Prevents duplicate email
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name= "password", nullable = false)
    private String password;

    //@Enumerated(EnumType.STRING)	Stores role as ADMIN or STUDENT
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name ="created_at", nullable= false)
    private LocalDateTime createdAt;

    //@PrePersist	Executes before inserting a new record
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
