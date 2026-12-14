package com.example.ApiPulse.user.repository;

import com.example.ApiPulse.user.entity.UserOrganization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserOrganizationRepository
		extends JpaRepository<UserOrganization, Long> {

	List<UserOrganization> findByUserId(Long userId);

	List<UserOrganization> findByOrganizationId(Long organizationId);

	Optional<UserOrganization> findByUserIdAndOrganizationId(
			Long userId,
			Long organizationId
	);

	boolean existsByUserIdAndOrganizationId(
			Long userId,
			Long organizationId
	);
}