package com.contentflix.cms.user.repos;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.user.entity.UserAccount;

public interface UserRepository extends JpaRepository<UserAccount, Long> {

	Optional<UserAccount> findByUsername(String username);

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);

}
