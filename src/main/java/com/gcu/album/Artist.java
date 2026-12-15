package com.gcu.album;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// maps to the Chinook Artist table, only here so album queries can join to it
// there is no controller or service for it
@Entity
@Table(name = "artist")
public class Artist
{
    @Id
    @Column(name = "artist_id")
    private Integer artistId;

    @Column(name = "name")
    private String name;

    public Integer getArtistId() { return artistId; }
    public String getName() { return name; }
}
