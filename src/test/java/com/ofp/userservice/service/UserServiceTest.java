package com.ofp.userservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ofp.userservice.dto.AuthResponse;
import com.ofp.userservice.dto.LoginRequest;
import com.ofp.userservice.dto.RegisterRequest;
import com.ofp.userservice.entity.Role;
import com.ofp.userservice.entity.User;
import com.ofp.userservice.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtService jwtService;

	@InjectMocks
	private UserService userService;

	@Test
	void register_shouldReturnAuthResponse() {
		String username = "mario";
		String password = "password123";
		String email = "mario@example.com";

		RegisterRequest request = new RegisterRequest();
		request.setUsername(username);
		request.setPassword(password);
		request.setEmail(email);

		when(userRepository.existsByUsername(username)).thenReturn(false);
		when(userRepository.existsByEmail(email)).thenReturn(false);
		when(passwordEncoder.encode(password)).thenReturn("encodedPassword");
		when(userRepository.save(any(User.class))).thenReturn(
				User.builder()
					.id(UUID.randomUUID())
					.username(username)
					.role(Role.USER)
					.password("encodedPassword")
					.build());

		when(jwtService.generateToken(username, "USER")).thenReturn("jwt-token");

		AuthResponse response = userService.register(request);

		assertThat(response).isNotNull();
		assertThat(response.getToken()).isEqualTo("jwt-token");
		assertThat(response.getUsername()).isEqualTo(username);
		assertThat(response.getRole()).isEqualTo("USER");
	}

	@Test
	void register_duplicateUsername_shouldThrowException() {
		String username = "mario";
		String password = "password123";
		String email = "mario@example.com";

		RegisterRequest request = new RegisterRequest();
		request.setUsername(username);
		request.setPassword(password);
		request.setEmail(email);

		when(userRepository.existsByUsername(username)).thenReturn(true);

		assertThatThrownBy(() -> userService.register(request))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("Username already exists");
	}


	@Test
	void register_duplicateEmail_shouldThrowException() {
		String username = "mario";
		String password = "password123";
		String email = "mario@example.com";

		RegisterRequest request = new RegisterRequest();
		request.setUsername(username);
		request.setPassword(password);
		request.setEmail(email);

		when(userRepository.existsByEmail(email)).thenReturn(true);

		assertThatThrownBy(() -> userService.register(request))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("Email already exists");
	}


	@Test
	void login_shouldReturnAuthResponse() {
		String username = "mario";
		String password = "password123";
		String email = "mario@example.com";

		LoginRequest request = new LoginRequest();
		request.setUsername(username);
		request.setPassword(password);

		User user = User.builder()
				.id(UUID.randomUUID())
				.username(username)
				.email(email)
				.role(Role.USER)
				.password("encodedPassword")
				.build();

		when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
		when(passwordEncoder.matches(password, "encodedPassword")).thenReturn(true);
		when(jwtService.generateToken(username, "USER")).thenReturn("jwt-token");

		AuthResponse response = userService.login(request);

		assertThat(response).isNotNull();
		assertThat(response.getToken()).isEqualTo("jwt-token");
		assertThat(response.getUsername()).isEqualTo(username);
	}

	@Test
	void login_invalidUsername_shouldThrownException() {
		LoginRequest request = new LoginRequest();
		request.setUsername("nonexistent");
		request.setPassword("password123");

		when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.login(request))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Invalid username or password");
	}

	@Test
	void login_invalidPassword_shouldThrownException() {
		String username = "mario";

		LoginRequest request = new LoginRequest();
		request.setUsername(username);
		request.setPassword("wrongpassword");

		User user = User.builder()
				.id(UUID.randomUUID())
				.username(username)
				.email("mario@example.com")
				.role(Role.USER)
				.password("encodedPassword")
				.build();

		when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
		when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);

		assertThatThrownBy(() -> userService.login(request))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Invalid username or password");

	}
}
