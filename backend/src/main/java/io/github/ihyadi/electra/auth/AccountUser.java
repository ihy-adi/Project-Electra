package io.github.ihyadi.electra.auth;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

/** The logged-in person. Spring Security keeps it in the session and removes the password hash after login. */
public class AccountUser extends User {

	private final long id;

	private final String displayName;

	private final boolean admin;

	public AccountUser(long id, String email, String passwordHash, String displayName, boolean admin) {
		super(email, passwordHash, AuthorityUtils.createAuthorityList(admin ? "ROLE_ADMIN" : "ROLE_USER"));
		this.id = id;
		this.displayName = displayName;
		this.admin = admin;
	}

	public long getId() {
		return id;
	}

	public String getDisplayName() {
		return displayName;
	}

	public boolean isAdmin() {
		return admin;
	}

}
