package com.gcu.album;

// read only message for the summaries query, it is not an Album and not an AlbumDto
// trackCount is a count over the track table, so it is not stored on the album
public record AlbumSummary(Long albumId, String title, String artistName, long trackCount)
{
}
