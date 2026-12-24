package com.disha.krikbuzz.entity;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        columnNames = {"userId", "matchId", "matchNo", "innings", "overNo"}))
public class Prediction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long userId;
    public String userName, matchId, bucket;
    public int matchNo, innings, overNo, points;
}