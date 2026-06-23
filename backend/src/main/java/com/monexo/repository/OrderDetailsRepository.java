package com.monexo.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.monexo.entity.OrderDetails;

import feign.Param;
@Repository
public interface OrderDetailsRepository extends JpaRepository<OrderDetails, String>{
	
	@Query("SELECT e FROM OrderDetails e WHERE e.orderId =:orderId")
	OrderDetails findByOrderId(@Param("orderId") String orderId);
	
	@Query("SELECT e FROM OrderDetails e WHERE e.customerId =:customerId and e.orderStatus = 'SUCCESS'")
    List<OrderDetails> findByFirstOrderDone(@Param("customerId") String customerId);
	
	//orderStatus for FrontEnd
	@Query(nativeQuery = true, value = "SELECT e.order_status FROM order_details e WHERE customer_id =:customerId order by updaste_date desc limit 1")
	String findOrderStatusByCustomerId(String customerId);
	//orderStatus for paymentLinkResponse Mail 
	@Query(nativeQuery = true, value = "select * FROM order_details e  WHERE e.updaste_date > timestamp(:updateDate) and order_status != 'ACTIVE' and (partner_id != null or partner_id != '')")
	List<OrderDetails> findOrderStatus(@Param("updateDate") String updateDate);
	//link status for frontend which shared by partner
	@Query(nativeQuery = true, value = "SELECT e.order_status FROM order_details e WHERE customer_id =:customerId and (partner_id != null or partner_id != '') order by updaste_date desc limit 1")
	String findLinkStatusByCustomerId(String customerId);
}
