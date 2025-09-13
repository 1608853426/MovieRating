package com.soonmachine.movierating;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.soonmachine.movierating.modules.movie.config.JwtBlacklistFilter;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import com.soonmachine.movierating.modules.movie.config.JwtProperties;

@SpringBootApplication
@ComponentScan({"com.soonmachine.movierating.modules.movie", "com.soonmachine.movierating.config"})
@MapperScan("com.soonmachine.movierating.modules.movie.mapper")
@EnableConfigurationProperties(JwtProperties.class)
public class MovieRatingApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieRatingApplication.class, args);
    }

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    @Bean
    public FilterRegistrationBean<JwtBlacklistFilter> jwtBlacklistFilterRegistration(JwtBlacklistFilter filter) {
        FilterRegistrationBean<JwtBlacklistFilter> reg = new FilterRegistrationBean<>();
        reg.setFilter(filter);
        reg.addUrlPatterns("/*");
        reg.setName("jwtBlacklistFilter");
        reg.setOrder(1);
        return reg;
    }
}
