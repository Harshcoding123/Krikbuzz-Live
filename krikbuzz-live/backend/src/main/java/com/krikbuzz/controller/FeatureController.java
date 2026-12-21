package com.krikbuzz.controller;

import com.krikbuzz.dto.Dtos.*;
import com.krikbuzz.entity.User;
import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.service.FeatureService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/matches")
public class FeatureController {
    private final FeatureService features;
    public FeatureController(FeatureService features){this.features=features;}
    @PostMapping("/{id}/predictions")
    public Map<String,Object> predict(@PathVariable String id,@RequestBody PredictionRequest r,Authentication auth){
        return features.predict((User)auth.getDetails(),id,r);
    }
    @GetMapping("/{id}/leaderboard")
    public List<Map<String,Object>> leaderboard(@PathVariable String id){return features.leaderboard(id);}
    @PostMapping("/{id}/chat")
    public ChatMessage chat(@PathVariable String id,@RequestBody ChatRequest r,Authentication auth){
        return features.chat((User)auth.getDetails(),id,r.text());
    }
    @GetMapping("/{id}/chat")
    public List<ChatMessage> chatHistory(@PathVariable String id){return features.chatHistory(id);}
    @PostMapping("/{id}/ask")
    public Map<String,Object> ask(@PathVariable String id,@RequestBody AskRequest r){
        return features.ask(id,r.question());
    }
}
