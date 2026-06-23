package com.monexo.serviceimpl;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.mail.MessagingException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.docx4j.Docx4J;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.itextpdf.text.DocumentException;
import com.monexo.config.MonexoConstant;

@Service
public class PdfEditingService {

	
	
	
	@Value("${t-c.source-file-docx-1}")
	private String srcDocx1;
	@Value("${t-c.source-file-docx-2}")
	private String srcDocx2;
	@Value("${t-c.source-file-docx-3}")
	private String srcDocx3;

	@Value("${t-c.destination-path}")
	private String dest;

	@Value("${template.img.verify.g-play}")
	private String gPlay;

	@Value("${template.img.verify.i-play}")
	private String iPlay;

	@Value("${template.img.verify.monexo-logo}")
	private String monexoLogo;

	@Autowired
	private EmailServiceImpl emailServiceImpl;
	
	 private static final Logger logger = LogManager.getLogger(PdfEditingService.class);

	public void sharePdfToUser(String userType,String cid, String customerName, String email, String mobile, String appTime, String ip,
			String approvalTime, String pan) throws IOException, DocumentException, MessagingException {
		Runnable r = () -> {
		try {

			String[] fileList = null;
			if(userType.equalsIgnoreCase("I")) {
				fileList = new String[] { srcDocx1,srcDocx2 };
			}else {
				fileList = new String[] { srcDocx1,srcDocx3 };
			}
//			String[] fileList = new String[] { "D:\\Lender_Terms_and_Conditions_Final.docx","D:\\MFPL_USER_TERMS_APR22.docx"};
			int i = 0;
			for (String docDest : fileList) {
				String outputDocx = getEditDocxFile(docDest,cid,customerName,email,mobile, appTime,ip,approvalTime, pan);
//				String outputDocx = getEditDocxFile(docDest,"cid","customerName","email","mobile", "appTime","ip","approvalTime", "pan");
				InputStream templateInputStream = new FileInputStream(outputDocx);
				WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(templateInputStream);
//				MainDocumentPart documentPart = wordMLPackage.getMainDocumentPart();
				String outputfilepath = outputDocx.replace("docx", "pdf");
				FileOutputStream os = new FileOutputStream(outputfilepath);
				Docx4J.toPDF(wordMLPackage, os);
				os.flush();
				os.close();
				fileList[i] = outputfilepath;
				i++;
			}
			Map<String, Object> templateModel = new HashMap<>();
			templateModel.put("customerName", " " + customerName + ",");
			templateModel.put("monexoLogo", monexoLogo);
			templateModel.put("gPlay", gPlay);
			templateModel.put("iPlay", iPlay);
			emailServiceImpl.sharePdfToUser( MonexoConstant.T_AND_C_SUBJECT, templateModel, fileList,email);
		  } catch (Throwable e) {
			  logger.info("Error :: {} sharePdfToUser :: {}",e.getMessage(),e);
		 }
	   };
	   Thread t = new Thread(r);
	   t.start();
	}

	public String getEditDocxFile(String src, String cid, String customerName, String email, String mobile,
			String appTime, String ip, String approvalTime, String pan) throws InvalidFormatException, IOException {

		String docx_dest = "";
		try {

			/**
			 * if uploaded doc then use HWPF else if uploaded Docx file use XWPFDocument
			 */
			logger.info("Started getEditDocxFile");
			XWPFDocument doc = new XWPFDocument(OPCPackage.open(src));
			for (XWPFParagraph p : doc.getParagraphs()) {
				List<XWPFRun> runs = p.getRuns();
				if (runs != null) {
					for (XWPFRun r : runs) {
						String text = r.getText(0);
						if (text != null && text.contains("CIDCIDCIDConst")) {
							text = text.replace("CIDCIDCIDConst", cid);// your content
							r.setText(text, 0);
						}
						if (text != null && text.contains("CustomerNameConst")) {
							text = text.replace("CustomerNameConst", customerName);// your content
							r.setText(text, 0);
						}

						if (text != null && text.contains("CustomerEmailConst")) {
							text = text.replace("CustomerEmailConst", email);// your content
							r.setText(text, 0);
						}

						if (text != null && text.contains("CustomerMobileConst")) {
							text = text.replace("CustomerMobileConst", mobile);// your content
							r.setText(text, 0);
						}

						if (text != null && text.contains("AppTimeConst")) {
							text = text.replace("AppTimeConst", appTime);// your content
							r.setText(text, 0);
						}

						if (text != null && text.contains("IpAddressConst")) {
							text = text.replace("IpAddressConst", ip);// your content
							r.setText(text, 0);
						}

						if (text != null && text.contains("APPAPPDATE")) {
							text = text.replace("APPAPPDATE", approvalTime);// your content
							r.setText(text, 0);
						}

						if (text != null && text.contains("PanPanConst")) {
							text = text.replace("PanPanConst", pan);// your content
							r.setText(text, 0);
						}

					}
				}
			}

			for (XWPFTable tbl : doc.getTables()) {
				for (XWPFTableRow row : tbl.getRows()) {
					for (XWPFTableCell cell : row.getTableCells()) {
						for (XWPFParagraph p : cell.getParagraphs()) {
							for (XWPFRun r : p.getRuns()) {
								String text = r.getText(0);
								if (text != null && text.contains("CIDCIDCIDConst")) {
									text = text.replace("CIDCIDCIDConst", cid);// your content
									r.setText(text, 0);
								}
								if (text != null && text.contains("CustomerNameConst")) {
									text = text.replace("CustomerNameConst", customerName);// your content
									r.setText(text, 0);
								}

								if (text != null && text.contains("CustomerEmailConst")) {
									text = text.replace("CustomerEmailConst", email);// your content
									r.setText(text, 0);
								}

								if (text != null && text.contains("CustomerMobileConst")) {
									text = text.replace("CustomerMobileConst", mobile);// your content
									r.setText(text, 0);
								}

								if (text != null && text.contains("AppTimeConst")) {
									text = text.replace("AppTimeConst", appTime);// your content
									r.setText(text, 0);
								}

								if (text != null && text.contains("IpAddressConst")) {
									text = text.replace("IpAddressConst", ip);// your content
									r.setText(text, 0);
								}

								if (text != null && text.contains("APPAPPDATE")) {
									text = text.replace("APPAPPDATE", approvalTime);// your content
									r.setText(text, 0);
								}

								if (text != null && text.contains("PanPanConst")) {
									text = text.replace("PanPanConst", pan);// your content
									r.setText(text, 0);
								}							}
						}
					}
				}
			}

			String[] fileSplit = src.split(".docx");
			docx_dest = fileSplit[0] + "_"+cid+".docx";
			doc.write(new FileOutputStream(docx_dest));
		} finally {
			logger.info("End finally getEditDocxFile");
		}
		logger.info("End getEditDocxFile");
		return docx_dest;
	}
}
