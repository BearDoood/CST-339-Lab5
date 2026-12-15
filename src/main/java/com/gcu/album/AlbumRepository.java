package com.gcu.album;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AlbumRepository extends JpaRepository<Album, Long>
{
    // case insensitive contains, runs as a LIKE in the database
    Page<Album> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // one query joins album to artist for the whole page, and a separate count query gives the total
    @Query(value = """
            select new com.gcu.album.AlbumSummary(a.albumId, a.title, ar.name)
            from Album a
            join Artist ar on ar.artistId = a.artistId
            """,
           countQuery = """
            select count(a)
            from Album a
            join Artist ar on ar.artistId = a.artistId
            """)
    Page<AlbumSummary> findSummaries(Pageable pageable);
}
