package com.krikbuzz.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.net.URI;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/** Tracks live connections and replays missed deliveries on reconnect. */
@Component
public class BallWebSocketHandler extends TextWebSocketHandler {
    private final BallRepository balls;
    private final ObjectMapper mapper;
    private final CopyOnWriteArrayList<WebSocketSession> sessions=new CopyOnWriteArrayList<>();
    public BallWebSocketHandler(BallRepository balls,ObjectMapper mapper){this.balls=balls;this.mapper=mapper;}
    @Override public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        URI uri=session.getUri();
        String query=uri==null?null:uri.getQuery();
        String matchId=queryParam(query,"matchId");
        long since=parseLong(queryParam(query,"since"),0);
        if(matchId!=null){
            for(Ball ball:balls.findByMatchIdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(matchId,since))
                send(session, ball);
        }
    }
    @Override public void afterConnectionClosed(WebSocketSession session,CloseStatus status){sessions.remove(session);}
    public synchronized void broadcast(Ball ball){
        for(WebSocketSession session:sessions){
            if(!session.isOpen()){sessions.remove(session);continue;}
            String match=getMatch(session);
            if("demo".equals(matchIdFrom(ball)) || match.equals(ball.getMatchId())){
                try{send(session,ball);}catch(Exception ignored){}
            }
        }
    }
    public synchronized void broadcastChat(com.krikbuzz.entity.ChatMessage message){
        for(WebSocketSession session:sessions){
            if(!session.isOpen()){sessions.remove(session);continue;}
            if(getMatch(session).equals(message.getMatchId())){
                try{
                    Map<String,Object> payload=Map.of("type","chat","matchId",message.getMatchId(),
                        "username",message.getUsername(),"text",message.getText(),"timestamp",message.getTimestamp().toString());
                    session.sendMessage(new TextMessage(mapper.writeValueAsString(payload)));
                }catch(Exception ignored){}
            }
        }
    }
    private void send(WebSocketSession session,Ball ball) throws Exception{
        if(!session.isOpen()) return;
        Map<String,Object> payload=new LinkedHashMap<>();
        payload.put("type","ball"); payload.put("seq",ball.getSequenceNumber());
        payload.put("matchId",ball.getMatchId()); payload.put("over",ball.getOverNumber());
        payload.put("ball",ball.getBallNumber()); payload.put("runs",ball.getRuns());
        payload.put("wicket",ball.isWicket()); payload.put("commentary",ball.getCommentary());
        session.sendMessage(new TextMessage(mapper.writeValueAsString(payload)));
    }
    private String getMatch(WebSocketSession s){
        URI uri=s.getUri(); return uri==null?"demo":queryParam(uri.getQuery(),"matchId");
    }
    private String matchIdFrom(Ball b){return b.getMatchId();}
    private static String queryParam(String query,String key){
        if(query==null)return "demo";
        for(String part:query.split("&")){String[] p=part.split("=",2);if(p.length==2&&p[0].equals(key))return p[1];}
        return "demo";
    }
    private static long parseLong(String v,long fallback){try{return Long.parseLong(v);}catch(Exception e){return fallback;}}
}
