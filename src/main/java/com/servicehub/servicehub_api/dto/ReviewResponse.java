package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.Review;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewResponse {

    private Long id;
    private Integer rating;
    private String comment;
    private Long serviceRequestId;
    private Long serviceId;
    private String clientName;
    private LocalDateTime createdAt;

    public static ReviewResponse from(Review review) {
        ReviewResponse r = new ReviewResponse();
        r.setId(review.getId());
        r.setRating(review.getRating());
        r.setComment(review.getComment());
        r.setCreatedAt(review.getCreatedAt());
        if (review.getServiceRequest() != null) {
            r.setServiceRequestId(review.getServiceRequest().getId());
            r.setServiceId(review.getServiceRequest().getService().getId());
            r.setClientName(review.getServiceRequest().getClient().getFullName());
        }
        return r;
    }
}
