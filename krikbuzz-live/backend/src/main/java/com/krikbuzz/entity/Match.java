package com.krikbuzz.entity;

import jakarta.persistence.*;

/** Cricket match state and scoreboard. */
@Entity @Table(name="matches")
public class Match {
    @Id @Column(length=50) private String id;
    @Column(nullable=false) private String team1;
    @Column(nullable=false) private String team2;
    private String status="LIVE";
    private int currentInnings=1;
    private int totalRuns;
    private int wickets;
    private int legalBalls;
    private double currentRunRate;
    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getTeam1(){return team1;} public void setTeam1(String team1){this.team1=team1;}
    public String getTeam2(){return team2;} public void setTeam2(String team2){this.team2=team2;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public int getCurrentInnings(){return currentInnings;} public void setCurrentInnings(int v){currentInnings=v;}
    public int getTotalRuns(){return totalRuns;} public void setTotalRuns(int v){totalRuns=v;}
    public int getWickets(){return wickets;} public void setWickets(int v){wickets=v;}
    public int getLegalBalls(){return legalBalls;} public void setLegalBalls(int v){legalBalls=v;}
    public double getCurrentRunRate(){return currentRunRate;} public void setCurrentRunRate(double v){currentRunRate=v;}
}
