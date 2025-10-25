package com.telegram.tgcoffee.entity;


import com.telegram.tgcoffee.entity.enums.UserState;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class User {
    @Id
    private Long chatId;
    @Column(unique = true, nullable = false, updatable = false)
    private String username;

    private String firstName;
    @Enumerated(EnumType.STRING)

    private UserState userState;
    @Column(nullable = true)
    private Boolean consentMarketing;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime atCreationDate;

    @Column(nullable = false)
    private Boolean isAdmin = false;

}
