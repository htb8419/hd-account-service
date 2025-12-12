package ir.helpdesk.account.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import ir.helpdesk.account.common.dynamicquery.model.*;
import ir.helpdesk.account.user.dto.CreateUserRequest;
import ir.helpdesk.account.user.dto.UserInfo;
import ir.helpdesk.account.user.dto.UserView;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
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

        // Convert JSON → userInfo
        UserInfo userInfo = objectMapper.readValue(viewJson, UserInfo.class);

        // Extra Assert
        Assertions.assertThat(userInfo).isNotNull();
        Assertions.assertThat(userInfo.username())
                .isNotEmpty()
                .isEqualTo("hadi.t");
        Assertions.assertThat(userInfo.fullName())
                .isNotEmpty()
                .isEqualTo("Hadi Tayebi");
        Assertions.assertThat(userInfo.enabled()).isTrue();
    }
    @Autowired
    private UserFixtures userFixtures;
    @Test
    public void givenUsers_whenFetchUsers_thenSuccess() throws Exception {
        userFixtures.deleteAllUsers();
        for (int i=0; i<10; i++) {
            userFixtures.createUser("user-"+i,"fullName-"+i, Collections.singleton("EXPERT"));
        }
        FilterClause filter = FilterClause.builder().field("username").value("user-6")
                .operator(Operator.EQ).build();
       FilterClause root = FilterClause.builder().logic(Logic.AND).filters(List.of(filter)).build();
        DataListRequest dataListRequest= DataListRequest.builder()
                .filter(root)
                .sorts(List.of(SortClause.builder().field("username").build()))
                .take(5)
                .skip(0)
                .build();
        String content=objectMapper.writeValueAsString(dataListRequest);
        mockMvc.perform(post("/user/list" )
                        .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.data[0].fullName").value("fullName-6"))
                .andReturn().getResponse().getContentAsString();
    }
}

