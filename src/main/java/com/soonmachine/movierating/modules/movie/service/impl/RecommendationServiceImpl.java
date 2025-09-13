package com.soonmachine.movierating.modules.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.soonmachine.movierating.modules.movie.controller.dto.RecommendationDtos.*;
import com.soonmachine.movierating.modules.movie.mapper.RatingMapper;
import com.soonmachine.movierating.modules.movie.mapper.MovieMapper;
import com.soonmachine.movierating.modules.movie.mapper.UserAccountMapper;
import com.soonmachine.movierating.modules.movie.model.Rating;
import com.soonmachine.movierating.modules.movie.model.Movie;
import com.soonmachine.movierating.modules.movie.model.UserAccount;
import com.soonmachine.movierating.modules.movie.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 推荐服务实现类
 * </p>
 *
 * @author soonmachine
 * @since 2025-09-13
 */
@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Override
    public List<PopularMovieStats> getPopularMovies() {
        // 获取所有评分数据
        List<Rating> ratings = ratingMapper.selectList(null);
        List<Movie> movies = movieMapper.selectList(null);
        
        // 按电影ID分组统计评分次数
        Map<Long, List<Rating>> ratingGroups = ratings.stream()
                .collect(Collectors.groupingBy(Rating::getMovieId));
        
        // 创建电影ID到电影信息的映射
        Map<Long, Movie> movieMap = movies.stream()
                .collect(Collectors.toMap(Movie::getId, movie -> movie));
        
        // 计算每部电影的评分统计
        List<PopularMovieStats> popularMovies = ratingGroups.entrySet().stream()
                .map(entry -> {
                    Long movieId = entry.getKey();
                    List<Rating> movieRatings = entry.getValue();
                    Movie movie = movieMap.get(movieId);
                    
                    if (movie == null) return null;
                    
                    PopularMovieStats stats = new PopularMovieStats();
                    stats.setMovieId(movieId);
                    stats.setMovieTitle(movie.getTitle());
                    stats.setRatingCount((long) movieRatings.size());
                    
                    double avgRating = movieRatings.stream()
                            .mapToDouble(Rating::getScore)
                            .average()
                            .orElse(0.0);
                    stats.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
                    
                    return stats;
                })
                .filter(Objects::nonNull)
                .sorted((a, b) -> Long.compare(b.getRatingCount(), a.getRatingCount()))
                .limit(10)
                .collect(Collectors.toList());
        
        return popularMovies;
    }

    @Override
    public List<GenderPreferenceStats> getGenderPreferences(String gender) {
        // 获取指定性别的用户
        LambdaQueryWrapper<UserAccount> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(UserAccount::getGender, gender);
        List<UserAccount> users = userAccountMapper.selectList(userWrapper);
        
        if (users.isEmpty()) {
            return new ArrayList<>();
        }
        
        Set<Long> userIds = users.stream()
                .map(UserAccount::getId)
                .collect(Collectors.toSet());
        
        // 获取这些用户的评分
        LambdaQueryWrapper<Rating> ratingWrapper = new LambdaQueryWrapper<>();
        ratingWrapper.in(Rating::getUserId, userIds);
        List<Rating> ratings = ratingMapper.selectList(ratingWrapper);
        
        // 获取所有电影信息
        List<Movie> movies = movieMapper.selectList(null);
        Map<Long, Movie> movieMap = movies.stream()
                .collect(Collectors.toMap(Movie::getId, movie -> movie));
        
        // 按电影ID分组统计
        Map<Long, List<Rating>> ratingGroups = ratings.stream()
                .collect(Collectors.groupingBy(Rating::getMovieId));
        
        List<GenderPreferenceStats> preferences = ratingGroups.entrySet().stream()
                .map(entry -> {
                    Long movieId = entry.getKey();
                    List<Rating> movieRatings = entry.getValue();
                    Movie movie = movieMap.get(movieId);
                    
                    if (movie == null) return null;
                    
                    GenderPreferenceStats stats = new GenderPreferenceStats();
                    stats.setGender(gender);
                    stats.setMovieId(movieId);
                    stats.setMovieTitle(movie.getTitle());
                    stats.setRatingCount((long) movieRatings.size());
                    
                    double avgRating = movieRatings.stream()
                            .mapToDouble(Rating::getScore)
                            .average()
                            .orElse(0.0);
                    stats.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
                    
                    return stats;
                })
                .filter(Objects::nonNull)
                .sorted((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating()))
                .limit(10)
                .collect(Collectors.toList());
        
        return preferences;
    }

    @Override
    public AgeGroupAnalysisResponse getAgeGroupAnalysis(Long movieId) {
        // 获取电影信息
        Movie movie = movieMapper.selectById(movieId);
        if (movie == null) {
            return null;
        }
        
        // 获取该电影的所有评分
        LambdaQueryWrapper<Rating> ratingWrapper = new LambdaQueryWrapper<>();
        ratingWrapper.eq(Rating::getMovieId, movieId);
        List<Rating> ratings = ratingMapper.selectList(ratingWrapper);
        
        if (ratings.isEmpty()) {
            AgeGroupAnalysisResponse response = new AgeGroupAnalysisResponse();
            response.setMovieId(movieId);
            response.setMovieTitle(movie.getTitle());
            response.setAgeGroupStats(new ArrayList<>());
            return response;
        }
        
        // 获取评分用户信息
        Set<Long> userIds = ratings.stream()
                .map(Rating::getUserId)
                .collect(Collectors.toSet());
        
        LambdaQueryWrapper<UserAccount> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.in(UserAccount::getId, userIds);
        List<UserAccount> users = userAccountMapper.selectList(userWrapper);
        
        Map<Long, UserAccount> userMap = users.stream()
                .collect(Collectors.toMap(UserAccount::getId, user -> user));
        
        // 按年龄段分组
        Map<String, List<Rating>> ageGroups = new HashMap<>();
        ageGroups.put("18岁以下", new ArrayList<>());
        ageGroups.put("18-25岁", new ArrayList<>());
        ageGroups.put("26-35岁", new ArrayList<>());
        ageGroups.put("36-45岁", new ArrayList<>());
        ageGroups.put("46-55岁", new ArrayList<>());
        ageGroups.put("55岁以上", new ArrayList<>());
        
        for (Rating rating : ratings) {
            UserAccount user = userMap.get(rating.getUserId());
            if (user != null && user.getAge() != null) {
                int age = user.getAge();
                String ageGroup;
                if (age < 18) {
                    ageGroup = "18岁以下";
                } else if (age <= 25) {
                    ageGroup = "18-25岁";
                } else if (age <= 35) {
                    ageGroup = "26-35岁";
                } else if (age <= 45) {
                    ageGroup = "36-45岁";
                } else if (age <= 55) {
                    ageGroup = "46-55岁";
                } else {
                    ageGroup = "55岁以上";
                }
                ageGroups.get(ageGroup).add(rating);
            }
        }
        
        // 计算各年龄段统计
        List<AgeGroupRatingStats> ageGroupStats = ageGroups.entrySet().stream()
                .map(entry -> {
                    String ageGroup = entry.getKey();
                    List<Rating> groupRatings = entry.getValue();
                    
                    if (groupRatings.isEmpty()) {
                        return null;
                    }
                    
                    AgeGroupRatingStats stats = new AgeGroupRatingStats();
                    stats.setAgeGroup(ageGroup);
                    stats.setRatingCount((long) groupRatings.size());
                    
                    double avgRating = groupRatings.stream()
                            .mapToDouble(Rating::getScore)
                            .average()
                            .orElse(0.0);
                    stats.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
                    
                    return stats;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        AgeGroupAnalysisResponse response = new AgeGroupAnalysisResponse();
        response.setMovieId(movieId);
        response.setMovieTitle(movie.getTitle());
        response.setAgeGroupStats(ageGroupStats);
        
        return response;
    }

    @Override
    public List<GenreTopMovies> getGenreTopMovies(String genre) {
        // 获取包含指定类型的电影
        LambdaQueryWrapper<Movie> movieWrapper = new LambdaQueryWrapper<>();
        movieWrapper.like(Movie::getGenres, genre);
        List<Movie> movies = movieMapper.selectList(movieWrapper);
        
        if (movies.isEmpty()) {
            return new ArrayList<>();
        }
        
        Set<Long> movieIds = movies.stream()
                .map(Movie::getId)
                .collect(Collectors.toSet());
        
        // 获取这些电影的评分
        LambdaQueryWrapper<Rating> ratingWrapper = new LambdaQueryWrapper<>();
        ratingWrapper.in(Rating::getMovieId, movieIds);
        List<Rating> ratings = ratingMapper.selectList(ratingWrapper);
        
        // 按电影ID分组统计
        Map<Long, List<Rating>> ratingGroups = ratings.stream()
                .collect(Collectors.groupingBy(Rating::getMovieId));
        
        Map<Long, Movie> movieMap = movies.stream()
                .collect(Collectors.toMap(Movie::getId, movie -> movie));
        
        List<GenreTopMovies> topMovies = ratingGroups.entrySet().stream()
                .map(entry -> {
                    Long movieId = entry.getKey();
                    List<Rating> movieRatings = entry.getValue();
                    Movie movie = movieMap.get(movieId);
                    
                    if (movie == null) return null;
                    
                    GenreTopMovies stats = new GenreTopMovies();
                    stats.setGenre(genre);
                    stats.setMovieId(movieId);
                    stats.setMovieTitle(movie.getTitle());
                    stats.setRatingCount((long) movieRatings.size());
                    
                    double avgRating = movieRatings.stream()
                            .mapToDouble(Rating::getScore)
                            .average()
                            .orElse(0.0);
                    stats.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
                    
                    return stats;
                })
                .filter(Objects::nonNull)
                .sorted((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating()))
                .limit(5)
                .collect(Collectors.toList());
        
        return topMovies;
    }

    @Override
    public RecommendationStatsResponse getAllRecommendationStats() {
        RecommendationStatsResponse response = new RecommendationStatsResponse();
        
        // 获取热门电影
        response.setPopularMovies(getPopularMovies());
        
        // 获取性别偏好
        response.setMalePreferences(getGenderPreferences("M"));
        response.setFemalePreferences(getGenderPreferences("F"));
        
        // 获取各类型热门电影（这里获取几个主要类型）
        List<GenreTopMovies> allGenreTopMovies = new ArrayList<>();
        String[] genres = {"Action", "Comedy", "Drama", "Romance", "Thriller", "Horror", "Sci-Fi"};
        
        for (String genre : genres) {
            List<GenreTopMovies> genreMovies = getGenreTopMovies(genre);
            allGenreTopMovies.addAll(genreMovies);
        }
        
        response.setGenreTopMovies(allGenreTopMovies);
        
        return response;
    }
}
