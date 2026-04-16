package com.agenttallybook.controller;

import com.agenttallybook.common.ApiResponse;
import com.agenttallybook.dto.NoteRequest;
import com.agenttallybook.dto.NoteResponse;
import com.agenttallybook.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public ApiResponse<List<NoteResponse>> list(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Long tagId) {
        return ApiResponse.ok(noteService.list(keyword, tagId));
    }

    @GetMapping("/{id}")
    public ApiResponse<NoteResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(noteService.get(id));
    }

    @PostMapping
    public ApiResponse<NoteResponse> create(@Valid @RequestBody NoteRequest request) {
        return ApiResponse.ok(noteService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<NoteResponse> update(@PathVariable Long id, @Valid @RequestBody NoteRequest request) {
        return ApiResponse.ok(noteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        noteService.delete(id);
        return ApiResponse.ok(null);
    }
}
