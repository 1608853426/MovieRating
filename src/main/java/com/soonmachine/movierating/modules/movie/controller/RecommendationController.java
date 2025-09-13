package com.soonmachine.movierating.modules.movie.controller;

import com.soonmachine.movierating.modules.movie.controller.dto.RecommendationDtos.*;
import com.soonmachine.movierating.modules.movie.service.RecommendationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author soonmachine
 */
@Api(tags = "电影推荐")
@RestController
@RequestMapping("/movie/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @ApiOperation("获取评价次数最多的10部电影")
    @GetMapping("/popular")
    public List<PopularMovieStats> getPopularMovies() {
        return recommendationService.getPopularMovies();
    }

    @ApiOperation("获取不同性别评分最高的10部电影")
    @GetMapping("/gender/{gender}")
    public List<GenderPreferenceStats> getGenderPreferences(
            @ApiParam("性别：M-男性，F-女性") @PathVariable String gender) {
        return recommendationService.getGenderPreferences(gender);
    }

    @ApiOperation("获取某电影各年龄段的平均评分")
    @PostMapping("/age-analysis")
    public AgeGroupAnalysisResponse getAgeGroupAnalysis(
            @Validated @RequestBody AgeGroupAnalysisRequest request) {
        return recommendationService.getAgeGroupAnalysis(request.getMovieId());
    }

    @ApiOperation("获取指定类型电影中评价最高的5部电影")
    @GetMapping("/genre/{genre}")
    public List<GenreTopMovies> getGenreTopMovies(
            @ApiParam("电影类型") @PathVariable String genre) {
        return recommendationService.getGenreTopMovies(genre);
    }

    @ApiOperation("获取所有推荐统计数据")
    @GetMapping("/stats")
    public RecommendationStatsResponse getAllRecommendationStats() {
        return recommendationService.getAllRecommendationStats();
    }

    @ApiOperation("获取所有电影类型列表")
    @GetMapping("/genres")
    public List<String> getAllGenres() {
        return List.of(
            "Action", "Comedy", "Drama", "Romance", "Thriller", 
            "Horror", "Sci-Fi", "Fantasy", "Animation", "Documentary", 
            "Crime", "Adventure"
        );
    }
}
