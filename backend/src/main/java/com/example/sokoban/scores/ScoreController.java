package com.example.sokoban.scores;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {
  private final ScoreRepository repo;

  public ScoreController(ScoreRepository repo) {
    this.repo = repo;
  }

  @GetMapping
  public List<ScoreDto> top(@RequestParam(defaultValue = "20") int limit) {
    int safe = Math.max(1, Math.min(200, limit));
    return repo.top(safe);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ScoreDto submit(@Valid @RequestBody SubmitScoreRequest req) {
    return repo.add(req);
  }
}

