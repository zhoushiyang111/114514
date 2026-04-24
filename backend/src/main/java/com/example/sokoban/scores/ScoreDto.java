package com.example.sokoban.scores;

import java.time.Instant;

public class ScoreDto {
  private String player;
  private String levelId;
  private int moves;
  private int pushes;
  private long durationMs;
  private Instant at;

  public ScoreDto() {}

  public ScoreDto(String player, String levelId, int moves, int pushes, long durationMs, Instant at) {
    this.player = player;
    this.levelId = levelId;
    this.moves = moves;
    this.pushes = pushes;
    this.durationMs = durationMs;
    this.at = at;
  }

  public String getPlayer() {
    return player;
  }

  public String getLevelId() {
    return levelId;
  }

  public int getMoves() {
    return moves;
  }

  public int getPushes() {
    return pushes;
  }

  public long getDurationMs() {
    return durationMs;
  }

  public Instant getAt() {
    return at;
  }
}

