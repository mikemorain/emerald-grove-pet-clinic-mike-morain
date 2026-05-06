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

/**
 * Projection record carrying the data needed to render one row in the Upcoming Visits
 * table. Populated via a JPQL constructor expression in
 * {@link VisitRepository#findUpcomingVisits}.
 *
 * @param date the date of the visit
 * @param petName the name of the pet being visited
 * @param ownerFirstName the first name of the pet's owner
 * @param ownerLastName the last name of the pet's owner
 * @param description a brief description of the visit
 */
public record UpcomingVisitDto(LocalDate date, String petName, String ownerFirstName, String ownerLastName,
		String description) {

}
