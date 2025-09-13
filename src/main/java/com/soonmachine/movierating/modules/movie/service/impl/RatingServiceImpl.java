package com.soonmachine.movierating.modules.movie.service.impl;

import com.soonmachine.movierating.modules.movie.model.Rating;
import com.soonmachine.movierating.modules.movie.mapper.RatingMapper;
import com.soonmachine.movierating.modules.movie.service.RatingService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 评分 服务实现类
 * </p>
 *
 * @author soonmachine
 * @since 2025-09-13
 */
@Service
public class RatingServiceImpl extends ServiceImpl<RatingMapper, Rating> implements RatingService {

}