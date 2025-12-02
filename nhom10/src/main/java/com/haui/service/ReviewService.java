package com.haui.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.haui.model.Product;
import com.haui.model.Review;
import com.haui.model.User;
import com.haui.repository.ProductRepository;
import com.haui.repository.ReviewRepository;
import com.haui.repository.UserRepository;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ProductRepository productRepo;

    public void saveReview(Review review) {
        review.setStatus("PENDING");
        reviewRepo.save(review);
    }

    public List<Review> getApprovedReviews(Integer productId) {
        List<Review> list = reviewRepo.findApprovedReviewByProductId(productId);

        // join thủ công thêm tên + avatar
        list.forEach(this::hydrateReviewerInfo);
        return list;
    }

    public List<Review> getPendingReviews() {
        return reviewRepo.findByStatus("PENDING");
    }

    public Page<Review> getAllReviewsWithDetails(String status, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        String normalizedStatus = (status == null || status.isBlank()) ? "ALL" : status;
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
        
        Page<Review> reviewsPage = reviewRepo.searchReviews(normalizedStatus, normalizedSearch, pageable);
        
        // Join thủ công thêm thông tin user và product
        reviewsPage.getContent().forEach(this::hydrateReviewerInfo);
        
        return reviewsPage;
    }

    public Optional<Review> getReviewById(Integer id) {
        Optional<Review> reviewOpt = reviewRepo.findById(id);
        reviewOpt.ifPresent(this::hydrateReviewerInfo);
        return reviewOpt;
    }

    private void hydrateReviewerInfo(Review review) {
        Long reviewerId = review.getUserId();
        if (reviewerId == null) {
            return;
        }
        userRepo.findById(reviewerId).ifPresent(u -> {
            review.setFullName(u.getFullName());
            review.setAvatar(u.getAvatar());
        });
    }

    public void approve(Integer id) {
        Review r = reviewRepo.findById(id).orElse(null);
        if (r != null) {
            r.setStatus("APPROVED");
            reviewRepo.save(r);
        }
    }

    public void reject(Integer id) {
        Review r = reviewRepo.findById(id).orElse(null);
        if (r != null) {
            r.setStatus("REJECTED");
            reviewRepo.save(r);
        }
    }

    public void delete(Integer id) {
        reviewRepo.deleteById(id);
    }
}
