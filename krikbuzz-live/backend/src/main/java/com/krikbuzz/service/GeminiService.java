package com.krikbuzz.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.repository.BallRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
public class GeminiService {
    private final RestTemplate http=new RestTemplate();
    private final String key;
    private final String url;
    private final BallRepository balls;
    public GeminiService(@Value("${app.gemini.api-key}")String key,
                         @Value("${app.gemini.url}")String url,BallRepository balls){this.key=key==null?"":key.trim();this.url=url;this.balls=balls;}

    public String commentary(Ball b){
        if(b.isWicket()) return "The batter is dismissed! "+(b.getWicketType()==null?"A wicket falls.":b.getWicketType()+".");
        if("wide".equalsIgnoreCase(b.getExtraType())) return "Wide ball. "+b.getExtras()+" extra run"+(b.getExtras()==1?"":"s")+" conceded.";
        if("no-ball".equalsIgnoreCase(b.getExtraType())) return "No ball! "+b.getExtras()+" extra run"+(b.getExtras()==1?"":"s")+" added.";
        if(b.getRuns()==6) return "A huge six over the boundary!";
        if(b.getRuns()==4) return "Beautifully timed! The ball races to the boundary.";
        if(b.getRuns()==0) return "A solid defensive shot. No run.";
        return b.getRuns()+" run"+(b.getRuns()==1?"":"s")+" taken by the batter.";
    }
    @Async
    public void enhanceCommentary(Ball b){
        if(key.isEmpty()) return;
        String prompt="Write one concise cricket commentary line using only this delivery: runs="+b.getRuns()
            +", extras="+b.getExtras()+", extraType="+b.getExtraType()+", wicket="+b.isWicket()
            +", wicketType="+b.getWicketType()+", batter="+b.getBatter()+", bowler="+b.getBowler()+".";
        try{
            Map<String,Object> body=Map.of("contents",List.of(Map.of("parts",List.of(Map.of("text",prompt)))));
            HttpHeaders h=new HttpHeaders();h.setContentType(MediaType.APPLICATION_JSON);
            String endpoint=url+"?key="+key;
            ResponseEntity<JsonNode> response=http.postForEntity(endpoint,new HttpEntity<>(body,h),JsonNode.class);
            String text=response.getBody().path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
            if(!text.isBlank()){b.setCommentary(text.trim().replace("\n"," ").strip());balls.save(b);}
        }catch(Exception ignored){}
    }
    public String ask(Match m,List<Ball> balls,String question){
        int sixes=(int)balls.stream().filter(b->b.getRuns()==6&&!b.isWicket()).count();
        int overs=m.getLegalBalls()/6;
        int ballsInOver=m.getLegalBalls()%6;
        String facts="Match "+m.getTeam1()+" vs "+m.getTeam2()+". Status="+m.getStatus()
            +"; totalRuns="+m.getTotalRuns()+"; wickets="+m.getWickets()+"; legalBalls="+m.getLegalBalls()
            +"; overs="+overs+"."+ballsInOver+"; runRate="+m.getCurrentRunRate()+"; sixes="+sixes
            +"."+ " Last ball="+(balls.isEmpty()?"none":balls.get(balls.size()-1).getRuns()+" runs");
        if(key.isEmpty()) return fallbackAnswer(facts,question.toLowerCase(Locale.ROOT));
        try{
            String prompt="Answer using only these database facts: "+facts
                +" Question: "+question+" If facts do not contain the answer, say exactly: I don't have enough match data to answer that question.";
            Map<String,Object> body=Map.of("contents",List.of(Map.of("parts",List.of(Map.of("text",prompt)))));
            HttpHeaders h=new HttpHeaders();h.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<JsonNode> response=http.postForEntity(url+"?key="+key,new HttpEntity<>(body,h),JsonNode.class);
            String text=response.getBody().path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
            return text.isBlank()?fallbackAnswer(facts,question.toLowerCase(Locale.ROOT)):text.trim();
        }catch(Exception e){return fallbackAnswer(facts,question.toLowerCase(Locale.ROOT));}
    }
    public boolean moderate(String text){
        if(key.isEmpty()) return !text.matches("(?i).*\\b(hate|idiot|stupid|kill|abuse|spam)\\b.*");
        try{
            String prompt="Reply SAFE or BLOCK. Is this abusive or hateful cricket chat? Text: "+text;
            Map<String,Object> body=Map.of("contents",List.of(Map.of("parts",List.of(Map.of("text",prompt)))));
            HttpHeaders h=new HttpHeaders();h.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<JsonNode> r=http.postForEntity(url+"?key="+key,new HttpEntity<>(body,h),JsonNode.class);
            String t=r.getBody().path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("SAFE");
            return !t.toUpperCase(Locale.ROOT).contains("BLOCK");
        }catch(Exception e){return !text.matches("(?i).*\\b(hate|idiot|stupid|kill|abuse|spam)\\b.*");}
    }
    private String fallbackAnswer(String facts,String q){
        if(q.contains("top scorer")||q.contains("batter")) return "I don't have enough match data to answer that question.";
        if(q.contains("wicket")) return facts.contains("wickets=")?facts.split("wickets=")[1].split(";")[0]+" wickets have fallen.":"I don't have enough match data to answer that question.";
        if(q.contains("run rate")) return "The current run rate is "+(facts.contains("runRate=")?facts.split("runRate=")[1].split(";")[0]: "?")+".";
        if(q.contains("last over")||q.contains("last ball")) return facts.contains("Last ball=")?facts.split("Last ball=")[1]: "I don't have enough match data to answer that question.";
        if(q.contains("batting")||q.contains("currently batting")) return "I don't have enough match data to answer that question.";
        if(q.contains("six")) return "There have been "+facts.split("sixes=")[1].split("\\.")[0]+" sixes.";
        if(q.contains("score")||q.contains("run")) return "The current score is "+facts.split("totalRuns=")[1].split(";")[0]+" runs.";
        return "I don't have enough match data to answer that question.";
    }
}
