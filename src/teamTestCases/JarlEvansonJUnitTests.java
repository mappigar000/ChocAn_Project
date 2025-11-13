package teamTestCases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.ByteBuffer;

import org.junit.jupiter.api.Test;

import chocAn.ChocAn;
import chocAn.MemberReport;
import dataCenter.InvalidFormatException;
import dataCenter.InvalidStateException;
import dataCenter.Member;
import dataCenter.Provider;
import dataCenter.Service;
import dataCenter.DataCenter.InvalidMemberNumberException;

public class JarlEvansonJUnitTests {
    /* 
     * Testing feature created by Jarl Evanson
    */
    @Test
    void testDeterministicMemberSerialization() {
        ByteBuffer buffer = ByteBuffer.allocate(2 * 1024);

        try {
            Member before = new Member(2, "Test String\uFFFF", "Test Address", "Test City", "Test State", 5, Member.Status.Valid, 50.0);

            before.serialize(buffer);
            buffer.flip();

            Member after = Member.deserialize(buffer);

            assertEquals(before.number, after.number);
            assertEquals(before.status, after.status);
            assertEquals(before.balance, after.balance);
            assertEquals(before.name, after.name);
            assertEquals(before.streetAddress, after.streetAddress);
            assertEquals(before.city, after.city);
            assertEquals(before.state, after.state);
            assertEquals(before.zipcode, after.zipcode);
        } catch(InvalidStateException e) {
            assertFalse(true);
        } catch(InvalidFormatException e) {
            assertFalse(true);
        }
    }

    /* 
     * Testing feature created by Jarl Evanson
    */
    @Test
    void testDeterministicProviderSerialization() {
        ByteBuffer buffer = ByteBuffer.allocate(2 * 1024);

        try {
            Provider before = new Provider(2, "Test String\uFFFF", "Test Address", "Test City", "Test State", 5, "money");

            before.serialize(buffer);
            buffer.flip();

            Provider after = Provider.deserialize(buffer);

            assertEquals(before.number, after.number);
            assertEquals(before.password, after.password);
            assertEquals(before.name, after.name);
            assertEquals(before.streetAddress, after.streetAddress);
            assertEquals(before.city, after.city);
            assertEquals(before.state, after.state);
            assertEquals(before.zipcode, after.zipcode);
        } catch(InvalidStateException e) {
            assertFalse(true);
        } catch(InvalidFormatException e) {
            assertFalse(true);
        }
    }

    /* 
     * Testing function created by combination of Garrett and Bradley
    */
    @Test
    void correctReportGeneration() {
        ChocAn chocAn = new ChocAn("dummy/");

        try {
            chocAn.addService(new Service(1, "Therapy", 50.0));

            int memberNumber = chocAn.addMember("Dr. Life", "Death Street", "Annihilation City", "MN", 66);
            int providerNumber = chocAn.addProvider("Walk-in Therapy", "null", "null", "null", 0);
    
            chocAn.writeServiceRecord("01-01-2024", providerNumber, memberNumber, 1, "Comments");

            MemberReport report = chocAn.runMemberReport(memberNumber);

            assertEquals(report.member.name, "Dr. Life");
            assertEquals(report.member.streetAddress, "Death Street");
            assertEquals(report.member.city, "Annihilation City");
            assertEquals(report.member.state, "MN");
            assertEquals(report.member.zipcode, 66);

            assertEquals(report.utilizedServices.size(), 1);
            assertEquals(report.utilizedServices.get(0).dateOfService, "01-01-2024");
            assertEquals(report.utilizedServices.get(0).providerName, "Walk-in Therapy");
            assertEquals(report.utilizedServices.get(0).serviceName, "Therapy");
        } catch(InvalidMemberNumberException | InvalidStateException e) {
            throw new RuntimeException(e);
        }
    }
}
