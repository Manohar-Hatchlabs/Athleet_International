package com.athleet.academy.drill.web;

import com.athleet.academy.drill.dto.DrillDtos.CategoryRequest;
import com.athleet.academy.drill.dto.DrillDtos.CategoryResponse;
import com.athleet.academy.drill.service.ActivityCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/activity-categories")
@Tag(name = "Activity categories")
public class ActivityCategoryController {

    private final ActivityCategoryService categories;

    public ActivityCategoryController(ActivityCategoryService categories) {
        this.categories = categories;
    }

    @Operation(summary = "The category tree in reading order (any staff)")
    @GetMapping
    public List<CategoryResponse> list(@PathVariable UUID orgId) {
        return categories.list(orgId);
    }

    @Operation(summary = "Add a category (head office, Settings manage)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@PathVariable UUID orgId, @Valid @RequestBody CategoryRequest request) {
        return categories.create(orgId, request);
    }

    @Operation(summary = "Rename, move, re-scope or switch a category on or off (head office, Settings manage)")
    @PutMapping("/{categoryId}")
    public CategoryResponse update(@PathVariable UUID orgId, @PathVariable UUID categoryId,
                                   @Valid @RequestBody CategoryRequest request) {
        return categories.update(orgId, categoryId, request);
    }

    @Operation(summary = "Delete a category that has no sub-categories and no drills (head office, Settings manage)")
    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID orgId, @PathVariable UUID categoryId) {
        categories.delete(orgId, categoryId);
    }
}
