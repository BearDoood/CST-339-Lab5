package com.gcu.album;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AlbumRepository extends JpaRepository<Album, Long>
{
    // case insensitive contains, runs as a LIKE in the database
    Page<Album> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // one query joins album to artist and counts tracks for the whole page, so each row is one album
    // the left join keeps albums with no tracks, they get a count of 0
    // a separate count query gives the total number of albums, not tracks
    // the patterns are lower case with % around them, so the filters are plain LIKEs in the database
    @Query(value = """
            select new com.gcu.album.AlbumSummary(a.albumId, a.title, ar.name, count(t.trackId))
            from Album a
            join Artist ar on ar.artistId = a.artistId
            left join Track t on t.albumId = a.albumId
            where lower(a.title) like :titlePattern
              and lower(ar.name) like :artistPattern
            group by a.albumId, a.title, ar.name
            """,
           countQuery = """
            select count(a)
            from Album a
            join Artist ar on ar.artistId = a.artistId
            where lower(a.title) like :titlePattern
              and lower(ar.name) like :artistPattern
            """)
    Page<AlbumSummary> findSummaries(@Param("titlePattern") String titlePattern,
                                     @Param("artistPattern") String artistPattern,
                                     Pageable pageable);
}
