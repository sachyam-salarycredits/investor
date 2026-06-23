package com.monexo.serviceimpl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.apache.http.util.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.AutoInvestment;
import com.monexo.entity.DAOUser;
import com.monexo.entity.Mip;
import com.monexo.entity.MipOption;
import com.monexo.entity.PanDetails;
import com.monexo.entity.UserDetails;
import com.monexo.entity.sip.NachDebitSip;
import com.monexo.entity.sip.Sip;
import com.monexo.repository.AutoInvestmentRepository;
import com.monexo.repository.MipOptionRepository;
import com.monexo.repository.MipRepository;
import com.monexo.repository.PanRepository;
import com.monexo.repository.ScreenStateRepository;
import com.monexo.repository.SipRepository;
import com.monexo.repository.UserDao;
import com.monexo.repository.UserDetailRepository;
import com.monexo.request.MipOptionRequest;
import com.monexo.response.SalesForceResponsePacket;
import com.monexo.service.SalesforceService;
import com.opencsv.CSVReader;

@Service
public class CSVToSql {

	@Value("${spring.datasource.url}")
	private String jdbcUrl;

	@Value("${spring.datasource.username}")
	private String dbUserName;

	@Value("${spring.datasource.password}")
	private String dbPassword;

	private static final Logger logger = LogManager.getLogger(CSVToSql.class);

	@Autowired
	private SipRepository sipRepo;
	
	@Autowired
	private MipRepository mipRepository;
	@Autowired
	private AutoInvestmentRepository autoInvestMentRepository;	

	@Autowired
	private PasswordEncoder bcryptEncoder;
	@Autowired
	UserDetailRepository userDetailRepository;
	
	@Autowired
	PanRepository panRepo;
	
	@Autowired
	ScreenStateRepository screenRepo;
	
	@Autowired
	private MipOptionRepository mipOptionRepository;
	
	@Autowired
	SalesforceService salesforceService;
	
	@Value("${t-c.daily-rep-path}")
	private String dailyRepPath;
	
	
	
	
	@Autowired
	UserDao userDaoJwtRepo;
	public void jwtGenerate() {
		List<UserDetails> list = userDetailRepository.findAll();
		logger.info(" JWTGenerate--- data Migration Started size is");
		for(final UserDetails user : list) {
			if(user.getJwtUser() == null) {
				String mobileNumber = user.getPhoneNumber();
				DAOUser newUser = userDaoJwtRepo.findByUsername(mobileNumber);
				if(newUser == null) {
					UUID uuid = UUID.randomUUID();
					newUser = new DAOUser();
					String recordId = uuid.toString();
					newUser.setRecordId(recordId);
					newUser.setPassword(bcryptEncoder.encode(recordId));
					newUser.setUsername(mobileNumber);
				}
				user.setJwtUser(newUser);
				userDetailRepository.save(user);
						
			}
		}
		logger.info(" JWTGenerate--- data Migration END size is");
	}
	
	public void pan() {
		//   
		try (CSVReader reader = new CSVReader(new FileReader("/home/ec2-user/pord_data/PAnDe_update.csv"))) {
			List<String[]> data = reader.readAll();
			logger.info(" Pan--- data Migration started size is {}",data.size());
			for (int i = 0; i < data.size(); i++) {
				String[] rowData = data.get(i);
				if (i == 0)
					continue;
				String cid = rowData[0];
				String fullName = rowData[1];
				String firstName = rowData[2];
				String lastName = rowData[3];
				String mindName = rowData[4];
				String csv_dob = rowData[5];
				String dob = null;
				if(!TextUtils.isEmpty(csv_dob)) {
					Date date1 = new SimpleDateFormat("dd-MM-yyyy").parse(csv_dob);
					SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
					 dob = DATE_FORMAT.format(date1);					
				}

				String email = rowData[6];
				String gender = rowData[7];
				String mobile = rowData[8];
				String panNumber = rowData[9];
				String pan_busness = rowData[10];
				String accountHoder = rowData[11];

				if (TextUtils.isBlank(gender) && accountHoder.contains("Individual")) {
					gender = "NA";
				} else if (TextUtils.isBlank(gender) && accountHoder.contains("Institiutional")) {
					gender = null;
				}

				if (TextUtils.isBlank(pan_busness) && TextUtils.isBlank(panNumber)) {
					continue;
				}
				if (TextUtils.isBlank(email) || TextUtils.isBlank(mobile)) {
					continue;
				}
				if (TextUtils.isBlank(panNumber)) {
					panNumber = pan_busness;
				}
				
				PanDetails o = panRepo.getPanDetailsByPan(panNumber);
				if(o == null) {

				o = new PanDetails();
				
				o.setFirstName(firstName);
				o.setFullName(fullName);
				o.setMiddleName(mindName);
				o.setLastName(lastName);
				o.setPan(panNumber);
				o.setDob(dob);
				o.setEmail(email);
				o.setMobile(mobile);
				o.setGender(gender);
				panRepo.save(o);
				logger.info( i+" Pan---inserted");
				}else {
					logger.info("This pan already exsit on DB {}",panNumber);
					
				}

			}
			logger.info(" Pan--- data Migration End size is {}",data.size());

		} catch (Exception e) {
			logger.error("Error :::: Recors Btch commit int Active customer Case"+ e.getMessage());
		} finally {
		}

	}
	
