package com.ankit.HealthCare_Backend.Security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Base64;
import java.util.List;

import com.ankit.HealthCare_Backend.Config.AppProperties;
import com.ankit.HealthCare_Backend.Controller.AdminController;
import com.ankit.HealthCare_Backend.JWT.JwtFilter;
import com.ankit.HealthCare_Backend.JWT.JwtService;
import com.ankit.HealthCare_Backend.Service.AdminService.AdminService;
import com.ankit.HealthCare_Backend.Service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminController.class)
@Import({ SecurityConfig.class, JwtFilter.class, AdminSecurityConfigTest.JwtTestConfiguration.class })
class AdminSecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtService jwtService;

    @Test
    void authenticatedAdminCanAccessPatientList() throws Exception {
        when(adminService.getAllPatients()).thenReturn(List.of());
        UserDetails admin = User.withUsername("admin@example.test")
                .password("unused-test-hash")
                .authorities("ROLE_ADMIN")
                .build();
        when(customUserDetailsService.loadUserByUsername(admin.getUsername())).thenReturn(admin);
        String token = jwtService.generateToken(admin);

        mockMvc.perform(get("/api/admin/patients").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void patientCannotAccessAdminPatientList() throws Exception {
        mockMvc.perform(get("/api/admin/patients"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void doctorCannotAccessAdminPatientList() throws Exception {
        mockMvc.perform(get("/api/admin/patients"))
                .andExpect(status().isForbidden());
    }

    @Test
    void missingAuthenticationIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/patients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedBearerTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/patients").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @TestConfiguration
    static class JwtTestConfiguration {

        @Bean
        JwtService jwtService() {
            AppProperties properties = new AppProperties();
            byte[] secretBytes = new byte[32];
            java.util.Arrays.fill(secretBytes, (byte) 0xFF);
            properties.getJwt().setSecret(Base64.getUrlEncoder().withoutPadding().encodeToString(secretBytes));
            return new JwtService(properties);
        }
    }
}
