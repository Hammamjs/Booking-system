package com.app.booking.modules.authentication.presentation.controller;

import com.app.booking.core.infrastructure.web.ApiRoutes;
import com.app.booking.core.infrastructure.web.response.ApiResponse;
import com.app.booking.modules.authentication.application.command.RegistrationCommand;
import com.app.booking.modules.authentication.application.usecases.RegistrationUseCase;
import com.app.booking.modules.authentication.presentation.dto.RegistrationDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiRoutes.AUTHENTICATION)
@RequiredArgsConstructor
public class AuthenticationController {

    private final RegistrationUseCase registrationUseCase;

    @PostMapping("/registration")
    public ApiResponse<String> registration(@Valid @RequestBody RegistrationDto dto) {
        var message = registrationUseCase.execute(new RegistrationCommand(dto.username(), dto.email(), dto.password()));

        return ApiResponse.success(message, null);
    }

}
