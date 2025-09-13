package com.soonmachine.movierating.modules.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.soonmachine.movierating.modules.movie.controller.dto.ReviewDtos.ReviewRequest;
import com.soonmachine.movierating.modules.movie.controller.dto.ReviewDtos.ReviewResponse;
import com.soonmachine.movierating.modules.movie.controller.dto.ReviewDtos.UpdateReviewRequest;
import com.soonmachine.movierating.modules.movie.model.Review;
import com.soonmachine.movierating.modules.movie.model.Movie;
import com.soonmachine.movierating.modules.movie.model.UserAccount;
import com.soonmachine.movierating.modules.movie.service.ReviewService;
import com.soonmachine.movierating.modules.movie.service.MovieService;
import com.soonmachine.movierating.modules.movie.service.UserAccountService;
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
@Api(tags = "电影评论")
@RestController
@RequestMapping("/movie/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final MovieService movieService;
    private final UserAccountService userAccountService;

    public ReviewController(ReviewService reviewService, MovieService movieService, UserAccountService userAccountService) {
        this.reviewService = reviewService;
        this.movieService = movieService;
        this.userAccountService = userAccountService;
    }

    @ApiOperation("用户对电影发表评论")
    @PostMapping
    public String createReview(
            @ApiParam("用户ID") @RequestHeader("X-User-Id") Long userId,
            @Validated @RequestBody ReviewRequest request) {
        
        // 检查电影是否存在
        Movie movie = movieService.getById(request.getMovieId());
        if (movie == null) {
            return "电影不存在";
        }
        
        // 检查用户是否存在
        UserAccount user = userAccountService.getById(userId);
        if (user == null) {
            return "用户不存在";
        }
        
        Review review = new Review();
        review.setUserId(userId);
        review.setMovieId(request.getMovieId());
        review.setContent(request.getContent());
        review.setCreatedAt(new Date());
        
        reviewService.save(review);
        return "评论发表成功";
    }

    @ApiOperation("更新评论")
    @PutMapping
    public String updateReview(
            @ApiParam("用户ID") @RequestHeader("X-User-Id") Long userId,
            @Validated @RequestBody UpdateReviewRequest request) {
        
        Review review = reviewService.getById(request.getId());
        if (review == null) {
            return "评论不存在";
        }
        
        // 检查是否是评论作者
        if (!review.getUserId().equals(userId)) {
            return "无权限修改此评论";
        }
        
        review.setContent(request.getContent());
        reviewService.updateById(review);
        return "评论更新成功";
    }

    @ApiOperation("删除评论")
    @DeleteMapping("/{id}")
    public String deleteReview(
            @ApiParam("用户ID") @RequestHeader("X-User-Id") Long userId,
            @ApiParam("评论ID") @PathVariable Long id) {
        
        Review review = reviewService.getById(id);
        if (review == null) {
            return "评论不存在";
        }
        
        // 检查是否是评论作者
        if (!review.getUserId().equals(userId)) {
            return "无权限删除此评论";
        }
        
        reviewService.removeById(id);
        return "评论删除成功";
    }

    @ApiOperation("获取用户的所有评论")
    @GetMapping("/user/{userId}")
    public List<ReviewResponse> getUserReviews(@ApiParam("用户ID") @PathVariable Long userId) {
        LambdaQueryWrapper<Review> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Review::getUserId, userId)
                   .orderByDesc(Review::getCreatedAt);
        
        List<Review> reviews = reviewService.list(queryWrapper);
        return reviews.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @ApiOperation("获取电影的所有评论")
    @GetMapping("/movie/{movieId}")
    public List<ReviewResponse> getMovieReviews(@ApiParam("电影ID") @PathVariable Long movieId) {
        LambdaQueryWrapper<Review> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Review::getMovieId, movieId)
                   .orderByDesc(Review::getCreatedAt);
        
        List<Review> reviews = reviewService.list(queryWrapper);
        return reviews.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @ApiOperation("获取评论详情")
    @GetMapping("/{id}")
    public ReviewResponse getReviewById(@ApiParam("评论ID") @PathVariable Long id) {
        Review review = reviewService.getById(id);
        if (review == null) {
            return null;
        }
        return convertToResponse(review);
    }

    private ReviewResponse convertToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        BeanUtils.copyProperties(review, response);
        
        // 获取用户名
        UserAccount user = userAccountService.getById(review.getUserId());
        if (user != null) {
            response.setUsername(user.getUsername());
        }
        
        // 获取电影标题
        Movie movie = movieService.getById(review.getMovieId());
        if (movie != null) {
            response.setMovieTitle(movie.getTitle());
        }
        
        return response;
    }
}