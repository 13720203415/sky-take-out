package com.sky.server.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.gson.JsonObject;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.server.UserService;
import com.sky.utils.HttpClientUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final String wxLoginUrl = "https://api.weixin.qq.com/sns/jscode2session";
    private final WeChatProperties weChatProperties;

    @Override
    public User wxLogin(UserLoginDTO userLoginDTO) {
        String openid = loginWx(userLoginDTO.getCode());
        if(openid == null) {
            throw new LoginFailedException("登录失败");
        }
        User user = lambdaQuery().eq(User::getOpenid, openid).one();
        if(user == null) {
            user = User.builder().openid(openid).createTime(LocalDateTime.now()).build();
            save(user);
        }
        return user;
    }

    private String loginWx(String code) {
        Map<String,String> map = new HashMap<>();
        map.put("js_code",code);
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("grant_type","authorization_code");
        String response = HttpClientUtil.doGet(wxLoginUrl, map);
        JSONObject jsonObject = JSON.parseObject(response);
       return jsonObject.getString("openid");
    }
}
