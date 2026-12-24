package com.example.annotations.book;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository repository;

    @BeforeEach
    void clearBooks() {
        repository.deleteAll();
    }

    @Test
    void createsAndReadsBook() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Dune","author":"Frank Herbert","isbn":"9780441013593"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Dune"));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isbn").value("9780441013593"));
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" ","author":"Frank Herbert","isbn":"9780441013593"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/books"));
    }

    @Test
    void patchesOnlyTheBookTitle() throws Exception {
        Book book = repository.save(new Book("Dune", "Frank Herbert", "9780441013593"));

        mockMvc.perform(patch("/api/books/{id}/title", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Dune Messiah"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune Messiah"))
                .andExpect(jsonPath("$.author").value("Frank Herbert"));
    }

    @Test
    void usesQualifierToSelectUppercaseFormatter() throws Exception {
        mockMvc.perform(get("/api/demo/format").param("text", "hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("HELLO"));
    }

    @Test
    void bindsConfigurationPropertiesAndUsesPrimaryBean() throws Exception {
        mockMvc.perform(get("/api/demo/format/default").param("text", "hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("hello"));

        mockMvc.perform(get("/api/demo/configuration"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.welcomeMessage").value("Welcome to the book catalog"))
                .andExpect(jsonPath("$.maxPageSize").value(100));
    }
}
