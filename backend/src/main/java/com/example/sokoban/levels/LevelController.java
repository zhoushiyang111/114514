package com.example.sokoban.levels;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/levels")
public class LevelController {
  private final LevelRepository repo;

  public LevelController(LevelRepository repo) {
    this.repo = repo;
  }

  @GetMapping
  public List<LevelDto> list() {
    return repo.findAll();
  }

  @GetMapping("/{id}")
  public ResponseEntity<LevelDto> one(@PathVariable String id) {
    return repo.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
  }
}

