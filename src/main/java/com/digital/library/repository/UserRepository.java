package com.digital.library.repository;

import com.digital.library.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

//    Find user using email
//    Find a user using email.
//    Return the user if available.
//    Return Optional.empty() if not found.

    Optional<User> findByEmail(String email);

    //Check whether an email is already registered.
    //Prevent duplicate user registration.
    //Check whether email already exists
    boolean existsByEmail(String email);


}
