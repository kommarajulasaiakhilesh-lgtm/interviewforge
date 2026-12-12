package com.interviewforge.application;

import com.interviewforge.application.ApplicationDtos.CreateRequest;
import com.interviewforge.application.ApplicationDtos.PageResponse;
import com.interviewforge.application.ApplicationDtos.Response;
import com.interviewforge.application.ApplicationDtos.StageChangeRequest;
import com.interviewforge.application.ApplicationDtos.StageHistoryResponse;
import com.interviewforge.application.ApplicationDtos.UpdateRequest;
import com.interviewforge.auth.AppPrincipal;
import jakarta.validation.Valid;
import java.util.UUID;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {
    private final ApplicationService service;
    public ApplicationController(ApplicationService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response create(@AuthenticationPrincipal AppPrincipal principal, @Valid @RequestBody CreateRequest request) {
        return service.create(principal.userId(), request);
    }

    @GetMapping
    public PageResponse<Response> list(@AuthenticationPrincipal AppPrincipal principal,
            @RequestParam(required = false) ApplicationStage stage,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        page(page, size);
        return service.list(principal.userId(), stage, page, size);
    }

    @GetMapping("/{id}")
    public Response get(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID id) {
        return service.get(principal.userId(), id);
    }

    @PutMapping("/{id}")
    public Response update(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID id,
            @Valid @RequestBody UpdateRequest request) {
        return service.update(principal.userId(), id, request);
    }

    @GetMapping("/{id}/stage-history")
    public List<StageHistoryResponse> stageHistory(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID id) {
        return service.stageHistory(principal.userId(), id);
    }

    @org.springframework.web.bind.annotation.PatchMapping("/{id}/stage")
    public StageHistoryResponse changeStage(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID id,
            @Valid @RequestBody StageChangeRequest request) {
        return service.changeStage(principal.userId(), id, request.stage(), request.note());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID id) {
        service.delete(principal.userId(), id);
    }

    static void page(int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new IllegalArgumentException("page must be non-negative and size must be between 1 and 100.");
    }
}
