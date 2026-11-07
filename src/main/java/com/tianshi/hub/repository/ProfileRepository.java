package com.tianshi.hub.repository;

import com.tianshi.hub.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    java.util.Optional<Profile> findFirstByOrderByIdAsc();
}