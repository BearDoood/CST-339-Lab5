package com.gcu.report;

import com.gcu.album.AlbumService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportRestController
{
    private final AlbumService albumService;

    public ReportRestController(AlbumService albumService)
    {
        this.albumService = albumService;
    }

    @GetMapping("/album-count")
    public Map<String, Long> albumCount()
    {
        return Map.of("albumCount", albumService.count());
    }
}
