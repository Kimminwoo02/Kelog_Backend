package com.kelog.domain.series.entity;

import com.kelog.domain.common.BaseEntity;
import com.kelog.domain.post.entity.Post;
import com.kelog.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "series")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Series extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    private String thumbnail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "series", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Post> posts = new ArrayList<>();

    // Business methods
    public void updateInfo(String title, String description, String thumbnail) {
        if (title != null) this.title = title;
        if (description != null) this.description = description;
        if (thumbnail != null) this.thumbnail = thumbnail;
    }

    public int getPostCount() {
        return posts != null ? posts.size() : 0;
    }

    public boolean isOwnedBy(User user) {
        return this.user != null && this.user.getId().equals(user.getId());
    }
}
