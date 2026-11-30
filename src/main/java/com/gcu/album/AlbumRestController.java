package com.gcu.album;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// no role checks here, SecurityConfig decides who can call which method
@RestController
@RequestMapping("/api/albums")
public class AlbumRestController
{
    private final AlbumService albumService;

    public AlbumRestController(AlbumService albumService)
    {
        this.albumService = albumService;
    }

    @GetMapping
    public List<AlbumDto> list()
    {
        return albumService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlbumDto> get(@PathVariable Long id)
    {
        return albumService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AlbumDto> create(@Valid @RequestBody AlbumDto dto)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlbumDto> update(@PathVariable Long id, @Valid @RequestBody AlbumDto dto)
    {
        return albumService.update(id, dto).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id)
    {
        return albumService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
