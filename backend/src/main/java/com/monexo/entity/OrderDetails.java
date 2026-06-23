package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.google.gson.Gson;
import com.monexo.enm.OrderStatus;

@Entity
@Table(name = "ORDER_DETAILS")
public class OrderDetails {

	@Id
	@Column(name = "order_id")
	private String orderId;

	@Column(name = "order_amt")
	private Double orderAmount;

	@Column(name = "order_currency")
	private String orderCurrency;

	@Column(name = "customer_id")
	private String customerId;
	
	@Column(name = "`payment_mode`")
	private String paymentMode;

	@Column(name = "`tx_msg`")
	private String txMsg;

	@Column(name = "`bank_code`")
	private String bankCode;
	
	@Column(name = "`ip`")
	private String ip;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "order_status")
	private OrderStatus orderStatus;

	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`updaste_date`")
	private Date updateDate;
	
	private String orderExpiryTime;
	
	private String partnerId;
	
	private String upiId;
	
	@Transient
	private boolean firstFundTransfer;
	
	@Transient
	private String paymentSessionId;
	
	private String errorCode;
	
	private String errorDescription;
	
	private String errorReason;
	
	private String errorSource;
	 
	
	
	public String getTxMsg() {
		return txMsg;
	}

	public void setTxMsg(String txMsg) {
		this.txMsg = txMsg;
	}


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

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	
	public Double getOrderAmount() {
		return orderAmount;
	}

	public void setOrderAmount(Double orderAmount) {
		this.orderAmount = orderAmount;
	}

	public String getOrderCurrency() {
		return this.orderCurrency;
	}

	public void setOrderCurrency(String orderCurrency) {
		this.orderCurrency = orderCurrency;
	}

	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	
	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}
	public String getPaymentSessionId() {
		return paymentSessionId;
	}

	public void setPaymentSessionId(String paymentSessionId) {
		this.paymentSessionId = paymentSessionId;
	}
	
	
	public String getOrderExpiryTime() {
		return orderExpiryTime;
	}

	public void setOrderExpiryTime(String orderExpiryTime) {
		this.orderExpiryTime = orderExpiryTime;
	}
	
	public boolean getFirstFundTransfer() {
		return firstFundTransfer;
	}
	public void setFirstFundTransfer(boolean firstFundTransfer) {
		this.firstFundTransfer = firstFundTransfer;
	}
	
	public String getPartnerId() {
		return this.partnerId;
	}
	public void setPartnerId(String partnerId){
		this.partnerId = partnerId;
	}
	public String getUpiId() {
		return upiId;
	}

	public void setUpiId(String upiId) {
		this.upiId = upiId;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorDescription() {
		return errorDescription;
	}

	public void setErrorDescription(String errorDescription) {
		this.errorDescription = errorDescription;
	}

	public String getErrorReason() {
		return errorReason;
	}

	public void setErrorReason(String errorReason) {
		this.errorReason = errorReason;
	}

	public String getErrorSource() {
		return errorSource;
	}

	public void setErrorSource(String errorSource) {
		this.errorSource = errorSource;
	}

	@Override
	public String toString() {
		return "OrderDetails [orderId=" + orderId + ", orderAmount=" + orderAmount + ", orderCurrency=" + orderCurrency
				+ ", customerId=" + customerId + ", paymentMode=" + paymentMode + ", txMsg=" + txMsg + ", bankCode="
				+ bankCode + ", ip=" + ip + ", orderStatus=" + orderStatus + ", createDate=" + createDate
				+ ", updateDate=" + updateDate + ", orderExpiryTime=" + orderExpiryTime + ", partnerId=" + partnerId
				+ ", upiId=" + upiId + ", firstFundTransfer=" + firstFundTransfer + ", paymentSessionId="
				+ paymentSessionId + ", errorCode=" + errorCode + ", errorDescription=" + errorDescription
				+ ", errorReason=" + errorReason + ", errorSource=" + errorSource + "]";
	}
	

}
