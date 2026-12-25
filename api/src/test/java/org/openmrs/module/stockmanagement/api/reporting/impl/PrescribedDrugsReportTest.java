package org.openmrs.module.stockmanagement.api.reporting.impl;

import org.junit.Before;
import org.junit.Test;
import org.openmrs.Concept;
import org.openmrs.api.context.Context;
import org.openmrs.test.BaseModuleContextSensitiveTest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Up to version 3.1.1 the module proposed two concepts of another implementation to find the
 * dispensing place chosen by the prescriber. Installations without them could not get any report of
 * prescriptions.
 */
public class PrescribedDrugsReportTest extends BaseModuleContextSensitiveTest {
	
	private static final String FORMER_DEFAULT = "0ebc62ac-4a43-4bbb-a9af-e4269e0f143f";
	
	private final PrescribedDrugsReport report = new FulfillmentPrescriptionsReport();
	
	@Before
	public void setup() throws Exception {
		initializeInMemoryDatabase();
	}
	
	@Test
	public void getOptionalConceptId_shouldIgnoreAConceptTheInstallationDoesNotHave() {
		assertNull(report.getOptionalConceptId(FORMER_DEFAULT));
	}
	
	@Test
	public void getOptionalConceptId_shouldIgnoreASettingLeftBlank() {
		assertNull(report.getOptionalConceptId(null));
		assertNull(report.getOptionalConceptId(" "));
	}
	
	@Test
	public void getOptionalConceptId_shouldFindAnExistingConcept() {
		Concept concept = Context.getConceptService().getConcept(3);
		
		assertEquals(concept.getConceptId(), report.getOptionalConceptId(concept.getUuid()));
	}
}
