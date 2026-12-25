package org.openmrs.module.stockmanagement;

import org.junit.Before;
import org.junit.Test;
import org.openmrs.module.stockmanagement.api.Privileges;
import org.openmrs.module.stockmanagement.api.dto.BatchJobDTO;
import org.openmrs.module.stockmanagement.api.model.BatchJobType;
import org.openmrs.module.stockmanagement.api.validator.BatchJobValidator;
import org.openmrs.test.BaseModuleContextSensitiveTest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

/**
 * The list of reports only shows those of the locations a user works at, and the file is only
 * handed over to them. Both the location and the privilege are taken from the parameters by
 * {@link BatchJobValidator}: a report saved without them is generated but never listed, and anyone
 * who knows its uuid can download it.
 */
public class BatchJobValidatorTest extends BaseModuleContextSensitiveTest {
	
	private static final String LOCATION_UUID = "8d6c993e-c2cc-11de-8d13-0010c6dffd0f";
	
	private final BatchJobValidator validator = new BatchJobValidator();
	
	@Before
	public void setup() throws Exception {
		initializeInMemoryDatabase();
	}
	
	private BatchJobDTO newReport(String... parameters) {
		BatchJobDTO report = new BatchJobDTO();
		report.setBatchJobType(BatchJobType.Report);
		report.setDescription("Stock on hand");
		report.setParameters("param.report=STOCK_STATUS_REPORT\r\n" + String.join("\r\n", parameters));
		return report;
	}
	
	private Errors validate(BatchJobDTO report) {
		Errors errors = new BeanPropertyBindingResult(report, "batchJobDTO");
		validator.validate(report, errors);
		return errors;
	}
	
	@Test
	public void validate_shouldKeepTheLocationAndThePrivilegeOfAReport() {
		BatchJobDTO report = newReport("param.Location.value=" + LOCATION_UUID, "param.ChildLocations.value=true");
		
		assertFalse(validate(report).hasErrors());
		assertEquals(LOCATION_UUID, report.getLocationScopeUuid());
		assertEquals(Privileges.APP_STOCKMANAGEMENT_REPORTS, report.getPrivilegeScope());
	}
	
	@Test
	public void validate_shouldRejectAReportWithoutALocation() {
		Errors errors = validate(newReport("param.ChildLocations.value=true"));
		
		assertNotNull(errors.getFieldError("parameters"));
		assertEquals("Location is required", errors.getFieldError("parameters").getCode());
	}
	
	@Test
	public void validate_shouldRejectAReportOfAnUnknownLocation() {
		Errors errors = validate(newReport("param.Location.value=unknown-location"));
		
		assertNotNull(errors.getFieldError("parameters"));
		assertEquals("Invalid value for Location", errors.getFieldError("parameters").getCode());
	}
}
