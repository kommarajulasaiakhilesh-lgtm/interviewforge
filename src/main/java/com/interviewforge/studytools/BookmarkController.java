package com.interviewforge.studytools;

import com.interviewforge.auth.AppPrincipal;
import com.interviewforge.studytools.BookmarkDtos.AddQuestionRequest;
import com.interviewforge.studytools.BookmarkDtos.BookmarkResponse;
import com.interviewforge.studytools.BookmarkDtos.ListSummary;
import com.interviewforge.studytools.BookmarkDtos.NameRequest;
import com.interviewforge.studytools.BookmarkDtos.NoteRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bookmark-lists")
public class BookmarkController {
    private final BookmarkService service;
    public BookmarkController(BookmarkService service) { this.service = service; }

    @GetMapping
    public List<ListSummary> list(@AuthenticationPrincipal AppPrincipal principal) {
        return service.listLists(principal.userId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListSummary create(@AuthenticationPrincipal AppPrincipal principal, @Valid @RequestBody NameRequest request) {
        return service.createList(principal.userId(), request.name());
    }

    @PatchMapping("/{listId}")
    public ListSummary rename(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID listId,
            @Valid @RequestBody NameRequest request) {
        return service.rename(principal.userId(), listId, request.name());
    }

    @DeleteMapping("/{listId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID listId) {
        service.deleteList(principal.userId(), listId);
    }

    @GetMapping("/{listId}/questions")
    public List<BookmarkResponse> questions(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID listId) {
        return service.getQuestions(principal.userId(), listId);
    }

    @PostMapping("/{listId}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public BookmarkResponse addQuestion(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID listId,
            @Valid @RequestBody AddQuestionRequest request) {
        return service.addQuestion(principal.userId(), listId, request.questionId(), request.privateNote());
    }

    @PatchMapping("/{listId}/questions/{questionId}")
    public BookmarkResponse updateNote(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID listId,
            @PathVariable UUID questionId, @Valid @RequestBody NoteRequest request) {
        return service.updateNote(principal.userId(), listId, questionId, request.privateNote());
    }

    @DeleteMapping("/{listId}/questions/{questionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeQuestion(@AuthenticationPrincipal AppPrincipal principal, @PathVariable UUID listId,
            @PathVariable UUID questionId) {
        service.removeQuestion(principal.userId(), listId, questionId);
    }
}
