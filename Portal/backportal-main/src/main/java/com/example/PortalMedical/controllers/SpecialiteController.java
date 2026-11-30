package com.example.PortalMedical.controllers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.PortalMedical.enteties.Specialite;

/** Public list of doctors' specialties (sign-up, profile, search filters, referral letters). */
@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class SpecialiteController {

	@GetMapping("/specialites")
	public List<Map<String, String>> getSpecialites() {
		List<Map<String, String>> list = new ArrayList<>();
		for (Specialite specialite : Specialite.values()) {
			Map<String, String> item = new LinkedHashMap<>();
			item.put("slug", specialite.getSlug());
			item.put("label", specialite.getLabel());
			item.put("hint", specialite.getHint());
			item.put("keywords", specialite.getKeywords());
			list.add(item);
		}
		return list;
	}
}
