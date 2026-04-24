package com.example.sokoban.scores;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class SubmitScoreRequest {
  @NotBlank
  @Size(max = 24)
  private String player;

  @NotBlank
  @Size(max = 32)
  private String levelId;

  @Min(0)
  @Max(9999)
  private int moves;

  @Min(0)
  @Max(9999)
  private int pushes;

  @NotNull
  @Min(0)
  private Long durationMs;

  public SubmitScoreRequest() {}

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

  public Long getDurationMs() {
    return durationMs;
  }
}

