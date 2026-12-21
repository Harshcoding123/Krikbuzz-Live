package com.krikbuzz.service;

import com.krikbuzz.dto.Dtos.MatchDto;
import com.krikbuzz.entity.Match;
import com.krikbuzz.exception.ApiException;
import com.krikbuzz.repository.MatchRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MatchService {
    private final MatchRepository matches;
    public MatchService(MatchRepository matches){this.matches=matches;}
    @EventListener(ApplicationReadyEvent.class)
    public void createDemoMatch(){
        if(!matches.existsById("demo")){
            Match m=new Match();m.setId("demo");m.setTeam1("India");m.setTeam2("Australia");
            m.setStatus("LIVE");m.setCurrentInnings(1);m.setTotalRuns(0);m.setWickets(0);
            m.setLegalBalls(0);m.setCurrentRunRate(0);matches.save(m);
        }
    }
    public List<MatchDto> list(){return matches.findAll().stream().map(this::dto).toList();}
    public MatchDto get(String id){return dto(matches.findById(id).orElseThrow(()->new ApiException(404,"Match not found")));}
    @Transactional
    public Match getEntity(String id){return matches.findById(id).orElseThrow(()->new ApiException(404,"Match not found"));}
    private MatchDto dto(Match m){return new MatchDto(m.getId(),m.getTeam1(),m.getTeam2(),m.getStatus(),m.getCurrentInnings(),m.getTotalRuns(),m.getWickets(),m.getLegalBalls(),m.getCurrentRunRate());}
}
