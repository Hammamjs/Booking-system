package com.app.booking.modules.user.presentation.controller;

import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.core.infrastructure.web.ApiRoutes;
import com.app.booking.core.infrastructure.web.response.ApiResponse;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.application.facade.UserFacade;
import com.app.booking.modules.user.presentation.dto.CreateUserRequest;
import com.app.booking.modules.user.presentation.dto.UpdateUserRequest;
import com.app.booking.modules.user.presentation.dto.UserSearchRequest;
import com.app.booking.modules.user.presentation.mapper.UserRequestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(ApiRoutes.USERS)
public class UserController {
    private final UserFacade facade;
    private final UserRequestMapper mapper;


    public UserController(UserFacade facade, UserRequestMapper mapper) {
        this.facade = facade;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResult<UserResult>>> getUsers(@Valid @ModelAttribute UserSearchRequest request) {
        var query = mapper.toSearchQuery(request);
        var results = this.facade.findAll(query);
        return ResponseEntity.ok(
                ApiResponse.success("Users retrieved successfully", results)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResult>> create(@Valid @RequestBody CreateUserRequest request) {

        var result = this.facade.create(this.mapper.toCreateCommand(request));

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("User created successfully", result)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResult>> getById(@PathVariable UUID id) {
        var result = this.facade.findById(id);
        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResult>> update(@PathVariable UUID id, @RequestBody UpdateUserRequest request) {
        var result = this.facade.updateById(this.mapper.toUpdateCommand(id, request));
        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        this.facade.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
