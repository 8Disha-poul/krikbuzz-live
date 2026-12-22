package com.disha.krikbuzz.entity;

import jakarta.persistence.*;

@Entity
public class AuthToken {
    @Id
    private String token;
    @ManyToOne
    private User user;

    public AuthToken() {}

    public AuthToken(String token, User user) {
        this.token = token;
        this.user = user;
    }

    public User getUser() { return user; }
}
