package com.kelog.domain.user.entity;

import com.kelog.domain.common.BaseEntity;
import com.kelog.domain.comment.entity.Comment;
import com.kelog.domain.follow.entity.Follow;
import com.kelog.domain.post.entity.Post;
import com.kelog.domain.post.entity.PostLike;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    @Column(length = 1000)
    private String bio;

    private String avatar;

    private String githubUrl;
    private String twitterUrl;
    private String websiteUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuthProvider provider;

    private String providerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Post> posts = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Comment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "follower", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Follow> following = new ArrayList<>();

    @OneToMany(mappedBy = "following", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Follow> followers = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PostLike> postLikes = new ArrayList<>();

    // Business methods
    public void updateProfile(String name, String bio, String avatar) {
        if (name != null) this.name = name;
        if (bio != null) this.bio = bio;
        if (avatar != null) this.avatar = avatar;
    }

    public void updateSocialLinks(String githubUrl, String twitterUrl, String websiteUrl) {
        this.githubUrl = githubUrl;
        this.twitterUrl = twitterUrl;
        this.websiteUrl = websiteUrl;
    }

    public enum AuthProvider {
        LOCAL, GOOGLE, GITHUB, KAKAO
    }

    public enum Role {
        USER, ADMIN
    }
}
