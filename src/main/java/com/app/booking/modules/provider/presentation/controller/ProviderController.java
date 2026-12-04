package com.app.booking.modules.provider.presentation.controller;

import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.core.infrastructure.web.ApiRoutes;
import com.app.booking.core.infrastructure.web.response.ApiResponse;
import com.app.booking.modules.provider.application.facade.ProviderFacade;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
import com.app.booking.modules.provider.presentation.dto.CreateProviderRequest;
import com.app.booking.modules.provider.presentation.dto.MarkApprovedRequest;
import com.app.booking.modules.provider.presentation.dto.ProviderQueryRequest;
import com.app.booking.modules.provider.presentation.dto.UpdateProviderRequest;
import com.app.booking.modules.provider.presentation.mapper.ProviderRequestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.http.HttpStatusCode;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping(ApiRoutes.PROVIDER)
@RequiredArgsConstructor
public class ProviderController {
    private final ProviderRequestMapper mapper;
    private final ProviderFacade facade;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProviderResult>> create(@Valid @ModelAttribute CreateProviderRequest request) throws IOException {
        var result = facade.create(mapper.toCreateCommand(request));

        return ResponseEntity.status(HttpStatusCode.CREATED).body(
                ApiResponse.success(result)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResult<ProviderResult>>> findAll(@Valid @ModelAttribute ProviderQueryRequest request) {
        var query = mapper.toSearchQuery(request);
        var result = facade.findAll(query);
        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }

    @PatchMapping(value = "/update-provider", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProviderResult>> update(@ModelAttribute UpdateProviderRequest request) {
        var command = mapper.toUpdateProviderCommand(request);
        var result = facade.updateProvider(command);
        return ResponseEntity.ok(
                ApiResponse.success("Data updated successfully", result)
        );
    }

    @PatchMapping("/mark-approved")
    public ResponseEntity<ApiResponse<ProviderResult>> markApproved(@Valid @RequestBody MarkApprovedRequest request) {
        var result = facade.markProviderAsApproved(mapper.toMarkProviderCommand(request));

        return ResponseEntity.ok(
                ApiResponse.success("Provider mark as approved", result)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Valid @PathVariable("id") UUID id) {
        facade.delete(new ProviderId(id));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteOwnerId() {
        facade.deleteByOwnerId();
        return ResponseEntity.noContent().build();
    }


}
