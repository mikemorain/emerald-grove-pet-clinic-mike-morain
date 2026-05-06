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

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @author Juergen Hoeller
 * @author Mark Fisher
 * @author Ken Krebs
 * @author Arjen Poutsma
 */
@Controller
class VetController {

	private static final int PAGE_SIZE = 5;

	private final VetRepository vetRepository;

	public VetController(VetRepository vetRepository) {
		this.vetRepository = vetRepository;
	}

	@GetMapping("/vets.html")
	public String showVetList(@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "all") String specialty, Model model) {
		Vets vets = new Vets();
		Page<Vet> paginated = findPaginated(page, specialty);
		vets.getVetList().addAll(paginated.toList());
		model.addAttribute("specialtyFilter", specialty);
		model.addAttribute("allSpecialties", loadSpecialtyNames());
		return addPaginationModel(page, paginated, model);
	}

	private String addPaginationModel(int page, Page<Vet> paginated, Model model) {
		List<Vet> listVets = paginated.getContent();
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", paginated.getTotalPages());
		model.addAttribute("totalItems", paginated.getTotalElements());
		model.addAttribute("listVets", listVets);
		return "vets/vetList";
	}

	/**
	 * Returns a paginated list of vets, optionally filtered by specialty.
	 * @param page 1-based page number
	 * @param specialty "all" for no filter, "none" for vets without any specialty, or a
	 * specialty name to match
	 * @return paginated {@link Vet} results
	 */
	private Page<Vet> findPaginated(int page, String specialty) {
		Pageable pageable = PageRequest.of(page - 1, PAGE_SIZE);
		if ("none".equalsIgnoreCase(specialty)) {
			return vetRepository.findWithNoSpecialties(pageable);
		}
		if (specialty == null || specialty.isBlank() || "all".equalsIgnoreCase(specialty)) {
			return vetRepository.findAll(pageable);
		}
		return vetRepository.findBySpecialtyName(specialty, pageable);
	}

	/**
	 * Loads the sorted list of all distinct specialty names for the filter control.
	 * @return sorted list of specialty name strings
	 */
	private List<String> loadSpecialtyNames() {
		return vetRepository.findAll()
			.stream()
			.flatMap(vet -> vet.getSpecialties().stream())
			.map(Specialty::getName)
			.distinct()
			.sorted()
			.collect(Collectors.toList());
	}

	@GetMapping({ "/vets" })
	public @ResponseBody Vets showResourcesVetList() {
		// Here we are returning an object of type 'Vets' rather than a collection of Vet
		// objects so it is simpler for JSon/Object mapping
		Vets vets = new Vets();
		vets.getVetList().addAll(this.vetRepository.findAll());
		return vets;
	}

}
