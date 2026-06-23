package com.monexo.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.monexo.enm.OrderStatus;

@Entity
@Table(name = "sales_force_status_respect_to_table",uniqueConstraints = { @UniqueConstraint(columnNames = { "payment_table", "customer_id" }) })
public class SalesForceStatusRespectToTable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "`id`")
	private int id;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`create_date`")
	private Date createDate;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "`updaste_date`")
	private Date updateDate;

	@Column(name = "customer_id")
	private String customerId;

	@Column(name = "push_msg")
    @Enumerated(EnumType.STRING)
	private OrderStatus pushMsg;

	@Column(name = "sales_force_push")	
	private boolean salesforcePush =false;
	
	@Column(name = "payment_table")	
	private String pamymentTable;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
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

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	

	public OrderStatus getPushMsg() {
		return pushMsg;
	}

	public void setPushMsg(OrderStatus pushMsg) {
		this.pushMsg = pushMsg;
	}

	public boolean isSalesforcePush() {
		return salesforcePush;
	}

	public void setSalesforcePush(boolean salesforcePush) {
		this.salesforcePush = salesforcePush;
	}

	public String getPamymentTable() {
		return pamymentTable;
	}

	public void setPamymentTable(String pamymentTable) {
		this.pamymentTable = pamymentTable;
	}

	


	

	
	
	
	
}
