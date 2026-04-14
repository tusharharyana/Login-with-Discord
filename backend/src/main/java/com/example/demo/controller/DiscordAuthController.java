package com.example.demo.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.Map;

@Controller
@RequestMapping("/auth/discord")
public class DiscordAuthController {

    @Value("${discord.client.id}")
    private String clientId;

    @Value("${discord.client.secret}")
    private String clientSecret;

    @Value("${discord.redirect.uri}")
    private String redirectUri;

    private final WebClient webClient = WebClient.create();

    @GetMapping("/login")
    public void redirectToDiscord(HttpServletResponse response) throws IOException {

        String url = "https://discord.com/api/oauth2/authorize" +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&response_type=code" +
                "&scope=identify%20email";

        response.sendRedirect(url);
    }

    @GetMapping("/callback")
    public void handleCallback(@RequestParam String code, HttpServletResponse response) throws IOException {

        Map tokenResponse = webClient.post()
                .uri("https://discord.com/api/oauth2/token")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .bodyValue("client_id=" + clientId +
                        "&client_secret=" + clientSecret +
                        "&grant_type=authorization_code" +
                        "&code=" + code +
                        "&redirect_uri=" + redirectUri)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String accessToken = (String) tokenResponse.get("access_token");

        Map user = webClient.get()
                .uri("https://discord.com/api/users/@me")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String username = user.get("username").toString();
        String email = user.get("email") != null ? user.get("email").toString() : username + "@discord.com";

        String jwt = "jwt-token-for-" + username;

        response.sendRedirect("http://localhost:5173/home?token=" + jwt);
    }
}