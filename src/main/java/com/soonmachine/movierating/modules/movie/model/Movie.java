package com.soonmachine.movierating.modules.movie.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 电影信息表
 * </p>
 *
 * @author soonmachine
 * @since 2025-09-13
 */
@Getter
@Setter
@TableName("movie")
@ApiModel(value = "Movie对象", description = "电影信息")
public class Movie implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "电影标题", required = true)
    private String title;

    @ApiModelProperty(value = "电影类型，多个类型用|分隔", example = "Action|Comedy")
    private String genres;

    @ApiModelProperty(value = "上映日期")
    private Date releaseDate;

    @ApiModelProperty(value = "剧情简介")
    private String brief;

    @ApiModelProperty(value = "电影海报地址")
    private String posterUrl;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
}