package com.krikbuzz.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="chat_messages")
public class ChatMessage {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long userId;
    private String matchId;
    private String username;
    @Column(length=1000) private String text;
    private Instant timestamp=Instant.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
    public String getMatchId(){return matchId;} public void setMatchId(String v){matchId=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getText(){return text;} public void setText(String v){text=v;}
    public Instant getTimestamp(){return timestamp;} public void setTimestamp(Instant v){timestamp=v;}
}
