package com.smartcommunity.platform;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcommunity.platform.user.CommunityUser;
import com.smartcommunity.platform.user.CommunityUserRepository;
import com.smartcommunity.platform.user.UserApprovalStatus;
import com.smartcommunity.platform.user.UserRole;
import java.time.LocalDate;
import java.util.Iterator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CommunityUserRepository communityUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldLoginSuccessfully() throws Exception {
        mockMvc.perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"admin\",\"password\":\"admin123\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.data.user.role").value("ADMIN"));
    }

    @Test
    void shouldRequireAdminApprovalBeforeRegisteredUserCanLogin() throws Exception {
        String username = "owner-register-" + System.currentTimeMillis();

        MvcResult registerResult = mockMvc.perform(
                post("/api/auth/register/owner")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{"
                        + "\"username\":\"" + username + "\","
                        + "\"password\":\"owner123\","
                        + "\"displayName\":\"新业主\","
                        + "\"phone\":\"13800008888\","
                        + "\"linkedPropertyCode\":\"A-1-101\""
                        + "}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.approvalStatus").value("PENDING"))
            .andReturn();

        long registrationId = readJson(registerResult).path("data").path("id").asLong();

        mockMvc.perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"" + username + "\",\"password\":\"owner123\"}")
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("账号已提交注册申请，待管理员审核通过后才能登录"));

        String adminToken = loginAndGetToken("admin", "admin123");

        mockMvc.perform(
                post("/api/admin/user-registrations/{id}/approve", registrationId)
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"remark\":\"信息核验通过\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.approvalStatus").value("APPROVED"))
            .andExpect(jsonPath("$.data.enabled").value(true));

        mockMvc.perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"" + username + "\",\"password\":\"owner123\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.user.username").value(username))
            .andExpect(jsonPath("$.data.user.role").value("OWNER"));

        CommunityUser saved = communityUserRepository.findByUsername(username).orElseThrow();
        assertThat(saved.getApprovalStatus()).isEqualTo(UserApprovalStatus.APPROVED);
    }

    @Test
    void shouldReturnCorsHeadersForLocalhostOrigin() throws Exception {
        mockMvc.perform(
                options("/api/auth/login")
                    .header("Origin", "http://localhost:5173")
                    .header("Access-Control-Request-Method", "POST")
            )
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void shouldAccessOwnerHomeAfterLogin() throws Exception {
        String token = loginAndGetToken("owner01", "owner123");

        mockMvc.perform(
                get("/api/owner/home")
                    .header("Authorization", "Bearer " + token)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.property.propertyCode").value("A-1-101"))
            .andExpect(jsonPath("$.data.residents").isArray())
            .andExpect(jsonPath("$.data.latestNotices").isArray())
            .andExpect(jsonPath("$.data.unpaidBillCount").isNumber());
    }

    @Test
    void shouldSupportPropertyAndResidentCrudFlow() throws Exception {
        String adminToken = loginAndGetToken("admin", "admin123");
        String propertyCode = "T-" + System.currentTimeMillis();

        MvcResult propertyResult = mockMvc.perform(
                post("/api/admin/properties")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{"
                        + "\"propertyCode\":\"" + propertyCode + "\","
                        + "\"buildingName\":\"测试楼\","
                        + "\"unitNo\":\"3单元\","
                        + "\"roomNo\":\"301\","
                        + "\"area\":88.6,"
                        + "\"ownerName\":\"测试业主\","
                        + "\"ownerPhone\":\"13900001111\","
                        + "\"status\":\"VACANT\""
                        + "}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.propertyCode").value(propertyCode))
            .andReturn();

        long propertyId = readJson(propertyResult).path("data").path("id").asLong();

        MvcResult residentResult = mockMvc.perform(
                post("/api/admin/residents")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{"
                        + "\"propertyCode\":\"" + propertyCode + "\","
                        + "\"residentName\":\"测试住户\","
                        + "\"phone\":\"13900002222\","
                        + "\"residentType\":\"TENANT\","
                        + "\"moveInDate\":\"2026-04-01\""
                        + "}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.propertyCode").value(propertyCode))
            .andReturn();

        long residentId = readJson(residentResult).path("data").path("id").asLong();

        mockMvc.perform(
                delete("/api/admin/residents/{id}", residentId)
                    .header("Authorization", "Bearer " + adminToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(
                delete("/api/admin/properties/{id}", propertyId)
                    .header("Authorization", "Bearer " + adminToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void shouldGenerateBillsAndQueryPaymentRecords() throws Exception {
        String adminToken = loginAndGetToken("admin", "admin123");

        MvcResult chargeItemResult = mockMvc.perform(
                get("/api/admin/charge-items")
                    .header("Authorization", "Bearer " + adminToken)
            )
            .andExpect(status().isOk())
            .andReturn();

        JsonNode chargeItems = readJson(chargeItemResult).path("data");
        long chargeItemId = findChargeItemIdByCategory(chargeItems, "WATER_FEE");
        assertThat(chargeItemId).isPositive();

        mockMvc.perform(
                post("/api/admin/bills/generate")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{"
                        + "\"chargeItemId\":" + chargeItemId + ","
                        + "\"dueDate\":\"" + LocalDate.now().plusDays(20) + "\","
                        + "\"propertyCodes\":[\"A-1-101\"]"
                        + "}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.generatedCount").value(1));

        mockMvc.perform(
                get("/api/admin/payment-records")
                    .header("Authorization", "Bearer " + adminToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void shouldPayOwnerBillAndExposePaymentRecords() throws Exception {
        String ownerToken = loginAndGetToken("owner01", "owner123");

        MvcResult billsResult = mockMvc.perform(
                get("/api/owner/bills")
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isOk())
            .andReturn();

        JsonNode bills = readJson(billsResult).path("data");
        JsonNode targetBill = findFirstBillByStatus(bills, "UNPAID");
        assertThat(targetBill).isNotNull();

        MvcResult payResult = mockMvc.perform(
                post("/api/owner/bills/{billId}/pay", targetBill.path("id").asLong())
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"channel\":\"WECHAT\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.channel").value("WECHAT"))
            .andExpect(jsonPath("$.data.paymentNo").isNotEmpty())
            .andReturn();

        String paymentNo = readJson(payResult).path("data").path("paymentNo").asText();

        mockMvc.perform(
                get("/api/owner/payment-records")
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].status").value("CREATED"))
            .andExpect(jsonPath("$.data[0].billNo").value(targetBill.path("billNo").asText()));

        mockMvc.perform(
                post("/api/owner/payments/{paymentNo}/sandbox-confirm", paymentNo)
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.paymentNo").value(paymentNo))
            .andExpect(jsonPath("$.data.status").value("SUCCESS"));

        mockMvc.perform(
                get("/api/owner/payment-records")
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].status").value("SUCCESS"))
            .andExpect(jsonPath("$.data[0].billNo").value(targetBill.path("billNo").asText()));
    }

    @Test
    void shouldHandleWorkOrderProcessAndOwnerReview() throws Exception {
        String ownerToken = loginAndGetToken("owner01", "owner123");
        String staffToken = loginAndGetToken("staff01", "staff123");

        MvcResult createResult = mockMvc.perform(
                post("/api/owner/work-orders")
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{"
                        + "\"type\":\"REPAIR\","
                        + "\"title\":\"测试工单-" + System.currentTimeMillis() + "\","
                        + "\"description\":\"单元测试创建的新工单\","
                        + "\"contactPhone\":\"13800000003\","
                        + "\"priority\":\"MEDIUM\","
                        + "\"attachments\":[\"https://mock-storage.smart-community.local/work-orders/test.png\"]"
                        + "}")
            )
            .andExpect(status().isOk())
            .andReturn();

        long workOrderId = readJson(createResult).path("data").path("id").asLong();

        mockMvc.perform(
                patch("/api/staff/work-orders/{id}/status", workOrderId)
                    .header("Authorization", "Bearer " + staffToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{"
                        + "\"status\":\"COMPLETED\","
                        + "\"assigneeName\":\"李管家\","
                        + "\"feedback\":\"已完成现场处理\","
                        + "\"attachments\":[\"https://mock-storage.smart-community.local/work-orders/complete.png\"]"
                        + "}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        mockMvc.perform(
                post("/api/owner/work-orders/{id}/review", workOrderId)
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"satisfactionScore\":5,\"feedback\":\"处理及时\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("CLOSED"))
            .andExpect(jsonPath("$.data.satisfactionScore").value(5));

        mockMvc.perform(
                get("/api/owner/work-orders/{id}", workOrderId)
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.attachments").isArray())
            .andExpect(jsonPath("$.data.logs").isArray());
    }

    @Test
    void shouldExposeOwnerAndBillingInfoToStaff() throws Exception {
        String staffToken = loginAndGetToken("staff01", "staff123");

        mockMvc.perform(
                get("/api/staff/properties")
                    .header("Authorization", "Bearer " + staffToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.data[0].propertyCode").isNotEmpty());

        mockMvc.perform(
                get("/api/staff/properties/{propertyCode}/owner-info", "A-1-101")
                    .header("Authorization", "Bearer " + staffToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.property.propertyCode").value("A-1-101"))
            .andExpect(jsonPath("$.data.property.ownerName").value("王业主"))
            .andExpect(jsonPath("$.data.residents").isArray());

        mockMvc.perform(
                get("/api/staff/properties/{propertyCode}/billing-info", "A-1-101")
                    .header("Authorization", "Bearer " + staffToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.property.propertyCode").value("A-1-101"))
            .andExpect(jsonPath("$.data.bills").isArray())
            .andExpect(jsonPath("$.data.paymentRecords").isArray())
            .andExpect(jsonPath("$.data.unpaidBillCount").isNumber())
            .andExpect(jsonPath("$.data.totalBillAmount").isNumber());
    }

    @Test
    void shouldOnlyExposeOwnersOwnSubmittedWorkOrders() throws Exception {
        String anotherOwnerUsername = "owner-shadow-" + System.currentTimeMillis();
        String anotherOwnerTitle = "同房屋隔离测试-" + System.currentTimeMillis();

        communityUserRepository.save(CommunityUser.builder()
            .username(anotherOwnerUsername)
            .password(passwordEncoder.encode("owner123"))
            .displayName("同住账号")
            .phone("13800009999")
            .role(UserRole.OWNER)
            .enabled(true)
            .linkedPropertyCode("A-1-101")
            .build());

        String ownerToken = loginAndGetToken("owner01", "owner123");
        String anotherOwnerToken = loginAndGetToken(anotherOwnerUsername, "owner123");

        MvcResult createResult = mockMvc.perform(
                post("/api/owner/work-orders")
                    .header("Authorization", "Bearer " + anotherOwnerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{"
                        + "\"type\":\"COMPLAINT\","
                        + "\"title\":\"" + anotherOwnerTitle + "\","
                        + "\"description\":\"用于验证同一房屋不同账号之间的工单隔离\","
                        + "\"contactPhone\":\"13800009999\","
                        + "\"priority\":\"MEDIUM\""
                        + "}")
            )
            .andExpect(status().isOk())
            .andReturn();

        long anotherOwnersWorkOrderId = readJson(createResult).path("data").path("id").asLong();

        MvcResult ownerListResult = mockMvc.perform(
                get("/api/owner/work-orders")
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isOk())
            .andReturn();

        assertThat(ownerListResult.getResponse().getContentAsString()).doesNotContain(anotherOwnerTitle);

        mockMvc.perform(
                get("/api/owner/work-orders/{id}", anotherOwnersWorkOrderId)
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("只能查看或评价本人提交的工单"));

        mockMvc.perform(
                post("/api/owner/work-orders/{id}/review", anotherOwnersWorkOrderId)
                    .header("Authorization", "Bearer " + ownerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"satisfactionScore\":5,\"feedback\":\"不应允许他人评价\"}")
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("只能查看或评价本人提交的工单"));
    }

    @Test
    void shouldMarkNoticeReadAndExposeReadRecords() throws Exception {
        String ownerToken = loginAndGetToken("owner01", "owner123");
        String adminToken = loginAndGetToken("admin", "admin123");

        MvcResult noticesResult = mockMvc.perform(
                get("/api/common/notices")
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isOk())
            .andReturn();

        JsonNode firstNotice = readJson(noticesResult).path("data").get(0);
        long noticeId = firstNotice.path("id").asLong();

        mockMvc.perform(
                post("/api/common/notices/{id}/read", noticeId)
                    .header("Authorization", "Bearer " + ownerToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.id").value(noticeId));

        mockMvc.perform(
                get("/api/admin/notices/{id}/read-records", noticeId)
                    .header("Authorization", "Bearer " + adminToken)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray());
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult loginResult = mockMvc.perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
            )
            .andExpect(status().isOk())
            .andReturn();

        return readJson(loginResult).path("data").path("accessToken").asText();
    }

    private JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private long findChargeItemIdByCategory(JsonNode chargeItems, String category) {
        Iterator<JsonNode> iterator = chargeItems.iterator();
        while (iterator.hasNext()) {
            JsonNode item = iterator.next();
            if (category.equals(item.path("category").asText())) {
                return item.path("id").asLong();
            }
        }
        return 0L;
    }

    private JsonNode findFirstBillByStatus(JsonNode bills, String status) {
        Iterator<JsonNode> iterator = bills.iterator();
        while (iterator.hasNext()) {
            JsonNode item = iterator.next();
            if (status.equals(item.path("status").asText())) {
                return item;
            }
        }
        return null;
    }
}
