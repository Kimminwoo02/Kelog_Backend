package com.kelog.domain.series.repository;

import com.kelog.domain.series.entity.Series;
import com.kelog.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeriesRepository extends JpaRepository<Series, Long> {

    List<Series> findByUser(User user);

    List<Series> findByUserOrderByCreatedAtDesc(User user);
}
