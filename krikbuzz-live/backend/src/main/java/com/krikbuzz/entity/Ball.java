package com.krikbuzz.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** One ball delivery persisted for history and replay. */
@Entity @Table(name="balls")
public class Ball {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String matchId;
    @Column(nullable=false, unique=true) private Long sequenceNumber;
    private int innings;
    private int overNumber;
    private int ballNumber;
    private String batter;
    private String bowler;
    private int runs;
    private int extras;
    private String extraType;
    private boolean wicket;
    private String wicketType;
    @Column(length=1000) private String commentary;
    private Instant timestamp=Instant.now();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getMatchId(){return matchId;} public void setMatchId(String v){matchId=v;}
    public Long getSequenceNumber(){return sequenceNumber;} public void setSequenceNumber(Long v){sequenceNumber=v;}
    public int getInnings(){return innings;} public void setInnings(int v){innings=v;}
    public int getOverNumber(){return overNumber;} public void setOverNumber(int v){overNumber=v;}
    public int getBallNumber(){return ballNumber;} public void setBallNumber(int v){ballNumber=v;}
    public String getBatter(){return batter;} public void setBatter(String v){batter=v;}
    public String getBowler(){return bowler;} public void setBowler(String v){bowler=v;}
    public int getRuns(){return runs;} public void setRuns(int v){runs=v;}
    public int getExtras(){return extras;} public void setExtras(int v){extras=v;}
    public String getExtraType(){return extraType;} public void setExtraType(String v){extraType=v;}
    public boolean isWicket(){return wicket;} public void setWicket(boolean v){wicket=v;}
    public String getWicketType(){return wicketType;} public void setWicketType(String v){wicketType=v;}
    public String getCommentary(){return commentary;} public void setCommentary(String v){commentary=v;}
    public Instant getTimestamp(){return timestamp;} public void setTimestamp(Instant v){timestamp=v;}
}
