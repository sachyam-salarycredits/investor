package com.monexo.entity;

import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.google.gson.Gson;
import com.monexo.enm.OrderStatus;

@Entity
@Table(name = "funds_transfer")
public class FundsTransfer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="`id`")
	private Integer id;
	
	//@NotEmpty(message = "customerId should not be null or empty")
	@Column(name = "customer_id",unique = true,nullable=false)
	private String customerId;

	//@NotEmpty(message = "ifsc should not be null or empty")
	@Column(name = "ifsc")
	private String ifsc;

	//@NotEmpty(message = "account_number should not be null or empty")
	@Column(name = "account_number")
	private String accountNumber;

	//@NotEmpty(message = "payment_mode should not be null or empty")
	@Column(name = "payment_mode")
	private String paymentMode;
	@Column(name = "payment_id")
	private String paymentId;

	//@NotEmpty(message = "amount should not be null or empty")
	@Column(name = "amount")
	private Double amount;

	@Enumerated(EnumType.STRING)
	@Column(name = "order_status")
	private OrderStatus orderStatus;
	
	//@NotEmpty(message = "upi_id should not be null or empty")
	@Column(name ="upi_id")
	private String upiId;
	
	private String ip;
	
	//@NotEmpty(message = "order_id should not be null or empty")
	@Column(name = "order_id")
	private String orderId;

	

	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`updaste_date`")
	private Date updateDate;
	

	@ManyToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "sf_status_res_to_tbl_id", referencedColumnName = "id")
	private SalesForceStatusRespectToTable salesForceStatusRespectToTable;
	
	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getIfsc() {
		return ifsc;
	}

	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	



	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public String getUpiId() {
		return upiId;
	}

	public void setUpiId(String upiId) {
		this.upiId = upiId;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public SalesForceStatusRespectToTable getSalesForceStatusRespectToTable() {
		return salesForceStatusRespectToTable;
	}

	public void setSalesForceStatusRespectToTable(SalesForceStatusRespectToTable salesForceStatusRespectToTable) {
		this.salesForceStatusRespectToTable = salesForceStatusRespectToTable;
	}

	
	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}
	

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}

	@Override
	public String toString() {
		return "FundsTransfer JSON : "+new Gson().toJson(this);
	}

}