	public void user() {
		try (CSVReader reader = new CSVReader(new FileReader("/home/ec2-user/pord_data/PAnDe_update.csv"))) {
			List<String[]> data = reader.readAll();
			
			logger.info(" user--- data Migration started size is {}",data.size());
			
			for (int i = 0; i < data.size(); i++) {
				String[] rowData = data.get(i);
				if (i == 0)
					continue;
				String cid = rowData[0];
				String fullName = rowData[1];
				String firstName = rowData[2];
				String lastName = rowData[3];
				String mindName = rowData[4];
				String csv_dob = rowData[5];
				String dob = null;
				if(!TextUtils.isEmpty(csv_dob)) {
					Date date1 = new SimpleDateFormat("dd-MM-yyyy").parse(csv_dob);
					SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
					 dob = DATE_FORMAT.format(date1);					
				}

				String email = rowData[6];
				String gender = rowData[7];
				String mobile = rowData[8];
				String panNumber = rowData[9];
				String pan_busness = rowData[10];
				String accountHoder = rowData[11];
				String aadhar_number = rowData[12];
				Boolean partner = Boolean.valueOf(rowData[13]);
				Boolean employee = Boolean.valueOf(rowData[14]);
				Boolean invester = Boolean.valueOf(rowData[15]);
				String referByCid = rowData[16];
				
				

				if (TextUtils.isBlank(gender) && accountHoder.contains("Individual")) {
					gender = "NA";
				} else if (TextUtils.isBlank(gender) && accountHoder.contains("Institiutional")) {
					gender = null;
				}

				if (TextUtils.isBlank(pan_busness) && TextUtils.isBlank(panNumber)) {
					continue;
				}
				if (TextUtils.isBlank(email) || TextUtils.isBlank(mobile)) {
					continue;
				}
				if (TextUtils.isBlank(panNumber)) {
					panNumber = pan_busness;
				}
				
				PanDetails paind = panRepo.getPanDetailsByPan(panNumber);
				if(paind == null)
					continue;
				
				UserDetails o = userDetailRepository.findByCustomerId(cid);
				if(o == null) {
					
					o = new UserDetails();
				
				o.setCustomerId(cid);
				o.setEmail(email);
				o.setPanDetails(paind);
				o.setPhoneNumber(mobile);
				o.setFullName(fullName);
				DAOUser newUser = userDaoJwtRepo.findByUsername(mobile);
				if(newUser == null) {
					UUID uuid = UUID.randomUUID();
					newUser = new DAOUser();
					String recordId = uuid.toString();
					newUser.setRecordId(recordId);
					newUser.setPassword(bcryptEncoder.encode(recordId));
					newUser.setUsername(mobile);
				}
				o.setJwtUser(newUser);
				
				o.setScreenState(screenRepo.findByState(4));
				o.setAadharNumber(aadhar_number!=null?aadhar_number:"");
				o.setEmployee(employee);
				o.setPartner(partner);
				o.setInvestor(invester);
				o.setReferBy(referByCid);
				o.setFirstTimeLogin(false);
				
			   }else {
				    o.setFirstTimeLogin(false);
				    o.setEmployee(employee);
					o.setPartner(partner);
					o.setInvestor(invester);
					o.setReferBy(referByCid);
			   }
				userDetailRepository.save(o);
				
				logger.info( i+" User---inserted");

			}
			logger.info(" user--- data Migration End size is {}",data.size());

		} catch (Exception e) {
			logger.error("Error :::: Recors Btch commit int Active customer Case"+ e.getMessage());
		} finally {
		}

	}	
	
//	@PostConstruct
	public void csvToPanDetails() throws SQLException {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try (CSVReader reader = new CSVReader(new FileReader("/home/ec2-user/pord_data/PAnDe_update.csv"))) {
			conn = DriverManager.getConnection(jdbcUrl, dbUserName, dbPassword);
			String insertQuery = "Insert into pan_details (full_name,first_name, last_name,middle_name,dob,email,gender,mobile,pan_id,aadhar_number) "
					+ "values (?,?,?,?,?,?,?,?,?,?)";
			pstmt = conn.prepareStatement(insertQuery);
			conn.setAutoCommit(false);
			
			
			
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int batchSize = 100;
			int count = 0;
			int batchCount = 0;
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = ", listSize);
			for (int i = 0; i < data.size(); i++) {
				String[] rowData = data.get(i);
				count++;
				if (i == 0)
					continue;
				String csv_dob = rowData[5];
				String dob = null;
				if(!TextUtils.isEmpty(csv_dob)) {
					Date date1 = new SimpleDateFormat("dd/MM/yyyy").parse(csv_dob);
					SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
					 dob = DATE_FORMAT.format(date1);					
				}

				System.out.println("DOB \t" + dob);
				String email = rowData[6];
				String gender = rowData[7];
				String mobile = rowData[8];
				String panNumber = rowData[9];
				String pan_busness = rowData[10];
				String accountHoder = rowData[11];
				if (TextUtils.isEmpty(gender) && accountHoder.contains("Individual")) {
					gender = "NA";
				} else if (TextUtils.isEmpty(gender) && accountHoder.contains("Institiutional")) {
					gender = null;
				}

				if (TextUtils.isEmpty(pan_busness) && TextUtils.isEmpty(panNumber)) {
					continue;
				}
				if (TextUtils.isEmpty(email) || TextUtils.isEmpty(mobile)) {
					continue;
				}
				if (TextUtils.isEmpty(panNumber)) {
					panNumber = pan_busness;
				}
				PreparedStatement stmt = conn
						.prepareStatement("select e.pan_id from pan_details e where e.pan_id =?  ");
				stmt.setString(1, panNumber);
				ResultSet rs = stmt.executeQuery();
				boolean pan_exist = rs.next();

//            	logger.info(" Panid="+panId+" === exist "+pan_exist);

				stmt.close();
				if (pan_exist)
					continue;

				pstmt.setString(1, rowData[1]);
				pstmt.setString(2, rowData[2]);
				pstmt.setString(3, rowData[3]);
				pstmt.setString(4, rowData[4]);
				pstmt.setString(5, dob);
				pstmt.setString(6, email);
				pstmt.setString(7, gender);
				pstmt.setString(8, mobile);
				pstmt.setString(9, panNumber);
				pstmt.setString(10, rowData[12]);
				pstmt.addBatch();

//				if (listSize > batchSize && batchSize == count) {
					pstmt.executeBatch();
					conn.commit();
//					listSize -= batchSize;
//					count = 0;
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				} else if (listSize < batchSize && count == listSize) {
//					pstmt.executeBatch();
//					conn.commit();
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				}
					logger.info(count + "---inserted");

			}

		} catch (Exception e) {
			logger.error("Error :::: Recors Btch commit int Active customer Case"+ e.getMessage());
			conn.rollback();
		} finally {
			if (pstmt != null)
				pstmt.close();
		}
	}

