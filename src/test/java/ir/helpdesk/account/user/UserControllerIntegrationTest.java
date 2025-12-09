package ir.helpdesk.account.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import ir.helpdesk.account.user.dto.CreateUserRequest;
import ir.helpdesk.account.user.dto.UserView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    // -------------------------------
    //        THE TEST
    // -------------------------------
    @Test
    void createUser_and_fetchUser_success() throws Exception {

        // 1) Prepare request
        CreateUserRequest createReq = new CreateUserRequest("hadi.t", "Hadi Tayebi", "secretPass", Set.of("ADMIN", "AGENT"));

        String json = objectMapper.writeValueAsString(createReq);

        // 2) Call POST /user
        String responseBody = mockMvc.perform(post("/user").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        // Extract UID from body
        UUID userUid = objectMapper.readValue(responseBody, UUID.class);

        // 3) Call GET /user/{uid}
        String viewJson = mockMvc.perform(get("/user/" + userUid)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("hadi.t"))
                .andExpect(jsonPath("$.fullName").value("Hadi Tayebi"))
                .andReturn().getResponse().getContentAsString();

        // Convert JSON → UserView
        UserView view = objectMapper.readValue(viewJson, UserView.class);

        // Extra Assert
        assert view.getUsername().equals("hadi.t");
        assert view.getFullName().equals("Hadi Tayebi");
    }
}

