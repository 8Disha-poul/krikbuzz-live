package com.disha.krikbuzz.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "matches")
public class Match {
    @Id
    public String id;
    public String teamA;
    public String teamB;
}