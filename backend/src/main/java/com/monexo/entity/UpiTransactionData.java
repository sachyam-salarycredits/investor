package com.monexo.entity;
import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
@Entity
@Table(name = "upi_transaction_data")
@Setter
@Getter
@ToString
public class UpiTransactionData {
    
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Record_Id")
    private Long recordId;
    
    @Column(name = "sf_customer_id", length = 45)
    private String sfCustomerId;
    
    @Column(name = "txn_Id", length = 90)
    private String txnId;
    
    @Column(name = "txn_Ref_Id", length = 45)
    private String txnRefId;
    
    @Column(name = "custRef_Id", length = 45)
    private String custRefId;
    
    @Column(name = "res_Desc", length = 255)
    private String resDesc;
    
    @Column(name = "time_Stamp")
    private String timeStamp;
    
    @Column(name = "HMAC", length = 255)
    private String hmac;
    
    @Column(name = "amount", length = 45)
    private String amount;
    
    @Column(name = "contract_id", length = 45)
    private String contractId;
    
    @Column(name = "json_field", length = 45)
    private String jsonField;
    
    @Column(name = "Customer_Id", length = 45)
    private String customerId;
    
    @Column(name = "loan_amount", length = 45)
    private String loanAmount;
    
    @Column(name = "unpaid_due_date", length = 45)
    private String unpaidDueDate;
    
    @Column(name = "principal_remaining", length = 45)
    private String principalRemaining;
    
    @Column(name = "current_month_upi_execution", length = 45)
    private String currentMonthUpiExecution;
    
    @Column(name = "delinquent_amount", length = 45)
    private String delinquentAmount;
    
    @Column(name = "fees_remaining", length = 45)
    private String feesRemaining;
    
    @Column(name = "amount_to_current", length = 45)
    private String amountToCurrent;
    
    @Column(name = "upi_status", length = 45)
    private String upiStatus;
    
    @Column(name = "Date_And_Time")
    private String dateAndTime;

}