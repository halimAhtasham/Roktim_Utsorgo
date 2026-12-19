package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUserName(String userName);
    boolean existsByUserNameIgnoreCase(String userName);
    boolean existsByUserNameIgnoreCaseAndIdNot(String userName, int id);
    Page<User> findByBloodGroup(String bloodGroup, Pageable pageable);
    Page<User> findByCityContainingIgnoreCase(String city, Pageable pageable);
    Page<User> findByBloodGroupAndCityContainingIgnoreCase(String bloodGroup, String city, Pageable pageable);
}