//	@PostConstruct
	public void csvToUserDetails() throws SQLException {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try (CSVReader reader = new CSVReader(
				new FileReader("/home/ec2-user/pord_data/PAnDe_update.csv"))) {
			conn = DriverManager.getConnection(jdbcUrl, dbUserName, dbPassword);
			String insertQuery = "Insert into user_details ( customer_id, full_name,email, phone_number, pan_id, state_id,id, aadhar_number) "
					+ "values (?,?,?,?,?,?,?,?)";
			pstmt = conn.prepareStatement(insertQuery);
			conn.setAutoCommit(false);
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int batchSize = 100;
			int count = 0;
			int batchCount = 0;
			int id = 0;			
			
			/* Id get for Auto Increment */
			PreparedStatement stmtForID = conn.prepareStatement("SELECT max(id) FROM user_details");
			ResultSet rsForID = stmtForID.executeQuery();
			boolean record_exist = rsForID.next();
			if (record_exist) {
				id = rsForID.getInt(1);
		    }
			stmtForID.close();
			
				
				

			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = ", listSize);
			for (int i = 0; i < data.size(); i++) {
				count++;
				String[] rowData = data.get(i);
				String cid = rowData[0];
				String fullName = rowData[1];
				String email = rowData[6];
				String mob = rowData[8];
				String panId = rowData[9];
				String pan_busness = rowData[10];
				if (TextUtils.isEmpty(pan_busness) && TextUtils.isEmpty(panId)) {
					continue;
				}
				if (TextUtils.isEmpty(email) || TextUtils.isEmpty(mob)) {
					continue;
				}
				
				/* CID check from User Tables */
				PreparedStatement stmtCID = conn
						.prepareStatement("select e.customer_id from user_details e where e.customer_id =?  ");
				stmtCID.setString(1, cid);
				ResultSet rsCID = stmtCID.executeQuery();
				boolean cid_exist = rsCID.next();
				stmtCID.close();
				if(cid_exist)continue;				
				
				
				/* Pan Check from pan tables */
				PreparedStatement stmt = conn
						.prepareStatement("select e.pan_id from pan_details e where e.pan_id =?  ");
				stmt.setString(1, panId);
				ResultSet rs = stmt.executeQuery();
				boolean pan_exist = rs.next();
				stmt.close();
				if (!pan_exist)
					continue;

				
				pstmt.setString(1, cid);
				pstmt.setString(2,fullName);
				pstmt.setString(3, email);
				pstmt.setString(4, mob);
				pstmt.setString(5, panId);
				pstmt.setInt(6, 4);
				pstmt.setInt(7, ++id);
				pstmt.setString(8, rowData[12]);
				pstmt.addBatch();

//				if (listSize > batchSize && batchSize == count) {
					pstmt.executeBatch();
					conn.commit();
//					listSize -= batchSize;
//					count = 0;
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				} else if (listSize < batchSize && count == listSize) {
//					pstmt.executeBatch();
//					conn.commit();
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				}
					logger.info(count + "---User inserted");
			}

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
			conn.rollback();
		} finally {
			if (pstmt != null)
				pstmt.close();
		}
	}
