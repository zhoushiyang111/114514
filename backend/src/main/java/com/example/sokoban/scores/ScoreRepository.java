package com.example.sokoban.scores;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class ScoreRepository {
  private final CopyOnWriteArrayList<ScoreDto> scores = new CopyOnWriteArrayList<>();

  public List<ScoreDto> top(int limit) {
    var list = new ArrayList<>(scores);
    list.sort(Comparator
        .comparing(ScoreDto::getDurationMs)
        .thenComparing(ScoreDto::getMoves)
        .thenComparing(ScoreDto::getPushes));
    if (list.size() > limit) return list.subList(0, limit);
    return list;
  }

  public ScoreDto add(SubmitScoreRequest req) {
    var dto = new ScoreDto(
        req.getPlayer(),
        req.getLevelId(),
        req.getMoves(),
        req.getPushes(),
        req.getDurationMs(),
        Instant.now()
    );
    scores.add(dto);
    return dto;
  }
}

