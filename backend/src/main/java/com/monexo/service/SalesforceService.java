package com.monexo.service;

import java.util.List;

import com.monexo.dto.MonthlyInvesterUserDetails;
import com.monexo.entity.AadharVerificationDetails;
import com.monexo.entity.AuthorizedSignatory;
import com.monexo.entity.BankDetailsSave;
import com.monexo.entity.ChequeDeposit;
import com.monexo.entity.FundsTransfer;
import com.monexo.entity.NomineeDetails;
import com.monexo.entity.OfficeAddress;
import com.monexo.entity.ResidenceAddress;
import com.monexo.entity.sip.Sip;
import com.monexo.request.CommonRequest;
import com.monexo.request.DashboardSummaryRequest;
import com.monexo.request.MipOptionRequest;
import com.monexo.request.PartnerClientRequest;
import com.monexo.request.SFAutoInvestment;
import com.monexo.request.UpdateRequest;
import com.monexo.request.Withdrawal;
import com.monexo.response.ResponsePacket;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.response.UserDetailsREsponce;

public interface SalesforceService {

	SalesForceResponsePacket pushAutoInvest(SFAutoInvestment autoInvestment);
	SalesForceResponsePacket pushMipAutoInvestTongle(CommonRequest commonRequest);

	SalesForceResponsePacket pushBankNominee(NomineeDetails nomineeDetails);

	SalesForceResponsePacket pushAuthorisedSignatory(AuthorizedSignatory authorizedSignatory);

	SalesForceResponsePacket pushAadharDetail(AadharVerificationDetails aadharVerificationDetails);

	SalesForceResponsePacket pushMip(MipOptionRequest mip);

	SalesForceResponsePacket pushChequeUpload(ChequeDeposit chequeDeposit);

	SalesForceResponsePacket saveBankDetails(BankDetailsSave bankDetailsSave);

	SalesForceResponsePacket updateOfficeAddress(OfficeAddress officeAddress);

	SalesForceResponsePacket pushResidenceAddress(ResidenceAddress residenceAddress);


	//SalesForceResponsePacket pushListOfCustomerIds(String listOfcutomerIds);

	SalesForceResponsePacket pushListOfCustomerIds(List<UserDetailsREsponce> phoneNumber);

	SalesForceResponsePacket pushSip(Sip sip);

	SalesForceResponsePacket pushPennyDrop(BankDetailsSave bankDetailsSave);

	SalesForceResponsePacket pushFunds(FundsTransfer fundtransferresult);
	SalesForceResponsePacket updateProfile(UpdateRequest updateRequest);
	
	ResponsePacket<Object> withdrawal(List<Withdrawal> withdrawal);
	
	ResponsePacket<Object> getPartnerClient(PartnerClientRequest request);
	
	ResponsePacket<Object> getDashboardSummary(DashboardSummaryRequest request);
	
	ResponsePacket<Object> getPortfolioDetails(String cid);
	
	ResponsePacket<Object> portfolioRiskDetails(String cid);

	MonthlyInvesterUserDetails monthlyInvesterReportSF(String cid);
	
	ResponsePacket<Object> getDeleqDetails(String cid);
}