//	@PostConstruct
	public void csvToBankDetails() throws SQLException {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try (CSVReader reader = new CSVReader(
				new FileReader("/home/ec2-user/pord_data/bank.csv"))) {
			conn = DriverManager.getConnection(jdbcUrl, dbUserName, dbPassword);
			String insertQuery = "Insert into bank_details_save (account_holder_name,account_number, account_type,customer_id,bank_name,ifsc_code,micr_code,branch_name,id) "
					+ "values (?,?,?,?,?,?,?,?,?)";
			pstmt = conn.prepareStatement(insertQuery);
			conn.setAutoCommit(false);
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int batchSize = 100;
			int count = 0;
			int batchCount = 0;
			int id = 0;			
			PreparedStatement stmtForID = conn.prepareStatement("SELECT max(id) FROM bank_details_save");
			ResultSet rsForID = stmtForID.executeQuery();
			boolean record_exist = rsForID.next();
			if (record_exist) {
				id = rsForID.getInt(1);
		    }
			stmtForID.close();
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = {}", listSize);
			logger.info(" BankDetails--- data Migration Started size is {}",listSize);
			for (int i = 0; i < data.size(); i++) {
				if (i == 0)
					continue;
				count++;
				String[] rowData = data.get(i);
				String cid = rowData[3];
				/* CID check from User Tables */
				PreparedStatement stmtCID = conn
						.prepareStatement("select e.customer_id from bank_details_save e where e.customer_id =?  ");
				stmtCID.setString(1, cid);
				ResultSet rsCID = stmtCID.executeQuery();
				boolean cid_exist = rsCID.next();
				stmtCID.close();
				if(cid_exist)continue;	
				String accountNumber = rowData[1];
				accountNumber = accountNumber.replaceAll("'","");
				accountNumber = accountNumber.trim();
				pstmt.setString(1, rowData[0]);
				pstmt.setString(2,accountNumber );
				pstmt.setString(3, rowData[2]);
				pstmt.setString(4, cid);
				pstmt.setString(5, rowData[4]);
				pstmt.setString(6, rowData[5]);
				pstmt.setString(7, rowData[6]);
				pstmt.setString(8, rowData[7]);
				pstmt.setInt(9, ++id);
				pstmt.addBatch();
				
//				if (listSize > batchSize && batchSize == count) {
					pstmt.executeBatch();
					conn.commit();
//					listSize -= batchSize;
//					count = 0;
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				} else if (listSize < batchSize && count == listSize) {
//					pstmt.executeBatch();
//					conn.commit();
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				}
					logger.info(count + "---Bank inserted");
			}
			
			logger.info(" BankDetails--- data Migration End size is {}",listSize);
			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
			conn.rollback();
		} finally {
			if (pstmt != null)
				pstmt.close();
		}
	}

//	@PostConstruct
	public void csvToAadharVerification() throws SQLException {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try (CSVReader reader = new CSVReader(
				new FileReader("/home/ec2-user/pord_data/Aadhar_verfication.csv"))) {
			conn = DriverManager.getConnection(jdbcUrl, dbUserName, dbPassword);
			String insertQuery = "Insert into aadhar_verification_details (aadhar_card_number,customer_id,date_of_birth,gender,id) "
					+ "values (?,?,?,?,?)";
			pstmt = conn.prepareStatement(insertQuery);
			conn.setAutoCommit(false);
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int batchSize = 100;
			int count = 0;
			int batchCount = 0;
			int id = 0;			
			PreparedStatement stmtForID = conn.prepareStatement("SELECT max(id) FROM aadhar_verification_details");
			ResultSet rsForID = stmtForID.executeQuery();
			boolean record_exist = rsForID.next();
			if (record_exist) {
				id = rsForID.getInt(1);
		    }
			stmtForID.close();
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = {}", listSize);
			logger.info(" AadharVerification--- data Migration Started size is {}",listSize);
			for (int i = 0; i < data.size(); i++) {
				count++;
				
				if(i ==0)continue;
				String[] rowData = data.get(i);
				String cid = rowData[1];
				/* CID check from User Tables */
				PreparedStatement stmtCID = conn
						.prepareStatement("select e.customer_id from aadhar_verification_details e where e.customer_id =?  ");
				stmtCID.setString(1, cid);
				ResultSet rsCID = stmtCID.executeQuery();
				boolean cid_exist = rsCID.next();
				stmtCID.close();
				if(cid_exist)continue;	
				
				pstmt.setString(1, rowData[0]);
				pstmt.setString(2, cid);
				pstmt.setString(3, rowData[2]);
				pstmt.setString(4, rowData[3]);
				pstmt.setInt(5, ++id);
				pstmt.addBatch();
				
//				if (listSize > batchSize && batchSize == count) {
					pstmt.executeBatch();
					conn.commit();
//					listSize -= batchSize;
//					count = 0;
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				} else if (listSize < batchSize && count == listSize) {
//					pstmt.executeBatch();
//					conn.commit();
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				}
					logger.info(count + "---Aadhar inserted");
			}
			logger.info(" AadharVerification--- data Migration End size is {}",listSize);
			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
			conn.rollback();
		} finally {
			if (pstmt != null)
				pstmt.close();
		}
	}
	
