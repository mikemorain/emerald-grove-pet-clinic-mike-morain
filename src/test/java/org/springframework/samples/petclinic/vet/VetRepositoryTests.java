/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.vet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Integration tests for {@link VetRepository} specialty filter queries.
 */
@DataJpaTest
// Ensure that if the mysql profile is active we connect to the real database:
@AutoConfigureTestDatabase(replace = Replace.NONE)
class VetRepositoryTests {

	@Autowired
	private VetRepository vetRepository;

	private final Pageable pageable = PageRequest.of(0, 10);

	@Test
	void shouldFindVetsBySpecialtyName() {
		Page<Vet> result = vetRepository.findBySpecialtyName("radiology", pageable);
		assertThat(result.getTotalElements()).isEqualTo(2);
		assertThat(result.getContent())
			.allMatch(vet -> vet.getSpecialties().stream().anyMatch(s -> "radiology".equalsIgnoreCase(s.getName())));
	}

	@Test
	void shouldFindVetsBySpecialtyNameCaseInsensitive() {
		Page<Vet> result = vetRepository.findBySpecialtyName("RADIOLOGY", pageable);
		assertThat(result.getTotalElements()).isEqualTo(2);
	}

	@Test
	void shouldReturnEmptyPageWhenSpecialtyDoesNotExist() {
		Page<Vet> result = vetRepository.findBySpecialtyName("cardiology", pageable);
		assertThat(result.getTotalElements()).isEqualTo(0);
	}

	@Test
	void shouldFindVetsWithNoSpecialties() {
		Page<Vet> result = vetRepository.findWithNoSpecialties(pageable);
		assertThat(result.getTotalElements()).isEqualTo(2);
		assertThat(result.getContent()).allMatch(vet -> vet.getNrOfSpecialties() == 0);
	}

}
