package com.forum.discussionforum.repository;

import com.forum.discussionforum.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    Page<Comment> findByPostIdAndParentCommentIsNull(Long postId, Pageable pageable);

    Page<Comment> findByAnswerIdAndParentCommentIsNull(Long answerId, Pageable pageable);

    Page<Comment> findByParentCommentId(Long parentCommentId, Pageable pageable);
}
