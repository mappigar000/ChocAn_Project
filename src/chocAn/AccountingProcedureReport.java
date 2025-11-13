package chocAn;

import java.util.List;


public class AccountingProcedureReport {
    public final List<ProviderReport> providerReports;
    public final List<MemberReport> memberReports;
    public final SummaryReport summaryReport;

	AccountingProcedureReport(List<ProviderReport> providerReports, List<MemberReport> memberReports, SummaryReport summaryReport) {
		this.providerReports = providerReports;
        this.memberReports = memberReports;
        this.summaryReport = summaryReport;
	}
}
