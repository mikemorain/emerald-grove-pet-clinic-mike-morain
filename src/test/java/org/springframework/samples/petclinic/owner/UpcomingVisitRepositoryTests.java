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
package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for {@link VisitRepository#findUpcomingVisits(LocalDate, LocalDate)}.
 * <p>
 * Uses the H2 in-memory database seeded by the application's schema and data SQL scripts.
 * Each test runs in its own transaction that is rolled back automatically.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class UpcomingVisitRepositoryTests {

	@Autowired
	private VisitRepository visitRepository;

	@Autowired
	private OwnerRepository ownerRepository;

	@Test
	@Transactional
	void shouldReturnVisitWithinDateWindow() {
		LocalDate tomorrow = LocalDate.now().plusDays(1);
		Visit visit = saveVisitOnDate(tomorrow);

		List<UpcomingVisitDto> results = visitRepository.findUpcomingVisits(LocalDate.now(),
				LocalDate.now().plusDays(7));

		assertThat(results).extracting(UpcomingVisitDto::description).contains(visit.getDescription());
	}

	@Test
	@Transactional
	void shouldExcludeVisitOutsideDateWindow() {
		LocalDate yesterday = LocalDate.now().minusDays(1);
		Visit visit = saveVisitOnDate(yesterday);

		List<UpcomingVisitDto> results = visitRepository.findUpcomingVisits(LocalDate.now(),
				LocalDate.now().plusDays(7));

		assertThat(results).extracting(UpcomingVisitDto::description).doesNotContain(visit.getDescription());
	}

	@Test
	void shouldReturnEmptyListWhenNoVisitsInWindow() {
		LocalDate farFuture = LocalDate.now().plusYears(100);
		List<UpcomingVisitDto> results = visitRepository.findUpcomingVisits(farFuture, farFuture.plusDays(7));

		assertThat(results).isNotNull().isEmpty();
	}

	@Test
	@Transactional
	void shouldReturnVisitsSortedByDateAscending() {
		LocalDate day1 = LocalDate.now().plusDays(1);
		LocalDate day3 = LocalDate.now().plusDays(3);
		Visit v1 = saveVisitOnDate(day1);
		Visit v3 = saveVisitOnDate(day3);

		List<UpcomingVisitDto> results = visitRepository.findUpcomingVisits(LocalDate.now(),
				LocalDate.now().plusDays(7));

		List<UpcomingVisitDto> relevant = results.stream()
			.filter(dto -> dto.description().equals(v1.getDescription())
					|| dto.description().equals(v3.getDescription()))
			.toList();
		assertThat(relevant).hasSizeGreaterThanOrEqualTo(2);
		for (int i = 0; i < relevant.size() - 1; i++) {
			assertThat(relevant.get(i).date()).isBeforeOrEqualTo(relevant.get(i + 1).date());
		}
	}

	@Test
	@Transactional
	void shouldPopulateAllDtoFields() {
		LocalDate tomorrow = LocalDate.now().plusDays(1);
		Visit visit = saveVisitOnDate(tomorrow);

		List<UpcomingVisitDto> results = visitRepository.findUpcomingVisits(LocalDate.now(),
				LocalDate.now().plusDays(7));

		UpcomingVisitDto dto = results.stream()
			.filter(r -> visit.getDescription().equals(r.description()))
			.findFirst()
			.orElseThrow(() -> new AssertionError("Expected to find visit in results"));

		assertThat(dto.date()).isNotNull();
		assertThat(dto.petName()).isNotBlank();
		assertThat(dto.ownerFirstName()).isNotBlank();
		assertThat(dto.ownerLastName()).isNotBlank();
		assertThat(dto.description()).isEqualTo(visit.getDescription());
	}

	private Visit saveVisitOnDate(LocalDate date) {
		Owner owner = ownerRepository.findById(1).orElseThrow();
		Pet pet = owner.getPets().get(0);

		Visit visit = new Visit();
		visit.setDate(date);
		visit.setDescription("test-visit-" + date + "-" + System.nanoTime());
		pet.addVisit(visit);
		ownerRepository.save(owner);
		return visit;
	}

}
