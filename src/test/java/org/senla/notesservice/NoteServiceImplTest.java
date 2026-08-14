package org.senla.notesservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.senla.notesservice.controller.dto.NoteCreationRequest;
import org.senla.notesservice.controller.dto.NoteCreationResponse;
import org.senla.notesservice.entity.Note;
import org.senla.notesservice.repository.NoteRepository;
import org.senla.notesservice.service.impl.NoteServiceImpl;

@ExtendWith(MockitoExtension.class)
class NoteServiceImplTest {

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private NoteServiceImpl noteService;

    @Test
    void create_shouldSaveNoteAndReturnResponse() {
        // given
        NoteCreationRequest request = new NoteCreationRequest(
                "Подготовка к интервью",
                "Повторить Spring Boot",
                Set.of("WORK")
        );

        UUID savedId = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.of(2026, 8, 14, 14, 0);

        Note savedNote = new Note(
                savedId,
                request.title(),
                request.content(),
                createdAt,
                request.tags()
        );

        when(noteRepository.save(any(Note.class))).thenReturn(savedNote);

        // when
        NoteCreationResponse response = noteService.create(request);

        // then
        assertNotNull(response);
        assertEquals(savedId, response.noteId());
        assertEquals(createdAt, response.createdAt());

        ArgumentCaptor<Note> noteCaptor = ArgumentCaptor.forClass(Note.class);
        verify(noteRepository).save(noteCaptor.capture());

        Note noteForSave = noteCaptor.getValue();
        assertNotNull(noteForSave.getId());
        assertEquals(request.title(), noteForSave.getTitle());
        assertEquals(request.content(), noteForSave.getContent());
        assertEquals(request.tags(), noteForSave.getTags());
        assertNotNull(noteForSave.getCreatedAt());
    }

    @Test
    void getById_shouldReturnNote_whenNoteExists() {
        // given
        UUID id = UUID.randomUUID();

        Note expectedNote = new Note(
                id,
                "Рабочая заметка",
                "Описание задачи",
                LocalDateTime.of(2026, 8, 14, 12, 0),
                Set.of("WORK")
        );

        when(noteRepository.findById(id)).thenReturn(Optional.of(expectedNote));

        // when
        Note actualNote = noteService.getById(id);

        // then
        assertEquals(expectedNote, actualNote);
        verify(noteRepository).findById(id);
    }

    @Test
    void getById_shouldThrowException_whenNoteDoesNotExist() {
        // given
        UUID id = UUID.randomUUID();
        when(noteRepository.findById(id)).thenReturn(Optional.empty());

        // when
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> noteService.getById(id)
        );

        // then
        assertEquals(
                String.format(NoteServiceImpl.NOT_FOUND, id),
                exception.getMessage()
        );

        verify(noteRepository).findById(id);
    }

    @Test
    void getAll_shouldReturnNotesFromRepository() {
        // given
        Note firstNote = new Note(
                UUID.randomUUID(),
                "Первая заметка",
                "Первое содержание",
                LocalDateTime.of(2026, 8, 14, 10, 0),
                Set.of("WORK")
        );

        Note secondNote = new Note(
                UUID.randomUUID(),
                "Вторая заметка",
                "Второе содержание",
                LocalDateTime.of(2026, 8, 14, 11, 0),
                Set.of("WORK")
        );

        List<Note> expectedNotes = List.of(firstNote, secondNote);
        when(noteRepository.findAll()).thenReturn(expectedNotes);

        // when
        List<Note> actualNotes = noteService.getAll();

        // then
        assertEquals(expectedNotes, actualNotes);
        assertEquals(2, actualNotes.size());
        verify(noteRepository).findAll();
    }

    @Test
    void getByTag_shouldReturnNotesFromRepository() {
        // given
        String tag = "WORK";

        Note note = new Note(
                UUID.randomUUID(),
                "Заметка по работе",
                "Сделать REST API",
                LocalDateTime.of(2026, 8, 14, 12, 30),
                Set.of("WORK")
        );

        List<Note> expectedNotes = List.of(note);
        when(noteRepository.findByTag(tag)).thenReturn(expectedNotes);

        // when
        List<Note> actualNotes = noteService.getByTag(tag);

        // then
        assertEquals(expectedNotes, actualNotes);
        verify(noteRepository).findByTag(tag);
    }

    @Test
    void deleteById_shouldReturnSuccessMessage_whenNoteExistsAndDeleted() {
        // given
        UUID id = UUID.randomUUID();

        Note note = new Note(
                id,
                "Удаляемая заметка",
                "Содержание",
                LocalDateTime.of(2026, 8, 14, 13, 0),
                Set.of("WORK")
        );

        when(noteRepository.findById(id)).thenReturn(Optional.of(note));
        when(noteRepository.deleteById(id)).thenReturn(true);

        // when
        String result = noteService.deleteById(id);

        // then
        assertEquals("Successfully deleted", result);
        verify(noteRepository).findById(id);
        verify(noteRepository).deleteById(id);
    }

    @Test
    void deleteById_shouldReturnFailureMessage_whenRepositoryDoesNotDelete() {
        // given
        UUID id = UUID.randomUUID();

        Note note = new Note(
                id,
                "Заметка",
                "Содержание",
                LocalDateTime.of(2026, 8, 14, 13, 0),
                Set.of("WORK")
        );

        when(noteRepository.findById(id)).thenReturn(Optional.of(note));
        when(noteRepository.deleteById(id)).thenReturn(false);

        // when
        String result = noteService.deleteById(id);

        // then
        assertEquals("Failed to delete note with id: " + id, result);
        verify(noteRepository).findById(id);
        verify(noteRepository).deleteById(id);
    }

    @Test
    void deleteById_shouldThrowException_whenNoteDoesNotExist() {
        // given
        UUID id = UUID.randomUUID();
        when(noteRepository.findById(id)).thenReturn(Optional.empty());

        // when
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> noteService.deleteById(id)
        );

        // then
        assertEquals(
                String.format(NoteServiceImpl.NOT_FOUND, id),
                exception.getMessage()
        );

        verify(noteRepository).findById(id);
    }
}