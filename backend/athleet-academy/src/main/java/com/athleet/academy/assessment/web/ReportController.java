package com.athleet.academy.assessment.web;

import com.athleet.academy.assessment.dto.ReportDtos.HomeRequest;
import com.athleet.academy.assessment.dto.ReportDtos.Leaderboard;
import com.athleet.academy.assessment.dto.ReportDtos.NormParameter;
import com.athleet.academy.assessment.dto.ReportDtos.NormSheet;
import com.athleet.academy.assessment.dto.ReportDtos.NormsRequest;
import com.athleet.academy.assessment.dto.ReportDtos.Report;
import com.athleet.academy.assessment.dto.ReportDtos.ReportBlock;
import com.athleet.academy.assessment.service.LeaderboardService;
import com.athleet.academy.assessment.service.NormService;
import com.athleet.academy.assessment.service.ReportService;
import com.athleet.academy.common.AgeBand;
import com.athleet.academy.student.domain.Gender;
import com.athleet.core.common.paging.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/orgs/{orgId}/assessment")
@Tag(name = "Assessment reports and leaderboards")
public class ReportController {

    private final ReportService reports;
    private final LeaderboardService leaderboards;
    private final NormService norms;

    public ReportController(ReportService reports, LeaderboardService leaderboards, NormService norms) {
        this.reports = reports;
        this.leaderboards = leaderboards;
        this.norms = norms;
    }

    @Operation(summary = "Assessments with completed scores, with attendee and assessed counts")
    @GetMapping("/reports")
    public PageResponse<ReportBlock> list(@PathVariable UUID orgId,
                                          @RequestParam(required = false) @Size(max = 100) String search,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        return reports.list(orgId, search, page, size);
    }

    @Operation(summary = "The list of reports as CSV")
    @GetMapping("/reports/export")
    public ResponseEntity<byte[]> exportList(@PathVariable UUID orgId,
                                             @RequestParam(required = false) @Size(max = 100) String search) {
        return csv("assessment-reports.csv", reports.exportList(orgId, search));
    }

    @Operation(summary = "Every assessed student's results, with averages per parameter")
    @GetMapping("/reports/{assessmentId}")
    public Report report(@PathVariable UUID orgId, @PathVariable UUID assessmentId,
                         @RequestParam(required = false) UUID centerId,
                         @RequestParam(required = false) UUID batchId,
                         @RequestParam(required = false) @Size(max = 100) String search,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "25") int size) {
        return reports.report(orgId, assessmentId, centerId, batchId, search, page, size);
    }

    @Operation(summary = "An assessment's report as CSV")
    @GetMapping("/reports/{assessmentId}/export")
    public ResponseEntity<byte[]> export(@PathVariable UUID orgId, @PathVariable UUID assessmentId,
                                         @RequestParam(required = false) UUID centerId,
                                         @RequestParam(required = false) UUID batchId) {
        return csv("assessment-report.csv", reports.export(orgId, assessmentId, centerId, batchId));
    }

    @Operation(summary = "Add an assessment's leaderboard to the home page, or remove it")
    @PutMapping("/reports/{assessmentId}/home")
    public ReportBlock home(@PathVariable UUID orgId, @PathVariable UUID assessmentId,
                            @Valid @RequestBody HomeRequest request) {
        return reports.showOnHome(orgId, assessmentId, request.show());
    }

    @Operation(summary = "Students ranked on one parameter of an assessment")
    @GetMapping("/leaderboard")
    public Leaderboard leaderboard(@PathVariable UUID orgId, @RequestParam UUID assessmentId,
                                   @RequestParam UUID parameterId,
                                   @RequestParam(required = false) UUID centerId,
                                   @RequestParam(required = false) UUID batchId,
                                   @RequestParam(required = false) Gender gender,
                                   @RequestParam(required = false) AgeBand ageBand,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "25") int size) {
        return leaderboards.parameter(orgId, assessmentId, parameterId,
                new LeaderboardService.Group(centerId, batchId, gender, ageBand), page, size);
    }

    @Operation(summary = "Students ranked by the average of their percentiles")
    @GetMapping("/leaderboard/overall")
    public Leaderboard overall(@PathVariable UUID orgId, @RequestParam UUID assessmentId,
                               @RequestParam(required = false) UUID testId,
                               @RequestParam(required = false) UUID centerId,
                               @RequestParam(required = false) UUID batchId,
                               @RequestParam(required = false) Gender gender,
                               @RequestParam(required = false) AgeBand ageBand,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "25") int size) {
        return leaderboards.overall(orgId, assessmentId, testId,
                new LeaderboardService.Group(centerId, batchId, gender, ageBand), page, size);
    }

    @Operation(summary = "Norms of the parameters an assessment measures")
    @GetMapping("/reports/{assessmentId}/norms")
    public NormSheet norms(@PathVariable UUID orgId, @PathVariable UUID assessmentId) {
        return norms.forAssessment(orgId, assessmentId);
    }

    @Operation(summary = "Replace a parameter's norms (head office)")
    @PutMapping("/parameters/{parameterId}/norms")
    public NormParameter replaceNorms(@PathVariable UUID orgId, @PathVariable UUID parameterId,
                                      @Valid @RequestBody NormsRequest request) {
        return norms.replace(orgId, parameterId, request.bands());
    }

    private static ResponseEntity<byte[]> csv(String filename, byte[] body) {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(body);
    }
}
