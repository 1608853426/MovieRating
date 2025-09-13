package com.soonmachine.movierating.modules.movie.service.impl;

import com.soonmachine.movierating.modules.movie.model.Movie;
import com.soonmachine.movierating.modules.movie.mapper.MovieMapper;
import com.soonmachine.movierating.modules.movie.service.MovieService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 电影信息 服务实现类
 * </p>
 *
 * @author soonmachine
 * @since 2025-09-13
 */
@Service
public class MovieServiceImpl extends ServiceImpl<MovieMapper, Movie> implements MovieService {

}