package org.senla.notesservice.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.senla.notesservice.controller.dto.NoteCreationRequest;
import org.senla.notesservice.controller.dto.NoteCreationResponse;
import org.senla.notesservice.entity.Note;
import org.senla.notesservice.repository.NoteRepository;
import org.senla.notesservice.service.NoteService;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    public static final String NOT_FOUND = "Note with id - %s is not found";
    private final NoteRepository noteRepository;

    @Override
    public NoteCreationResponse create(NoteCreationRequest request) {

        Note note = noteRepository.save(new Note(
                UUID.randomUUID(),
                request.title(),
                request.content(),
                LocalDateTime.now(),
                request.tags() == null ? Set.of() : request.tags()
        ));

        return new NoteCreationResponse(note.getId(), note.getCreatedAt());
    }


    @Override
    public Note getById(UUID id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(String.format(NOT_FOUND, id)));
    }

    @Override
    public List<Note> getAll() {
        return noteRepository.findAll();
    }

    @Override
    public List<Note> getByTag(String tag) {
        return noteRepository.findByTag(tag);
    }

    @Override
    public String deleteById(UUID id) {

        boolean result = noteRepository.deleteById(noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(String.format(NOT_FOUND, id))).getId());

        return result
                ? "Successfully deleted"
                : "Failed to delete note with id: " + id;
    }
}
