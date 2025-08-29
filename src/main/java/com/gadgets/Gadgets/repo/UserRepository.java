package com.gadgets.Gadgets.repo;

import java.util.Optional;
//import com.gadgets.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gadgets.Gadgets.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByEmail(String email);
}
