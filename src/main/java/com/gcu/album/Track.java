package com.gcu.album;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// maps to the Chinook Track table, only here so album queries can count tracks
// there is no controller or service for it
@Entity
@Table(name = "track")
public class Track
{
    @Id
    @Column(name = "track_id")
    private Integer trackId;

    @Column(name = "album_id")
    private Long albumId;

    public Integer getTrackId() { return trackId; }
    public Long getAlbumId() { return albumId; }
}
