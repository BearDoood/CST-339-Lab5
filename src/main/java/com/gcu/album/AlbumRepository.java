package com.gcu.album;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlbumRepository extends JpaRepository<Album, Long>
{
    // case insensitive contains, runs as a LIKE in the database
    Page<Album> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
