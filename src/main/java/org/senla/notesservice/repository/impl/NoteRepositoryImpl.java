package org.senla.notesservice.repository.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.senla.notesservice.entity.Note;
import org.senla.notesservice.repository.NoteRepository;
import org.springframework.stereotype.Repository;

@Repository
public class NoteRepositoryImpl implements NoteRepository {

    private final Map<UUID, Note> notes = new ConcurrentHashMap<>();

    @Override
    public Note save(Note note) {
        notes.put(note.getId(), note);
        return note;
    }

    @Override
    public Optional<Note> findById(UUID id) {
        return Optional.ofNullable(notes.get(id));
    }

    @Override
    public List<Note> findAll() {
        return new ArrayList<>(notes.values());
    }

    @Override
    public List<Note> findByTag(String tag) {
        return notes.values().stream()
                .filter(note -> note.getTags().contains(tag))
                .toList();
    }

    @Override
    public boolean deleteById(UUID id) {
        return notes.remove(id) != null;
    }


}
