package com.utility;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApplicationUtils {

	private static final String EMAIL_PATTERN = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";
	private static final String MOBILE_PATTERN = "^([5-9]{1})([0-9]{9})$";

	public static boolean checkIfEmailValid(String email) {
		Pattern pattern = Pattern.compile(EMAIL_PATTERN);
		Matcher matcher = pattern.matcher(email);
		return matcher.matches();
	}

	public static boolean checkIfMobileValid(String phoneNo) {
		Pattern pattern = Pattern.compile(MOBILE_PATTERN);
		Matcher matcher = pattern.matcher(phoneNo);
		return matcher.matches();
	}
}
