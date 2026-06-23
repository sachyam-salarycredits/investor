package com.monexo.helper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import com.monexo.config.MonexoConstant;
import com.monexo.entity.BankDetails;

public class ExcelHelper {

	public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";


	public static boolean hasExcelFormat(MultipartFile file) {

		if (!TYPE.equals(file.getContentType())) {
			return false;
		}

		return true;
	}

	public static List<BankDetails> excelToBankDetails(InputStream is) {
		try {
			List<BankDetails> bankDetails = new ArrayList<BankDetails>();
			DataFormatter formatter = new DataFormatter();
			Workbook workbook = new XSSFWorkbook(is);
			for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
				Sheet sheet = workbook.getSheetAt(i);
				Iterator<Row> rows = sheet.iterator();
				int rowNumber = 0;
				while (rows.hasNext()) {
					Row currentRow = rows.next();
					// skip header
					if (rowNumber == 0) {
						rowNumber++;
						continue;
					}
					Iterator<Cell> cellsInRow = currentRow.iterator();
					BankDetails bankDetail = new BankDetails();
					int cellIdx = 0;
					while (cellsInRow.hasNext()) {
						Cell currentCell = cellsInRow.next();
						switch (cellIdx) {
						case 0:
							formatter.formatCellValue(currentCell);
							bankDetail.setBankName(formatter.formatCellValue(currentCell));
							break;

						case 1:
							bankDetail.setIfscCode(formatter.formatCellValue(currentCell));
							break;

						case 2:
							bankDetail.setBranch(formatter.formatCellValue(currentCell));
							break;

						case 3:
							bankDetail.setAddress(formatter.formatCellValue(currentCell));
							break;

						case 4:
							bankDetail.setCity1(formatter.formatCellValue(currentCell));
							break;

						case 5:
							bankDetail.setCity2(formatter.formatCellValue(currentCell));
							break;

						case 6:
							bankDetail.setState(formatter.formatCellValue(currentCell));
							break;

						case 7:
							bankDetail.setStdCode(formatter.formatCellValue(currentCell));
							break;

						case 8:
							bankDetail.setPhone(formatter.formatCellValue(currentCell));
							break;

						default:
							break;
						}

						cellIdx++;
					}

					bankDetails.add(bankDetail);
				}
			}



			workbook.close();

			return bankDetails;
		} catch (IOException e) {
			throw new RuntimeException(MonexoConstant.FAILED + e.getMessage());
		}
	}

}
