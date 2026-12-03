package com.athleet.academy.messaging.web;

import com.athleet.academy.expense.dto.ExpenseDtos.StaffOption;
import com.athleet.academy.messaging.dto.MessagingDtos.InboxMessageResponse;
import com.athleet.academy.messaging.dto.MessagingDtos.MessageCampaignResponse;
import com.athleet.academy.messaging.dto.MessagingDtos.MessageTemplateRequest;
import com.athleet.academy.messaging.dto.MessagingDtos.MessageTemplateResponse;
import com.athleet.academy.messaging.dto.MessagingDtos.SendMessageRequest;
import com.athleet.academy.messaging.dto.MessagingDtos.UnreadCountResponse;
import com.athleet.academy.messaging.service.MessagingService;
import com.athleet.core.common.paging.PageResponse;
import com.athleet.core.notification.domain.MessageChannel;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/messaging")
@Tag(name = "Messaging")
public class MessagingController {

    private final MessagingService service;

    public MessagingController(MessagingService service) {
        this.service = service;
    }

    @Operation(summary = "List inbox messages for the signed-in user")
    @GetMapping("/inbox")
    public PageResponse<InboxMessageResponse> inbox(@PathVariable UUID orgId,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        return service.inbox(orgId, page, size);
    }

    @Operation(summary = "Get unread inbox message count")
    @GetMapping("/unread-count")
    public UnreadCountResponse unreadCount(@PathVariable UUID orgId) {
        return service.unreadCount(orgId);
    }

    @Operation(summary = "Mark an inbox message as read")
    @PutMapping("/inbox/{recipientId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable UUID orgId, @PathVariable UUID recipientId) {
        service.markRead(orgId, recipientId);
    }

    @Operation(summary = "List sent message campaigns for the organization")
    @GetMapping("/campaigns")
    public PageResponse<MessageCampaignResponse> campaigns(@PathVariable UUID orgId,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        return service.campaigns(orgId, page, size);
    }

    @Operation(summary = "List active message templates")
    @GetMapping("/templates")
    public List<MessageTemplateResponse> templates(@PathVariable UUID orgId,
                                                   @RequestParam(required = false) MessageChannel channel) {
        return service.listTemplates(orgId, channel);
    }

    @Operation(summary = "Create a message template")
    @PostMapping("/templates")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageTemplateResponse createTemplate(@PathVariable UUID orgId,
                                                  @Valid @RequestBody MessageTemplateRequest req) {
        return service.createTemplate(orgId, req);
    }

    @Operation(summary = "Delete a message template")
    @DeleteMapping("/templates/{templateId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTemplate(@PathVariable UUID orgId, @PathVariable UUID templateId) {
        service.deleteTemplate(orgId, templateId);
    }

    @Operation(summary = "List the staff the caller may message")
    @GetMapping("/staff-options")
    public List<StaffOption> staffOptions(@PathVariable UUID orgId) {
        return service.staffOptions(orgId);
    }

    @Operation(summary = "Send a message via Email or SMS (placeholder sender)")
    @PostMapping("/send")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageCampaignResponse send(@PathVariable UUID orgId, @Valid @RequestBody SendMessageRequest req) {
        return service.send(orgId, req);
    }
}
