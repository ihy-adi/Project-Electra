package io.github.ihyadi.electra.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Sign-up, and who is logged in. Spring Security answers login and logout itself: see {@link SecurityConfig}. */
@RestController
@RequestMapping("/api/auth")
class AuthController {

	/** BCrypt ignores everything after this. */
	private static final int MAX_PASSWORD_BYTES = 72;

	private final AccountRepository accounts;

	private final PasswordEncoder passwordEncoder;

	private final String inviteCode;

	AuthController(AccountRepository accounts, PasswordEncoder passwordEncoder,
			@Value("${electra.auth.invite-code}") String inviteCode) {
		this.accounts = accounts;
		this.passwordEncoder = passwordEncoder;
		this.inviteCode = inviteCode;
	}

	@GetMapping("/me")
	Me me(@AuthenticationPrincipal AccountUser user) {
		return new Me(user.getDisplayName(), user.isAdmin());
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	void register(@Valid @RequestBody Registration registration) {
		if (inviteCode.isBlank()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sign-up is closed");
		}
		if (!MessageDigest.isEqual(bytes(inviteCode), bytes(registration.inviteCode().strip()))) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "That invite code is not right");
		}
		if (bytes(registration.password()).length > MAX_PASSWORD_BYTES) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That password is too long");
		}
		if (!accounts.add(registration.email(), passwordEncoder.encode(registration.password()),
				registration.displayName().strip())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "There is already an account with that email");
		}
	}

	private static byte[] bytes(String text) {
		return text.getBytes(StandardCharsets.UTF_8);
	}

	record Me(String displayName, boolean admin) {
	}

	record Registration(@NotNull String inviteCode, @NotBlank @Email @Size(max = 254) String email,
			@NotNull @Size(min = 10, max = MAX_PASSWORD_BYTES) String password,
			@NotBlank @Size(max = 50) String displayName) {
	}

}
