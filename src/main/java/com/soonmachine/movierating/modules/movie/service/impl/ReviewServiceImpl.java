package com.soonmachine.movierating.modules.movie.service.impl;

import com.soonmachine.movierating.modules.movie.model.Review;
import com.soonmachine.movierating.modules.movie.mapper.ReviewMapper;
import com.soonmachine.movierating.modules.movie.service.ReviewService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 评论 服务实现类
 * </p>
 *
 * @author soonmachine
 * @since 2025-09-13
 */
@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

}