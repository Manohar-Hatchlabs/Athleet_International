package com.athleet.academy.drill.web;

import com.athleet.academy.drill.domain.DrillStatus;
import com.athleet.academy.drill.dto.DrillDtos.DrillDetail;
import com.athleet.academy.drill.dto.DrillDtos.DrillRequest;
import com.athleet.academy.drill.dto.DrillDtos.DrillSummary;
import com.athleet.academy.drill.service.DrillService;
import com.athleet.core.common.paging.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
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

import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/orgs/{orgId}/coaching-drills")
@Tag(name = "Coaching drills")
public class DrillController {

    private final DrillService drills;

    public DrillController(DrillService drills) {
        this.drills = drills;
    }

    @Operation(summary = "Drills, filtered by status, category (with its sub-categories) and search")
    @GetMapping
    public PageResponse<DrillSummary> list(@PathVariable UUID orgId,
                                           @RequestParam(required = false) DrillStatus status,
                                           @RequestParam(required = false) UUID categoryId,
                                           @RequestParam(required = false) @Size(max = 100) String search,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "12") int size) {
        return drills.list(orgId, status, categoryId, search, page, size);
    }

    @Operation(summary = "One drill with signed links to its pictures")
    @GetMapping("/{drillId}")
    public DrillDetail get(@PathVariable UUID orgId, @PathVariable UUID drillId) {
        return drills.get(orgId, drillId);
    }

    @Operation(summary = "Create a drill (head office). Upload pictures first with purpose DRILL_MEDIA.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DrillDetail create(@PathVariable UUID orgId, @Valid @RequestBody DrillRequest request) {
        return drills.create(orgId, request);
    }

    @Operation(summary = "Change a drill (head office)")
    @PutMapping("/{drillId}")
    public DrillDetail update(@PathVariable UUID orgId, @PathVariable UUID drillId,
                              @Valid @RequestBody DrillRequest request) {
        return drills.update(orgId, drillId, request);
    }

    @Operation(summary = "Delete a drill (head office)")
    @DeleteMapping("/{drillId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID orgId, @PathVariable UUID drillId) {
        drills.delete(orgId, drillId);
    }
}
