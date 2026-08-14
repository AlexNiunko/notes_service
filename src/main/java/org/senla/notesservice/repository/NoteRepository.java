package org.senla.notesservice.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.senla.notesservice.entity.Note;

public interface NoteRepository {

        Note save(Note note);

        Optional<Note> findById(UUID id);

        List<Note> findAll();

        List<Note> findByTag(String tag);

        boolean deleteById(UUID id);

}
