package com.monexo.config;

import java.util.HashMap;
import java.util.Map;

public final class MonexoConstant {
	
	
    /**
     * Constant for Status code
     * */
//	public static final String STATUS_CODE_204 = "204";
//	public static final String STATUS_CODE_400 = "400";
//	public static final String STATUS_CODE_200 = "200";
//	public static final String STATUS_CODE_404 = "404";
//	public static final String STATUS_CODE_500 = "500";
	
	public static final Map<String, String> statusCode = new HashMap<>();
    static {
    	statusCode.put("200", "200");
    	statusCode.put("204", "204");
    	statusCode.put("400", "400");
    	statusCode.put("404", "404");
    	statusCode.put("500", "500");
    	
    }
	
	/**
	 *  Constant messages for success
	 * */
	public static final String MIP_DETAILS ="Mip Details";
	public static final int _18Plus = 216;
	public static final int _1YearMonth = 12;
	public static final String DATA_SAVED ="Saved";
	public static final String GETUSERDETAILS = "getuserDetails";
	public static final String FILE_UPLOADED = "file uploaded";
	public static final String SUCCESSFULLY_SUBMITTED   = "successfully submitted";
	public static final String DATA_RETRIEVED_SUCCESSFULLY  = "Data Retrieved successfully";
	public static final String FETCHED_LIST_CUSTOMERIDS  = "fetched list CustomerIDs";
	public static final String FILE_DOWNLOADED = "file downloaded";
	public static final String GETFUNDTRANSFER = "getfundTransfer";
	public static final String NOMINEEDETAILS = "nomineeDetails";
	public static final String UPDATED_SUCCESSFULLY = "updated";
	public static final String MAIL_SENT_SUCCESSFULLY  = "Mail Sent Successfully";
	public static final String OTP_SENT_SUCCESSFULLY  = "OTP sent successfully";
	public static final String OTP_VERIFICATION_SUCCESSFUL = "Otp Verification Successful";
	public static final String OTP_EXPIRED = "Otp has expired.Please resend OTP";
	public static final String SUCCESS = "Success";
	public static final String ORDER = "order";
 
	/**
	 *  Constant messages for errors
	 * */
	//public static final String FAILED_TO_CHECKSTATUS = "Failed";
	public static final String FAILED_TO_GET_DETAILS = "Failed to get bank details";
	public static final String INVALID_CUSTOMER_ID = "Invalid Customer Id";
	public static final String FILE_IS_EMPTY= "File is Empty";
	public static final String PLEASE_ENTER_THE_VALID_CUSTOMERID= "please enter the valid customerId";
	public static final String PLEASE_ENTER_THE_EXIST_CUSTOMERID= "please enter the exist customerId";
	
	public static final String ALREADY_E_KYC = "This customer already have e-KYC";
	public static final String E_KYC_UPDATED = "E-KYC Done for this user ";

