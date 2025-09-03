package com.guibedan.crud.dynamodb.controller;

import com.guibedan.crud.dynamodb.controller.dto.GameScoreDto;
import com.guibedan.crud.dynamodb.controller.dto.ScoreDto;
import com.guibedan.crud.dynamodb.service.PlayerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @PostMapping("{username}/games")
    public ResponseEntity<Void> save(@RequestBody ScoreDto scoreDto, @PathVariable String username) {
        var gameId = playerService.save(scoreDto, username);
        return ResponseEntity.created(URI.create(String.format("/v1/players/%s/games/%s", username, gameId))).build();
    }

    @GetMapping("{username}/games")
    public ResponseEntity<List<GameScoreDto>> getAllScoresByUsername(@PathVariable String username) {
        var gameScoreDtoList = playerService.getAllScoresByUsername(username);
        return ResponseEntity.ok(gameScoreDtoList);
    }

    @GetMapping("{username}/games/{gameId}")
    public ResponseEntity<GameScoreDto> getScoreByUsernameAndGameId(@PathVariable String username,
                                                                    @PathVariable String gameId) {
        var gameScoreDto = playerService.getScoreByUsernameAndGameId(username, gameId);
        return ResponseEntity.ok(gameScoreDto);
    }

    @PutMapping("{username}/games/{gameId}")
    public ResponseEntity<Void> updateScoreByUsernameAndGameId(@PathVariable String username,
                                                               @PathVariable String gameId,
                                                               @RequestBody ScoreDto scoreDto) {
        playerService.updateScoreByUsernameAndGameId(username, gameId, scoreDto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("{username}/games/{gameId}")
    public ResponseEntity<Void> deleteScoreByUsernameAndGameId(@PathVariable String username,
                                                               @PathVariable String gameId) {
        playerService.deleteScoreByUsernameAndGameId(username, gameId);
        return ResponseEntity.noContent().build();
    }

}
