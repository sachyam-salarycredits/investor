package com.monexo.serviceimpl;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.BankDetails;
import com.monexo.helper.ExcelHelper;
import com.monexo.repository.BankDetailRepository;
import com.monexo.request.GetBankDetailsRequest;
import com.monexo.response.ResponsePacket;
import com.monexo.service.BankDetailService;
import com.monexo.utility.S3ServiceFile;

@Service
public class BankDetailServiceImpl implements BankDetailService {

	@Autowired
	private BankDetailRepository bankDetailRepository;
	
	@Autowired
	S3ServiceFile s3Service;

	@Value("${cloud.aws.application.bucket.name}")
	private String bucket;
	
	private static final Logger logger = LogManager.getLogger(BankDetailServiceImpl.class);

	@Override
	public ResponsePacket<Object> getBankDetails(GetBankDetailsRequest request) throws IOException {
		BankDetails bankDetails = new BankDetails();
		if (null != request) {
			logger.info("Request :::: "+request);
			String ifscCode = request.getIfscCode();
			if (null != ifscCode) {
				logger.info("IfscCode :::: "+ifscCode);
				Optional<BankDetails> findById = this.bankDetailRepository.findById(ifscCode);
				
				if (findById.isPresent()) {
					bankDetails = findById.get();
					return new ResponsePacket<Object>(bankDetails,MonexoConstant.statusCode.get("200"),MonexoConstant.SUCCESS);
				} 
			}
		}
		return new ResponsePacket<Object>(bankDetails,MonexoConstant.statusCode.get("204"),MonexoConstant.FAILED_TO_GET_DETAILS);
	}

	public XSSFRow getBankData(XSSFSheet sheet, String colName, String ifscCode) {
		int colIndex = 0;
		for (int colNum = 0; colNum <= sheet.getRow(0).getLastCellNum(); colNum++) {
			if (sheet.getRow(0).getCell(colNum).toString().equalsIgnoreCase(colName)) {
				colIndex = colNum;
				break;
			}
		}
		for (int RowNum = 0; RowNum < sheet.getLastRowNum(); RowNum++) {
			if (sheet.getRow(RowNum).getCell(colIndex).toString().equalsIgnoreCase(ifscCode)) {
				return sheet.getRow(RowNum);
			}
		}
		System.out.println("No any row found that contains " + ifscCode);
		return null;
	}

	@Override
	public void save(MultipartFile file) {
		try {
			List<BankDetails> bankDetails = ExcelHelper.excelToBankDetails(file.getInputStream());
			
//			String urlPath = file.getOriginalFilename();
//			OutputStream os = new FileOutputStream(urlPath);
//				os.write(file.getBytes());
//			 String s3filePath =s3Service.s3BucketFileUpload(bucket, "BankDetails",
//			 file, urlPath);

			this.bankDetailRepository.saveAll(bankDetails);
		} catch (IOException e) {
			logger.error("Error "+e.getMessage(),e);
			throw new RuntimeException(MonexoConstant.FAILED + e.getMessage());
			
				
		}

	}

}