	public static final String ORDERID_SHOULD_NOT_BE_EMPTY = "OrderId should not be empty";
	public static final String CUSTOMERID_NOT_EXISTED    = "CustomerId not Existed";
	public static final String FILE_TOO_LARGE    = "File too large!";
	public static final String EMAIL_ID_EXIST    = "Email id is  already exist please try another email id.";
	public static final String AADHARNUMBER_IS_DUPLICATE   = "AadharNumber is duplicate";
	public static final String CUSTOMERID_IS_NOT_PRESENT   =   "CustomerId is not present";
	public static final String PLEASE_ENTER_PROPER_AMOUNT  = " please enter the valid amountRatio All three Risk equal to 100%";
	public static final String PLEASE_ENTER_VALID_PHONENUMBER  = "Please enter the valid mobile number";
	public static final String FAILED_TO_SAVE = "Something went wrong, Please try again.";
	public static final String PLEASE_TRY_AGAIN = "Something went wrong, Please try again.";
	public static final String PLEASE_CHECK_THE_CUSTOMERID = "please check the CustomerId";
	public static final String PAN_NUMBER_DOES_NOT_EXISTS = "Pan Number Does Not Exists";
	public static final String OTP_FAILED_PLEASE_CHECK_YOUR_MOBILE_NUMBER = "OTP failed, please check your mobile number";
	public static final String USER_DOES_NOT_EXIST_PLEASE_TRY_TO_REGISTER_FIRST = "User doesn't exists. Please try to register first.";
	public static final String INVALID_CUSTOMER_DETAILS  = "Invalid customer details";
	public static final String INVALID_OTP = "Invalid OTP";
	public static final String INVALID_MOBILE_NUMBER_AND_OTP_COMBINATION = "Invalid Mobile Number and OTP Combination";
	public static final String CASHFREE_NAME_MATCHFAILED  = "Dear {User}, Your registered name and the bank account name provided does not match. Please enter the bank details registered under your name and try again.";
	public static final String CASHFREE_NAME_UNAVAILABLE  = "Dear {User}, Kindly Mail us your first page of Bank Statement / Bank Passbook to lend@monexo.co. We will verify your details and update your status";
	public static final String FAILED  = "Something went wrong, Please try again.";
	public static final String NOFILES  = "file is not uploaded";
	public static final String INVALID_PAN = "Invalid PAN";
	public static final String PAN_VERIFICATION_FAILED = "We are unable to verify your PAN now. Please try after sometime.";
	public static final String FILE_TYPE = "File type is not Valid please enter Validtype";
	public static final String CREATED_CUSTOMER_ID_ALREADY_EXIST   = "Customer id already exists.";
	public static final String INVALID_DOB_ENTER = "Please enter the valid DOB";
	public static final String NO_DATA_FOUND = "No Data Found";
	public static final String DATA_NOT_RETRIEVED  = "Data not Retrieved";
	public static final String INVALID_MOBILE_NUMBER = "Invalid Mobile Number";
	public static final String INVALID_PHONE_NUMBER = "Invalid Mobile Number";
	public static final String ORDER_CREATED = "Order Created";
	public static final String COULD_NOT_UPLOAD_THE_FILE = "Could not upload the file";
	public static final String PLEASE_UPLOAD_AN_EXCEL_FILE = "Please upload an excel file!";
	public static final String PLEASE_ENTER_THE_CUSTOMERID ="please enter the valid customerId";
	public static final String INTERNAL_SERVER_ERROR = "Internal Server Error";
	public static final String BAD_REQUEST = "Bad Request";
	public static final String INSUFFICIENT_CREDITS = "Insufficient Credits";
	public static final String CUSTOMER_ID_CANNOT_BE_NULL_OR_EMPTY  = "Customer id cannot be empty";
	public static final String PLEASE_ENTER_THE_PHONENUMBER = "please enter the valid mobile number";
	public static final String IS_NULL = "Parameter is  null";
	public static final String PARAMETER_MANDETORY = "parameter is mandetory";
	public static final String IFSC_CODE  = "ifsccode mandetory";
	public static final String BANK_ACCOUNT_MANDETORY  = "Bank account number mandetory";
	public static final String PLEASE_ENTER_VALID_MORE_THEN_0 = "please enter valid amount more than 0";
	public static final String MIP_OPTION_ID_SHOULD_NOT_BE_NULL = "Mip option id should not be null";
	public static final String INVALID_ID  = "Invalid id.";
	public static final String OPTION_PARTNER_AND_CAUSE_ID_SHOULD_BE_NULL  = " option -> Partner and Cause Id should not be Blank";
	public static final String PROVIDE_CUSTOMER_DETAILS = "provide customer details ";
	public static final String RECORD_NOT_FOUND = "Record not found";
	public static final String INVALID_OTP_ENTER = "Please enter the valid OTP";
	public static final String INVALID_PAN_ENTER = "Please enter the valid PAN number";
	public static final String PAN_VALID_DETAILS = "Please enter valid details";
	public static final String PAN_IS_NULL = "PAN not found";
	public static final String PAN_SERVICE_DOWN = "PAN Services is down please try after some time.";
	public static final String PENNYDROP_CONNECTION_FAIL = "We are unable to authenticate your account now. Please try after sometime.";
	public static final String PAN_INSUFFICIENT_CREDITS = "We are unable to fetch your data from IT Department. Please try again after sometime.";
	public static final String PAN_RECHECK_INOFRMATION= "Please recheck and enter correct PAN information";
	public static final String NO_QUIZ_AVAILABLE="currently no quiz available";
	public static final String NO_SURVEY_AVAILABLE="currently no survey available";
	public static final String QUIZ_ANSWERED="all quiz questions are answered";
	public static final String SURVEY_ANSWERED="all survey questions are answered";
	public static final String REDEMPTION_ERROR="You do not have any loans to redeem currently";	
	public static final String REDEMPTION_ERROR2="You are yet to add funds and earn Inflation beating returns of upto 13% p.a*";
//	public static final String PAN_SERVICE_UNAVAILABLE= "Pan service is down. Please try after sometime";
	
