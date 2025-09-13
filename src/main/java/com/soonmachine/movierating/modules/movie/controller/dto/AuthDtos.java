package com.soonmachine.movierating.modules.movie.controller.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

public class AuthDtos {

    @Data
    @ApiModel("注册请求")
    public static class RegisterRequest {
        @ApiModelProperty(value = "用户名", required = true, example = "alice")
        @NotBlank
        private String username;
        @ApiModelProperty(value = "密码", required = true, example = "123456")
        @NotBlank
        private String password;
        @ApiModelProperty(value = "性别", example = "F")
        private String gender;
        @ApiModelProperty(value = "年龄", example = "20")
        private Integer age;
    }

    @Data
    @ApiModel("登录请求")
    public static class LoginRequest {
        @ApiModelProperty(value = "用户名", required = true, example = "alice")
        @NotBlank
        private String username;
        @ApiModelProperty(value = "密码", required = true, example = "123456")
        @NotBlank
        private String password;
    }

    @Data
    @ApiModel("登录响应")
    public static class TokenResponse {
        @ApiModelProperty(value = "JWT令牌", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        private String token;
        @ApiModelProperty(value = "用户ID", example = "1")
        private Long userId;
        @ApiModelProperty(value = "用户名", example = "alice")
        private String username;
    }
}


