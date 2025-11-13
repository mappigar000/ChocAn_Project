// Edited by Bradley Hicks and Jarl Evanson
// Commented by Bradley Hicks

package chocAn;

import java.io.IOException;
import java.util.List;

import dataCenter.DataCenter;
import dataCenter.DataCenter.InvalidMemberNumberException;
import dataCenter.DataCenter.InvalidProviderNumberException;
import dataCenter.DataCenter.InvalidServiceCodeException;
import dataCenter.InvalidFormatException;
import dataCenter.InvalidStateException;
import dataCenter.Member;
import dataCenter.Provider;
import dataCenter.Service;

/**
 * This class acts as a connector, linking the GuiTerminal class and user to the rest
 * of the program. Specifically, this class loads and saves the dataCenter
 * and allows for the calling of functions from other classes.
 * 
 * @author Bradley Hicks and Jarl Evanson
 */
public class ChocAn {
	private DataCenter dataCenter;
	private DirectoryHandler directoryHandler = null;
	private ReportHandler reportHandler = null;
	
	/**
	 * This enumerated data type has 3 states and allows for
	 * the tracking of validation status
	 */
	public static enum MemberIdValidationStatus {
		Valid,
		Suspended,
		InvalidId,
	}
	
	/**
	 * This function is the class constructor for the ChocAn class.
	 * Its only parameter is loadPath, which is used to load the data
	 * center and set up the handlers.
	 * 
	 * @param loadPath	String path that references a storeDirectory to load		
	 */
	public ChocAn(String loadPath) {
		this.dataCenter = new DataCenter(loadPath);
		this.directoryHandler = new DirectoryHandler(this.dataCenter);
		this.reportHandler = new ReportHandler(this.dataCenter);
	}

	/**
	 * This function generates logins and data that simulates what
	 * would be saved and used in the system. This allows for testing
	 * as well as a basic understanding of how the program works
	 * 
	 * @throws IllegalArgumentException
	 */
	public void generateDummyData() {
		try {
			this.dataCenter.addManagerLogin("manager", "password");
		} catch(IllegalArgumentException e) {
			this.dataCenter.updateManagerLogin("manager", "password");
		}
		try {
			this.dataCenter.addOperatorLogin("operator", "password");
		} catch(IllegalArgumentException e) {
			this.dataCenter.updateOperatorLogin("operator", "password");
		}

		try { this.dataCenter.addService(new Service(0, "Counseling", 100.0)); } catch(InvalidStateException e) {}
		try { this.dataCenter.addService(new Service(598470, "Dietitian", 200.0)); } catch(InvalidStateException e) {}
		try { this.dataCenter.addService(new Service(883948, "Aerobics", 50.0)); } catch(InvalidStateException e) {}

	 
		int providerNumber1 = this.dataCenter.addProvider("Business Inc.", "Road Street", "Fake City", "AL", 0); 
		this.dataCenter.updateProviderLogin(providerNumber1, "money");
		int providerNumber2 = this.dataCenter.addProvider("Bankers Inc.", "Money Street", "Dollar City", "NY", 500); 
		this.dataCenter.updateProviderLogin(providerNumber2, "profit");

		int memberNumber1 = this.dataCenter.addMember("Joe Smith", "Street Road", "Town Lake", "IN", 4444);
		int memberNumber2 = this.dataCenter.addMember("Mike Adams", "123 Road", "Old Town", "AL", 4433);

		System.out.println("Business Inc.: " + providerNumber1);
		System.out.println("Banker Inc.: " + providerNumber2);
		System.out.println("Joe Smith.: " + memberNumber1);
		System.out.println("Mike Adams: " + memberNumber2);

		this.dataCenter.addServiceRecord("01-24-2024", providerNumber1, memberNumber1, 0, "Test Comment");
		this.dataCenter.addServiceRecord("02-24-2024", providerNumber1, memberNumber2, 598470, "Test Comment");
		this.dataCenter.addServiceRecord("03-24-2024", providerNumber1, memberNumber1, 883948, "Test Comment");
		this.dataCenter.addServiceRecord("01-24-2024", providerNumber2, memberNumber2, 0, new String());
		this.dataCenter.addServiceRecord("02-24-2024", providerNumber2, memberNumber1, 598470, "Test Comment");
		this.dataCenter.addServiceRecord("03-24-2024", providerNumber2, memberNumber2, 883948, "Test Comment");
	}
	
