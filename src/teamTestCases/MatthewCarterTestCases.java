package teamTestCases;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import chocAn.DirectoryHandler;
import dataCenter.DataCenter;
import dataCenter.InvalidStateException;
import dataCenter.Service;
import chocAn.ProviderDirectory;



class MatthewCarterTestCases {
    private DirectoryHandler directoryHandler;
    private DataCenter dataCenter;

    @BeforeEach
    void setUp() {
        dataCenter = new DataCenter();
        directoryHandler = new DirectoryHandler(dataCenter);
    }

    // Created By Lucy Bonhus
    @Test
    void testAddService() throws InvalidStateException {
        // Create a new service
        Service s = new Service(123, "ServiceName", 50.0); // Replace "ServiceName" with actual service name
        directoryHandler.addService(s);

        
        assertTrue(dataCenter.getAllServices().contains(s));
    }
    
    @Test
    void testRequestPublicDirectory() throws InvalidStateException {
    	Service[] services = {
                new Service(111, "ServiceName1", 30.0),
                new Service(222, "ServiceName2", 40.0)
        };

        
        ProviderDirectory providerDirectory = new ProviderDirectory(services);

        
        directoryHandler.providerDirectories.add(providerDirectory);

        
        String expectedResult = "Provider Directory:\n" +
                                 "Service Code: 111\n" +
                                 "Service Name: ServiceName1\n" +
                                 "Service Fee: 30.0\n\n" +
                                 "\n" +
                                 "Provider Directory:\n" +
                                 "Service Code: 222\n" +
                                 "Service Name: ServiceName2\n" +
                                 "Service Fee: 40.0\n\n" +
                                 "\n";

        
        assertEquals(expectedResult, directoryHandler.requestPublicDirectory());
    }
    
    @Test
    void testProviderDirectory() throws InvalidStateException {
    	Service[] services = {
    			new Service(111, "Service1", 30.0),
    			new Service(222, "Service2", 40.0)
    	};
    	
    	ProviderDirectory providerDirectory = new ProviderDirectory(services);

       
        assertArrayEquals(services, providerDirectory.services);
    }
}