	public static final String USER_ALREADY_EXIST_TRY_LOGIN= "User already exists.Please try again.";
	public static final String USER_ALREADY_EXIST_AS_PARTNER= "This Phone number is already registered as a partner. Please try another number.";
	public static final String MARKETLOAN_CHECKOUT_DETAILS_NOTSAVED_IN_SALESFORCE = "MarketLoan CheckOut Details failed to save";
	public static final String _18_PLUS_MSG = "You must be 18 years old or over to use this application";
	public static final String INVALID_MIP_ID = "Please enter valid mip option";
	public static final String INVALID_PARTNER_ID = "Please enter valid partner";
	public static final String INVALID_CAUSE_ID = "Please enter cause id";
	public static final String bankAccountNotSupport = "Your bank account is not supported for Net banking. Kindly do Cheque deposit";
	public static final String VERIFY_OTP_MAIL_SUBJECT = "Verify Your Personal Email-id to complete your Application";
	public static final String REFERBY_VERIFY_MAIL_SUBJECT = "Earn 13% - Complete your onboarding";
	public static final String SEND_OTP_MAIL_SUBJECT = "Monexo Verification Code";
	public static final String PAYMENT_LINK_SUCCESSFUL_SUBJECT = "Payment Link Transaction Successful";
	public static final String PAYMENT_LINK_FAILED_SUBJECT = "Payment Link Transaction Failed";
	public static final String MAIL_SUBJECT_SERVER = "Third Party service down";
	public static final String OTP_OR_VERIFY_MAIL_FILE_NAME = "otp-or-verify.html";
	public static final String PARTNER_OTP_OR_VERIFY_MAIL_FILE_NAME = "partner-otp-or-verify.html";
	public static final String REFER_BY_VERIFY_MAIL_FILE_NAME = "refer-by-verify.html";
	public static final String SERVER_DOWN_FILE_NAME = "server-down.html";
	public static final String REDEMPTION_LIST_FILE = "redemption_mail.html";
	public static final String REDEMPTION_LIST_SUBJECT = "Your loans are listed in the secondary market for redemption";
	public static final String SHARED_PDF = "shared_pdf.html";
	public static final String PAYMENT_LINK_RESPONSE_FILE_NAME = "payment_link_response.html";
	public static final String T_AND_C_SUBJECT = "Monexo T&C Document";
	public static final int  AMOUNT = 1000;
	public static final int  SIP_CONVERT_AMT= 100;
	public static final String  SAME_EMAIL_ADDRESS_HIT_MSG= "Wait 5 minutes before sending source invitation email to the same email address.";
	public static final String  WITHDRAWAL_PERMITTED_9_TO_11= "Withdrawal transactions should be permitted between 9:00 AM to 11:00 PM.";
	public static final String  WITHDRAWAL_PERMITTED_AFTER_72_HOURS= "Withdrawal is permitted after 72 hours of the bank account number being changed.";
	public static final String EXT_USER_ID = "ext-user-id";
	public static final String SOME_INTERNAL_ERROR_CHECK_LOG = "Something went wrong kindly check log for more information.";
	public static final String REFER_BY_USER_IS_INVALID = "Refer by user is not a Partner or Employee user please check log for more information.";
	
	public static final int  NET_BANKING_AMT = 15;
	
	public static final String MP3 = "audio/mpeg";
	public static final String MP4 = "video/mp4";
	

	//Encoded code
	public static final String ENCODED_START = "eyJhbGciOiJIU4523zUxMiJ9A";
	public static final String ENCODED_MIDDEL = "TeyJzdWIiOiI4OD456A1MzUw02659C";
	public static final String ENCODED_END = "SkyUPuCDJQg";
	public static final String USER_IS_INVESTOR = "This Mobile number is already registered in Investor App, Please login in Investor App.";

    public static final String API_LOGS_FILE_NAME = "api-logs.html";
	public static final String API_LOGS_REPORT_MAIL_SUBJECT = " API Logs Report UAT";
	public static final String API_LOGS_REPORT_PROD_MAIL_SUBJECT = " API Logs Report PROD";
	
	public static final String USER_DELETED = "This user is deleted From UAT";
	
	public static final String USER_DELETED_ON_UAT_MESSAGE = "You are not in UAT environment";
	
	public static final String USER_DELETE_URL_UAT = "https://monexofin--fmonexoind.sandbox.my.salesforce.com/services/apexrest/DeleteData";
	
	public static final String APPSFLYER_PARTNER_KEY = "k4qtCxPBo8YdDPvB2pTV6F";
	
	public static final String APPSFLYER_INVESTER_KEY = "fhtyehx3ft4GLrb97RDqUU";
	
