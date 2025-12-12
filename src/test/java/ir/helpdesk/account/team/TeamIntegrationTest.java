package ir.helpdesk.account.team;

import com.fasterxml.jackson.databind.ObjectMapper;
import ir.helpdesk.account.common.dynamicquery.model.*;
import ir.helpdesk.account.team.entity.Team;
import ir.helpdesk.account.team.service.TeamRepository;
import ir.helpdesk.account.team.service.TeamService;
import ir.helpdesk.account.tenant.entity.Tenant;
import ir.helpdesk.account.tenant.service.TenantRepository;
import ir.helpdesk.account.tenant.service.TenantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TeamIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TeamService teamService;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void testTeamListFiltering() throws Exception {

        // ایجاد تیم‌ها
        createTeam("Ops-Team-1");
        createTeam("Support-Team-1");
        createTeam("Dev-Team-1");

        FilterClause filter = FilterClause.builder().build();
                /* FilterClause.builder().field("name").value("dev")
                .operator(Operator.STARTS_WITH).ignoreCase(true)
                .build()*/;
        FilterClause root = FilterClause.builder().logic(Logic.AND).filters(List.of()).build();
        var dataListRequest= DataListRequest.builder()
                .filter(root)
                .sorts(List.of(SortClause.builder().field("id").dir("asc").build()))
                .skip(0)
                .take(10)
                .build();

        var json = objectMapper.writeValueAsString(dataListRequest);

        // فراخوانی REST API
        var mvcResult = mockMvc.perform(
                        post("/team/list")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].name").value("Ops-Team-1"))
                .andReturn();

        // بررسی محتوای واقعی
        String response = mvcResult.getResponse().getContentAsString();
        var parsed = objectMapper.readTree(response);

        var items = parsed.get("data");
        assertThat(items.get(0).get("name").asText()).isEqualTo("Ops-Team-1");
    }


    private UUID createTeam(String name) {
       return teamService.createTeam(name);
    }
}
