package com.worksphere.repository;

import com.worksphere.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {


//check is mail already exist
    boolean existsByEmail(String email);

    //wheather email belongd to another user
    boolean existsByEmailAndIdNot(String email ,Long id);

    Optional<User> findByEmail(String email);
}
