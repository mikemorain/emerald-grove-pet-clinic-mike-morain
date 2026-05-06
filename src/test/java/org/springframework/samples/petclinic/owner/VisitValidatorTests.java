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
import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.Errors;
import org.springframework.validation.MapBindingResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for {@link VisitValidator}
 */
@ExtendWith(MockitoExtension.class)
@DisabledInNativeImage
public class VisitValidatorTests {

	private VisitValidator visitValidator;

	private Visit visit;

	private Errors errors;

	@BeforeEach
	void setUp() {
		visitValidator = new VisitValidator();
		visit = new Visit();
		errors = new MapBindingResult(new HashMap<>(), "visit");
	}

	@Test
	void shouldAcceptToday() {
		visit.setDate(LocalDate.now());
		visit.setDescription("Check-up");

		visitValidator.validate(visit, errors);

		assertFalse(errors.hasFieldErrors("date"), "Today's date should be accepted but was rejected");
	}

	@Test
	void shouldAcceptFutureDate() {
		visit.setDate(LocalDate.now().plusDays(1));
		visit.setDescription("Check-up");

		visitValidator.validate(visit, errors);

		assertFalse(errors.hasFieldErrors("date"), "A future date should be accepted but was rejected");
	}

	@Nested
	class ValidateHasErrors {

		@Test
		void shouldRejectPastDate() {
			visit.setDate(LocalDate.now().minusDays(1));
			visit.setDescription("Check-up");

			visitValidator.validate(visit, errors);

			assertTrue(errors.hasFieldErrors("date"), "A past date should be rejected but was accepted");
		}

		@Test
		void shouldRejectNullDate() {
			visit.setDate(null);
			visit.setDescription("Check-up");

			visitValidator.validate(visit, errors);

			assertTrue(errors.hasFieldErrors("date"), "A null date should be rejected but was accepted");
		}

	}

}
