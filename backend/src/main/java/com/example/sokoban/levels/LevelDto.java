package com.example.sokoban.levels;

import java.util.List;

public class LevelDto {
  private String id;
  private String name;
  private int width;
  private int height;
  private List<String> grid;

  public LevelDto() {}

  public LevelDto(String id, String name, int width, int height, List<String> grid) {
    this.id = id;
    this.name = name;
    this.width = width;
    this.height = height;
    this.grid = grid;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public int getWidth() {
    return width;
  }

  public int getHeight() {
    return height;
  }

  public List<String> getGrid() {
    return grid;
  }
}

