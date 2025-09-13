package com.soonmachine.movierating.modules.movie.controller.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

public class ReviewDtos {

    @Data
    @ApiModel("评论请求")
    public static class ReviewRequest {
        @ApiModelProperty(value = "电影ID", required = true, example = "1")
        @NotNull
        private Long movieId;
        
        @ApiModelProperty(value = "评论内容", required = true, example = "这是一部非常精彩的电影，强烈推荐！")
        @NotBlank
        private String content;
    }

    @Data
    @ApiModel("评论响应")
    public static class ReviewResponse {
        @ApiModelProperty(value = "评论ID")
        private Long id;
        
        @ApiModelProperty(value = "用户ID")
        private Long userId;
        
        @ApiModelProperty(value = "用户名")
        private String username;
        
        @ApiModelProperty(value = "电影ID")
        private Long movieId;
        
        @ApiModelProperty(value = "电影标题")
        private String movieTitle;
        
        @ApiModelProperty(value = "评论内容")
        private String content;
        
        @ApiModelProperty(value = "评论时间")
        private java.util.Date createdAt;
    }

    @Data
    @ApiModel("更新评论请求")
    public static class UpdateReviewRequest {
        @ApiModelProperty(value = "评论ID", required = true)
        @NotNull
        private Long id;
        
        @ApiModelProperty(value = "评论内容", required = true)
        @NotBlank
        private String content;
    }
}
