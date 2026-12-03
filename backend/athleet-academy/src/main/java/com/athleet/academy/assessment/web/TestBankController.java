package com.athleet.academy.assessment.web;

import com.athleet.academy.assessment.domain.TestStatus;
import com.athleet.academy.assessment.dto.AssessmentDtos.OrderRequest;
import com.athleet.academy.assessment.dto.AssessmentDtos.ParameterRequest;
import com.athleet.academy.assessment.dto.AssessmentDtos.ParameterResponse;
import com.athleet.academy.assessment.dto.AssessmentDtos.TestDetail;
import com.athleet.academy.assessment.dto.AssessmentDtos.TestRequest;
import com.athleet.academy.assessment.dto.AssessmentDtos.TestSummary;
import com.athleet.academy.assessment.service.TestBankService;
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

import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/orgs/{orgId}/assessment")
@Tag(name = "Assessment test bank")
public class TestBankController {

    private final TestBankService testBank;

    public TestBankController(TestBankService testBank) {
        this.testBank = testBank;
    }

    @Operation(summary = "List the tests of the test bank")
    @GetMapping("/tests")
    public PageResponse<TestSummary> list(@PathVariable UUID orgId,
                                          @RequestParam(required = false) TestStatus status,
                                          @RequestParam(required = false) @Size(max = 100) String search,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        return testBank.list(orgId, status, search, page, size);
    }

    @Operation(summary = "A test with its parameters in order")
    @GetMapping("/tests/{testId}")
    public TestDetail get(@PathVariable UUID orgId, @PathVariable UUID testId) {
        return testBank.get(orgId, testId);
    }

    @Operation(summary = "Create a test (head office)")
    @PostMapping("/tests")
    @ResponseStatus(HttpStatus.CREATED)
    public TestDetail create(@PathVariable UUID orgId, @Valid @RequestBody TestRequest request) {
        return testBank.create(orgId, request);
    }

    @Operation(summary = "Change a test's name, description or status (head office)")
    @PutMapping("/tests/{testId}")
    public TestDetail update(@PathVariable UUID orgId, @PathVariable UUID testId,
                             @Valid @RequestBody TestRequest request) {
        return testBank.update(orgId, testId, request);
    }

    @Operation(summary = "Delete a test and its parameters (head office)")
    @DeleteMapping("/tests/{testId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID orgId, @PathVariable UUID testId) {
        testBank.delete(orgId, testId);
    }

    @Operation(summary = "Add the sample Health-Related Fitness Test (head office)")
    @PostMapping("/tests/sample")
    @ResponseStatus(HttpStatus.CREATED)
    public TestDetail addSample(@PathVariable UUID orgId) {
        return testBank.addSample(orgId);
    }

    @Operation(summary = "Add a parameter to a test (head office)")
    @PostMapping("/tests/{testId}/parameters")
    @ResponseStatus(HttpStatus.CREATED)
    public ParameterResponse addParameter(@PathVariable UUID orgId, @PathVariable UUID testId,
                                          @Valid @RequestBody ParameterRequest request) {
        return testBank.addParameter(orgId, testId, request);
    }

    @Operation(summary = "Change a parameter (head office)")
    @PutMapping("/tests/{testId}/parameters/{parameterId}")
    public ParameterResponse updateParameter(@PathVariable UUID orgId, @PathVariable UUID testId,
                                             @PathVariable UUID parameterId,
                                             @Valid @RequestBody ParameterRequest request) {
        return testBank.updateParameter(orgId, testId, parameterId, request);
    }

    @Operation(summary = "Delete a parameter (head office)")
    @DeleteMapping("/tests/{testId}/parameters/{parameterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteParameter(@PathVariable UUID orgId, @PathVariable UUID testId,
                                @PathVariable UUID parameterId) {
        testBank.deleteParameter(orgId, testId, parameterId);
    }

    @Operation(summary = "Put a test's parameters in a new order (head office)")
    @PutMapping("/tests/{testId}/parameters/order")
    public TestDetail reorder(@PathVariable UUID orgId, @PathVariable UUID testId,
                              @Valid @RequestBody OrderRequest request) {
        return testBank.reorder(orgId, testId, request.parameterIds());
    }

    @Operation(summary = "Area names already used, for autocomplete")
    @GetMapping("/areas")
    public List<String> areas(@PathVariable UUID orgId,
                              @RequestParam(required = false) @Size(max = 60) String search) {
        return testBank.areas(orgId, search);
    }
}
