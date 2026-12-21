package com.krikbuzz.controller;

import com.krikbuzz.dto.Dtos.*;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.ChatRepository;
import com.krikbuzz.service.MatchService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api")
public class ApiController {
    private final MatchService matches;
    private final BallRepository balls;
    private final ChatRepository chats;
    public ApiController(MatchService matches,BallRepository balls,ChatRepository chats){this.matches=matches;this.balls=balls;this.chats=chats;}
    @GetMapping("/health") public Map<String,String> health(){return Map.of("status","ok");}
    @GetMapping("/matches") public Object matchList(){return matches.list();}
    @GetMapping("/matches/{id}")
    public Object matchDetail(@PathVariable String id){return matches.get(id);}
    @GetMapping("/matches/{id}/balls")
    public Map<String,Object> ballHistory(@PathVariable String id,@RequestParam(defaultValue="0")long since){
        return Map.of("balls",balls.findByMatchIdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(id,since));
    }
    @PostMapping("/matches/{id}/simulate")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String,Object> simulate(){return Map.of("status","Ball simulator is running automatically");}
}
