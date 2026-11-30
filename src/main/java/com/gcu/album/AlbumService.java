package com.gcu.album;

import java.util.List;
import java.util.Optional;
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

    public List<AlbumDto> findAll()
    {
        return albumRepository.findAll().stream().map(this::toDto).toList();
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
