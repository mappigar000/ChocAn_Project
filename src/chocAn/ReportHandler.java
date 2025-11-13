// Edited by Bradley Hicks and Garrett

package chocAn;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

import dataCenter.DataCenter;
import dataCenter.ServiceRecord;
import dataCenter.DataCenter.InvalidMemberNumberException;
import dataCenter.DataCenter.InvalidProviderNumberException;
import dataCenter.DataCenter.InvalidServiceCodeException;
import dataCenter.Member;
import dataCenter.Provider;
import chocAn.MemberReport.UtilizedService;

/**
 * This class handles the calls to create reports
 */
public class ReportHandler {
	private DataCenter dataCenter;

	public ReportHandler(DataCenter dataCenter) {
        this.dataCenter = dataCenter;
    }
	
    /**
     * This function takes in a member number and produces a list of service records that matches that member within the last 7 days
     * 
     * @param memberNumber
     * @return
     */

    public List<MemberReport.UtilizedService> getServiceRecordsWithMember(int memberNumber) {
        List<MemberReport.UtilizedService> matchingRecords = new ArrayList<>();

        for (ServiceRecord record : dataCenter.serviceRecordsWithin(7)) {
            if(record.memberNumber == memberNumber) {
                try {
                    String dateOfService = this.dataCenter.lookupServiceRecord(record.id).providedDateFormatted();
                    String providerName = dataCenter.lookupProvider(this.dataCenter.lookupServiceRecord(record.id).providerNumber).name;
                    String serviceName = dataCenter.lookupService(this.dataCenter.lookupServiceRecord(record.id).serviceCode).serviceName;

                    MemberReport.UtilizedService utilizedService = new UtilizedService(dateOfService, providerName, serviceName);
                    matchingRecords.add(utilizedService);
                } catch (InvalidProviderNumberException | InvalidServiceCodeException e) {
                    throw new RuntimeException();  
                }
            }
        }

        return matchingRecords;
    }

    /**
     * This function takes in a provider number and procudes a list of service records that matches that provider within the last 7 days
     * 
     * @param providerNumber
     * @return
     */
    public List<ProviderReport.ProvidedService> getServiceRecordsWithProvider(int providerNumber) {
        List<ProviderReport.ProvidedService> matchingRecords = new ArrayList<>();

        for (ServiceRecord record : dataCenter.serviceRecordsWithin(7)) {
            if(record.providerNumber == providerNumber) {
                try {
                    String dateOfService = this.dataCenter.lookupServiceRecord(record.id).providedDateFormatted();
		            String dateTimeOfSave = this.dataCenter.lookupServiceRecord(record.id).saveDateTimeFormatted();
		            String memberName = dataCenter.lookupMember(this.dataCenter.lookupServiceRecord(record.id).memberNumber).name;
		            int memberNumber = this.dataCenter.lookupServiceRecord(record.id).memberNumber;
		            int serviceCode = this.dataCenter.lookupServiceRecord(record.id).serviceCode;
		            double fee = dataCenter.lookupService(this.dataCenter.lookupServiceRecord(record.id).serviceCode).fee;
                
                    ProviderReport.ProvidedService providedService = new ProviderReport.ProvidedService(dateOfService, dateTimeOfSave, memberName, memberNumber, serviceCode, fee);
                    matchingRecords.add(providedService);
                } catch(InvalidMemberNumberException | InvalidServiceCodeException e) {
                    throw new RuntimeException();
                }
            }
        }

        return matchingRecords;
    }

