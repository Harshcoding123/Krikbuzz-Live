package com.krikbuzz.dto;

import java.util.Map;
public class Dtos {
    public record AuthRequest(String email, String password, String name) {}
    public record LoginRequest(String email, String password) {}
    public record AuthResponse(String token, UserDto user) {}
    public record UserDto(Long id, String name, String email, String role) {}
    public record PredictionRequest(int innings, int over, String bucket) {}
    public record ChatRequest(String text) {}
    public record AskRequest(String question) {}
    public record ErrorResponse(String error, String message) {}
    public record MatchDto(String id, String team1, String team2, String status, int currentInnings,
                           int totalRuns, int wickets, int legalBalls, double currentRunRate) {}
}
