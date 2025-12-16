package com.synkup.campus.service;

import com.synkup.campus.dto.request.PostRequest;
import com.synkup.campus.model.Post;
import com.synkup.campus.repository.PostRepository;
import com.synkup.campus.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public Post createPost(String campusId, String userId, PostRequest request) throws Exception {

        List<String> imageUrls = new ArrayList<>();
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            for (var image : request.getImages()) {
                if (image != null && !image.isEmpty()) {
                    String imageUrl = fileStorageService.storeImage(image, "posts");
                    imageUrls.add(imageUrl);
                }
            }
        }

        Post post = Post.builder()
                .campusId(campusId)
                .userId(userId)
                .userName(userId) // User name will be fetched from auth service if needed
                .content(request.getContent())
                .imageUrls(imageUrls)
                .isActive(true)
                .build();

        return postRepository.save(post);
    }

    public Page<Post> getPostsByCampus(String campusId, Pageable pageable) {
        return postRepository.findByCampusIdAndIsActiveTrueOrderByCreatedAtDesc(campusId, pageable);
    }

    public Post getPostById(String postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
    }

    @Transactional
    public Post likePost(String postId, String userId) {
        Post post = getPostById(postId);
        if (post.getLikedBy().contains(userId)) {
            post.getLikedBy().remove(userId);
        } else {
            post.getLikedBy().add(userId);
        }
        return postRepository.save(post);
    }

    @Transactional
    public Post reportPost(String postId, String userId) {
        Post post = getPostById(postId);
        post.getReportedBy().add(userId);
        return postRepository.save(post);
    }

    @Transactional
    public void deletePost(String postId) {
        Post post = getPostById(postId);
        post.setActive(false);
        postRepository.save(post);
    }
}

