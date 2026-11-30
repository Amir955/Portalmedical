package com.example.PortalMedical.DTO;

import com.example.PortalMedical.enteties.RegimeCnam;

/** The patient's CNAM cover, saved on its own (PUT /patient/{id}/cnam). */
public class PatientCnamRequest {

	private RegimeCnam regimeCnam;
	private String matriculeCnam;
	private boolean apci;
	private String apciAffection;

	public RegimeCnam getRegimeCnam() {
		return regimeCnam;
	}

	public void setRegimeCnam(RegimeCnam regimeCnam) {
		this.regimeCnam = regimeCnam;
	}

	public String getMatriculeCnam() {
		return matriculeCnam;
	}

	public void setMatriculeCnam(String matriculeCnam) {
		this.matriculeCnam = matriculeCnam;
	}

	public boolean isApci() {
		return apci;
	}

	public void setApci(boolean apci) {
		this.apci = apci;
	}

	public String getApciAffection() {
		return apciAffection;
	}

	public void setApciAffection(String apciAffection) {
		this.apciAffection = apciAffection;
	}
}
