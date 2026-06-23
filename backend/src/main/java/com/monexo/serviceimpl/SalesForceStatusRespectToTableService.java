package com.monexo.serviceimpl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.monexo.enm.OrderStatus;
import com.monexo.entity.SalesForceStatusRespectToTable;
import com.monexo.repository.SalesForceStatusRespectToTableRepository;

@Service
public class SalesForceStatusRespectToTableService {

	private static final Logger logger = LogManager.getLogger(SalesForceStatusRespectToTableService.class);
	@Autowired
	private SalesForceStatusRespectToTableRepository salesForceStatusRespectToTableRepository;
	
	public void saveOrUpdate(String customerId,boolean salesForcePush,String paymentTableName) {
		Runnable r = () -> {
		try {
			logger.info("Request Data for Save :: customerId ="+customerId+"  salesForcePush = "+salesForcePush+"  paymentTableName="+paymentTableName);
			SalesForceStatusRespectToTable entity = salesForceStatusRespectToTableRepository.getByCustomerIdAndTableName(customerId,paymentTableName);
			if(entity == null) {
				entity = new SalesForceStatusRespectToTable();
			}
			entity.setCustomerId(customerId);
			entity.setPamymentTable(paymentTableName);
			entity.setSalesforcePush(salesForcePush);
			if(salesForcePush) {
				entity.setPushMsg(OrderStatus.SUCCESS);
			}else {
				entity.setPushMsg(OrderStatus.PENDING);
			}
			salesForceStatusRespectToTableRepository.save(entity);
			logger.info("Success Saved in DB "+entity.toString());
		} catch (Exception e) {
			logger.info("Failed Saved in DB "+e.getMessage()+"  "+e);
			
		}
		};
		Thread t = new Thread(r);
		t.start();
	}
	
	public List<SalesForceStatusRespectToTable> getListById(String customerId){
		return salesForceStatusRespectToTableRepository.getListByCustomerId(customerId);
	}
	public List<SalesForceStatusRespectToTable> getListById(boolean salesforcePush){
		return salesForceStatusRespectToTableRepository.getListBySalesforcePush(salesforcePush);
	}
}
