package com.trendpilot.backend;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TrendControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsHealth() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.service").value("hasta-shilpa-backend"));
    }

    @Test
    void returnsTrends() throws Exception {
        mockMvc.perform(get("/api/trends"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trends", hasSize(6)));
    }

    @Test
    void answersWithoutExternalAiKey() throws Exception {
        mockMvc.perform(post("/api/assistant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "What AI trend should I follow?",
                                  "interests": ["ai", "business"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").isNotEmpty())
                .andExpect(jsonPath("$.relatedTrends").isArray());
    }

    @Test
    void createsAndDeletesTrend() throws Exception {
        mockMvc.perform(post("/api/trends")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Community Repair Markets",
                                  "category": "Sustainability",
                                  "summary": "Local repair and resale events are growing as buyers seek durable products.",
                                  "momentum": 73,
                                  "timeframe": "6 to 18 months",
                                  "opportunity": "Offer repair kits, care guides, and in-person service days."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title").value("Community Repair Markets"));

        mockMvc.perform(delete("/api/trends/community-repair-markets"))
                .andExpect(status().isNoContent());
    }

    @Test
    void returnsCraftDashboard() throws Exception {
        mockMvc.perform(get("/api/craft/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.designs", hasSize(3)))
                .andExpect(jsonPath("$.designs[0].title").isNotEmpty());
    }

    @Test
    void returnsAndGeneratesFurniturePlans() throws Exception {
        mockMvc.perform(get("/api/craft/furniture-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].materialRequirement").isNotEmpty())
                .andExpect(jsonPath("$[0].blueprint").isNotEmpty());

        mockMvc.perform(post("/api/craft/furniture-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "prompt": "modern bamboo coffee table with traditional cane pattern",
                                  "localMaterialBudget": 1800,
                                  "hourlyRate": 150,
                                  "profitMarginPercent": 35
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("modern bamboo coffee table with trad"))
                .andExpect(jsonPath("$.makingCost").value(3300.0))
                .andExpect(jsonPath("$.expectedProfit").value(1155.0));
    }

    @Test
    void savesAndDeletesFurnitureDesign() throws Exception {
        String created = mockMvc.perform(post("/api/craft/furniture-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "prompt": "bamboo storage bench",
                                  "localMaterialBudget": 1600,
                                  "hourlyRate": 120,
                                  "profitMarginPercent": 30
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String planId = created.replaceAll(".*\\\"id\\\":(\\d+).*", "$1");
        String saved = mockMvc.perform(post("/api/craft/saved-designs/" + planId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sourcePlanId").value(Integer.parseInt(planId)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String savedId = saved.replaceAll(".*\\\"id\\\":(\\d+).*", "$1");
        mockMvc.perform(get("/api/craft/saved-designs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("bamboo storage bench"));

        mockMvc.perform(delete("/api/craft/saved-designs/" + savedId))
                .andExpect(status().isNoContent());
    }

    @Test
    void createsMaterialBatchAndSuggestsPrice() throws Exception {
        mockMvc.perform(post("/api/craft/materials")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productName": "Bamboo Laptop Stand batch",
                                  "bambooPoles": 4,
                                  "caneBundles": 1,
                                  "materialCost": 320,
                                  "hoursWorked": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productName").value("Bamboo Laptop Stand batch"));

        mockMvc.perform(post("/api/craft/price-suggestion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "materialCost": 320,
                                  "hoursWorked": 5,
                                  "hourlyRate": 120,
                                  "marginPercent": 25
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestedPrice").value(1150.0));
    }

    @Test
    void createsAndDeletesMarketplaceListing() throws Exception {
        String response = mockMvc.perform(post("/api/craft/marketplace")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Modern Cane Lamp Shade",
                                  "description": "Handwoven shade for urban homes.",
                                  "price": 1450
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = response.replaceAll(".*\\\"id\\\":(\\d+).*", "$1");
        mockMvc.perform(delete("/api/craft/marketplace/" + id))
                .andExpect(status().isNoContent());
    }
}