    /**
     * This function grabs all service records within the last 7 days
     * 
     * @return
     */
    public List<SummaryReport.ProviderData> getAllServiceRecords() {
        List<SummaryReport.ProviderData> matchingRecords = new ArrayList<>();

        for (ServiceRecord record : dataCenter.serviceRecordsWithin(7)) {
            try {
                int providerNumber = record.providerNumber;
                String providerName = dataCenter.lookupProvider(providerNumber).name;
                double fee = dataCenter.lookupService(record.serviceCode).fee;
    
                boolean found = false;
                for (SummaryReport.ProviderData providerData : matchingRecords) {
                    if (providerData.providerNumber == providerNumber) {
                        providerData.totalFees += fee;
                        providerData.consulationCount++;
                        found = true;
                        break;
                    }
                }
    
                if (!found) {
                    matchingRecords.add(new SummaryReport.ProviderData(providerName, providerNumber, 0, 0));
                }
            } catch(InvalidProviderNumberException | InvalidServiceCodeException e) {
                throw new RuntimeException();
            }
        }   

        return matchingRecords;
    }

    /**
     * This function takes in a provider number and creates a Provider report
     * 
     * @param providerNumber
     * @return
     * @throws InvalidProviderNumberException
     */
	public ProviderReport createProviderReport(int providerNumber) throws InvalidProviderNumberException {
        Provider provider = dataCenter.lookupProvider(providerNumber);
        List<ProviderReport.ProvidedService> matchingRecords = getServiceRecordsWithProvider(providerNumber);

        int totalConsultations = 0;
        double totalFee = 0.00;

        for (ProviderReport.ProvidedService service : matchingRecords) {
            totalFee += service.fee;
            totalConsultations++;
        }

        return new ProviderReport(provider, matchingRecords, totalConsultations, totalFee);
	}

    /**
     * This function takes in a member number and generates a member report
     * 
     * @param memberNumber
     * @return
     * @throws InvalidMemberNumberException
     */
	public MemberReport createMemberReport(int memberNumber) throws InvalidMemberNumberException {
        Member member = dataCenter.lookupMember(memberNumber);
        List<MemberReport.UtilizedService> matchingRecords = getServiceRecordsWithMember(memberNumber);

        return new MemberReport(member, matchingRecords);
	}

    /**
     * This function creates a Summary report over all service records over the last 7 days
     * 
     * @return
     */
    public SummaryReport createSummaryReport() {
        List<SummaryReport.ProviderData> providerData = getAllServiceRecords();
        int totalProviders = 0;
        int totalConsultations = 0;
        double overallFee = 0.00;
        
        for (SummaryReport.ProviderData eachproviderData : providerData) {
            totalProviders++;
            totalConsultations += eachproviderData.consulationCount;
            overallFee += eachproviderData.totalFees;
        }

        return new SummaryReport(providerData, totalProviders, totalConsultations, overallFee);
    }

    /**
     * This function creates the Accounting Procedure report that uses all other functions in this class
     * 
     * @return
     */
    public AccountingProcedureReport runAccountingProcedure() {
        List<MemberReport> memberReports = new ArrayList<>();
        List<ProviderReport> providerReports = new ArrayList<>();
        Set<Integer> allMemberNumbers = new HashSet<>();
        Set<Integer> allProviderNumbers = new HashSet<>();

        // Generate member reports for all members and track member numbers
        for (ServiceRecord record : dataCenter.serviceRecordsWithin(7)) {
            try {
                Member member = dataCenter.lookupMember(record.memberNumber);
                if (allMemberNumbers.add(member.number)) {
                    MemberReport memberReport = createMemberReport(member.number);
                    memberReports.add(memberReport);
                }
            } catch (InvalidMemberNumberException e) {
                throw new RuntimeException();
            }
        }

        // Generate provider reports for all providers and track provider numbers
        for (ServiceRecord record : dataCenter.serviceRecordsWithin(7)) {
            try {
                Provider provider = dataCenter.lookupProvider(record.providerNumber);
                if (allProviderNumbers.add(provider.number)) {
                    ProviderReport providerReport = createProviderReport(provider.number);
                    providerReports.add(providerReport);
                }
            } catch (InvalidProviderNumberException e) {
                throw new RuntimeException();
            }
        }

        // Generate a summary report
        SummaryReport summaryReport = createSummaryReport();

        return new AccountingProcedureReport(providerReports, memberReports, summaryReport);
    }
}
