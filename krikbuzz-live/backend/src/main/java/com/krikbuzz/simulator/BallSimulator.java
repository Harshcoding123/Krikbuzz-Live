package com.krikbuzz.simulator;

import com.krikbuzz.entity.*;
import com.krikbuzz.repository.*;
import com.krikbuzz.service.GeminiService;
import com.krikbuzz.service.MatchService;
import com.krikbuzz.websocket.BallWebSocketHandler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BallSimulator {
    private final MatchService matches;
    private final MatchRepository matchRepo;
    private final BallRepository balls;
    private final PredictionRepository predictions;
    private final BallWebSocketHandler socket;
    private final GeminiService ai;
    private final String[] batters={"Rohit Sharma","Shubman Gill","Virat Kohli","Suryakumar Yadav","Rishabh Pant"};
    private final String[] bowlers={"Mitchell Starc","Pat Cummins","Josh Hazlewood","Adam Zampa","Glenn Maxwell"};
    private int batterIndex=0,bowlerIndex=0;
    private boolean wicketFall=false;

    public BallSimulator(MatchService matches,MatchRepository matchRepo,BallRepository balls,
                         PredictionRepository predictions,BallWebSocketHandler socket,GeminiService ai){
        this.matches=matches;this.matchRepo=matchRepo;this.balls=balls;this.predictions=predictions;this.socket=socket;this.ai=ai;
    }
    @Scheduled(fixedDelay=2500,initialDelay=3000)
    @Transactional
    public synchronized void generateDelivery(){
        Match match=matches.getEntity("demo");
        long seq=balls.findTopByMatchIdOrderBySequenceNumberDesc("demo").map(b->b.getSequenceNumber()).orElse(0L)+1;
        int legalBefore=match.getLegalBalls();
        int over=legalBefore/6+1;
        int ball=(legalBefore%6)+1;
        int roll=ThreadLocalRandom.current().nextInt(100);
        int runs,extras=0; String extraType=null,wicketType=null; boolean wicket=false;
        if(roll<8){extras=1;extraType="wide";runs=0;}
        else if(roll<12){extras=1;extraType="no-ball";runs=0;}
        else if(roll<15){extras=1;extraType="bye";runs=0;}
        else if(roll<18){extras=1;extraType="leg-bye";runs=0;}
        else if(roll<24){runs=0;}
        else if(roll<48){runs=1;}
        else if(roll<62){runs=2;}
        else if(roll<69){runs=3;}
        else if(roll<89){runs=4;}
        else if(roll<96){runs=6;}
        else {runs=0;wicket=true;wicketType=ThreadLocalRandom.current().nextBoolean()?"caught":"bowled";}

        int addedScore=runs+extras;
        match.setTotalRuns(match.getTotalRuns()+addedScore);
        if(wicket){match.setWickets(match.getWickets()+1);batterIndex=(batterIndex+1)%batters.length;}
        if(extraType==null||(!extraType.equals("wide")&&!extraType.equals("no-ball"))){
            match.setLegalBalls(match.getLegalBalls()+1);
        }
        double overs=match.getLegalBalls()/6.0+(match.getLegalBalls()%6)/6.0;
        match.setCurrentRunRate(match.getLegalBalls()==0?0:match.getTotalRuns()*6.0/match.getLegalBalls());
        matchRepo.save(match);

        Ball b=new Ball();b.setMatchId("demo");b.setSequenceNumber(seq);b.setInnings(match.getCurrentInnings());
        b.setOverNumber(over);b.setBallNumber(ball);b.setBatter(batters[batterIndex]);b.setBowler(bowlers[bowlerIndex]);
        b.setRuns(runs);b.setExtras(extraType==null?0:extras);b.setExtraType(extraType);
        b.setWicket(wicket);b.setWicketType(wicketType);b.setCommentary(ai.commentary(b));
        b=balls.saveAndFlush(b);
        ai.enhanceCommentary(b);
        socket.broadcast(b);

        if(match.getLegalBalls()>0 && match.getLegalBalls()%6==0){
            scoreOver(over);
            bowlerIndex=(bowlerIndex+1)%bowlers.length;
        }
    }
    private void scoreOver(int overNumber){
        List<Ball> overBalls=balls.findByMatchIdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc("demo",0)
            .stream().filter(b->b.getOverNumber()==overNumber).toList();
        int overRuns=overBalls.stream().mapToInt(b->b.getRuns()+b.getExtras()).sum();
        String actual=bucket(overRuns);
        for(Prediction p:predictions.findByMatchId("demo")){
            if(p.getOverNumber()==overNumber&&p.getPoints()==0){
                int points=0;
                if(p.getPredictedBucket().equals(actual))points=10;
                else if(Math.abs(bucketIndex(p.getPredictedBucket())-bucketIndex(actual))==1)points=3;
                p.setPoints(points);predictions.save(p);
            }
        }
    }
    private static String bucket(int runs){return runs<=5?"0-5":runs<=10?"6-10":"11+";}
    private static int bucketIndex(String b){return "0-5".equals(b)?0:"6-10".equals(b)?1:2;}
    /** Public hook used to run one delivery in tests or through the admin API. */
    public void simulateOne(){generateDelivery();}
}
