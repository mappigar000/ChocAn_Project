package teamTestCases;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.time.Instant;
import java.time.LocalDate;

import dataCenter.DataCenter;
import dataCenter.DataCenter.*;
import dataCenter.InvalidStateException;
import dataCenter.Member.Status;
import dataCenter.Member;
import dataCenter.Service;
import dataCenter.ServiceRecord;

public class GatesArnoldTestCases {
    DataCenter d;
    Member m;
    Service s;
    
	@Test
	public void testServiceCodeException() {
		InvalidServiceCodeException thrown = Assertions.assertThrows(InvalidServiceCodeException.class, () -> {
			d = new DataCenter("save_data");
			s = new Service(35071, "John Doe", 56.10);
			d.addService(s);
			d.lookupService(0);
		});
		
		Assertions.assertEquals("0 is not a valid service code", thrown.getMessage());
	}
	
	@Test
	public void testMember() {
		InvalidStateException thrown = Assertions.assertThrows(InvalidStateException.class, () -> {
			m = new Member(1000000001, "John Doe", "1234 Main Street", "Springfield", "IL", 34021, Status.Valid, 56.10);
		});
		Assertions.assertEquals("Member number must be less than or equal to 9 digits", thrown.getMessage());
	}
	
	// Function created by Jarl here
	@Test
	public void testDeleteMember() {
		InvalidMemberNumberException thrown = Assertions.assertThrows(InvalidMemberNumberException.class, () -> {
			d = new DataCenter("save_data");
			d.addMember("John Doe", "1234 Main Street", "Springfield", "IL", 34021);
			d.deleteMember(1);
			d.addMember("John Doe", "1234 Main Street", "Springfield", "IL", 34021);
			d.deleteMember(0);
		});
		Assertions.assertEquals("0 is not a valid member number", thrown.getMessage());
	}
}
