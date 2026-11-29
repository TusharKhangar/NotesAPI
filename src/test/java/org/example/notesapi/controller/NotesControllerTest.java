package org.example.notesapi.controller;

import org.example.notesapi.filter.ApiKeyFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.example.notesapi.entity.Note;
import org.example.notesapi.records.NoteRequest;
import org.example.notesapi.service.NoteService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotesController.class)
@TestPropertySource(properties = "app.api-key=test-key")
public class NotesControllerTest {
    
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NoteService noteService;
    @Autowired
    private ApiKeyFilter apiKeyFilter;

    @Test
    public void testCreateNote() throws Exception {
        String noteJson = "{\"title\": \"Test Note\", \"content\": \"This is a test note.\"}";
        Note note = new Note();
        note.setTitle("Test Note");
        note.setContent("This is a test note.");
        when(noteService.saveNote(any(NoteRequest.class))).thenReturn(note);
        mockMvc.perform(post("/notes")
                        .header("X-API-KEY","test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(noteJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Note"))
                .andExpect(jsonPath("$.content").value("This is a test note."));
    }

    @Test
    public void createNote_blankTitle_returns400() throws Exception {
        String noteJson = "{\"title\": \"\", \"content\": \"This is a test note.\"}";
        mockMvc.perform(post("/notes")
                        .header("X-API-KEY","test-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(noteJson))
            .andDo(print())
                .andExpect(status().isBadRequest());
        verify(noteService, never()).saveNote(any(NoteRequest.class));
    }
}
