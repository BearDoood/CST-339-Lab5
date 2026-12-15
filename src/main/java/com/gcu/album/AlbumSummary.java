package com.gcu.album;

// read only message for the summaries query, it is not an Album and not an AlbumDto
public record AlbumSummary(Long albumId, String title, String artistName)
{
}