//	@PostConstruct
	public void csvToOfficeAddress() throws SQLException {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try (CSVReader reader = new CSVReader(
				new FileReader("/home/ec2-user/pord_data/office_address.csv"))) {
			conn = DriverManager.getConnection(jdbcUrl, dbUserName, dbPassword);
			String insertQuery = "Insert into office_address (customer_id,pincode,city,flat_no,state,door_no,id) "
					+ "values (?,?,?,?,?,?,?)";
			pstmt = conn.prepareStatement(insertQuery);
			conn.setAutoCommit(false);
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int batchSize = 1;
			int count = 0;
			int batchCount = 0;
			int id = 0;			
			PreparedStatement stmtForID = conn.prepareStatement("SELECT max(id) FROM office_address");
			ResultSet rsForID = stmtForID.executeQuery();
			boolean record_exist = rsForID.next();
			if (record_exist) {
				id = rsForID.getInt(1);
		    }
			stmtForID.close();
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = {}", listSize);
			logger.info(" OfficeAddress--- data Migration Started size is {}",listSize);
			for (int i = 0; i < data.size(); i++) {
				count++;
				
				if(i ==0)continue;
				String[] rowData = data.get(i);
				String cid = rowData[0];
				/* CID check from User Tables */
				PreparedStatement stmtCID = conn
						.prepareStatement("select e.customer_id from office_address e where e.customer_id =?  ");
				stmtCID.setString(1, cid);
				ResultSet rsCID = stmtCID.executeQuery();
				boolean cid_exist = rsCID.next();
				stmtCID.close();
				logger.info(cid_exist+"::: "+cid);
				if(cid_exist) {
					logger.info(cid_exist+"::: "+cid);
					continue;	
				}	
				
				pstmt.setString(1, cid);
				pstmt.setString(2, rowData[1]);
				pstmt.setString(3, rowData[2]);
				pstmt.setString(4, rowData[3]);
				pstmt.setString(5, rowData[4]);
				pstmt.setString(6, rowData[5]);
				pstmt.setInt(7, ++id);
				pstmt.addBatch();
				
//				if (listSize > batchSize && batchSize == count) {
					pstmt.executeBatch();
					conn.commit();
//					listSize -= batchSize;
//					count = 0;
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				} else if (listSize < batchSize && count == listSize) {
//					pstmt.executeBatch();
//					conn.commit();
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				}
					logger.info("Office Address Inserted ::: "+count);
			}
			logger.info(" OfficeAddress--- data Migration END size is {}",listSize);
			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
			conn.rollback();
		} finally {
			if (pstmt != null)
				pstmt.close();
		}
	}

	
