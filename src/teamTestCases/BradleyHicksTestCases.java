package teamTestCases;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import chocAn.ChocAn;
import chocAn.ChocAn.MemberIdValidationStatus;
import dataCenter.DataCenter.InvalidMemberNumberException;
import dataCenter.InvalidStateException;
import dataCenter.Member;
import dataCenter.Member.Status;

class BradleyHicksTestCases {
	ChocAn testChocAn = new ChocAn("null");
	
	/*Function created by Bradley Hicks*/
	@Test
	void testAuthenticate() {
		testChocAn.generateDummyData();
		String[] managerLogin = {"Manager","manager","password"};
		String[] operatorLogin = {"Operator","operator","password"};
		String[] providerLogin = {"Provider", "1" ,"money"};
		
		assertTrue(testChocAn.authenticate(managerLogin));
		assertTrue(testChocAn.authenticate(operatorLogin));
		assertTrue(testChocAn.authenticate(providerLogin));
		
	}
	
	/*Function created by Bradley Hicks*/
	@Test
	void testAddMember() {
		try {
			Member newMember = new Member(1, "testName", "testAddress","testCity", "testState", 12345, Member.Status.Valid, 0);
			int result = testChocAn.addMember("testName", "testAddress","testCity", "testState", 12345);
		
			assertEquals(newMember.name, testChocAn.lookupMember(result).name);
			assertEquals(newMember.status, testChocAn.lookupMember(result).status);
			assertEquals(newMember.streetAddress, testChocAn.lookupMember(result).streetAddress);
			assertEquals(newMember.city, testChocAn.lookupMember(result).city);
			assertEquals(newMember.state, testChocAn.lookupMember(result).state);
			assertEquals(newMember.zipcode, testChocAn.lookupMember(result).zipcode);
			assertEquals(newMember.balance, testChocAn.lookupMember(result).balance);
		} catch(InvalidStateException e) {
			assertFalse(true);
		} catch(InvalidMemberNumberException e) {
			assertFalse(true);
		}
	}
	
	
	/*Function created by Jarl Evanson*/
	@Test
	void testValidateMemberId() {
		testChocAn.generateDummyData();
		Member.Status statusValid;
		Member.Status statusInvalid;
		try {
			
			statusValid = testChocAn.lookupMember(1).status;
			assertEquals(statusValid, Member.Status.Valid);
			
		}catch(InvalidMemberNumberException e) {
			assertFalse(true);
		}
		
		try {
			
			statusInvalid = testChocAn.lookupMember(-1).status;
			statusInvalid = testChocAn.lookupMember(999999).status;
			assertFalse(true);
		}catch(InvalidMemberNumberException e) {
			assertTrue(true);
		}
		
	}

}
