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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Collections;
import java.util.List;

import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Test class for the {@link VetController}
 */
@WebMvcTest(VetController.class)
@DisabledInNativeImage
@DisabledInAotMode
class VetControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private VetRepository vets;

	private Vet james() {
		Vet james = new Vet();
		james.setFirstName("James");
		james.setLastName("Carter");
		james.setId(1);
		return james;
	}

	private Vet helen() {
		Vet helen = new Vet();
		helen.setFirstName("Helen");
		helen.setLastName("Leary");
		helen.setId(2);
		Specialty radiology = new Specialty();
		radiology.setId(1);
		radiology.setName("radiology");
		helen.addSpecialty(radiology);
		return helen;
	}

	@BeforeEach
	void setup() {
		Specialty radiology = new Specialty();
		radiology.setId(1);
		radiology.setName("radiology");

		// Default: findAll returns both vets
		given(this.vets.findAll()).willReturn(Lists.newArrayList(james(), helen()));
		given(this.vets.findAll(any(Pageable.class))).willReturn(new PageImpl<>(Lists.newArrayList(james(), helen())));

		// Filter by "radiology" → only helen
		given(this.vets.findBySpecialtyName(eq("radiology"), any(Pageable.class)))
			.willReturn(new PageImpl<>(List.of(helen())));

		// Filter by unknown specialty → empty
		given(this.vets.findBySpecialtyName(eq("cardiology"), any(Pageable.class)))
			.willReturn(new PageImpl<>(Collections.emptyList()));

		// Filter by "none" → only james (no specialties)
		given(this.vets.findWithNoSpecialties(any(Pageable.class))).willReturn(new PageImpl<>(List.of(james())));
	}

	// ---- Original tests (backward compatibility) ----

	@Test
	void testShowVetListHtml() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("listVets"))
			.andExpect(view().name("vets/vetList"));
	}

	@Test
	void testShowResourcesVetList() throws Exception {
		ResultActions actions = mockMvc.perform(get("/vets").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk());
		actions.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.vetList[0].id").value(1));
	}

	// ---- New filter tests (Task 2.0) ----

	@Test
	void testShowVetListNoFilter() throws Exception {
		// No specialty param → returns all vets, backward compatible
		mockMvc.perform(get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("listVets"))
			.andExpect(model().attribute("specialtyFilter", is("all")))
			.andExpect(view().name("vets/vetList"));
	}

	@Test
	void testShowVetListFilterByAll() throws Exception {
		// specialty=all → returns all vets
		mockMvc.perform(get("/vets.html").param("specialty", "all").param("page", "1"))
			.andExpect(status().isOk())
			.andExpect(model().attribute("specialtyFilter", is("all")))
			.andExpect(model().attributeExists("listVets"))
			.andExpect(view().name("vets/vetList"));
	}

	@Test
	void testShowVetListFilterBySpecialty() throws Exception {
		// specialty=radiology → returns only helen (1 vet)
		mockMvc.perform(get("/vets.html").param("specialty", "radiology").param("page", "1"))
			.andExpect(status().isOk())
			.andExpect(model().attribute("specialtyFilter", is("radiology")))
			.andExpect(model().attribute("listVets", hasSize(1)))
			.andExpect(view().name("vets/vetList"));
	}

	@Test
	void testShowVetListFilterByNone() throws Exception {
		// specialty=none → returns only james (no specialties, 1 vet)
		mockMvc.perform(get("/vets.html").param("specialty", "none").param("page", "1"))
			.andExpect(status().isOk())
			.andExpect(model().attribute("specialtyFilter", is("none")))
			.andExpect(model().attribute("listVets", hasSize(1)))
			.andExpect(view().name("vets/vetList"));
	}

	@Test
	void testModelContainsSpecialtyFilterAttributes() throws Exception {
		// Model must always contain specialtyFilter and allSpecialties
		mockMvc.perform(get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("specialtyFilter"))
			.andExpect(model().attributeExists("allSpecialties"))
			.andExpect(view().name("vets/vetList"));
	}

}
