package com.disha.krikbuzz.entity;

import jakarta.persistence.*;

@Entity
public class ChatMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String matchId, userName;
    @Column(length = 200)
    public String text;

    public String getType() { return "chat"; }
}
