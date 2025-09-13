package com.soonmachine.movierating.modules.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.soonmachine.movierating.modules.movie.controller.dto.MovieDtos.CreateMovieRequest;
import com.soonmachine.movierating.modules.movie.controller.dto.MovieDtos.UpdateMovieRequest;
import com.soonmachine.movierating.modules.movie.controller.dto.MovieDtos.MovieResponse;
import com.soonmachine.movierating.modules.movie.model.Movie;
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
@Api(tags = "电影管理")
@RestController
@RequestMapping("/movie/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @ApiOperation("创建电影")
    @PostMapping
    public String createMovie(@Validated @RequestBody CreateMovieRequest request) {
        Movie movie = new Movie();
        BeanUtils.copyProperties(request, movie);
        movie.setCreatedAt(new Date());
        movieService.save(movie);
        return "电影创建成功";
    }

    @ApiOperation("更新电影")
    @PutMapping
    public String updateMovie(@Validated @RequestBody UpdateMovieRequest request) {
        Movie movie = movieService.getById(request.getId());
        if (movie == null) {
            return "电影不存在";
        }
        BeanUtils.copyProperties(request, movie);
        movieService.updateById(movie);
        return "电影更新成功";
    }

    @ApiOperation("删除电影")
    @DeleteMapping("/{id}")
    public String deleteMovie(@ApiParam("电影ID") @PathVariable Long id) {
        boolean exists = movieService.removeById(id);
        return exists ? "电影删除成功" : "电影不存在";
    }

    @ApiOperation("根据ID获取电影详情")
    @GetMapping("/{id}")
    public MovieResponse getMovieById(@ApiParam("电影ID") @PathVariable Long id) {
        Movie movie = movieService.getById(id);
        if (movie == null) {
            return null;
        }
        return convertToResponse(movie);
    }

    @ApiOperation("分页查询电影列表")
    @GetMapping
    public IPage<MovieResponse> getMovies(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam("电影标题") @RequestParam(required = false) String title,
            @ApiParam("电影类型") @RequestParam(required = false) String genres) {
        
        Page<Movie> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Movie> queryWrapper = new LambdaQueryWrapper<>();
        
        if (title != null && !title.trim().isEmpty()) {
            queryWrapper.like(Movie::getTitle, title);
        }
        if (genres != null && !genres.trim().isEmpty()) {
            queryWrapper.like(Movie::getGenres, genres);
        }
        
        queryWrapper.orderByDesc(Movie::getCreatedAt);
        
        IPage<Movie> moviePage = movieService.page(page, queryWrapper);
        
        // 转换为响应对象
        IPage<MovieResponse> responsePage = new Page<>(pageNum, pageSize, moviePage.getTotal());
        List<MovieResponse> responses = moviePage.getRecords().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        responsePage.setRecords(responses);
        
        return responsePage;
    }

    @ApiOperation("获取所有电影列表")
    @GetMapping("/all")
    public List<MovieResponse> getAllMovies() {
        List<Movie> movies = movieService.list();
        return movies.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse response = new MovieResponse();
        BeanUtils.copyProperties(movie, response);
        // TODO: 这里可以添加平均评分和评分人数的计算
        response.setAverageRating(0.0);
        response.setRatingCount(0);
        return response;
    }
}