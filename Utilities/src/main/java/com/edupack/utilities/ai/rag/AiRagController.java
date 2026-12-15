package com.edupack.utilities.ai.rag;

import com.edupack.commons.exceptions.InvalidRequestException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * AI document intelligence: upload documents, inspect the corpus, and ask
 * grounded questions with citations.
 *
 * <p>Read-only for consumers; ingestion endpoints are authenticated and the
 * security chain additionally requires the {@code UTILITIES:...} route
 * authority for non-admins.
 */
@RestController
@RequestMapping("/api/ai/rag")
@Validated
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AiRagController {

    private static final long STREAM_TIMEOUT_MS = 120_000L;
    private static final int STREAM_CHUNK_CHARS = 40;

    private final AiRagIngestionService ingestionService;
    private final AiRagAnswerService answerService;
    private final AiDocumentRepository documentRepository;
    private final AiDocumentAccessService accessService;

    @PostMapping("/documents")
    public AiDocument upload(@RequestParam("file") MultipartFile file,
                             @RequestParam(required = false) String title,
                             @RequestParam(required = false) String module,
                             @RequestParam(required = false) String visibility,
                             @RequestParam(required = false) String allowedRoles) {
        return ingestionService.ingest(file, title, module, visibility, allowedRoles);
    }

    @GetMapping("/documents")
    public List<AiDocument> documents(@RequestParam(required = false) String module,
                                      Authentication authentication) {
        List<AiDocument> documents = module == null || module.isBlank()
                ? documentRepository.findByDeletedFalseOrderByCreatedDateDesc()
                : documentRepository.findByDeletedFalseAndModuleOrderByCreatedDateDesc(module);
        return accessService.filterVisible(documents, authentication);
    }

    @PostMapping("/documents/{id}/reindex")
    public AiDocument reindex(@PathVariable Long id, Authentication authentication) {
        accessService.requireManage(requireDocument(id), authentication);
        return ingestionService.reindex(id);
    }

    @DeleteMapping("/documents/{id}")
    public void delete(@PathVariable Long id, Authentication authentication) {
        accessService.requireManage(requireDocument(id), authentication);
        ingestionService.softDelete(id);
    }

    @PostMapping("/ask")
    public AiRagAnswerService.RagAnswer ask(@Valid @RequestBody AiRagChatRequest request,
                                            Authentication authentication) {
        return answerService.ask(request.question(), request.module(), request.limit(), authentication);
    }

    /**
     * Server-sent events: citations first, then answer text, then a completion
     * event. Uses a managed default executor for the blocking provider call.
     */
    @PostMapping("/ask/stream")
    public SseEmitter askStream(@Valid @RequestBody AiRagChatRequest request,
                                Authentication authentication) {
        SseEmitter emitter = new SseEmitter(STREAM_TIMEOUT_MS);
        Authentication actor = authentication;
        CompletableFuture.runAsync(() -> {
            try {
                AiRagAnswerService.RagAnswer answer =
                        answerService.ask(request.question(), request.module(), request.limit(), actor);

                emitter.send(SseEmitter.event().name("citations").data(answer.citations()));

                String text = answer.answer();
                for (int start = 0; start < text.length(); start += STREAM_CHUNK_CHARS) {
                    int end = Math.min(text.length(), start + STREAM_CHUNK_CHARS);
                    emitter.send(SseEmitter.event().name("content")
                            .data(Map.of("text", text.substring(start, end))));
                }

                emitter.send(SseEmitter.event().name("done").data(Map.of(
                        "model", answer.model(),
                        "provider", answer.provider(),
                        "grounded", answer.grounded())));
                emitter.complete();
            } catch (Exception exception) {
                try {
                    emitter.send(SseEmitter.event().name("error").data(Map.of(
                            "message", exception.getMessage() == null
                                    ? "Answer generation failed." : exception.getMessage())));
                } catch (Exception ignored) {
                    // Client already disconnected.
                }
                emitter.completeWithError(exception);
            }
        });
        return emitter;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("ok", true, "documents", documentRepository.count());
    }

    private AiDocument requireDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Document not found: " + id));
    }
}