	public static final String ANDROID = "android";
	
	public static final String IOS = "ios";
	
	public static final String PARTNER_ANDROID_APP_ID = "com.monexo.partner";
	
	public static final String PARTNER_IOS_APP_ID = "id1633033349";
	
	public static final String INVESTER_ANDROID_APP_ID = "com.monexo.lender";
	
	public static final String INVESTER_IOS_APP_ID = "id1614462026";	
	
	public static final String INR = "INR";
	
	public static final String AF_FUNDTRANSFER = "af_fundTransfer";
	
	public static final String AF_AUTOINVEST  = "af_autoInvest";
	
	public static final String AF_SIP  = "af_sip";	
	
	public static final String AF_WITHDRAWAL  = "af_withdrawal";
	
	public static final String AF_MANUALFUNDING  = "af_manualFunding";
	
	public static final String AF_REGISTER  = "af_register";
	
	public static final String AF_API_TOKEN  = "acba38a2-8d85-4a13-94a3-1fe9cc8153ac";
	
	public static final String AF_BEARER_TOKEN  = "eyJhbGciOiJBMjU2S1ciLCJjdHkiOiJKV1QiLCJlbmMiOiJBMjU2R0NNIiwidHlwIjoiSldUIiwiemlwIjoiREVGIn0.x2vBNBUDXU8KbV8DJ57Q2fOLM-91-ouvVi1S9Ppk-UDVBThmZ0IS-Q.kqcjm_OipzRSOr1f.bVWvLv2TJomnidBocOMbfeLlnCSWCJLjkQ5NfwURa7pUHjqLUFsxdo1ovQhfvzYpcqoIy1EAj3xHb8vF3M8-ky28whjNRzHkevwj1q2cgnhy6lkWvwpXs0rIitY_DkQT_eLi5dUKSZ5E4oaPxZXgGmWpDtXUQ1hVBkcNlSNLfUaAMZPcLX7SYCS6BXcGcDqiZ0DP0PZWyUXBpYYCK17fTiZKtlg4wfB7QT29OZDtGz-S2G7buxJqnmMv-vcOqGMK4789gQD3NcFKzioR-Cpzu7ibOsM5J4RsNEpQ0a9xJWnkFFkva823ndFwand3o3wk0zgC0LjbHMHxgDAWyiMsNqj7-ZnYsnIjfink1nJwyHn28UWrsV2HnGgJAECvjjZBdXN44sSgv-WjXrtRCqDvhkScbKmBDrzT_MQZmdkm_wSmpKJi-x-LaNWa_FYTN2knh5j5ToGBkNVLLy6t9QVeFmVyfSGyJjbVoOYsi2fuF3lrPqsQFvHZ-4lNhiFV3XzJ_5ZfbMsW0PtXNvK4TXpVFWed.72MMre4k7Wys9t7X4jxMyw";
	
	public static final String APPID  = "appId";
	
	public static final String REFER_BY_VERIFY_MAIL_FILE_NAME_PARTNER = "refer-by-verify-partner.html";
	
	public static final String PARTNER_SIP  = "partner_sip";
	
	public static final String MONTHLY_SIP  = "montly_sip";
	
	public static final String INVEST_LOAN  = "invest_loan";
	
	public static final String SEND_MAIL_WYLTH_DAILY = "partner-otp-or-verify.html";
	
	public static final String DAILY_INVESTER_REPORT_WYLTH = "Daily_Invester_Report_wylth";
	
	public static final String INVESTOR_SURVEY_REPORT = "Investor_Survey_Report";
	
	public static final String PARTNER_SURVEY_REPORT = "Partner_Survey_Report";
	
	public static final String INVESTOR_QUIZ_REPORT = "Investor_Quiz_Report";
	
	public static final String PARTNER_QUIZ_REPORT = "Partner_Quiz_Report";
	
	public static final String PAN_VERIFIED_CUSTOMERS = "PAN_Verified_Customers_Report";
	
	public static final String SIP_PRESENTATION_REPORT = "SIP_PRESENTATION_REPORT";
	
	public static final String XLSX = ".xlsx";
	
	public static final String NACH_RESPONSE_FILE = "nachResponse/{tdy}_NachResponse.xlsx";
	
	public static final String UNDERSCORE = "_";
	
	public static final String INVESTER_REPORT_MAIL_FILE_NAME = "invesrtorReport.html";
	
	public static final String SURVEY_REPORT_FILE_NAME="surveyReport.html";
	
	public static final String W_USER_NAME = "wylth";
	