//	@PostConstruct
	public void csvToResidanceAddress() throws SQLException {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try (CSVReader reader = new CSVReader(new FileReader("/home/ec2-user/pord_data/residenceAdress.csv"))) {
			conn = DriverManager.getConnection(jdbcUrl, dbUserName, dbPassword);
			String insertQuery = "Insert into residence_address (city,state,flat_no,pincode,door_no,customer_id,id) "
					+ "values (?,?,?,?,?,?,?)";
			pstmt = conn.prepareStatement(insertQuery);
			conn.setAutoCommit(false);
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int batchSize = 1;
			int count = 0;
			int batchCount = 0;
			int id = 0;			
			PreparedStatement stmtForID = conn.prepareStatement("SELECT max(id) FROM residence_address");
			ResultSet rsForID = stmtForID.executeQuery();
			boolean record_exist = rsForID.next();
			if (record_exist) {
				id = rsForID.getInt(1);
		    }
			stmtForID.close();
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = {}", listSize);
			logger.info(" ResidanceAddress--- data Migration Started size is {}",listSize);
			for (int i = 0; i < data.size(); i++) {
				count++;
				
				if(i ==0)continue;
				String[] rowData = data.get(i);
				String cid = rowData[5];
				/* CID check from User Tables */
				PreparedStatement stmtCID = conn
						.prepareStatement("select e.customer_id from residence_address e where e.customer_id =?  ");
				stmtCID.setString(1, cid);
				ResultSet rsCID = stmtCID.executeQuery();
				boolean cid_exist = rsCID.next();
				stmtCID.close();
				logger.info(cid_exist+"::: "+cid);
				if(cid_exist) {
					logger.info(cid_exist+"::: "+cid);
					continue;	
				}	
				
				pstmt.setString(1, rowData[0]);
				pstmt.setString(2, rowData[1]);
				pstmt.setString(3, rowData[2]);
				pstmt.setString(4, rowData[3]);
				pstmt.setString(5, rowData[4]);
				pstmt.setString(6, cid);
				pstmt.setInt(7, ++id);
				pstmt.addBatch();
				
//				if (listSize > batchSize && batchSize == count) {
					pstmt.executeBatch();
					conn.commit();
//					listSize -= batchSize;
//					count = 0;
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				} else if (listSize < batchSize && count == listSize) {
//					pstmt.executeBatch();
//					conn.commit();
//					batchCount++;
//					logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= " + batchSize
//							+ ", Bathch No = " + batchCount);
//				}
					logger.info("Residance Address Inserted ::: "+count);
			}
			logger.info(" ResidanceAddress--- data Migration END size is {}",listSize);
			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
			conn.rollback();
		} finally {
			if (pstmt != null)
				pstmt.close();
		}
	}
	
	public void csvToMIP() throws SQLException {
		try (CSVReader reader = new CSVReader(
				new FileReader("/home/ec2-user/pord_data/mip.csv"))) {
			
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int count = 0;
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = {}", listSize);
			logger.info(" MIP--- data Migration Started size is {}",listSize);
			for (int i = 0; i < data.size(); i++) {
				count++;
				if(i ==0)continue;
				String[] rowData = data.get(i);
				String cid = rowData[0];
				String intrest = rowData[1];
				
				Mip mip = mipRepository.findByCustomerId(cid);
				if(mip == null)
					mip = new Mip();
				mip.setCustomerId(cid);
				if(intrest.contains("8")) {
					mip.setMipOptionId(1);
				}else if(intrest.contains("10")) {
					mip.setMipOptionId(2);
				}else if(intrest.equals("Receive Full Interest")) {
					mip.setMipOptionId(3);
				}else if(intrest.contains("EMI")) {
					mip.setMipOptionId(4);
				}else {
					continue;
				}
				mipRepository.save(mip);
				logger.info("MIP insertedt ::: "+count);
			}
			logger.info(" MIP--- data Migration ENDED size is {}",listSize);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
		} finally {
			
		}
	}
	
	
	public void csvToAutoInvestment() throws SQLException {
		try (CSVReader reader = new CSVReader(
				new FileReader("/home/ec2-user/pord_data/AutoInvestData.csv"))) {
			
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int count = 0;
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = "+ listSize);
			logger.info(" AutoInvestment--- data Migration Started size is {}",listSize);
			for (int i = 0; i < data.size(); i++) {
				count++;
				if(i ==0)continue;
				try {
					String[] rowData = data.get(i);
					String cid = rowData[0];
					Boolean invest = Boolean.valueOf(rowData[5]);
					if(!invest)
						continue;
					double totalAmount = Double.parseDouble(rowData[1]);
					double conservetiverisk = Double.parseDouble(rowData[2]);;
					double moderaterisk = Double.parseDouble(rowData[3]);
					double highrisk = Double.parseDouble(rowData[4]);
					
					
					
					AutoInvestment auotInvestMent= autoInvestMentRepository.findAutoInvestmentByCustomerId(cid);
					if(auotInvestMent == null)
						auotInvestMent = new AutoInvestment();
					auotInvestMent.setCustomerId(cid);
					auotInvestMent.setTotalAmount(totalAmount);
					auotInvestMent.setConservetiveRisk(conservetiverisk);
					auotInvestMent.setHighRisk(highrisk);
					auotInvestMent.setModerateRisk(moderaterisk);
					autoInvestMentRepository.save(auotInvestMent);
					logger.info("Auto Invest ment insertedt ::: "+count);
				} catch (Exception e) {
					logger.error("Auto-investment ::: "+e.getMessage());
				}
			}
			logger.info(" AutoInvestment--- data Migration END size is {}",listSize);
			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
		} finally {
			
		}
	}
	
	///home/ec2-user/pord_data/sipMain.csv
	public void csvToSIP() throws SQLException {
		try (CSVReader reader = new CSVReader(
				new FileReader("/home/ec2-user/pord_data/sipMain.csv"))) {
			
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int count = 0;
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = {}", listSize);
			logger.info(" SIP--- data Migration Started size is {}",listSize);
			for (int i = 0; i < data.size(); i++) {
				count++;
				if(i ==0)continue;
				String[] rowData = data.get(i);
				int amount = Integer.valueOf(rowData[0]);
				String month = rowData[1];
				String cid = rowData[2];
				String startDt = rowData[3];
				String endDt = rowData[4];
				
				
				
				
				try {
					SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
					Date startDate = new SimpleDateFormat("dd-MM-yyyy").parse(startDt);
					startDt = DATE_FORMAT.format(startDate);
					
					Date endDate = new SimpleDateFormat("dd-MM-yyyy").parse(endDt);
					endDt = DATE_FORMAT.format(endDate);
					 
					Sip  sip = new Sip();
					
					NachDebitSip nachDebit = new NachDebitSip();
					nachDebit.setCustomerRecordId(cid);
					nachDebit.setDate_first_collection(startDt);
					nachDebit.setDate_final_collection(endDt);
					
					nachDebit.setAmount_maximum(amount);
					sip.setCustomerRecordId(cid);
					sip.setMonth_duration(month);
					sip.setStatus("submitted");
					sip.setNach_debit(nachDebit);
					sipRepo.save(sip);
					logger.info("SIP insertedt ::: "+count);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					logger.info("SIP insertedt Fail ::: "+e.getLocalizedMessage());
				}
			}
			logger.info(" SIP--- data Migration End size is {}",listSize);
			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
		} finally {
			
		}
	}
	
