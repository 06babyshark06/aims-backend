package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.CD;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CDRepository extends JpaRepository<CD, Long> {
    List<CD> findByArtistsContaining(String artist);
    List<CD> findByGenre(String genre);
    List<CD> findByRecordLabel(String recordLabel);
}
