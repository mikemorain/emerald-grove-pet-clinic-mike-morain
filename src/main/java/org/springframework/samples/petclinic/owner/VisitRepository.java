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

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for {@link Visit} entities.
 * <p>
 * Provides a JPQL date-range query that joins across the Visit, Pet and Owner
 * relationships so that the controller can populate the Upcoming Visits page without N+1
 * queries.
 */
public interface VisitRepository extends JpaRepository<Visit, Integer> {

	/**
	 * Returns all visits whose date falls within [{@code start}, {@code end}]
	 * (inclusive), ordered by date ascending. Each result is projected into an
	 * {@link UpcomingVisitDto} via a JPQL constructor expression.
	 * @param start the first day of the window (inclusive)
	 * @param end the last day of the window (inclusive)
	 * @return list of matching visits as DTOs; never {@literal null}
	 */
	@Query("SELECT new org.springframework.samples.petclinic.owner.UpcomingVisitDto("
			+ "v.date, p.name, o.firstName, o.lastName, v.description) " + "FROM Owner o JOIN o.pets p JOIN p.visits v "
			+ "WHERE v.date >= :start AND v.date <= :end ORDER BY v.date ASC")
	List<UpcomingVisitDto> findUpcomingVisits(@Param("start") LocalDate start, @Param("end") LocalDate end);

}
