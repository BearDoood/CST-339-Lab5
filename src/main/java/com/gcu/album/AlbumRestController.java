package com.gcu.album;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    // spring turns ?page=0&size=20&sort=title into the Pageable, no parsing here
    @Operation(summary = "List albums one page at a time",
               description = "page starts at 0, size defaults to 20, sort is an album field like title or albumId, add ,desc to reverse it. "
                         + "title is optional and keeps albums whose title contains the text, ignoring case")
    @GetMapping
    public Page<AlbumDto> list(@RequestParam(required = false) String title,
                               @ParameterObject @PageableDefault(size = 20) Pageable pageable)
    {
        return albumService.findAll(title, pageable);
    }

    // the fixed path wins over /{id}, so summaries is never read as an album id
    @Operation(summary = "List album summaries one page at a time",
               description = "Each row has the album id, title, artist name and track count. Same page, size and sort parameters as the album list. "
                         + "Sort by title or albumId. artistName and title are optional and keep rows that contain the text, ignoring case.")
    @GetMapping("/summaries")
    public Page<AlbumSummary> summaries(@RequestParam(required = false) String artistName,
                                        @RequestParam(required = false) String title,
                                        @ParameterObject @PageableDefault(size = 20, sort = {"title", "albumId"}) Pageable pageable)
    {
        return albumService.findSummaries(title, artistName, pageable);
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
