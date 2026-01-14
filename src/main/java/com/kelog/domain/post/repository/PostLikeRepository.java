package com.kelog.domain.post.repository;

import com.kelog.domain.post.entity.Post;
import com.kelog.domain.post.entity.PostLike;
import com.kelog.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    Optional<PostLike> findByPostAndUser(Post post, User user);

    Boolean existsByPostAndUser(Post post, User user);

    void deleteByPostAndUser(Post post, User user);
}
