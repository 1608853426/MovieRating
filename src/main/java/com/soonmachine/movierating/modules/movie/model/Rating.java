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
 * 评分表
 * </p>
 *
 * @author soonmachine
 * @since 2025-09-13
 */
@Getter
@Setter
@TableName("rating")
@ApiModel(value = "Rating对象", description = "用户对电影的评分")
public class Rating implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "用户ID", required = true)
    private Long userId;

    @ApiModelProperty(value = "电影ID", required = true)
    private Long movieId;

    @ApiModelProperty(value = "评分，范围0.5-5.0，步长0.5", required = true, example = "4.5")
    private Double score;

    @ApiModelProperty(value = "评分时间")
    private Date ratedAt;
}