package com.guibedan.crud.dynamodb.service;

import com.guibedan.crud.dynamodb.controller.dto.GameScoreDto;
import com.guibedan.crud.dynamodb.controller.dto.ScoreDto;
import com.guibedan.crud.dynamodb.entity.PlayerHistory;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.List;
import java.util.UUID;

@Service
public class PlayerService {

    private final DynamoDbTemplate dynamoDbTemplate;

    public PlayerService(DynamoDbTemplate dynamoDbTemplate) {
        this.dynamoDbTemplate = dynamoDbTemplate;
    }

    public UUID save(ScoreDto scoreDto, String username) {

        var entity = PlayerHistory.fromScore(username, scoreDto);
        dynamoDbTemplate.save(entity);

        return entity.getGameId();
    }

    public List<GameScoreDto> getAllScoresByUsername(String username) {
        var key = Key.builder().partitionValue(username).build();
        var condition = QueryConditional.keyEqualTo(key);

        var query = QueryEnhancedRequest.builder()
                .queryConditional(condition)
                .build();

        var response = dynamoDbTemplate.query(query, PlayerHistory.class);

        return response.stream()
                .flatMap(p -> p.items()
                        .stream()
                        .map(GameScoreDto::fromPlayerHistory)
                ).toList();
    }

    public GameScoreDto getScoreByUsernameAndGameId(String username, String gameId) {
        var response = dynamoDbTemplate.load(Key.builder()
                .partitionValue(username)
                .sortValue(gameId)
                .build(), PlayerHistory.class);

        if (response == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return GameScoreDto.fromPlayerHistory(response);
    }

    public void updateScoreByUsernameAndGameId(String username, String gameId, ScoreDto scoreDto) {
        var entity = dynamoDbTemplate.load(Key.builder()
                .partitionValue(username)
                .sortValue(gameId)
                .build(), PlayerHistory.class);

        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        entity.setScore(scoreDto.score());
        dynamoDbTemplate.save(entity);
    }

    public void deleteScoreByUsernameAndGameId(String username, String gameId) {
        var entity = dynamoDbTemplate.load(Key.builder()
                .partitionValue(username)
                .sortValue(gameId)
                .build(), PlayerHistory.class);

        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        dynamoDbTemplate.delete(entity);
    }

}
