package com.monexo.entity;

import javax.persistence.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

@Entity
@Table(name = "upi_storage_Mandate_Data")
@Setter
@Getter
@ToString
public class UpiStorageMandateData {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Record_Id")
	private int recordId;
	
	@Column(name = "Customer_Id")
	private String customerId;

	@Column(name = "custRefId")
	private String custRefId;
	
	@Column(name = "Payer_Name")
	private String payerName;
	
	@Column(name = "txn_Id")
	private String txnId;
	
	@Column(name = "IFSC_Code")
	private String ifscCode;
	
	@Column(name = "Txn_ref_id")
	private String txnrefid;
	
	@Column(name = "UMN")
	private String umn;
	
	@Column(name = "Res_dec")
	private String resdec;
	
	@Column(name = "Time_Stamp")
	private String timeStamp;
	
	@Column(name = "Error_Messages")
	private String errorMessages;
	
	@Column(name = "Json_field", length = 65555)
	private String jsonField;
	
	@Column(name = "amount")
	private String amount;
	
	@Column(name = "payer_vpa")
	private String payervpa;
	
	@Column(name = "payer_Vir_Addr")
	private String payerVirAddr;
	
	@Column(name = "validity_Start")
	private LocalDate validityStart;
	
	@Column(name = "validity_End")
	private LocalDate validityEnd;
	
	@Column(name = "presentation_On")
	private int presentationOn;
	
	@Column(name = "payment_flag")
	private String paymentFlag;
	
	@Column(name = "revoke_TxnID")
	private String revokeTxnId;
	
	@Column(name = "revoke_date")
	private String revokeDate;
	
	@Column(name = "notification_date")
	private int notificationDate;
	
	@Column(name = "notification_json", length = 65555)
	private String notificationJson;
	
	@Column(name = "status_for_Multiple")
	private String status_for_Multiple;
	
	@Column(name = "created_date")
	@CreationTimestamp
	private Date createdDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "updated_date")
	private Date updateDate;
	
}