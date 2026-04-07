package com.protfolio.api.demo.task;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import com.protfolio.api.demo.security.JwtService;

@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class TaskControllerTest {
    
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private TaskRepository repository;

    @Test
    void getTask_return200() throws Exception {

        when(repository.findAll()).thenReturn(List.of(
            new Task("task1"),
            new Task("task2")
        ));

        mockMvc.perform(MockMvcRequestBuilders.get("/tasks"))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.content().contentTypeCompatibleWith("application/json"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(2))
            .andExpect(MockMvcResultMatchers.jsonPath("$[0].title").value("task1"))
            .andExpect(MockMvcResultMatchers.jsonPath("$[1].title").value("task2"));
    }

    @Test
    void getTask_return200_empty() throws Exception {

        when(repository.findAll()).thenReturn(List.of());

        mockMvc.perform(MockMvcRequestBuilders.get("/tasks"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                 .andExpect(MockMvcResultMatchers.content().contentTypeCompatibleWith("application/json"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(0));
    }

    @Test
    void postTask_return200() throws Exception {

        when(repository.save(any(Task.class))).thenReturn(new Task("task01_20260407"));

        mockMvc.perform(MockMvcRequestBuilders.post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":"task01_20260407"}
                """))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    void postTask_return400_titleIsEmpty() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":""}
                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void postTask_return400_titleIsBlank() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":" "}
                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void postTask_return400_titleIsNull() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":null}
                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

}
