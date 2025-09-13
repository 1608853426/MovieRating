package com.soonmachine.movierating.modules.movie.controller.dto;

import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;

public class RecommendationDtos {

    @Data
    @ApiModel("热门电影统计")
    public static class PopularMovieStats {
        @ApiModelProperty(value = "电影ID")
        private Long movieId;
        
        @ApiModelProperty(value = "电影标题")
        private String movieTitle;
        
        @ApiModelProperty(value = "评分次数")
        private Long ratingCount;
        
        @ApiModelProperty(value = "平均评分")
        private Double averageRating;
    }

    @Data
    @ApiModel("性别偏好统计")
    public static class GenderPreferenceStats {
        @ApiModelProperty(value = "性别")
        private String gender;
        
        @ApiModelProperty(value = "电影ID")
        private Long movieId;
        
        @ApiModelProperty(value = "电影标题")
        private String movieTitle;
        
        @ApiModelProperty(value = "平均评分")
        private Double averageRating;
        
        @ApiModelProperty(value = "评分人数")
        private Long ratingCount;
    }

    @Data
    @ApiModel("年龄段评分统计")
    public static class AgeGroupRatingStats {
        @ApiModelProperty(value = "年龄段")
        private String ageGroup;
        
        @ApiModelProperty(value = "平均评分")
        private Double averageRating;
        
        @ApiModelProperty(value = "评分人数")
        private Long ratingCount;
    }

    @Data
    @ApiModel("电影类型统计")
    public static class GenreTopMovies {
        @ApiModelProperty(value = "电影类型")
        private String genre;
        
        @ApiModelProperty(value = "电影ID")
        private Long movieId;
        
        @ApiModelProperty(value = "电影标题")
        private String movieTitle;
        
        @ApiModelProperty(value = "平均评分")
        private Double averageRating;
        
        @ApiModelProperty(value = "评分人数")
        private Long ratingCount;
    }

    @Data
    @ApiModel("推荐统计响应")
    public static class RecommendationStatsResponse {
        @ApiModelProperty(value = "热门电影列表")
        private List<PopularMovieStats> popularMovies;
        
        @ApiModelProperty(value = "男性偏好电影")
        private List<GenderPreferenceStats> malePreferences;
        
        @ApiModelProperty(value = "女性偏好电影")
        private List<GenderPreferenceStats> femalePreferences;
        
        @ApiModelProperty(value = "各类型热门电影")
        private List<GenreTopMovies> genreTopMovies;
    }

    @Data
    @ApiModel("年龄段分析请求")
    public static class AgeGroupAnalysisRequest {
        @ApiModelProperty(value = "电影ID", required = true)
        private Long movieId;
    }

    @Data
    @ApiModel("年龄段分析响应")
    public static class AgeGroupAnalysisResponse {
        @ApiModelProperty(value = "电影ID")
        private Long movieId;
        
        @ApiModelProperty(value = "电影标题")
        private String movieTitle;
        
        @ApiModelProperty(value = "各年龄段评分统计")
        private List<AgeGroupRatingStats> ageGroupStats;
    }
}
