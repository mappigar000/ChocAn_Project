// Edited by Jarl Evanson and Lucy and Garrett

package chocAn;

import java.util.List;

import dataCenter.Provider;

public class ProviderReport {
    public final Provider provider;
	public final List<ProvidedService> providedServices;

	public final int totalConsultations;
	public final double totalFee;
	
	public static class ProvidedService {
		public String dateOfService;
		public String dateTimeOfSave;
		public String memberName;
		public int memberNumber;
		public int serviceCode;
		public double fee;

		ProvidedService(String dateOfService, String dateTimeOfSave, String memberName, int memberNumber, int serviceCode, double fee){
			this.dateOfService = dateOfService;
			this.dateTimeOfSave = dateTimeOfSave;
			this.memberName = memberName;
			this.memberNumber = memberNumber;
			this.serviceCode = serviceCode;
			this.fee = fee;
		}
	}

	ProviderReport(Provider provider, List<ProvidedService> providedServices, int totalConsultations, double totalFee) {
		this.provider = provider;
		this.providedServices = providedServices;
		
		this.totalConsultations = totalConsultations;
		this.totalFee = totalFee;
	}
}
