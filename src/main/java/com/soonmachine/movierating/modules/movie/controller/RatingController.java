package com.soonmachine.movierating.modules.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.soonmachine.movierating.modules.movie.controller.dto.RatingDtos.RatingRequest;
import com.soonmachine.movierating.modules.movie.controller.dto.RatingDtos.RatingResponse;
import com.soonmachine.movierating.modules.movie.controller.dto.RatingDtos.MovieRatingStats;
import com.soonmachine.movierating.modules.movie.model.Rating;
import com.soonmachine.movierating.modules.movie.model.Movie;
import com.soonmachine.movierating.modules.movie.service.RatingService;
import com.soonmachine.movierating.modules.movie.service.MovieService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author soonmachine
 */
@Api(tags = "电影评分")
@RestController
@RequestMapping("/movie/ratings")
public class RatingController {

    private final RatingService ratingService;
    private final MovieService movieService;

    public RatingController(RatingService ratingService, MovieService movieService) {
        this.ratingService = ratingService;
        this.movieService = movieService;
    }

    @ApiOperation("用户对电影评分")
    @PostMapping
    public String rateMovie(
            @ApiParam("用户ID") @RequestHeader("X-User-Id") Long userId,
            @Validated @RequestBody RatingRequest request) {
        
        // 检查电影是否存在
        Movie movie = movieService.getById(request.getMovieId());
        if (movie == null) {
            return "电影不存在";
        }
        
        // 检查用户是否已经评分过
        LambdaQueryWrapper<Rating> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Rating::getUserId, userId)
                   .eq(Rating::getMovieId, request.getMovieId());
        Rating existingRating = ratingService.getOne(queryWrapper);
        
        if (existingRating != null) {
            // 更新现有评分
            existingRating.setScore(request.getScore());
            existingRating.setRatedAt(new Date());
            ratingService.updateById(existingRating);
            return "评分更新成功";
        } else {
            // 创建新评分
            Rating rating = new Rating();
            rating.setUserId(userId);
            rating.setMovieId(request.getMovieId());
            rating.setScore(request.getScore());
            rating.setRatedAt(new Date());
            ratingService.save(rating);
            return "评分成功";
        }
    }

    @ApiOperation("获取用户的所有评分")
    @GetMapping("/user/{userId}")
    public List<RatingResponse> getUserRatings(@ApiParam("用户ID") @PathVariable Long userId) {
        LambdaQueryWrapper<Rating> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Rating::getUserId, userId)
                   .orderByDesc(Rating::getRatedAt);
        
        List<Rating> ratings = ratingService.list(queryWrapper);
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @ApiOperation("获取电影的所有评分")
    @GetMapping("/movie/{movieId}")
    public List<RatingResponse> getMovieRatings(@ApiParam("电影ID") @PathVariable Long movieId) {
        LambdaQueryWrapper<Rating> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Rating::getMovieId, movieId)
                   .orderByDesc(Rating::getRatedAt);
        
        List<Rating> ratings = ratingService.list(queryWrapper);
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @ApiOperation("获取电影评分统计")
    @GetMapping("/movie/{movieId}/stats")
    public MovieRatingStats getMovieRatingStats(@ApiParam("电影ID") @PathVariable Long movieId) {
        Movie movie = movieService.getById(movieId);
        if (movie == null) {
            return null;
        }
        
        LambdaQueryWrapper<Rating> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Rating::getMovieId, movieId);
        List<Rating> ratings = ratingService.list(queryWrapper);
        
        MovieRatingStats stats = new MovieRatingStats();
        stats.setMovieId(movieId);
        stats.setMovieTitle(movie.getTitle());
        stats.setRatingCount(ratings.size());
        
        if (ratings.isEmpty()) {
            stats.setAverageRating(0.0);
            stats.setMaxRating(0.0);
            stats.setMinRating(0.0);
        } else {
            double sum = ratings.stream().mapToDouble(Rating::getScore).sum();
            stats.setAverageRating(Math.round(sum / ratings.size() * 10.0) / 10.0);
            stats.setMaxRating(ratings.stream().mapToDouble(Rating::getScore).max().orElse(0.0));
            stats.setMinRating(ratings.stream().mapToDouble(Rating::getScore).min().orElse(0.0));
        }
        
        return stats;
    }

    @ApiOperation("删除用户对电影的评分")
    @DeleteMapping("/user/{userId}/movie/{movieId}")
    public String deleteRating(
            @ApiParam("用户ID") @PathVariable Long userId,
            @ApiParam("电影ID") @PathVariable Long movieId) {
        
        LambdaQueryWrapper<Rating> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Rating::getUserId, userId)
                   .eq(Rating::getMovieId, movieId);
        
        boolean removed = ratingService.remove(queryWrapper);
        return removed ? "评分删除成功" : "评分不存在";
    }

    private RatingResponse convertToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        BeanUtils.copyProperties(rating, response);
        return response;
    }
}