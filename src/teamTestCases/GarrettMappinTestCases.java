package teamTestCases;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.ArrayList;

import chocAn.ChocAn.MemberIdValidationStatus;
import dataCenter.DataCenter.InvalidMemberNumberException;
import dataCenter.DataCenter.InvalidProviderNumberException;
import dataCenter.*;
import chocAn.*;

public class GarrettMappinTestCases {
    private ChocAn testChocAn = new ChocAn("null");
    private DataCenter dataCenter;
    
    ReportHandler testReportHandler = new ReportHandler(dataCenter);

    /* Function created by Garrett */
    @Test
	public void testcreateMemberReport() throws InvalidMemberNumberException {
		testChocAn.generateDummyData();
        try {
            Member member = new Member(1, "Joe Smith", "Street Road", "Town Lake", "IN", 4444, Member.Status.Valid, 0);
            List<MemberReport.UtilizedService> utilizedServices = new ArrayList<>();
            utilizedServices.add(new MemberReport.UtilizedService("01-24-2024", "Business Inc.", "Counseling"));
            utilizedServices.add(new MemberReport.UtilizedService("03-24-2024", "Business Inc.", "Aerobics"));
            utilizedServices.add(new MemberReport.UtilizedService("02-24-2024", "Bankers Inc.", "Dietitian"));
    
            MemberReport expectedResult = new MemberReport(member, utilizedServices);
    
            assertEquals(expectedResult,testReportHandler.createMemberReport(1));
        } catch(InvalidStateException e) {
            assertFalse(true);
        }
	}
    
    /* Function created by Garrett */
    @Test
    public void testcreateProviderReport() throws InvalidProviderNumberException {
        testReportHandler.createProviderReport(1);
    }
}