package com.immapa.management;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.immapa.management.dto.access.AccessPermissionRequest;
import com.immapa.management.dto.aspiration.AspirationFormRequest;
import com.immapa.management.dto.aspiration.AspirationFormStatusRequest;
import com.immapa.management.dto.aspiration.PublicAspirationSubmitRequest;
import com.immapa.management.dto.auth.LoginRequest;
import com.immapa.management.dto.auth.LogoutRequest;
import com.immapa.management.dto.auth.RefreshTokenRequest;
import com.immapa.management.dto.division.DivisionRequest;
import com.immapa.management.dto.member.MemberRequest;
import com.immapa.management.dto.member.MemberStatusUpdateRequest;
import com.immapa.management.dto.monitoring.MonitoringReportRequest;
import com.immapa.management.dto.monitoring.MonitoringScoreRequest;
import com.immapa.management.dto.period.CabinetPeriodRequest;
import com.immapa.management.entity.Aspiration;
import com.immapa.management.entity.CabinetPeriod;
import com.immapa.management.entity.Division;
import com.immapa.management.entity.MonitoringIndicator;
import com.immapa.management.entity.User;
import com.immapa.management.entity.WorkProgram;
import com.immapa.management.enums.AccessPermission;
import com.immapa.management.enums.AspirationCategory;
import com.immapa.management.enums.AspirationFormStatus;
import com.immapa.management.enums.MemberStatus;
import com.immapa.management.enums.PeriodStatus;
import com.immapa.management.enums.UserRole;
import com.immapa.management.enums.WorkProgramStatus;
import com.immapa.management.repository.AspirationRepository;
import com.immapa.management.repository.CabinetPeriodRepository;
import com.immapa.management.repository.DivisionRepository;
import com.immapa.management.repository.MonitoringIndicatorRepository;
import com.immapa.management.repository.UserRepository;
import com.immapa.management.repository.WorkProgramRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ImmapaIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MonitoringIndicatorRepository monitoringIndicatorRepository;

    @Autowired
    private CabinetPeriodRepository cabinetPeriodRepository;

    @Autowired
    private DivisionRepository divisionRepository;

    @Autowired
    private WorkProgramRepository workProgramRepository;

    @Autowired
    private AspirationRepository aspirationRepository;

    @BeforeEach
    void setupBaseData() {
        if (!userRepository.existsByUsername("sekjen2")) {
            userRepository.save(User.builder()
                    .username("sekjen2")
                    .email("sekjen2@immapa.org")
                    .passwordHash(passwordEncoder.encode("Sekjen2@2026"))
                    .fullName("Sekjen Kedua")
                    .role(UserRole.SEKJEN)
                    .active(true)
                    .build());
        }

        if (monitoringIndicatorRepository.count() == 0) {
            for (int i = 1; i <= 5; i++) {
                monitoringIndicatorRepository.save(MonitoringIndicator.builder()
                        .code("IND_" + i)
                        .name("Indikator Monitoring " + i)
                        .description("Deskripsi indikator " + i)
                        .maxScore(20)
                        .orderIndex(i)
                        .active(true)
                        .build());
            }
        }
    }

    private JsonNode loginAndGetData(String identifier, String password) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsernameOrEmail(identifier);
        req.setPassword(password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    private Long createCabinetPeriod(String token, String name, int startYear, int endYear) throws Exception {
        CabinetPeriodRequest req = CabinetPeriodRequest.builder()
                .name(name)
                .startYear(startYear)
                .endYear(endYear)
                .status(PeriodStatus.AKTIF)
                .isActive(true)
                .build();

        MvcResult res = mockMvc.perform(post("/api/cabinet-periods")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(res.getResponse().getContentAsString())
                .get("data").get("id").asLong();
    }

    private Long createDivision(String token, Long periodId, String name) throws Exception {
        DivisionRequest req = DivisionRequest.builder()
                .cabinetPeriodId(periodId)
                .name(name)
                .headName("Ketua " + name)
                .description("Divisi " + name)
                .active(true)
                .build();

        MvcResult res = mockMvc.perform(post("/api/divisions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(res.getResponse().getContentAsString())
                .get("data").get("id").asLong();
    }

    private Long createMember(String token, Long periodId, Long divisionId, String fullName, String nim) throws Exception {
        MemberRequest req = MemberRequest.builder()
                .cabinetPeriodId(periodId)
                .divisionId(divisionId)
                .fullName(fullName)
                .nim(nim)
                .roleTitle("Staf Ahli")
                .batchYear("2024")
                .joinDate(LocalDate.of(2025, 1, 15))
                .status(MemberStatus.AKTIF)
                .email(nim.toLowerCase() + "@immapa.org")
                .build();

        MvcResult res = mockMvc.perform(post("/api/members")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(res.getResponse().getContentAsString())
                .get("data").get("id").asLong();
    }

    // -------------------------------------------------------------------------
    // Skenario 1: Login & autentikasi JWT berhasil
    // -------------------------------------------------------------------------
    @Test
    @Order(1)
    @DisplayName("1. Login berhasil mengembalikan JWT & Refresh Token serta /api/auth/me dapat diakses")
    void scenario01_loginAndJwtAuthSuccess() throws Exception {
        JsonNode data = loginAndGetData("sekjen", "Sekjen@2026");
        String accessToken = data.get("accessToken").asText();
        String refreshToken = data.get("refreshToken").asText();

        assertThat(accessToken).isNotBlank();
        assertThat(refreshToken).isNotBlank();

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("sekjen"))
                .andExpect(jsonPath("$.data.role").value("SEKJEN"));
    }

    // -------------------------------------------------------------------------
    // Skenario 2: Login gagal & endpoint terproteksi menolak tanpa token
    // -------------------------------------------------------------------------
    @Test
    @Order(2)
    @DisplayName("2. Kredensial salah dan akses tanpa token ditolak (401 Unauthorized)")
    void scenario02_invalidLoginAndUnauthenticatedRejected() throws Exception {
        LoginRequest badReq = new LoginRequest();
        badReq.setUsernameOrEmail("sekjen");
        badReq.setPassword("PasswordSalah!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badReq)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/cabinet-periods"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // Skenario 3: Refresh Token & Logout mencabut Refresh Token
    // -------------------------------------------------------------------------
    @Test
    @Order(3)
    @DisplayName("3. Refresh token menghasilkan token baru dan logout mencabut refresh token")
    void scenario03_refreshTokenAndLogoutRevocation() throws Exception {
        JsonNode loginData = loginAndGetData("sekjen", "Sekjen@2026");
        String accessToken = loginData.get("accessToken").asText();
        String refreshToken = loginData.get("refreshToken").asText();

        RefreshTokenRequest refreshReq = new RefreshTokenRequest();
        refreshReq.setRefreshToken(refreshToken);

        MvcResult refreshRes = mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andReturn();

        String rotatedRefreshToken = objectMapper.readTree(refreshRes.getResponse().getContentAsString())
                .get("data").get("refreshToken").asText();

        LogoutRequest logoutReq = new LogoutRequest();
        logoutReq.setRefreshToken(rotatedRefreshToken);

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(logoutReq)))
                .andExpect(status().isOk());

        RefreshTokenRequest revokedReq = new RefreshTokenRequest();
        revokedReq.setRefreshToken(rotatedRefreshToken);

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(revokedReq)))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // Skenario 4: Sekjen pemilik kabinet vs Sekjen tanpa izin (ditolak)
    // -------------------------------------------------------------------------
    @Test
    @Order(4)
    @DisplayName("4. Sekjen pemilik kabinet memiliki akses penuh, Sekjen lain tanpa izin ditolak (403)")
    void scenario04_ownerSekjenAllowedVsNonOwnerDenied() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        String otherSekjenToken = loginAndGetData("sekjen2", "Sekjen2@2026").get("accessToken").asText();

        Long periodId = createCabinetPeriod(ownerToken, "Kabinet Harmoni 2026", 2026, 2027);

        // Pemilik bisa GET & POST
        mockMvc.perform(get("/api/cabinet-periods/" + periodId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());

        createDivision(ownerToken, periodId, "Divisi PSDM");

        // Sekjen lain tanpa izin ditolak saat GET & POST
        mockMvc.perform(get("/api/cabinet-periods/" + periodId)
                        .header("Authorization", "Bearer " + otherSekjenToken))
                .andExpect(status().isForbidden());

        DivisionRequest divReq = DivisionRequest.builder()
                .cabinetPeriodId(periodId)
                .name("Divisi Ilegal")
                .headName("Anonim")
                .build();

        mockMvc.perform(post("/api/divisions")
                        .header("Authorization", "Bearer " + otherSekjenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(divReq)))
                .andExpect(status().isForbidden());
    }

    // -------------------------------------------------------------------------
    // Skenario 5: Sekjen Read-Only hanya bisa GET, ditolak saat POST/PUT/PATCH/DELETE
    // -------------------------------------------------------------------------
    @Test
    @Order(5)
    @DisplayName("5. Sekjen dengan izin READ_ONLY hanya bisa GET, ditolak saat POST/PUT/PATCH/DELETE")
    void scenario05_readOnlySekjenOnlyGetAllowedWriteDenied() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        String readOnlyToken = loginAndGetData("sekjen2", "Sekjen2@2026").get("accessToken").asText();

        Long periodId = createCabinetPeriod(ownerToken, "Kabinet ReadOnly Test 2026", 2026, 2027);
        Long divisionId = createDivision(ownerToken, periodId, "Divisi Riset");
        Long memberId = createMember(ownerToken, periodId, divisionId, "Budi Santoso", "NIM-RO-001");

        // Pemilik memberikan izin READ_ONLY ke sekjen2
        AccessPermissionRequest grantReq = AccessPermissionRequest.builder()
                .cabinetPeriodId(periodId)
                .granteeIdentifier("sekjen2")
                .permissionLevel(AccessPermission.READ_ONLY)
                .build();

        MvcResult grantRes = mockMvc.perform(post("/api/access-permissions")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(grantReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long grantId = objectMapper.readTree(grantRes.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        // GET diizinkan
        mockMvc.perform(get("/api/cabinet-periods/" + periodId)
                        .header("Authorization", "Bearer " + readOnlyToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/members")
                        .param("cabinetPeriodId", String.valueOf(periodId))
                        .header("Authorization", "Bearer " + readOnlyToken))
                .andExpect(status().isOk());

        // POST ditolak
        DivisionRequest divReq = DivisionRequest.builder()
                .cabinetPeriodId(periodId)
                .name("Divisi Baru")
                .headName("Ketua")
                .build();
        mockMvc.perform(post("/api/divisions")
                        .header("Authorization", "Bearer " + readOnlyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(divReq)))
                .andExpect(status().isForbidden());

        // PUT ditolak
        CabinetPeriodRequest updatePeriodReq = CabinetPeriodRequest.builder()
                .name("Kabinet Diubah")
                .startYear(2026)
                .endYear(2027)
                .status(PeriodStatus.AKTIF)
                .build();
        mockMvc.perform(put("/api/cabinet-periods/" + periodId)
                        .header("Authorization", "Bearer " + readOnlyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePeriodReq)))
                .andExpect(status().isForbidden());

        // PATCH ditolak
        MemberStatusUpdateRequest statusReq = MemberStatusUpdateRequest.builder()
                .status(MemberStatus.MENGUNDURKAN_DIRI)
                .reason("Uji coba patch")
                .build();
        mockMvc.perform(patch("/api/members/" + memberId + "/status")
                        .header("Authorization", "Bearer " + readOnlyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusReq)))
                .andExpect(status().isForbidden());

        // DELETE ditolak
        mockMvc.perform(delete("/api/access-permissions/" + grantId)
                        .header("Authorization", "Bearer " + readOnlyToken))
                .andExpect(status().isForbidden());
    }

    // -------------------------------------------------------------------------
    // Skenario 6: Pencabutan izin Read-Only langsung menghentikan akses
    // -------------------------------------------------------------------------
    @Test
    @Order(6)
    @DisplayName("6. Pencabutan izin READ_ONLY langsung menghentikan akses GET")
    void scenario06_revokingPermissionImmediatelyStopsAccess() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        String granteeToken = loginAndGetData("sekjen2", "Sekjen2@2026").get("accessToken").asText();

        Long periodId = createCabinetPeriod(ownerToken, "Kabinet Revoke Test 2026", 2026, 2027);

        AccessPermissionRequest grantReq = AccessPermissionRequest.builder()
                .cabinetPeriodId(periodId)
                .granteeIdentifier("sekjen2")
                .permissionLevel(AccessPermission.READ_ONLY)
                .build();

        MvcResult grantRes = mockMvc.perform(post("/api/access-permissions")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(grantReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long grantId = objectMapper.readTree(grantRes.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        // Sebelum dicabut: GET berhasil
        mockMvc.perform(get("/api/cabinet-periods/" + periodId)
                        .header("Authorization", "Bearer " + granteeToken))
                .andExpect(status().isOk());

        // Pemilik mencabut izin
        mockMvc.perform(delete("/api/access-permissions/" + grantId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());

        // Setelah dicabut: GET langsung ditolak (403)
        mockMvc.perform(get("/api/cabinet-periods/" + periodId)
                        .header("Authorization", "Bearer " + granteeToken))
                .andExpect(status().isForbidden());
    }

    // -------------------------------------------------------------------------
    // Skenario 7: Monitoring wajib memiliki tepat 5 indikator
    // -------------------------------------------------------------------------
    @Test
    @Order(7)
    @DisplayName("7. Monitoring ditolak jika jumlah indikator kurang dari 5")
    void scenario07_monitoringRequiresFiveIndicators() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        Long periodId = createCabinetPeriod(ownerToken, "Kabinet Monitoring Validasi", 2026, 2027);
        Long divisionId = createDivision(ownerToken, periodId, "Divisi Operasional");

        CabinetPeriod period = cabinetPeriodRepository.findById(periodId).orElseThrow();
        Division division = divisionRepository.findById(divisionId).orElseThrow();
        WorkProgram wp = workProgramRepository.save(WorkProgram.builder()
                .cabinetPeriod(period)
                .division(division)
                .name("Rapat Kerja")
                .leadName("Andi")
                .scheduledDate(LocalDate.of(2026, 5, 10))
                .scheduledTime(LocalTime.of(9, 0))
                .location("Aula")
                .status(WorkProgramStatus.BERJALAN)
                .build());

        List<MonitoringIndicator> indicators = monitoringIndicatorRepository.findByActiveTrueOrderByOrderIndexAsc();
        assertThat(indicators).hasSize(5);

        // Hanya kirim 4 indikator
        List<MonitoringScoreRequest> fourScores = indicators.subList(0, 4).stream()
                .map(ind -> MonitoringScoreRequest.builder()
                        .indicatorId(ind.getId())
                        .score(15)
                        .build())
                .toList();

        MonitoringReportRequest badReq = MonitoringReportRequest.builder()
                .workProgramId(wp.getId())
                .divisionId(divisionId)
                .executionDatetime(LocalDateTime.of(2026, 5, 10, 9, 0))
                .location("Aula")
                .monitoringDate(LocalDate.of(2026, 5, 10))
                .supervisorName("Sekjen")
                .scores(fourScores)
                .build();

        mockMvc.perform(post("/api/monitoring")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badReq)))
                .andExpect(status().isUnprocessableEntity());
    }

    // -------------------------------------------------------------------------
    // Skenario 8: Total skor & kategori monitoring dihitung akurat di backend
    // -------------------------------------------------------------------------
    @Test
    @Order(8)
    @DisplayName("8. Total skor dan kategori monitoring dihitung akurat di backend dari 5 indikator")
    void scenario08_monitoringTotalScoreCalculatedAccuratelyInBackend() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        Long periodId = createCabinetPeriod(ownerToken, "Kabinet Monitoring Skor", 2026, 2027);
        Long divisionId = createDivision(ownerToken, periodId, "Divisi Advokasi");

        CabinetPeriod period = cabinetPeriodRepository.findById(periodId).orElseThrow();
        Division division = divisionRepository.findById(divisionId).orElseThrow();
        WorkProgram wp = workProgramRepository.save(WorkProgram.builder()
                .cabinetPeriod(period)
                .division(division)
                .name("Seminar Nasional")
                .leadName("Citra")
                .scheduledDate(LocalDate.of(2026, 6, 15))
                .scheduledTime(LocalTime.of(10, 0))
                .location("Auditorium")
                .status(WorkProgramStatus.SELESAI)
                .build());

        List<MonitoringIndicator> indicators = monitoringIndicatorRepository.findByActiveTrueOrderByOrderIndexAsc();
        int[] scores = {18, 17, 19, 16, 18}; // Total = 88 -> SANGAT_BAIK

        List<MonitoringScoreRequest> scoreRequests = new java.util.ArrayList<>();
        for (int i = 0; i < 5; i++) {
            scoreRequests.add(MonitoringScoreRequest.builder()
                    .indicatorId(indicators.get(i).getId())
                    .score(scores[i])
                    .evaluationNote("Catatan " + (i + 1))
                    .build());
        }

        MonitoringReportRequest req = MonitoringReportRequest.builder()
                .workProgramId(wp.getId())
                .divisionId(divisionId)
                .executionDatetime(LocalDateTime.of(2026, 6, 15, 10, 0))
                .location("Auditorium")
                .monitoringDate(LocalDate.of(2026, 6, 16))
                .supervisorName("Sekjen")
                .strengths("Pelaksanaan tepat waktu")
                .weaknesses("Dokumentasi kurang")
                .recommendations("Siapkan tim media")
                .scores(scoreRequests)
                .build();

        mockMvc.perform(post("/api/monitoring")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.totalScore").value(88))
                .andExpect(jsonPath("$.data.category").value("SANGAT_BAIK"))
                .andExpect(jsonPath("$.data.scores.length()").value(5));
    }

    // -------------------------------------------------------------------------
    // Skenario 9: Anggota yang keluar/diberhentikan tetap menyimpan riwayat keanggotaan
    // -------------------------------------------------------------------------
    @Test
    @Order(9)
    @DisplayName("9. Anggota yang keluar atau diberhentikan tetap menyimpan riwayat keanggotaan")
    void scenario09_memberResignedOrDismissedRetainsHistory() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        Long periodId = createCabinetPeriod(ownerToken, "Kabinet Riwayat Anggota", 2026, 2027);
        Long divisionId = createDivision(ownerToken, periodId, "Divisi Humas");
        Long memberId = createMember(ownerToken, periodId, divisionId, "Dina Lestari", "NIM-HIS-001");

        MemberStatusUpdateRequest statusReq = MemberStatusUpdateRequest.builder()
                .status(MemberStatus.DIBERHENTIKAN)
                .reason("Tidak memenuhi komitmen kehadiran rapat")
                .build();

        mockMvc.perform(patch("/api/members/" + memberId + "/status")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DIBERHENTIKAN"));

        // Data anggota tetap tersimpan
        mockMvc.perform(get("/api/members/" + memberId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DIBERHENTIKAN"));

        // Riwayat keanggotaan mencatat transisi AKTIF -> DIBERHENTIKAN
        mockMvc.perform(get("/api/members/" + memberId + "/history")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].previousStatus").value("AKTIF"))
                .andExpect(jsonPath("$.data[0].newStatus").value("DIBERHENTIKAN"))
                .andExpect(jsonPath("$.data[0].reason").value("Tidak memenuhi komitmen kehadiran rapat"));
    }

    // -------------------------------------------------------------------------
    // Skenario 10: Form aspirasi publik hanya menerima saat status OPEN
    // -------------------------------------------------------------------------
    @Test
    @Order(10)
    @DisplayName("10. Form aspirasi publik hanya menerima pengiriman saat status OPEN")
    void scenario10_publicAspirationFormOnlyAcceptsWhenOpen() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        Long periodId = createCabinetPeriod(ownerToken, "Kabinet Aspirasi Open", 2026, 2027);

        AspirationFormRequest formReq = AspirationFormRequest.builder()
                .cabinetPeriodId(periodId)
                .title("Kotak Aspirasi Triwulan 1")
                .description("Sampaikan saran Anda")
                .status(AspirationFormStatus.OPEN)
                .allowAnonymous(true)
                .build();

        MvcResult formRes = mockMvc.perform(post("/api/aspiration-forms")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(formReq)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode formData = objectMapper.readTree(formRes.getResponse().getContentAsString()).get("data");
        Long formId = formData.get("id").asLong();
        String publicToken = formData.get("publicToken").asText();

        PublicAspirationSubmitRequest submitReq = PublicAspirationSubmitRequest.builder()
                .isAnonymous(true)
                .category(AspirationCategory.KEPENGURUSAN)
                .title("Evaluasi Rapat")
                .body("Mohon jadwal rapat lebih teratur.")
                .build();

        // Status OPEN -> diterima (201)
        mockMvc.perform(post("/api/public/aspirations/forms/" + publicToken + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submitReq)))
                .andExpect(status().isCreated());

        // Tutup formulir (CLOSED)
        AspirationFormStatusRequest closeReq = AspirationFormStatusRequest.builder()
                .status(AspirationFormStatus.CLOSED)
                .build();
        mockMvc.perform(patch("/api/aspiration-forms/" + formId + "/status")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(closeReq)))
                .andExpect(status().isOk());

        // Status CLOSED -> GET dan POST publik ditolak (422)
        mockMvc.perform(get("/api/public/aspirations/forms/" + publicToken))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(post("/api/public/aspirations/forms/" + publicToken + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submitReq)))
                .andExpect(status().isUnprocessableEntity());
    }

    // -------------------------------------------------------------------------
    // Skenario 11: Aspirasi anonim menyimpan member_id = NULL di database
    // -------------------------------------------------------------------------
    @Test
    @Order(11)
    @DisplayName("11. Aspirasi anonim wajib menyimpan member_id = NULL dan senderName = NULL")
    void scenario11_anonymousAspirationStoresNullMemberId() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        Long periodId = createCabinetPeriod(ownerToken, "Kabinet Aspirasi Anonim", 2026, 2027);
        Long divisionId = createDivision(ownerToken, periodId, "Divisi Kaderisasi");
        Long memberId = createMember(ownerToken, periodId, divisionId, "Eko Prasetyo", "NIM-ASP-001");

        AspirationFormRequest formReq = AspirationFormRequest.builder()
                .cabinetPeriodId(periodId)
                .title("Form Aspirasi Anonim")
                .status(AspirationFormStatus.OPEN)
                .allowAnonymous(true)
                .build();

        MvcResult formRes = mockMvc.perform(post("/api/aspiration-forms")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(formReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String publicToken = objectMapper.readTree(formRes.getResponse().getContentAsString())
                .get("data").get("publicToken").asText();

        // Kirim dengan isAnonymous = true (meski menyertakan memberId/senderName, backend wajib mengosongkannya)
        PublicAspirationSubmitRequest anonReq = PublicAspirationSubmitRequest.builder()
                .isAnonymous(true)
                .memberId(memberId)
                .senderName("Eko Prasetyo")
                .divisionId(divisionId)
                .category(AspirationCategory.DIVISI)
                .title("Masukan Anonim")
                .body("Perlu transparansi anggaran divisi.")
                .build();

        MvcResult submitRes = mockMvc.perform(post("/api/public/aspirations/forms/" + publicToken + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(anonReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isAnonymous").value(true))
                .andExpect(jsonPath("$.data.memberId").isEmpty())
                .andExpect(jsonPath("$.data.senderName").isEmpty())
                .andReturn();

        Long aspirationId = objectMapper.readTree(submitRes.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        Aspiration saved = aspirationRepository.findById(aspirationId).orElseThrow();
        assertThat(saved.getIsAnonymous()).isTrue();
        assertThat(saved.getMember()).isNull();
        assertThat(saved.getSenderName()).isNull();
    }

    // -------------------------------------------------------------------------
    // Skenario 12: Identitas aspirasi tidak dapat diakses pengguna tidak berwenang
    // -------------------------------------------------------------------------
    @Test
    @Order(12)
    @DisplayName("12. Identitas dan daftar aspirasi tidak bisa diakses pengguna tidak berwenang")
    void scenario12_aspirationIdentityDeniedForUnauthorizedUsers() throws Exception {
        String ownerToken = loginAndGetData("sekjen", "Sekjen@2026").get("accessToken").asText();
        String unauthorizedSekjenToken = loginAndGetData("sekjen2", "Sekjen2@2026").get("accessToken").asText();

        Long periodId = createCabinetPeriod(ownerToken, "Kabinet Privasi Aspirasi", 2026, 2027);
        Long divisionId = createDivision(ownerToken, periodId, "Divisi Internal");
        Long memberId = createMember(ownerToken, periodId, divisionId, "Fajar Nugroho", "NIM-PRV-001");

        AspirationFormRequest formReq = AspirationFormRequest.builder()
                .cabinetPeriodId(periodId)
                .title("Form Aspirasi Internal")
                .status(AspirationFormStatus.OPEN)
                .allowAnonymous(true)
                .build();

        MvcResult formRes = mockMvc.perform(post("/api/aspiration-forms")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(formReq)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode formData = objectMapper.readTree(formRes.getResponse().getContentAsString()).get("data");
        Long formId = formData.get("id").asLong();
        String publicToken = formData.get("publicToken").asText();

        PublicAspirationSubmitRequest namedReq = PublicAspirationSubmitRequest.builder()
                .isAnonymous(false)
                .memberId(memberId)
                .category(AspirationCategory.LINGKUNGAN_ORGANISASI)
                .title("Saran Ruang Sekretariat")
                .body("Perlu perbaikan AC ruang rapat.")
                .build();

        mockMvc.perform(post("/api/public/aspirations/forms/" + publicToken + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(namedReq)))
                .andExpect(status().isCreated());

        // Tanpa login -> 401
        mockMvc.perform(get("/api/aspirations")
                        .param("cabinetPeriodId", String.valueOf(periodId)))
                .andExpect(status().isUnauthorized());

        // Sekjen tanpa izin periode -> 403
        mockMvc.perform(get("/api/aspirations")
                        .param("cabinetPeriodId", String.valueOf(periodId))
                        .header("Authorization", "Bearer " + unauthorizedSekjenToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/aspiration-forms/" + formId + "/responses")
                        .header("Authorization", "Bearer " + unauthorizedSekjenToken))
                .andExpect(status().isForbidden());

        // Sekjen pemilik -> 200 & identitas terlihat
        mockMvc.perform(get("/api/aspiration-forms/" + formId + "/responses")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].senderName").value("Fajar Nugroho"))
                .andExpect(jsonPath("$.data.content[0].memberId").value(memberId));
    }
}
