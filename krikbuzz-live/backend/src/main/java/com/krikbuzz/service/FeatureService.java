package com.krikbuzz.service;

import com.krikbuzz.dto.Dtos.*;
import com.krikbuzz.entity.*;
import com.krikbuzz.exception.ApiException;
import com.krikbuzz.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import com.krikbuzz.websocket.BallWebSocketHandler;

@Service
public class FeatureService {
    private final PredictionRepository predictions;private final ChatRepository chats;
    private final BallRepository balls;private final MatchRepository matches;
    private final GeminiService ai;
    private final UserRepository users;
    private final BallWebSocketHandler socket;
    private final Map<Long,List<Long>> chatTimes=new ConcurrentHashMap<>();
    public FeatureService(PredictionRepository predictions,ChatRepository chats,BallRepository balls,
                          MatchRepository matches,GeminiService ai,UserRepository users,BallWebSocketHandler socket){
        this.predictions=predictions;this.chats=chats;this.balls=balls;this.matches=matches;this.ai=ai;this.users=users;this.socket=socket;
    }
    @Transactional
    public Map<String,Object> predict(User user,String matchId,PredictionRequest r){
        if(!matches.existsById(matchId)) throw new ApiException(404,"Match not found");
        if(!Set.of("0-5","6-10","11+").contains(r.bucket())) throw new ApiException(400,"Invalid bucket");
        Match m=matches.findById(matchId).orElseThrow();
        int nextOver=m.getLegalBalls()/6+1;
        if(r.over()<nextOver||r.over()!=nextOver||r.innings()!=m.getCurrentInnings())
            throw new ApiException(422,"Predictions are locked for this over");
        if(predictions.findByUserIdAndMatchIdAndInningsAndOverNumber(user.getId(),matchId,r.innings(),r.over()).isPresent())
            throw new ApiException(409,"You already predicted this over");
        Prediction p=new Prediction();p.setUserId(user.getId());p.setMatchId(matchId);p.setInnings(r.innings());
        p.setOverNumber(r.over());p.setPredictedBucket(r.bucket());
        try{predictions.save(p);}catch(DataIntegrityViolationException e){throw new ApiException(409,"You already predicted this over");}
        return Map.of("status","saved","bucket",r.bucket(),"over",r.over());
    }
    public List<Map<String,Object>> leaderboard(String matchId){
        Map<Long,List<Prediction>> byUser=new HashMap<>();
        for(Prediction p:predictions.findByMatchId(matchId))byUser.computeIfAbsent(p.getUserId(),k->new ArrayList<>()).add(p);
        List<Map<String,Object>> rows=new ArrayList<>();
        for(var entry:byUser.entrySet()){
            int points=entry.getValue().stream().mapToInt(Prediction::getPoints).sum();
            int correct=(int)entry.getValue().stream().filter(p->p.getPoints()==10).count();
            String name=users.findById(entry.getKey()).map(User::getName).orElse("Fan");
            rows.add(new AbstractMap.SimpleEntry<Long,Map<String,Object>>(entry.getKey(),Map.of("userId",entry.getKey(),"username",name,
                "points",points,"correct",correct,"predictions",entry.getValue().size())).getValue());
        }
        rows.sort((a,b)->Integer.compare((int)b.get("points"),(int)a.get("points")));
        for(int i=0;i<rows.size();i++)rows.get(i).put("rank",i+1);
        return rows;
    }
    @Transactional
    public ChatMessage chat(User user,String matchId,String text){
        if(text==null||text.trim().isEmpty())throw new ApiException(400,"Message text is required");
        if(text.length()>500)throw new ApiException(400,"Message is too long");
        if(!matches.existsById(matchId))throw new ApiException(404,"Match not found");
        long now=System.currentTimeMillis();
        List<Long> times=chatTimes.computeIfAbsent(user.getId(),k->new CopyOnWriteArrayList<>());
        times.removeIf(t->t<now-10000);
        if(times.size()>=5)throw new ApiException(429,"Please wait before sending more messages");
        if(!ai.moderate(text))throw new ApiException(422,"This message was blocked by moderation");
        times.add(now);
        ChatMessage m=new ChatMessage();m.setUserId(user.getId());m.setMatchId(matchId);m.setUsername(user.getName());m.setText(text.trim());
        m=chats.save(m);
        socket.broadcastChat(m);
        return m;
    }
    public List<ChatMessage> chatHistory(String matchId){return chats.findTop50ByMatchIdOrderByTimestampDesc(matchId);}
    public Map<String,Object> ask(String matchId,String question){
        Match m=matches.findById(matchId).orElseThrow(()->new ApiException(404,"Match not found"));
        if(question==null||question.trim().isEmpty())throw new ApiException(400,"Question is required");
        List<Ball> history=balls.findByMatchIdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(matchId,0);
        return Map.of("answer",ai.ask(m,history,question.trim()));
    }
}