	/**
	 * This function saves any changes made to the dataCenter
	 * 
	 * @throws IOException, InvalidFormatException
	 */
	public void saveDataCenter() throws IOException, InvalidFormatException {
		this.dataCenter.save();
	}

	/**
	 * This function loads the dataCenter
	 * 
	 * @throws IOException, InvalidFormatException
	 */
	public void loadDataCenter() throws IOException, InvalidFormatException {
		this.dataCenter.load();
	}
    
	/**
	 * This function takes in a member number and return the member status associated with it
	 * 
	 * @param memberNumber					integer number linked with a specific Member instance
	 * @return 								returns the state of the MemberId
	 * @throws InvalidMemberNumberException
	 */
	public MemberIdValidationStatus validateMemberId(int memberNumber) {
		try {
			Member.Status status = this.dataCenter.lookupMember(memberNumber).status;

			switch(status) {
				case Valid:
					return MemberIdValidationStatus.Valid;
				case Suspended:
					return MemberIdValidationStatus.Suspended;
			}
		} catch(InvalidMemberNumberException e) {
			return MemberIdValidationStatus.InvalidId;
		}
		return MemberIdValidationStatus.InvalidId;
	}
	
	/**
	 * This function takes in a service code and returns the service associated with it
	 * 
	 * @param serviceCode						integer code associated with a specific Service
	 * @return  								returns the Service associated with the serviceCode
	 * @throws InvalidServiceCodeException
	 */
	public Service lookupServiceCode(int serviceCode) throws InvalidServiceCodeException {
		return dataCenter.lookupService(serviceCode);
	}

	/**
	 * This function takes in data required for a service record and creates a new one with it
	 * 
	 * @param dateProvided, providerNumber, memberNumber, serviceCode, comments		data associated with a serviceRecord
	 */
	public void writeServiceRecord(String dateProvided, int providerNumber, int memberNumber, int serviceCode, String comments) {
		dataCenter.addServiceRecord(dateProvided, providerNumber, memberNumber, serviceCode, comments);
	}

	/**
	 * This function takes in all the required parameters for a member and creates a new member using them
	 * 
	 * @param memberNumber			integer identifying number of Member
	 * @param name					String name of Member
	 * @param streetAddress			String streetAddress of Member
	 * @param city					String city of Member
	 * @param state					String state of Member
	 * @param zipcode				five or less digit integer zipcode of Member
	 * @return						returns the memberNumber associated with newly created Member
	 */
	public int addMember(String name, String streetAddress, String city, String state, int zipcode) {
		return dataCenter.addMember(name, streetAddress, city, state, zipcode);
	}

	/**
	 * This function takes in a member number and returns the member associated with it
	 * 
	 * @param memberNumber						integer associated with a specific Member
	 * @return 									returns Member associated with number provided
	 * @throws InvalidMemberNumberException
	 */
	public Member lookupMember(int memberNumber) throws InvalidMemberNumberException {
		return dataCenter.lookupMember(memberNumber);
	}

	/**
	 * This function takes in member data and a member number and updates the member information
	 * associated with that member number
	 * 
	 * @param memberNumber			integer identifying number of Member
	 * @param name					String name of Member
	 * @param streetAddress			String streetAddress of Member
	 * @param city					String city of Member
	 * @param state					String state of Member
	 * @param zipcode				five or less digit integer zipcode of Member
	 */
	public void updateMember(int memberNumber, String name, String streetAddress, String city, String state, int zipcode) throws InvalidMemberNumberException {
		dataCenter.updateMember(memberNumber, name, streetAddress, city, state, zipcode);
	}
	
