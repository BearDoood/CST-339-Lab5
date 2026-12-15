package com.gcu.album;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// maps to the Chinook Album table
@Entity
@Table(name = "album")
public class Album
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "album_id")
    private Long albumId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "artist_id", nullable = false)
    private Integer artistId;

    public Long getAlbumId() { return albumId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getArtistId() { return artistId; }
    public void setArtistId(Integer artistId) { this.artistId = artistId; }
}
