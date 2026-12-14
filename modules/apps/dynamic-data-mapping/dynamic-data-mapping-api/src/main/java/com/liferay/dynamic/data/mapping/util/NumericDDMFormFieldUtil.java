/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.util;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import java.math.BigDecimal;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;

import java.util.Locale;

/**
 * @author Rafael Praxedes
 * @author Guilherme Camacho
 */
public class NumericDDMFormFieldUtil {

	public static DecimalFormat getDecimalFormat(Locale locale) {
		DecimalFormat decimalFormat = (DecimalFormat)DecimalFormat.getInstance(
			locale);

		DecimalFormatSymbols decimalFormatSymbols =
			decimalFormat.getDecimalFormatSymbols();

		decimalFormatSymbols.setZeroDigit('0');

		decimalFormat.setDecimalFormatSymbols(decimalFormatSymbols);

		decimalFormat.setGroupingUsed(false);
		decimalFormat.setMaximumFractionDigits(Integer.MAX_VALUE);
		decimalFormat.setNegativePrefix(StringPool.DASH);
		decimalFormat.setParseBigDecimal(true);

		return decimalFormat;
	}

	public static String getFormattedValue(Locale locale, String value) {
		if (Validator.isNull(value) || !NumberUtil.hasDecimalSeparator(value)) {
			return value;
		}

		DecimalFormat decimalFormat = getDecimalFormat(locale);

		DecimalFormatSymbols decimalFormatSymbols =
			decimalFormat.getDecimalFormatSymbols();

		return StringUtil.replace(
			value, value.charAt(NumberUtil.getDecimalSeparatorIndex(value)),
			decimalFormatSymbols.getDecimalSeparator());
	}

	public static BigDecimal getParsedValueBigDecimal(
			Locale locale, String value)
		throws ParseException {

		if (value.length() > 64) {
			throw new ParseException(value, 64);
		}

		DecimalFormat decimalFormat = getDecimalFormat(locale);

		DecimalFormatSymbols decimalFormatSymbols =
			decimalFormat.getDecimalFormatSymbols();

		String upperCaseValue = StringUtil.toUpperCase(value);

		int index = upperCaseValue.indexOf(
			decimalFormatSymbols.getExponentSeparator());

		if (index != -1) {
			throw new ParseException(value, index);
		}

		BigDecimal bigDecimal = (BigDecimal)decimalFormat.parse(value);

		if ((bigDecimal.precision() > 30) || (bigDecimal.scale() > 16)) {
			throw new ParseException(value, 0);
		}

		return bigDecimal;
	}

}