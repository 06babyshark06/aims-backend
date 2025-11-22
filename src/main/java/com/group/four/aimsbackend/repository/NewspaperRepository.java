package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.Newspaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewspaperRepository extends JpaRepository<Newspaper, Long> {
    List<Newspaper> findByPublisher(String publisher);
    List<Newspaper> findByEditorInChief(String editorInChief);
}
