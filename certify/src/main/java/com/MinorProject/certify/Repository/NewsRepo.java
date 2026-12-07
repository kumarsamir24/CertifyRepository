package com.MinorProject.certify.Repository;

import com.MinorProject.certify.Model.NewsItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsRepo extends JpaRepository<NewsItem, Integer> {

    // Newest first.
    List<NewsItem> findAllByOrderByPublishedOnDescIdDesc();
}
