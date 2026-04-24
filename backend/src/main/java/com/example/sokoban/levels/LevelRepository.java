package com.example.sokoban.levels;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class LevelRepository {
  private final Map<String, LevelDto> levels = new LinkedHashMap<>();

  public LevelRepository() {
    put(new LevelDto(
        "l1",
        "新手 1",
        9,
        7,
        List.of(
            "#########",
            "#   .   #",
            "#   $   #",
            "#   @   #",
            "#       #",
            "#       #",
            "#########"
        )
    ));

    put(new LevelDto(
        "l2",
        "新手 2",
        11,
        8,
        List.of(
            "###########",
            "#    .    #",
            "#   $$    #",
            "#    @    #",
            "#         #",
            "#   .     #",
            "#         #",
            "###########"
        )
    ));

    put(new LevelDto(
        "l3",
        "走廊",
        13,
        7,
        List.of(
            "#############",
            "#@    $   . #",
            "# ##### #####",
            "#           #",
            "##### ##### #",
            "# .   $    ##",
            "#############"
        )
    ));
  }

  private void put(LevelDto level) {
    levels.put(level.getId(), level);
  }

  public List<LevelDto> findAll() {
    return new ArrayList<>(levels.values());
  }

  public Optional<LevelDto> findById(String id) {
    return Optional.ofNullable(levels.get(id));
  }
}

