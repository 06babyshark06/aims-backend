package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.DVD;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DVDRepository extends JpaRepository<DVD, Long> {
    List<DVD> findByDirector(String director);
    List<DVD> findByGenre(String genre);
    List<DVD> findByStudio(String studio);
}
