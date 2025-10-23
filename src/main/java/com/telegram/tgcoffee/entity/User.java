package com.telegram.tgcoffee.entity;


import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;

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
    @Column(unique = true)
    private String username;
    private String firstName;
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime atCreationDate;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserState userState;


}
