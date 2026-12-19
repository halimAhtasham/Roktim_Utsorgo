package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUserName(String userName);
    boolean existsByUserNameIgnoreCase(String userName);
    boolean existsByUserNameIgnoreCaseAndIdNot(String userName, int id);
    Page<User> findByBloodGroup(String bloodGroup, Pageable pageable);
    Page<User> findByCityContainingIgnoreCase(String city, Pageable pageable);
    Page<User> findByBloodGroupAndCityContainingIgnoreCase(String bloodGroup, String city, Pageable pageable);

    List<User> findTop10ByEmailOrderById(String email);
    User findByResetTokenHashAndResetTokenExpiresAfter(String hash, Instant now);

    /** Returns 0 when the donor was already sent a link that expires after {@code recent}. */
    @Modifying
    @Transactional
    @Query("""
            update User u set u.resetTokenHash = :hash, u.resetTokenExpires = :expires
            where u.id = :id and (u.resetTokenExpires is null or u.resetTokenExpires < :recent)""")
    int startReset(int id, String hash, Instant expires, Instant recent);

    /** Changes the password and uses up the link in one step, so a link works only once. */
    @Modifying
    @Transactional
    @Query("""
            update User u set u.password = :password, u.resetTokenHash = null, u.resetTokenExpires = null
            where u.resetTokenHash = :hash and u.resetTokenExpires > :now""")
    int finishReset(String hash, String password, Instant now);
}
