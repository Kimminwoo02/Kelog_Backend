package com.kelog.domain.post.repository;

import com.kelog.domain.post.entity.Post;
import com.kelog.domain.post.entity.PostTag;
import com.kelog.domain.post.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostTagRepository extends JpaRepository<PostTag, Long> {

    List<PostTag> findByPost(Post post);

    List<PostTag> findByTag(Tag tag);

    boolean existsByPostAndTag(Post post, Tag tag);

    @Modifying
    @Query("DELETE FROM PostTag pt WHERE pt.post = :post")
    void deleteByPost(@Param("post") Post post);

    @Modifying
    @Query("DELETE FROM PostTag pt WHERE pt.post = :post AND pt.tag = :tag")
    void deleteByPostAndTag(@Param("post") Post post, @Param("tag") Tag tag);
}
