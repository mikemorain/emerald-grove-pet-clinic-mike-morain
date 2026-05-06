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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Web layer tests for {@link UpcomingVisitController}.
 */
@WebMvcTest(UpcomingVisitController.class)
@DisabledInNativeImage
@DisabledInAotMode
class UpcomingVisitControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private VisitRepository visitRepository;

	@BeforeEach
	void setUp() {
		given(visitRepository.findUpcomingVisits(any(LocalDate.class), any(LocalDate.class))).willReturn(List.of());
	}

	@Test
	void testShowUpcomingVisitsReturnsOk() throws Exception {
		mockMvc.perform(get("/visits/upcoming")).andExpect(status().isOk());
	}

	@Test
	void testShowUpcomingVisitsReturnsCorrectView() throws Exception {
		mockMvc.perform(get("/visits/upcoming")).andExpect(view().name("visits/upcomingVisits"));
	}

	@Test
	void testShowUpcomingVisitsHasUpcomingVisitsModelAttribute() throws Exception {
		mockMvc.perform(get("/visits/upcoming")).andExpect(model().attributeExists("upcomingVisits"));
	}

	@Test
	void testShowUpcomingVisitsHasDaysModelAttribute() throws Exception {
		mockMvc.perform(get("/visits/upcoming")).andExpect(model().attributeExists("days"));
	}

	@Test
	void testDefaultDaysIsSeven() throws Exception {
		mockMvc.perform(get("/visits/upcoming")).andExpect(model().attribute("days", 7));
	}

	@Test
	void testDaysParamAboveMaxIsClampedTo90() throws Exception {
		mockMvc.perform(get("/visits/upcoming").param("days", "200")).andExpect(model().attribute("days", 90));
	}

	@Test
	void testDaysParamBelowMinIsClampedTo1() throws Exception {
		mockMvc.perform(get("/visits/upcoming").param("days", "0")).andExpect(model().attribute("days", 1));
	}

	@Test
	void testNegativeDaysIsClampedTo1() throws Exception {
		mockMvc.perform(get("/visits/upcoming").param("days", "-5")).andExpect(model().attribute("days", 1));
	}

	@Test
	void testExactlyMaxDaysIsAllowed() throws Exception {
		mockMvc.perform(get("/visits/upcoming").param("days", "90")).andExpect(model().attribute("days", 90));
	}

	@Test
	void testExactlyMinDaysIsAllowed() throws Exception {
		mockMvc.perform(get("/visits/upcoming").param("days", "1")).andExpect(model().attribute("days", 1));
	}

	@Test
	void testUpcomingVisitsContainsReturnedDtos() throws Exception {
		UpcomingVisitDto dto = new UpcomingVisitDto(LocalDate.now().plusDays(1), "Max", "George", "Franklin",
				"annual checkup");
		given(visitRepository.findUpcomingVisits(any(LocalDate.class), any(LocalDate.class))).willReturn(List.of(dto));

		mockMvc.perform(get("/visits/upcoming")).andExpect(model().attribute("upcomingVisits", List.of(dto)));
	}

}
