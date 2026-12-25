package com.disha.krikbuzz.entity;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"matchId", "seq"}))
public class Ball {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String matchId;
    public long seq;
    public int matchNo, innings, overNo, ballNo;
    public String striker, nonStriker, bowler, extra; // extra: wide, noball or null
    public int runs, totalRuns, totalWickets, legalBalls, target;
    public boolean wicket;
    @Column(length = 300)
    public String commentary;

    public String getType() { return "ball"; }

    public double getRunRate() {
        return legalBalls == 0 ? 0 : Math.round(totalRuns * 600.0 / legalBalls) / 100.0;
    }
    public boolean endsInnings() {
        return legalBalls == 30 || totalWickets == 10 || (innings == 2 && totalRuns >= target);
    }
    public int getNextMatchNo() { 
    	return endsInnings() && innings == 2 ? matchNo + 1 : matchNo; 
    }
    public int getNextInnings() { 
    	return endsInnings() ? (innings == 1 ? 2 : 1) : innings; 
    }
    public int getNextOver() { 
    	return endsInnings() ? 1 : overNo + 1; 
    }
}
