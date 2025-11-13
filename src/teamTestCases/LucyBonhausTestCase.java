package teamTestCases;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import chocAn.DirectoryHandler;
import dataCenter.Service;
import dataCenter.DataCenter;
import dataCenter.InvalidFormatException;
import dataCenter.InvalidStateException;
import java.util.List;


class LucyBonhausTestCase {
	private DirectoryHandler directoryHandler; 
	

	@BeforeEach  
    public void setUp() {
        DataCenter dataCenter = new DataCenter();
        directoryHandler = new DirectoryHandler(dataCenter);
    }

    @Test 
    public void testAddService() {
       Service service1 = new Service(111, "Service 1",0);
       directoryHandler.addService(service1);

       List<Service> getAllServices = directoryHandler.getDataCenter().getAllServices();
        assertEquals(1, getAllServices().size());
        assertEquals(service1, getAllServices().get(0));
    }
	 
    @Test
    public void testfindServiceCode() {
       Service service1 = new Service(111, "Service 1", 0);
       directoryHandler.addService(service1);
       
       int serviceCode = directoryHandler.findServiceCode("Service 1");
        assertEquals(111, serviceCode);
    }
    @Test
    public void testFindServiceCodeWithNonExistingService() {
        Service service1 = new Service(111, "Service 1", 0);
        directoryHandler.addService(service1);
        
        assertThrows(InvalidStateException.class, () -> {
            directoryHandler.findServiceCode("Service 2");
        });
        
    }
    
    
     @Test
     void testInvalidFormatException() {
     String expectedMessage = "Invalid format: input is not in the right format.";

     InvalidFormatException exception = assertThrows(InvalidFormatException.class, () ->{
     	throw new InvalidFormatException (expectedMessage); 
   });   
     assertNotNull(exception);
     assertEquals(expectedMessage, exception.getMessage());
     }
}

 
