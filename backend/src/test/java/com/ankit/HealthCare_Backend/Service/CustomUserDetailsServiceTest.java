package com.ankit.HealthCare_Backend.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.ankit.HealthCare_Backend.Entity.Role;
import com.ankit.HealthCare_Backend.Entity.User;
import com.ankit.HealthCare_Backend.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @BeforeEach
    void configureHardcodedAdmin() {
        ReflectionTestUtils.setField(userDetailsService, "adminEmail", "configured-admin@example.test");
        ReflectionTestUtils.setField(userDetailsService, "adminPasswordHash", "unused-test-hash");
    }

    @Test
    void prefixesDatabaseRoleNamesWithRolePrefix() {
        UserDetails userDetails = loadUserWithRole("ADMIN");

        assertEquals("ROLE_ADMIN", userDetails.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void doesNotDuplicateAnExistingRolePrefix() {
        UserDetails userDetails = loadUserWithRole("ROLE_ADMIN");

        assertEquals("ROLE_ADMIN", userDetails.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void mapsPatientAndDoctorDatabaseRoles() {
        assertEquals("ROLE_PATIENT", loadUserWithRole("patient").getAuthorities().iterator().next().getAuthority());
        assertEquals("ROLE_DOCTOR", loadUserWithRole("doctor").getAuthorities().iterator().next().getAuthority());
    }

    private UserDetails loadUserWithRole(String roleName) {
        User user = new User();
        user.setEmail("database-user@example.test");
        user.setPassword("unused-test-hash");
        user.setRole(new Role(1L, roleName));
        when(userRepository.findByEmail(user.getEmail())).thenReturn(user);

        return userDetailsService.loadUserByUsername(user.getEmail());
    }
}