	public static final String MONTHLY = "montly";
	
	public static final String DAILY = "daily";
	
	public static final String INVESTOR_QUIZ="Investor_Quiz";
	
	public static final String PARTNER_QUIZ="Partner_Quiz";
	
	public static final String INVESTOR_SURVEY="Investor_Survey";
	
	public static final String PARTNER_SURVEY="Partner_Survey";
	
	public static final String MONTHLY_INVESTER_REPORT_WYLTH = "Monthly_Invester_Report_wylth";
	
	public static final String UAT = "UAT";
	
	public static final String PROD = "PROD";
	
	public static final String PRIVATEKYFILENAME = "Private_key.pem";
	
	public static final String CLIENT_CREDENTIALS = "client_credentials";
	
	public static final String CLIENT_ASSERTION_TYPE = "urn:ietf:params:oauth:client-assertion-type:jwt-bearer";
	
	public static final String DEVICE = "DEVICE0000";
	
	public static final String CHANNEL = "06";
	
	public static final String APPVESRION = "1.0.0";
	
	public static final String MERCHANTVALIDATEVPA = "MerchantValidateVPA";
	
	public static final String MANDATE = "Mandate";
	
	public static final String CREATE = "CREATE";
	
	public static final String PAYEE = "PAYEE";
	
	public static final String INDIA = "INDIA";
	
	public static final String OK = "OK";
	
	public static final String Y = "Y";
	
	public static final String REFURL ="http://www.idfc.com/";

	public static final String ZEROZERO = "00";
	
	public static final String ONEFOUR = "14";
	
	public static final String IPADDRESS = "100.100.100.100";
	
	public static final String GEOCODE = "13.082680,80.270718";
	
	public static final String ASPRESENTED = "ASPRESENTED";
	
	public static final String NA = "NA";
	
	public static final String EMPTYSTRING = "";
	
	public static final String N = "N";
	
	//public static final String APPNAME = "com.idfcfirstbank.monexo";
	
	public static final String MAX = "MAX";
	
//	public static final String APPNAME = "com.monexo.idfcupi";
	public static final String APPNAME = "namecom.monexo.idfcupi";  //appName changed as recommended by idfc
	
	public static final String VIR = "VIR";
	
	public static final String WEB = "WEB";
	
	public static final String THOUSAND = "1000";
	
	public static final String PREDEBITOP = "MerchantPreDebitNotificationReq";
	
	public static final String CHENNAI = "CHENNAI";
	
	//upi e nach
	public static final String NAME_MATCH_FAIL = "Entered UPI id's Bank not registered with Monexo";
	public static final String INVALID_UPI = "Please provide the valid UPI id";
	public static final String VALIDATE_FAILED = "We are unable to verify your UPI now. Please try after sometime.";
	
	//moEngage CONSTANTS
	public static final String MOTYPE_EVENT ="event";
	public static final String MOTYPE_CUSTOMER ="customer";
	
	public static final String MOACTION_MIP ="MIP_COMPLETED";
	public static final String MOACTION_SIP ="SIP_COMPLETED";
	public static final String MOACTION_FUNDTRANSFER ="FUNDTRANSFER_COMPLETED";
	public static final String MOACTION_WITHDRAWAL ="WITHDRAWAL_COMPLETED";
	
	//TARTAN const
	public static final String TARTAN_CATEGORY = "individual-pii-data";
	public static final String TARTAN_TYPE = "pan-detail-v2";	
	public static final String TARTAN_APPLICATION_ID = "test";
	
	//login wait time
	public static final String WAIT_TIME ="Dear User,wait for some time and try again";
	
	//multiple sip status
	public static final String SIP_SUBMITTED = "submitted";
	public static final String SIP_MATURED = "matured";
	public static final String SIP_NACH_SUBJECT = "SIP NACH response not updated";
	
	//multipleSIP mail
	public static final String PREDEBT_SUBJECT= "Account alert! SIP – Pre debit intimation.";
	public static final String PREDEBT_FILENAME = "mSIP_preDebt_mail.html";
	public static final String SIPSTS_FILENAME = "mSIP_sts_mail.html";
	public static final String SIP_SUCCESS_SUBJECT = "Alert! Autopay(E-mandate) towards your SIP payment successful!";
	public static final String SIP_FAILURE_SUBJECT = "Alert! Autopay(E-mandate) towards your SIP payment declined!";
	
	//tnc link
	public static final String T_C_LINK = "https://uat-lender.monexo.co/monexo-service-v1/t-c";
	
}

