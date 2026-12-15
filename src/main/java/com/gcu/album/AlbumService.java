package com.gcu.album;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlbumService
{
    private final AlbumRepository albumRepository;

    public AlbumService(AlbumRepository albumRepository)
    {
        this.albumRepository = albumRepository;
    }

    // the database does the limit, offset, order by and count
    public Page<AlbumDto> findAll(String title, Pageable pageable)
    {
        if (title == null || title.isBlank())
        {
            return albumRepository.findAll(pageable).map(this::toDto);
        }
        return albumRepository.findByTitleContainingIgnoreCase(title.trim(), pageable).map(this::toDto);
    }

    public Page<AlbumSummary> findSummaries(String title, String artistName, Pageable pageable)
    {
        return albumRepository.findSummaries(likePattern(title), likePattern(artistName), pageable);
    }

    // lower case with % around it, a missing filter becomes % and matches everything
    private String likePattern(String text)
    {
        if (text == null || text.isBlank())
        {
            return "%";
        }
        return "%" + text.trim().toLowerCase() + "%";
    }

    public Optional<AlbumDto> findById(Long id)
    {
        return albumRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public AlbumDto create(AlbumDto dto)
    {
        Album album = new Album();
        album.setTitle(dto.getTitle());
        album.setArtistId(dto.getArtistId());
        return toDto(albumRepository.save(album));
    }

    @Transactional
    public Optional<AlbumDto> update(Long id, AlbumDto dto)
    {
        return albumRepository.findById(id).map(album ->
        {
            album.setTitle(dto.getTitle());
            album.setArtistId(dto.getArtistId());
            return toDto(albumRepository.save(album));
        });
    }

    @Transactional
    public boolean delete(Long id)
    {
        if (!albumRepository.existsById(id))
        {
            return false;
        }
        albumRepository.deleteById(id);
        return true;
    }

    public long count()
    {
        return albumRepository.count();
    }

    private AlbumDto toDto(Album album)
    {
        AlbumDto dto = new AlbumDto();
        dto.setAlbumId(album.getAlbumId());
        dto.setTitle(album.getTitle());
        dto.setArtistId(album.getArtistId());
        return dto;
    }
}
