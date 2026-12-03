package com.athleet.academy.cascade.web;

import com.athleet.academy.cascade.dto.CascadeDtos.CascadeOptions;
import com.athleet.academy.cascade.dto.CascadeDtos.CascadeRequest;
import com.athleet.academy.cascade.dto.CascadeDtos.CascadeResult;
import com.athleet.academy.cascade.dto.CascadeDtos.CascadeType;
import com.athleet.academy.cascade.service.CascadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/cascade")
@Tag(name = "Cascade activities")
public class CascadeController {

    private final CascadeService cascade;

    public CascadeController(CascadeService cascade) {
        this.cascade = cascade;
    }

    @Operation(summary = "What a primary academy can cascade of one type, and to which affiliates")
    @GetMapping("/options")
    public CascadeOptions options(@PathVariable UUID orgId, @RequestParam CascadeType type) {
        return cascade.options(orgId, type);
    }

    @Operation(summary = "Copy drills, categories or tests to affiliated academies (head office of the primary)")
    @PostMapping
    public CascadeResult cascade(@PathVariable UUID orgId, @Valid @RequestBody CascadeRequest request) {
        return cascade.cascade(orgId, request);
    }
}
