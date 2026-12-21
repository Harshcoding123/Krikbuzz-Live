package com.krikbuzz.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="predictions", uniqueConstraints=@UniqueConstraint(name="uq_prediction",
 columnNames={"user_id","match_id","innings","over_number"}))
public class Prediction {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="user_id", nullable=false) private Long userId;
    @Column(name="match_id", nullable=false) private String matchId;
    private int innings;
    @Column(name="over_number") private int overNumber;
    private String predictedBucket;
    private int points;
    private Instant createdAt=Instant.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
    public String getMatchId(){return matchId;} public void setMatchId(String v){matchId=v;}
    public int getInnings(){return innings;} public void setInnings(int v){innings=v;}
    public int getOverNumber(){return overNumber;} public void setOverNumber(int v){overNumber=v;}
    public String getPredictedBucket(){return predictedBucket;} public void setPredictedBucket(String v){predictedBucket=v;}
    public int getPoints(){return points;} public void setPoints(int v){points=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
