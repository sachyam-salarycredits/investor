//package com.monexo.serviceimpl;
//
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.io.InputStream;
//import java.nio.file.Files;
//import java.util.Arrays;
//import java.util.List;
//import java.util.zip.ZipEntry;
//import java.util.zip.ZipOutputStream;
//
//import javax.annotation.PostConstruct;
//
//import org.apache.poi.openxml4j.opc.OPCPackage;
//import org.apache.poi.xwpf.usermodel.XWPFDocument;
//import org.apache.poi.xwpf.usermodel.XWPFParagraph;
//import org.apache.poi.xwpf.usermodel.XWPFRun;
//import org.apache.poi.xwpf.usermodel.XWPFTable;
//import org.apache.poi.xwpf.usermodel.XWPFTableCell;
//import org.apache.poi.xwpf.usermodel.XWPFTableRow;
//import org.docx4j.Docx4J;
//import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
//import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
////
//@Service
//public class WebHookDecrpyt {
//
//	@Value("${t-c.cid-replace-able-constant}")
//	private String cidReplaceAbleConstant;
//
//	@Value("${t-c.customer-name-replace-able-constant}")
//	private String customerNameReplaceAbleConstant;
//
//	@Value("${t-c.customer-email-replace-able-constant}")
//	private String customerEmailReplaceAbleConstant;
//
//	@Value("${t-c.customer-mobile-replace-able-constant}")
//	private String customerMobileReplaceAbleConstant;
//
//	@Value("${t-c.app-date-time-replace-able-constant}")
//	private String appDateTimeReplaceAbleConstant;
//
//	@Value("${t-c.ip-address-replace-able-constant}")
//	private String ipAddressReplaceAbleConstant;
//
//	@Value("${t-c.approval-date-time-replace-able-constant}")
//	private String approvalDateTimeReplaceAbleConstant;
//
//	@Value("${t-c.pan-replace-able-constant}")
//	private String panReplaceAbleConstant;
//
//	@Value("${t-c.source-file}")
//	private String src;
//
//	@PostConstruct
//	public void test() {
//
//		try {
//
//			try {
//
//				/**
//				 * if uploaded doc then use HWPF else if uploaded Docx file use XWPFDocument
//				 */
//				XWPFDocument doc = new XWPFDocument(OPCPackage.open("D:\\MFPL_USER_TERMS_APR22.docx"));
//				for (XWPFParagraph p : doc.getParagraphs()) {
//					List<XWPFRun> runs = p.getRuns();
//					if (runs != null) {
//						for (XWPFRun r : runs) {
//							String text = r.getText(0);
//							if (text != null && text.contains(cidReplaceAbleConstant)) {
//								text = text.replace(cidReplaceAbleConstant, "CID");// your content
//								r.setText(text, 0);
//							}
//							if (text != null && text.contains(customerNameReplaceAbleConstant)) {
//								text = text.replace(customerNameReplaceAbleConstant, "Name");// your content
//								r.setText(text, 0);
//							}
//
//							if (text != null && text.contains(customerEmailReplaceAbleConstant)) {
//								text = text.replace(customerEmailReplaceAbleConstant, "Email");// your content
//								r.setText(text, 0);
//							}
//
//							if (text != null && text.contains(customerMobileReplaceAbleConstant)) {
//								text = text.replace(customerMobileReplaceAbleConstant, "Mob");// your content
//								r.setText(text, 0);
//							}
//
//							if (text != null && text.contains(appDateTimeReplaceAbleConstant)) {
//								text = text.replace(appDateTimeReplaceAbleConstant, "appDate");// your content
//								r.setText(text, 0);
//							}
//
//							if (text != null && text.contains(ipAddressReplaceAbleConstant)) {
//								text = text.replace(ipAddressReplaceAbleConstant, "ip");// your content
//								r.setText(text, 0);
//							}
//
//							if (text != null && text.contains(approvalDateTimeReplaceAbleConstant)) {
//								text = text.replace(approvalDateTimeReplaceAbleConstant, "appro_date");// your content
//								r.setText(text, 0);
//							}
//
//							if (text != null && text.contains(panReplaceAbleConstant)) {
//								text = text.replace(panReplaceAbleConstant, "PANPAN");// your content
//								r.setText(text, 0);
//							}
//
//						}
//					}
//				}
//
//				for (XWPFTable tbl : doc.getTables()) {
//					for (XWPFTableRow row : tbl.getRows()) {
//						for (XWPFTableCell cell : row.getTableCells()) {
//							for (XWPFParagraph p : cell.getParagraphs()) {
//								for (XWPFRun r : p.getRuns()) {
//									String text = r.getText(0);
//									if (text != null && text.contains(cidReplaceAbleConstant)) {
//										text = text.replace(cidReplaceAbleConstant, "CID");// your content
//										r.setText(text, 0);
//									}
//									if (text != null && text.contains(customerNameReplaceAbleConstant)) {
//										text = text.replace(customerNameReplaceAbleConstant, "Name");// your content
//										r.setText(text, 0);
//									}
//
//									if (text != null && text.contains(customerEmailReplaceAbleConstant)) {
//										text = text.replace(customerEmailReplaceAbleConstant, "Email");// your content
//										r.setText(text, 0);
//									}
//
//									if (text != null && text.contains(customerMobileReplaceAbleConstant)) {
//										text = text.replace(customerMobileReplaceAbleConstant, "Mob");// your content
//										r.setText(text, 0);
//									}
//
//									if (text != null && text.contains(appDateTimeReplaceAbleConstant)) {
//										text = text.replace(appDateTimeReplaceAbleConstant, "appDate");// your content
//										r.setText(text, 0);
//									}
//
//									if (text != null && text.contains(ipAddressReplaceAbleConstant)) {
//										text = text.replace(ipAddressReplaceAbleConstant, "ip");// your content
//										r.setText(text, 0);
//									}
//
//									if (text != null && text.contains(approvalDateTimeReplaceAbleConstant)) {
//										text = text.replace(approvalDateTimeReplaceAbleConstant, "appro_date");// your content
//										r.setText(text, 0);
//									}
//
//									if (text != null && text.contains(panReplaceAbleConstant)) {
//										text = text.replace(panReplaceAbleConstant, "PANPAN");// your content
//										r.setText(text, 0);
//									}
//								}
//							}
//						}
//					}
//				}
//
//				doc.write(new FileOutputStream("D:\\output.docx"));
//			} finally {
//
//			}
//
//			InputStream templateInputStream = new FileInputStream("D:\\output.docx");
//			WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(templateInputStream);
//			MainDocumentPart documentPart = wordMLPackage.getMainDocumentPart();
//
//			String outputfilepath = "D:\\Sample_2.pdf";
//			FileOutputStream os = new FileOutputStream(outputfilepath);
//			Docx4J.toPDF(wordMLPackage, os);
//			os.flush();
//			os.close();
//
//			List<String> filePaths = Arrays.asList("/absolute/path/file1.txt", "/absolute/path/file2.txt");
//			String zipPath = "/absolute/path/output.zip";
//
//			try (ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(zipPath))) {
//				for (String filePath : filePaths) {
//					File fileToZip = new File(filePath);
//					zipOut.putNextEntry(new ZipEntry(fileToZip.getName()));
//					Files.copy(fileToZip.toPath(), zipOut);
//				}
//			}
//		} catch (Throwable e) {
//
//			e.printStackTrace();
//		}
//	}
//}
