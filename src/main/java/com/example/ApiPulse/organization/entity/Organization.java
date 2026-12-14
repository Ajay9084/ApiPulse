package com.example.ApiPulse.organization.entity;

import com.example.ApiPulse.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.*;


@Entity
@Table(
		name = "organizations",
		indexes = {
				@Index(name = "idx_organization_name", columnList = "name")
		}
)

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization  extends BaseEntity {

	@Column(nullable = false, length = 100)
	private String name;

	@Column(nullable = false, unique = true, length = 100)
	private String slug;

	@Column(nullable = false,unique = true, length = 150)
	private String email;

	@Column(length = 255)
	private String website;

	@Column(length = 500)
	private String description;

	@Builder.Default
	@Column(name = "is_active", nullable = false)
	private Boolean active = true;
}
