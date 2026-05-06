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

import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

/**
 * {@code Validator} for {@code Visit} forms.
 * <p>
 * Enforces the rule that a visit date must be today or in the future. Past dates and null
 * dates are rejected.
 * </p>
 */
public class VisitValidator implements Validator {

	private static final String PAST_DATE = "pastDate";

	@Override
	public void validate(Object obj, Errors errors) {
		Visit visit = (Visit) obj;
		LocalDate date = visit.getDate();
		if (date == null || date.isBefore(LocalDate.now())) {
			errors.rejectValue("date", PAST_DATE, "must be today or in the future");
		}
	}

	/**
	 * This Validator validates <em>only</em> {@link Visit} instances.
	 */
	@Override
	public boolean supports(Class<?> clazz) {
		return Visit.class.isAssignableFrom(clazz);
	}

}
