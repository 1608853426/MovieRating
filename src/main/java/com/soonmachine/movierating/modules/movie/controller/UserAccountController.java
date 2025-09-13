package com.soonmachine.movierating.modules.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.soonmachine.movierating.modules.movie.config.JwtUtil;
import com.soonmachine.movierating.modules.movie.controller.dto.AuthDtos.LoginRequest;
import com.soonmachine.movierating.modules.movie.controller.dto.AuthDtos.RegisterRequest;
import com.soonmachine.movierating.modules.movie.controller.dto.AuthDtos.TokenResponse;
import com.soonmachine.movierating.modules.movie.model.UserAccount;
import com.soonmachine.movierating.modules.movie.service.UserAccountService;
import com.soonmachine.movierating.modules.movie.service.TokenBlacklistService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * @author soonmachine
 */
@Api(tags = "用户账户管理")
@RestController
@RequestMapping("/movie/userAccount")
public class UserAccountController {

    private final UserAccountService userAccountService;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final TokenBlacklistService tokenBlacklistService;

    public UserAccountController(UserAccountService userAccountService, JwtUtil jwtUtil, TokenBlacklistService tokenBlacklistService) {
        this.userAccountService = userAccountService;
        this.jwtUtil = jwtUtil;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public String register(@Validated @RequestBody RegisterRequest request) {
        long exists = userAccountService.count(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getUsername, request.getUsername()));
        if (exists > 0) {
            return "用户名已存在";
        }
        UserAccount user = new UserAccount();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setGender(request.getGender());
        user.setAge(request.getAge());
        userAccountService.save(user);
        return "注册成功";
    }

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public TokenResponse login(@Validated @RequestBody LoginRequest request) {
        UserAccount user = userAccountService.getOne(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getUsername, request.getUsername()), false);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        TokenResponse resp = new TokenResponse();
        resp.setToken(token);
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        return resp;
    }

    @ApiOperation("用户登出")
    @PostMapping("/logout")
    public String logout(@org.springframework.web.bind.annotation.RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return "未登录";
        }
        String token = authorization.substring(7);
        io.jsonwebtoken.Claims claims = jwtUtil.parseToken(token);
        String jti = claims.getId();
        java.util.Date exp = claims.getExpiration();
        if (jti != null && exp != null) {
            tokenBlacklistService.blacklist(jti, exp.getTime());
        }
        return "已登出";
    }


}

