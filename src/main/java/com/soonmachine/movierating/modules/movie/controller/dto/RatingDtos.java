package com.soonmachine.movierating.modules.movie.controller.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

public class RatingDtos {

    @Data
    @ApiModel("评分请求")
    public static class RatingRequest {
        @ApiModelProperty(value = "电影ID", required = true, example = "1")
        @NotNull
        private Long movieId;
        
        @ApiModelProperty(value = "评分，范围0.5-5.0，步长0.5", required = true, example = "4.5")
        @NotNull
        @DecimalMin(value = "0.5", message = "评分不能低于0.5")
        @DecimalMax(value = "5.0", message = "评分不能高于5.0")
        private Double score;
    }

    @Data
    @ApiModel("评分响应")
    public static class RatingResponse {
        @ApiModelProperty(value = "评分ID")
        private Long id;
        
        @ApiModelProperty(value = "用户ID")
        private Long userId;
        
        @ApiModelProperty(value = "电影ID")
        private Long movieId;
        
        @ApiModelProperty(value = "评分")
        private Double score;
        
        @ApiModelProperty(value = "评分时间")
        private java.util.Date ratedAt;
    }

    @Data
    @ApiModel("电影评分统计")
    public static class MovieRatingStats {
        @ApiModelProperty(value = "电影ID")
        private Long movieId;
        
        @ApiModelProperty(value = "电影标题")
        private String movieTitle;
        
        @ApiModelProperty(value = "平均评分")
        private Double averageRating;
        
        @ApiModelProperty(value = "评分人数")
        private Integer ratingCount;
        
        @ApiModelProperty(value = "最高评分")
        private Double maxRating;
        
        @ApiModelProperty(value = "最低评分")
        private Double minRating;
    }
}
