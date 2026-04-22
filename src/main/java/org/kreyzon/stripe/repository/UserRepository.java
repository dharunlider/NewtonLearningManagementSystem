package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);
    public Optional<User>  findByEmail(String email);
    Optional<User> findByUserId(String userId);

    Optional<User> findBySfidAndUsertype(long sfid, int usertype);
}
