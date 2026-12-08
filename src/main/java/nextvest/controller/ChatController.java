package nextvest.controller;

import jakarta.validation.Valid;
import nextvest.dto.ChatRequest;
import nextvest.dto.ChatResponse;
import nextvest.dto.ChatUsageResponse;
import nextvest.security.AccessGuard;
import nextvest.service.AiChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AiChatService aiChatService;
    private final AccessGuard accessGuard;

    public ChatController(AiChatService aiChatService, AccessGuard accessGuard) {
        this.aiChatService = aiChatService;
        this.accessGuard = accessGuard;
    }

    @GetMapping("/user/{userId}/usage")
    public ResponseEntity<ChatUsageResponse> getUsage(@PathVariable Integer userId,
                                                      Authentication authentication) {
        accessGuard.checkOwnerOrAdmin(userId, authentication);
        return ResponseEntity.ok(aiChatService.getUsage(userId));
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<ChatResponse> ask(@PathVariable Integer userId,
                                            @Valid @RequestBody ChatRequest request,
                                            Authentication authentication) {
        accessGuard.checkOwnerOrAdmin(userId, authentication);
        return ResponseEntity.ok(aiChatService.ask(userId, request.message()));
    }
}
