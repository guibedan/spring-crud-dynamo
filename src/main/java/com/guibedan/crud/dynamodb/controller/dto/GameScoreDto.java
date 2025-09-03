package com.guibedan.crud.dynamodb.controller.dto;

import com.guibedan.crud.dynamodb.entity.PlayerHistory;

import java.time.Instant;
import java.util.UUID;

public record GameScoreDto(UUID gameId, double score, Instant createdAt) {

    public static GameScoreDto fromPlayerHistory(PlayerHistory playerHistory) {
        return new GameScoreDto(playerHistory.getGameId(), playerHistory.getScore(), playerHistory.getCreatedAt());
    }

}
