package com.soonmachine.movierating.modules.movie.service;

import com.soonmachine.movierating.modules.movie.controller.dto.RecommendationDtos.*;

import java.util.List;

/**
 * <p>
 * 推荐服务接口
 * </p>
 *
 * @author soonmachine
 * @since 2025-09-13
 */
public interface RecommendationService {

    /**
     * 获取评价次数最多的10部电影
     */
    List<PopularMovieStats> getPopularMovies();

    /**
     * 获取不同性别评分最高的10部电影
     */
    List<GenderPreferenceStats> getGenderPreferences(String gender);

    /**
     * 获取某电影各年龄段的平均评分
     */
    AgeGroupAnalysisResponse getAgeGroupAnalysis(Long movieId);

    /**
     * 获取各类型电影中评价最高的5部电影
     */
    List<GenreTopMovies> getGenreTopMovies(String genre);

    /**
     * 获取所有推荐统计数据
     */
    RecommendationStatsResponse getAllRecommendationStats();
}