//	@PostConstruct
	public void csvToIfcBankData() throws SQLException {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try (CSVReader reader = new CSVReader(new FileReader("src/main/resources/static/csv/ifc_1to10000.csv"))) {
			conn = DriverManager.getConnection(jdbcUrl, dbUserName, dbPassword);
			String insertQuery = "Insert into banks_data(bank,ifsc,branch) " + "values (?,?,?)";
			pstmt = conn.prepareStatement(insertQuery);
			conn.setAutoCommit(false);
			List<String[]> data = reader.readAll();
			int listSize = data.size();
			int batchSize = 50;
			int count = 0;
			int batchCount = 0;
			logger.info("Total Records for inserting in Active customer Case ::::  Total Records = " + listSize);
			for (int i = 0; i < data.size(); i++) {
				count++;
				String[] rowData = data.get(i);
				String ifc = rowData[1];
				PreparedStatement stmt = conn.prepareStatement("select e.ifsc from banks_data e where e.ifsc =?  ");
				stmt.setString(1, ifc);
				ResultSet rs = stmt.executeQuery();
				boolean ifc_exit = rs.next();
				stmt.close();
//            	logger.info(count+"----"+ifc_exit);
				if (ifc_exit)
					continue;
				pstmt.setString(1, rowData[0]);
				pstmt.setString(2, ifc);
				pstmt.setString(3, rowData[2]);

//					  pstmt.setString(4, rowData[3]); 
//					  pstmt.setString(5, rowData[4]);
//					  pstmt.setString(6, rowData[5]); 
//					  pstmt.setString(7, rowData[6]);
//					  pstmt.setString(8, rowData[7]);
//					  pstmt.setString(9, rowData[8]);

				pstmt.addBatch();

//                    if(listSize > batchSize && batchSize == count) {
				pstmt.executeBatch();
				conn.commit();
				logger.info(count + "---inserted");
//                        listSize -= batchSize;
//                        count = 0;
//                        batchCount++;
//                        logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= "+batchSize+", Bathch No = "+batchCount);
//                    }else if(listSize < batchSize && count == listSize) {
//                        pstmt.executeBatch();
//                        conn.commit();
//                        batchCount++;
//                        logger.info("Recors Btch commit int Active customer Case ::::  BatchOfRecors= "+batchSize+", Bathch No = "+batchCount);
//                    }

			}

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error :::: Recors Btch commit int Active customer Case", e.getMessage());
			conn.rollback();
		} finally {
			if (pstmt != null)
				pstmt.close();
		}
	}
	public void MIPDataUpdate() {
		//   
		try (CSVReader reader = new CSVReader(new FileReader("/home/ec2-user/pord_data/MIPDataForUpdate.csv"))) {
			List<String[]> data = reader.readAll();
			logger.info(" MIP Data For Update started size is {}",data.size());
			for (int i = 0; i < data.size(); i++) {
				String[] rowData = data.get(i);
				if (i == 0)
					continue;
				String cid = rowData[0];
				String incomePlan = rowData[2];
				if(cid ==null || cid.isEmpty() || incomePlan.equalsIgnoreCase("0")){
					continue;
				}
				Mip mip = mipRepository.findByCustomerId(cid);
				logger.info("mip :::: " + mip);
				if (mip == null) {
					continue;
					
				}
				if (mip.getMipOptionId() == null) {
					continue;
					
				}
				MipOption mipOption = mipOptionRepository.getById(mip.getMipOptionId());

				MipOptionRequest mipRequestfinal = new MipOptionRequest(mip.getCustomerId(), mipOption.getIntrestPercent(),mip.getMipPartnerId());
				SalesForceResponsePacket sfResponse = salesforceService.pushMip(mipRequestfinal);
				logger.info(" MIP Data For Update salesforce response {}",sfResponse);
				
			}
			logger.info(" MIP Data For Update End size is {}",data.size());

		} catch (Exception e) {
			logger.error("MIP Update Error {} ::::  MIP Data For Update :: {} ",e.getMessage(),e);
		} 

	}
	public void MIPFlagDataUpdate() {
		//   
		try (CSVReader reader = new CSVReader(new FileReader("/home/ec2-user/pord_data/MIPDataForUpdate.csv"))) {
			List<String[]> data = reader.readAll();
			logger.info(" MIP Data For Update started size is {}",data.size());
			int tableNotExistsCount = 0;
			int mipOptionIdNotExistsCount = 0;
			int mipEnableTrueCount = 0;
			int mipEnableFalseCount = 0;
			for (int i = 0; i < data.size(); i++) {
				String[] rowData = data.get(i);
				if (i == 0)
					continue;
				String cid = rowData[0];
				String incomePlan = rowData[2];
				if(cid ==null || cid.isEmpty()){
					continue;
				}
				Mip mip = mipRepository.findByCustomerId(cid);
				
				if (mip == null) {
					tableNotExistsCount += 1;
					continue;
					
				}
				if (mip.getMipOptionId() == null) {
					mipOptionIdNotExistsCount += 1;
					continue;
					
				}
				if(mip.getEnable() == null && incomePlan.equalsIgnoreCase("1")) {
					mipEnableTrueCount +=1;
					mip.setEnable(true);
					mipRepository.save(mip);
				}
				if(mip.getEnable() == null && incomePlan.equalsIgnoreCase("0")) {
					mipEnableFalseCount += 1;
					mip.setEnable(false);
					mipRepository.save(mip);
				}
				
				
			}
			logger.info("mip table not exists :::: {}", tableNotExistsCount);
			logger.info("mip Optionid not exists :::: {}", mipOptionIdNotExistsCount);
			logger.info("mip table Enable true update count :::: {}", mipEnableTrueCount);
			logger.info("mip table Enable false update count :::: {}", mipEnableFalseCount);
			logger.info(" MIP Data For Update End size is {}",data.size());

		} catch (Exception e) {
			logger.error("MIP Update Error {} ::::  MIP Data For Update :: {} ",e.getMessage(),e);
		} 

	}
	public void MIPDataDiff() {
		//   
		try (CSVReader reader = new CSVReader(new FileReader("/home/ec2-user/pord_data/MIPDataForUpdate.csv"))) {
			List<String[]> data = reader.readAll();
			logger.info(" MIP Data For Update started size is {}",data.size());
					String	fileName = dailyRepPath
									+ "MIPData/MIPDataDiff"
										+ MonexoConstant.XLSX; 
				
				logger.info("FileName :: {} ", fileName);
				
				System.setProperty("javax.xml.transform.TransformerFactory",
					"com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
				
				XSSFWorkbook workbook = new XSSFWorkbook();
				XSSFSheet sheet = workbook.createSheet("MIP diff from MW to sf");
				
				Map<String, Object[]> fileData = new LinkedHashMap<String, Object[]>();
				fileData.put("1",new Object[] { "index","Customer ID","Customer Name", "Income Plan SF","Partner SF", "MIP Percent SF","MIP Percent to update SF","MW flag","MW MIP Option","lastUpdate on MW" });
				
				
			for (int i = 0, j=2; i < data.size(); i++,j++) {
				String[] rowData = data.get(i);
				if (i == 0)
					continue;
				String cid = rowData[0];
				if(cid ==null || cid.isEmpty()){
					continue;
				}
				Mip mip = mipRepository.findByCustomerId(cid);

				if (mip == null) {
					fileData.put(String.valueOf(j),new Object[] {
							i+1+"",
							rowData[0], 
							rowData[1], 
							rowData[2],
							rowData[3],
							rowData[4],
							rowData[5],
							"--",
							"--",
							"--"
					});	
					
				}else {
					String MIPOtionData = "--";
					if(mip.getMipOptionId() != null) {
						MipOption mipOption = mipOptionRepository.getById(mip.getMipOptionId());
						MIPOtionData = mipOption.getIntrestPercent();
					}
					
					fileData.put(String.valueOf(j),new Object[] {
							i+1+"",
							rowData[0], 
							rowData[1], 
							rowData[2],
							rowData[3],
							rowData[4],
							rowData[5],
							mip.getEnable(),
							MIPOtionData,
							mip.getUpdateDate()
					});	
					
				}
				
				
			}
			Set<String> keyset = fileData.keySet();
			int rownum = 0;
			for (String key : keyset) {
				Row row = sheet.createRow(rownum++);
				Object[] objArr = fileData.get(key);
				int cellnum = 0;
				for (Object obj : objArr) {
			    	Cell cell = row.createCell(cellnum++);
			    	if (obj instanceof String)
			        	cell.setCellValue((String)obj);
			    	else if (obj instanceof Integer)
			    		cell.setCellValue((Integer)obj);
			    	else if (obj instanceof Double)
			    		cell.setCellValue((Double)obj);
			    	else if (obj instanceof Float)
			    		cell.setCellValue((Float)obj);
			    	else if (obj instanceof Boolean)
			    		cell.setCellValue((Boolean)obj);
			    	else if (obj instanceof Date)
			    		cell.setCellValue((Date)obj);
				}
			}
			try {
				FileOutputStream out = new FileOutputStream(new File(fileName));
				workbook.write(out);
				out.close();
			}
			catch (Exception e) {
				logger.info("error :: {} MIP MAN DIFF ",e.getMessage());
			}
			logger.info(" MIP MAN DIFF End size is {}",data.size());

		} catch (Exception e) {
			logger.error("MIP MAN DIFF Error {} ::::  MIP Data For Update :: {} ",e.getMessage(),e);
		} 

	}

}
