package com.haui.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.haui.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Integer>{

    // Comment đã được duyệt
    @Query("SELECT r FROM Review r WHERE r.productId = :productId AND r.status = 'APPROVED' ORDER BY r.createdAt DESC")
    List<Review> findApprovedReviewByProductId(Integer productId);

    // Comment chờ duyệt
    List<Review> findByStatus(String status);
    
    // Lấy reviews theo status với phân trang
    Page<Review> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    
    // Lấy tất cả reviews với phân trang
    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("""
        SELECT r FROM Review r
        LEFT JOIN User u ON u.id = r.userId
        WHERE (:status = 'ALL' OR r.status = :status)
          AND (
                :search IS NULL OR :search = ''
                OR LOWER(r.comment) LIKE LOWER(CONCAT('%', :search, '%'))
                OR (u.fullName IS NOT NULL AND LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')))
          )
        ORDER BY r.createdAt DESC
    """)
    Page<Review> searchReviews(@Param("status") String status,
                               @Param("search") String search,
                               Pageable pageable);
    
    @Query("""
        SELECT r.rating AS rating, COUNT(r) AS total
        FROM Review r
        WHERE r.productId = :productId AND r.status = 'APPROVED'
        GROUP BY r.rating
    """)
    List<Object[]> countApprovedReviewsByRating(@Param("productId") Integer productId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.productId = :productId AND r.status = 'APPROVED'")
    Double findAverageRatingForProduct(@Param("productId") Integer productId);
    
    Long countByProductIdAndStatus(Integer productId, String status);
}
