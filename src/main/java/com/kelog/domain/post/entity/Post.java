package com.kelog.domain.post.entity;

import com.kelog.domain.common.BaseEntity;
import com.kelog.domain.comment.entity.Comment;
import com.kelog.domain.series.entity.Series;
import com.kelog.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(length = 1000)
    private String description;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    private String thumbnail;

    @Column(nullable = false)
    @Builder.Default
    private Integer viewCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isPublic = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PostTag> postTags = new ArrayList<>();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Comment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PostLike> likes = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "series_id")
    private Series series;

    // Business methods
    public void addTag(Tag tag) {
        boolean exists = postTags.stream()
                .anyMatch(pt -> pt.getTag().getId().equals(tag.getId()));
        if (!exists) {
            PostTag postTag = PostTag.of(this, tag);
            postTags.add(postTag);
        }
    }

    public void removeTag(Tag tag) {
        postTags.removeIf(pt -> pt.getTag().getId().equals(tag.getId()));
    }

    public void clearTags() {
        postTags.clear();
    }

    public Set<Tag> getTags() {
        return postTags.stream()
                .map(PostTag::getTag)
                .collect(Collectors.toSet());
    }

    public List<String> getTagNames() {
        return postTags.stream()
                .map(pt -> pt.getTag().getName())
                .collect(Collectors.toList());
    }

    public void incrementViewCount() {
        this.viewCount++;
    }

    public void publish() {
        this.isPublic = true;
    }

    public void unpublish() {
        this.isPublic = false;
    }

    public void updateContent(String title, String content, String description) {
        if (title != null) this.title = title;
        if (content != null) this.content = content;
        if (description != null) this.description = description;
    }

    public void updateThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public int getLikeCount() {
        return likes != null ? likes.size() : 0;
    }

    public int getCommentCount() {
        return comments != null ? comments.size() : 0;
    }

    public boolean isOwnedBy(User user) {
        return this.author != null && this.author.getId().equals(user.getId());
    }
}
