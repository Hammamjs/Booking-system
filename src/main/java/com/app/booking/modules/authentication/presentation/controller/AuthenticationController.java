package com.app.booking.modules.authentication.presentation.controller;

import com.app.booking.core.infrastructure.web.ApiRoutes;
import com.app.booking.core.infrastructure.web.response.ApiResponse;
import com.app.booking.modules.authentication.application.command.LoginCommand;
import com.app.booking.modules.authentication.application.command.RegistrationCommand;
import com.app.booking.modules.authentication.application.facade.AuthenticationFacade;
import com.app.booking.modules.authentication.presentation.dto.LoginRequest;
import com.app.booking.modules.authentication.presentation.dto.LoginResponse;
import com.app.booking.modules.authentication.presentation.dto.RegistrationRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Duration;

@RestController
@RequestMapping(ApiRoutes.AUTHENTICATION)
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationFacade authenticationFacade;

    @PostMapping("/registration")
    public ApiResponse<String> registration(@Valid @RequestBody RegistrationRequest dto, HttpServletRequest request) {
        String baseUrl = generateBaseUrl(request);

        var message = authenticationFacade.registration(new RegistrationCommand(dto.username(), dto.email(), dto.password(), baseUrl));


        return ApiResponse.success(message, null);
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        var result = authenticationFacade.login(new LoginCommand(request.email(), request.password()));
        setCookie(response, result.refreshToken());
        return ApiResponse.success(new LoginResponse(result.accessToken(), result.user()));
    }

    @GetMapping("/activate")
    public ApiResponse<String> activate(@RequestParam("token") String token) {
        var message = authenticationFacade.activate(token);

        return ApiResponse.success(message, null);
    }

    private void setCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie
                .from("refresh_token", token)
                .httpOnly(true)
                .secure(true)
                .sameSite("strict")
                .path("/")
                .maxAge(Duration.ofDays(7))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String generateBaseUrl(HttpServletRequest request) {

        return ServletUriComponentsBuilder
                .fromRequest(request)
                .replacePath("")
                .build()
                .toUriString();
    }
}
