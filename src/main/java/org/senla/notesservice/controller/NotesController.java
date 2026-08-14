package org.senla.notesservice.controller;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.senla.notesservice.controller.dto.NoteCreationRequest;
import org.senla.notesservice.controller.dto.NoteCreationResponse;
import org.senla.notesservice.entity.Note;
import org.senla.notesservice.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NotesController {

    private final NoteService noteService;

    @GetMapping
    public List<Note> getAll(
            @RequestParam(required = false) String tag
    ) {
        if (tag == null) {
            return noteService.getAll();
        }

        return noteService.getByTag(tag);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteCreationResponse createNote(@RequestBody NoteCreationRequest request) {
        return noteService.create(request);

    }

    @DeleteMapping("/{id}")
    public String deleteNote(@PathVariable UUID id) {

        if (id == null) {
            throw new RuntimeException("Id can not be null");

        }
        return noteService.deleteById(id);

    }

}
