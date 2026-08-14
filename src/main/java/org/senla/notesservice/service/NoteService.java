package org.senla.notesservice.service;

import java.util.List;
import java.util.UUID;
import org.senla.notesservice.controller.dto.NoteCreationRequest;
import org.senla.notesservice.controller.dto.NoteCreationResponse;
import org.senla.notesservice.entity.Note;

public interface NoteService {

    NoteCreationResponse create(NoteCreationRequest request);

    Note getById(UUID id);

    List<Note> getAll();

    List<Note> getByTag(String tag);

    String deleteById(UUID id);
}
