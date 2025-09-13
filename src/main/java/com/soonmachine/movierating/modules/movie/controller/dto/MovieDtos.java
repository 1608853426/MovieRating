package com.soonmachine.movierating.modules.movie.controller.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;

public class MovieDtos {

    @Data
    @ApiModel("创建电影请求")
    public static class CreateMovieRequest {
        @ApiModelProperty(value = "电影标题", required = true, example = "肖申克的救赎")
        @NotBlank
        private String title;
        
        @ApiModelProperty(value = "电影类型，多个类型用|分隔", example = "Drama|Crime")
        private String genres;
        
        @ApiModelProperty(value = "上映日期", example = "1994-09-23")
        private Date releaseDate;
        
        @ApiModelProperty(value = "剧情简介", example = "银行家安迪被冤枉杀害了妻子和其情人...")
        private String brief;
        
        @ApiModelProperty(value = "电影海报地址", example = "https://example.com/poster.jpg")
        private String posterUrl;
    }

    @Data
    @ApiModel("更新电影请求")
    public static class UpdateMovieRequest {
        @ApiModelProperty(value = "电影ID", required = true)
        @NotNull
        private Long id;
        
        @ApiModelProperty(value = "电影标题", example = "肖申克的救赎")
        private String title;
        
        @ApiModelProperty(value = "电影类型，多个类型用|分隔", example = "Drama|Crime")
        private String genres;
        
        @ApiModelProperty(value = "上映日期", example = "1994-09-23")
        private Date releaseDate;
        
        @ApiModelProperty(value = "剧情简介", example = "银行家安迪被冤枉杀害了妻子和其情人...")
        private String brief;
        
        @ApiModelProperty(value = "电影海报地址", example = "https://example.com/poster.jpg")
        private String posterUrl;
    }

    @Data
    @ApiModel("电影响应")
    public static class MovieResponse {
        @ApiModelProperty(value = "电影ID")
        private Long id;
        
        @ApiModelProperty(value = "电影标题")
        private String title;
        
        @ApiModelProperty(value = "电影类型")
        private String genres;
        
        @ApiModelProperty(value = "上映日期")
        private Date releaseDate;
        
        @ApiModelProperty(value = "剧情简介")
        private String brief;
        
        @ApiModelProperty(value = "电影海报地址")
        private String posterUrl;
        
        @ApiModelProperty(value = "创建时间")
        private Date createdAt;
        
        @ApiModelProperty(value = "平均评分")
        private Double averageRating;
        
        @ApiModelProperty(value = "评分人数")
        private Integer ratingCount;
    }
}
