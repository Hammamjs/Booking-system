package com.app.booking.modules.authentication.presentation.controller;

import com.app.booking.core.infrastructure.web.ApiRoutes;
import com.app.booking.core.infrastructure.web.response.ApiResponse;
import com.app.booking.modules.authentication.application.command.LogoutCommand;
import com.app.booking.modules.authentication.application.command.RefreshTokenCommand;
import com.app.booking.modules.authentication.application.facade.AuthenticationFacade;
import com.app.booking.modules.authentication.infrastructure.security.CurrentUser;
import com.app.booking.modules.authentication.presentation.dto.*;
import com.app.booking.modules.authentication.presentation.mapper.AuthenticationMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Duration;

@RestController
@RequestMapping(ApiRoutes.AUTHENTICATION)
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationFacade authenticationFacade;
    private final AuthenticationMapper mapper;
    private final CurrentUser currentUser;

    @PostMapping("/registration")
    public ResponseEntity<ApiResponse<String>> registration(@Valid @RequestBody RegistrationRequest request, HttpServletRequest httpReq) {
        String baseUrl = generateBaseUrl(httpReq);

        var message = authenticationFacade.registration(mapper.toRegistrationCommand(request, baseUrl));


        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(message, null)
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        var result = authenticationFacade.login(mapper.toLoginCommand(request));

        setCookie(response, result.refreshToken());
        return ResponseEntity.ok(
                ApiResponse.success(new LoginResponse(result.accessToken(), result.user()))
        );
    }


    @PostMapping("/login/mobile")
    public ResponseEntity<ApiResponse<MobileLoginResponse>> loginOnMobile(@Valid @RequestBody LoginRequest request) {
        var result = authenticationFacade.login(mapper.toLoginCommand(request));

        return ResponseEntity.ok(
                ApiResponse.success(new MobileLoginResponse(
                        result.accessToken(),
                        result.refreshToken(),
                        result.user()
                ))
        );
    }


    @PostMapping("/refresh/mobile")
    public ResponseEntity<ApiResponse<MobileLoginResponse>> mobileRefresh(@Valid @RequestBody RefreshTokenRequest request) {
        var result = authenticationFacade.refresh(new RefreshTokenCommand(request.refreshToken()));

        return ResponseEntity.ok(
                ApiResponse.success(new MobileLoginResponse(result.accessToken(), result.refreshToken(), result.user()))
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@CookieValue(value = "refresh_token", required = false) String refreshToken, HttpServletResponse httpRes) {
        var result = authenticationFacade.refresh(new RefreshTokenCommand(refreshToken));
        setCookie(httpRes, result.refreshToken());

        return ResponseEntity.ok(
                ApiResponse.success(new LoginResponse(result.accessToken(), result.user()))
        );
    }

    @PatchMapping("/update-password")
    public ResponseEntity<ApiResponse<String>> updatePassword(@Valid @RequestBody UpdatePasswordRequest request) {
        var message = authenticationFacade.updatePassword(mapper.toUpdatePasswordCommand(request, currentUser.getId()));

        return ResponseEntity.ok(
                ApiResponse.success(message, null)
        );
    }

    @GetMapping("/activate")
    public ResponseEntity<ApiResponse<String>> activate(@RequestParam("token") String token) {
        var message = authenticationFacade.activate(token);

        return ResponseEntity.ok(
                ApiResponse.success(message, null)
        );
    }

    @PostMapping("/verify-reset-code")
    public ResponseEntity<ApiResponse<String>> verifyResetCode(@RequestBody VerifyResetCodeRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success(null, authenticationFacade.verifyResetCode(
                        mapper.toVerifyCodeCommand(request)
                ))
        );
    }

    @PatchMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        String message = authenticationFacade.resetPassword(mapper.toResetPasswordCommand(request));

        return ResponseEntity.ok(
                ApiResponse.success(message, null)
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(
            @CookieValue(value = "refresh_token", required = false)
            String refreshToken,
            HttpServletResponse response
    ) {


        authenticationFacade.logout(new LogoutCommand(refreshToken));
        clearRefreshTokenCookie(response);

        return ResponseEntity.ok(
                ApiResponse.success(null, "Logout successfully")
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {

        authenticationFacade.forgotPassword(request.email());

        return ResponseEntity.ok(
                ApiResponse.success(null, "If an account exists, you will receive a password reset email.")
        );
    }

    private void clearRefreshTokenCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("strict")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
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
