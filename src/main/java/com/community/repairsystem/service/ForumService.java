package com.community.repairsystem.service;

import com.community.repairsystem.dto.*;
import com.community.repairsystem.entity.*;
import com.community.repairsystem.enums.ForumReactionType;
import com.community.repairsystem.enums.ForumReviewStatus;
import com.community.repairsystem.enums.UserRole;
import com.community.repairsystem.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ForumService {

    @Autowired
    private ForumPostRepository forumPostRepository;

    @Autowired
    private ForumCommentRepository forumCommentRepository;

    @Autowired
    private ForumReactionRepository forumReactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ForumSettingService forumSettingService;

    public ForumPageDTO getPublicPosts(String keyword, int page, int size, Long userId) {
        return buildPageResponse(keyword, page, size, userId, false);
    }

    public ForumPageDTO getAllPosts(String keyword, int page, int size, Long userId) {
        return buildPageResponse(keyword, page, size, userId, true);
    }

    @Transactional(readOnly = true)
    public List<ForumPostDTO> getPostsByUser(Long userId) {
        User user = getUserOrThrow(userId);
        return forumPostRepository.findByAuthorOrderByUpdateTimeDesc(user)
                .stream()
                .map(post -> enrichPost(post, userId))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ForumDetailDTO getPostDetail(Long id, Long userId) {
        ForumPost post = getPostEntityOrThrow(id);
        if (Boolean.FALSE.equals(post.getVisible()) && !isAuthorOrAdmin(userId, post)) {
            throw new IllegalArgumentException("帖子不存在");
        }

        ForumDetailDTO detail = new ForumDetailDTO();
        detail.setPost(enrichPost(post, userId));
        detail.setComments(buildCommentTree(post));
        return detail;
    }

    public ForumPostDTO createPost(ForumPostRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("内容不能为空");
        }

        User author = getUserOrThrow(request.getAuthorId());
        if (author.getRole() == UserRole.ADMIN) {
            throw new IllegalArgumentException("管理员不支持在论坛发帖");
        }

        ForumPost post = new ForumPost(request.getTitle().trim(), request.getContent().trim(), author);
        boolean reviewEnabled = forumSettingService.isReviewEnabled();
        if (reviewEnabled) {
            post.setReviewStatus(ForumReviewStatus.PENDING);
            post.setVisible(false);
            post.setReviewRemark("等待管理员审核");
        } else {
            post.setReviewStatus(ForumReviewStatus.APPROVED);
            post.setVisible(true);
            post.setReviewRemark("审核已关闭，系统自动通过");
        }
        ForumPost saved = forumPostRepository.save(post);
        return enrichPost(saved, request.getAuthorId());
    }

    public ForumPostDTO updatePost(Long id, ForumPostRequest request) {
        ForumPost post = getPostEntityOrThrow(id);
        User operator = getUserOrThrow(request.getOperatorId());
        ensureCanEdit(operator, post);

        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            post.setTitle(request.getTitle().trim());
        }
        if (request.getContent() != null && !request.getContent().trim().isEmpty()) {
            post.setContent(request.getContent().trim());
        }

        if (isAdmin(operator)) {
            if (request.getVisible() != null) {
                post.setVisible(request.getVisible());
            }
            if (request.getPinned() != null) {
                post.setPinned(request.getPinned());
            }
            if (request.getReviewStatus() != null && !request.getReviewStatus().trim().isEmpty()) {
                applyReviewStatus(post, request.getReviewStatus(), request.getReviewRemark());
            } else if (request.getReviewRemark() != null) {
                post.setReviewRemark(request.getReviewRemark());
            }
        }

        return enrichPost(forumPostRepository.save(post), request.getOperatorId());
    }

    public ForumPostDTO reviewPost(Long id, ForumPostRequest request) {
        ForumPost post = getPostEntityOrThrow(id);
        User operator = getUserOrThrow(request.getOperatorId());
        if (!isAdmin(operator)) {
            throw new IllegalArgumentException("只有管理员可以审核帖子");
        }
        if (request.getReviewStatus() == null || request.getReviewStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("审核状态不能为空");
        }
        applyReviewStatus(post, request.getReviewStatus(), request.getReviewRemark());
        if (post.getReviewStatus() == ForumReviewStatus.APPROVED) {
            post.setVisible(true);
        } else if (post.getReviewStatus() == ForumReviewStatus.REJECTED) {
            post.setVisible(false);
        }
        return enrichPost(forumPostRepository.save(post), request.getOperatorId());
    }

    public ForumPostDTO togglePinned(Long id, Long operatorId, Boolean pinned) {
        ForumPost post = getPostEntityOrThrow(id);
        User operator = getUserOrThrow(operatorId);
        if (!isAdmin(operator)) {
            throw new IllegalArgumentException("只有管理员可以置顶或取消置顶帖子");
        }
        post.setPinned(Boolean.TRUE.equals(pinned));
        return enrichPost(forumPostRepository.save(post), operatorId);
    }

    public ForumPostDTO toggleVisible(Long id, Long operatorId, Boolean visible) {
        ForumPost post = getPostEntityOrThrow(id);
        User operator = getUserOrThrow(operatorId);
        if (!isAdmin(operator)) {
            throw new IllegalArgumentException("只有管理员可以修改帖子可见性");
        }
        post.setVisible(Boolean.TRUE.equals(visible));
        if (Boolean.TRUE.equals(visible) && post.getReviewStatus() == ForumReviewStatus.PENDING) {
            post.setReviewStatus(ForumReviewStatus.APPROVED);
        }
        return enrichPost(forumPostRepository.save(post), operatorId);
    }

    public void deletePost(Long id, Long operatorId) {
        ForumPost post = getPostEntityOrThrow(id);
        User operator = getUserOrThrow(operatorId);
        ensureCanEdit(operator, post);
        post.setVisible(false);
        forumPostRepository.save(post);
    }

    public ForumCommentDTO addComment(Long postId, ForumCommentRequest request) {
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        User author = getUserOrThrow(request.getAuthorId());
        if (request.getOperatorId() != null && !Objects.equals(request.getAuthorId(), request.getOperatorId())) {
            User operator = getUserOrThrow(request.getOperatorId());
            if (!isAdmin(operator)) {
                throw new IllegalArgumentException("无权发表评论");
            }
        }

        ForumPost post = getPostEntityOrThrow(postId);
        if (Boolean.FALSE.equals(post.getVisible()) && !isAdmin(author)) {
            throw new IllegalArgumentException("帖子不存在");
        }

        ForumComment parent = null;
        if (request.getParentCommentId() != null) {
            parent = forumCommentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new IllegalArgumentException("父评论不存在"));
            if (!parent.getPost().getId().equals(postId)) {
                throw new IllegalArgumentException("回复目标不属于当前帖子");
            }
        }

        ForumComment comment = new ForumComment(request.getContent().trim(), post, author, parent);
        return ForumCommentDTO.fromEntity(forumCommentRepository.save(comment));
    }

    public ForumPostDTO toggleReaction(Long postId, Long userId, ForumReactionType type) {
        ForumPost post = getPostEntityOrThrow(postId);
        User user = getUserOrThrow(userId);
        if (post.getVisible() == null || !post.getVisible()) {
            throw new IllegalArgumentException("帖子不存在");
        }

        Optional<ForumReaction> reactionOpt = forumReactionRepository.findByPostIdAndUserIdAndReactionType(postId, userId, type);
        if (reactionOpt.isPresent()) {
            forumReactionRepository.delete(reactionOpt.get());
        } else {
            forumReactionRepository.save(new ForumReaction(post, user, type));
        }
        return enrichPost(post, userId);
    }

    private ForumPageDTO buildPageResponse(String keyword, int page, int size, Long userId, boolean adminView) {
        int normalizedPage = Math.max(page, 1) - 1;
        int normalizedSize = Math.max(size, 1);
        Pageable pageable = PageRequest.of(normalizedPage, normalizedSize);

        Page<ForumPost> result = adminView
                ? forumPostRepository.searchAllPosts(keyword, pageable)
                : forumPostRepository.searchPublicPosts(keyword, pageable);

        ForumPageDTO dto = new ForumPageDTO();
        dto.setItems(result.getContent().stream().map(post -> enrichPost(post, userId)).collect(Collectors.toList()));
        dto.setTotal(result.getTotalElements());
        dto.setPage(page);
        dto.setSize(normalizedSize);
        dto.setTotalPages(result.getTotalPages());
        return dto;
    }

    private ForumPostDTO enrichPost(ForumPost post, Long userId) {
        ForumPostDTO dto = ForumPostDTO.fromEntity(post);
        dto.setLikeCount(forumReactionRepository.countByPostIdAndReactionType(post.getId(), ForumReactionType.LIKE));
        dto.setFavoriteCount(forumReactionRepository.countByPostIdAndReactionType(post.getId(), ForumReactionType.FAVORITE));
        dto.setCommentCount(forumCommentRepository.countByPostAndVisibleTrue(post));
        dto.setLikedByCurrentUser(userId != null && forumReactionRepository.existsByPostIdAndUserIdAndReactionType(post.getId(), userId, ForumReactionType.LIKE));
        dto.setFavoritedByCurrentUser(userId != null && forumReactionRepository.existsByPostIdAndUserIdAndReactionType(post.getId(), userId, ForumReactionType.FAVORITE));
        return dto;
    }

    private List<ForumCommentDTO> buildCommentTree(ForumPost post) {
        List<ForumComment> comments = forumCommentRepository.findByPostAndVisibleTrueOrderByCreateTimeAsc(post);
        Map<Long, ForumCommentDTO> dtoMap = new LinkedHashMap<>();
        List<ForumCommentDTO> roots = new ArrayList<>();

        for (ForumComment comment : comments) {
            ForumCommentDTO dto = ForumCommentDTO.fromEntity(comment);
            dtoMap.put(dto.getId(), dto);
        }

        for (ForumComment comment : comments) {
            ForumCommentDTO dto = dtoMap.get(comment.getId());
            if (comment.getParentComment() != null && dtoMap.containsKey(comment.getParentComment().getId())) {
                dtoMap.get(comment.getParentComment().getId()).getReplies().add(dto);
            } else {
                roots.add(dto);
            }
        }
        return roots;
    }

    private void applyReviewStatus(ForumPost post, String reviewStatus, String reviewRemark) {
        ForumReviewStatus status = ForumReviewStatus.valueOf(reviewStatus.trim().toUpperCase());
        post.setReviewStatus(status);
        if (reviewRemark != null) {
            post.setReviewRemark(reviewRemark);
        }
    }

    private ForumPost getPostEntityOrThrow(Long id) {
        return forumPostRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("帖子不存在"));
    }

    private User getUserOrThrow(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户信息不能为空");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    private void ensureCanEdit(User operator, ForumPost post) {
        if (isAdmin(operator)) {
            return;
        }
        if (post.getAuthor() == null || !post.getAuthor().getId().equals(operator.getId())) {
            throw new IllegalArgumentException("无权操作该帖子");
        }
    }

    private boolean isAdmin(User user) {
        return user != null && user.getRole() == UserRole.ADMIN;
    }

    private boolean isAuthorOrAdmin(Long userId, ForumPost post) {
        if (userId == null || post.getAuthor() == null) {
            return false;
        }
        if (post.getAuthor().getId().equals(userId)) {
            return true;
        }
        User user = userRepository.findById(userId).orElse(null);
        return isAdmin(user);
    }
}