	/**
	 * This function takes in a memberNumber and deletes the member associated with it
	 * 
	 * @param memberNumber		integer associated with a specific Member
	 */
	public void deleteMember(int memberNumber) throws InvalidMemberNumberException {
		dataCenter.deleteMember(memberNumber);
	}

	/**
	 * This function takes in the data required for a provider and creates a new one with it,
	 * returning the provider number of the provider created
	 * 
	 * @param providerNumber		integer identifying number of Provider
	 * @param name					String name of Provider
	 * @param streetAddress			String streetAddress of Provider
	 * @param city					String city of Provider
	 * @param state					String state of Provider
	 * @param zipcode				five or less digit integer zipcode of Provider
	 * @return 													returns providerNumber associated with new Provider
	 */
	public int addProvider(String name, String streetAddress, String city, String state, int zipcode) {
		return dataCenter.addProvider(name, streetAddress, city, state, zipcode);
	}

	/**
	 * Takes in a providerNumber and returns the provider associated with it
	 * 
	 * @param providerNumber		integer associated with a specific Provider
	 * @return						returns Provider associated with the providerNumber
	 * @throws InvalidProviderNumberException
	 */
	public Provider lookupProvider(int providerNumber) throws InvalidProviderNumberException {
		return dataCenter.lookupProvider(providerNumber);
	}
	
	/**
	 * This function takes in the data for a provider and a provider number and updates the provider associated with
	 * the provider number using the data taken in
	 *
	 * @param providerNumber		integer identifying number of Provider
	 * @param name					String name of Provider
	 * @param streetAddress			String streetAddress of Provider
	 * @param city					String city of Provider
	 * @param state					String state of Provider
	 * @param zipcode				five or less digit integer zipcode of Provider
	 * @throws InvalidProviderNumberException
	 */
	public void updateProvider(int providerNumber, String name, String streetAddress, String city, String state, int zipcode) throws InvalidProviderNumberException {
		dataCenter.updateProvider(providerNumber, name, streetAddress, city, state, zipcode);
	}

	/**
	 * This function takes in a providerNumber and deletes the provider associated with it
	 * 
	 * @param providerNumber		integer associated with a specific Provider
	 * @throws InvalidProviderNumberException
	 */
	public void deleteProvider(int providerNumber) throws InvalidProviderNumberException {
		dataCenter.deleteProvider(providerNumber);
	}

	public MemberReport runMemberReport(int memberId) throws InvalidMemberNumberException {
		return this.reportHandler.createMemberReport(memberId);
	}

	public ProviderReport runProviderReport(int providerId) throws InvalidProviderNumberException {
		return this.reportHandler.createProviderReport(providerId);
	}

	public SummaryReport runSummaryReport() {
		return this.reportHandler.createSummaryReport();
	}

	public AccountingProcedureReport runMainAccountingProcedure() {
		return this.reportHandler.runAccountingProcedure();
	}

	public List<Service> requestProviderDirectory() {
		return this.directoryHandler.requestPublicDirectory();
	}

	public void addService(Service service) {
		this.dataCenter.addService(service);
	}
    
    /**
     * This function takes in a string array of login information and
     * calls a dataCenter lookup based on the user type, specified in login[0].
     * if the lookup returns true, then the program returns true, meaning 
     * the input login matches up with authenticated login info in data
     * center. The reverse is also true.
     * 
     * @param login				String array of login information
     * @returns 				returns true if successful, false if unsuccessful
     */
    public boolean authenticate(String[] login) {
		if(login[0].equals("Operator")) {
			return this.dataCenter.lookupOperatorLogin(login[1]).equals(login[2]);
		} else if(login[0].equals("Manager")) {
			return this.dataCenter.lookupManagerLogin(login[1]).equals(login[2]);
		} else if(login[0].equals("Provider")) {
			return this.dataCenter.lookupProviderLogin(Integer.parseInt(login[1])).equals(login[2]);
		} 

		return false;
    }
}