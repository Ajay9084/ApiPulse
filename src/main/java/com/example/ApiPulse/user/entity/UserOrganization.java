package com.example.ApiPulse.user.entity;

import com.example.ApiPulse.common.entity.BaseEntity;
import com.example.ApiPulse.common.enums.Role;
import com.example.ApiPulse.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
		name = "user_organizations",
		uniqueConstraints = {
				@UniqueConstraint(
						name = "uk_user_organization",
						columnNames = {"user_id", "organization_id"}
				)
		},
		indexes = {
				@Index(
						name = "idx_user_organizations_user",
						columnList = "user_id"
				),
				@Index(
						name = "idx_user_organizations_organization",
						columnList = "organization_id"
				)
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserOrganization extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
			name = "user_id",
			nullable = false
	)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
			name = "organization_id",
			nullable = false
	)
	private Organization organization;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Role role;

	@Builder.Default
	@Column(name = "is_active", nullable = false)
	private Boolean active = true;
}