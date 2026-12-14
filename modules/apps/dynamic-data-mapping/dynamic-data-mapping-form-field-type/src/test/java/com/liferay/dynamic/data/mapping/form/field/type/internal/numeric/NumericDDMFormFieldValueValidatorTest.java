/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.field.type.internal.numeric;

import com.liferay.dynamic.data.mapping.form.field.type.DDMFormFieldValueValidationException;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.LocalizedValue;
import com.liferay.dynamic.data.mapping.storage.DDMFormFieldValue;
import com.liferay.dynamic.data.mapping.test.util.DDMFormTestUtil;
import com.liferay.dynamic.data.mapping.test.util.DDMFormValuesTestUtil;
import com.liferay.portal.kernel.test.AssertUtils;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Locale;

import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Marcellus Tavares
 */
public class NumericDDMFormFieldValueValidatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		_numericDDMFormFieldValueValidator =
			new NumericDDMFormFieldValueValidator();
	}

	@Test
	public void testValidationWithInvalidNumber() throws Exception {
		_assertFailure("0".repeat(64) + "1");
		_assertFailure("0." + "1".repeat(17));
		_assertFailure("1".repeat(31));
		_assertFailure("1E-4000000");
		_assertFailure("1e-4000000");
		_assertFailure("invalid number");
	}

	@Test
	public void testValidationWithNegativeNumber() throws Exception {
		DDMFormField ddmFormField = DDMFormTestUtil.createDDMFormField(
			"double", "double", "numeric", "double", true, false, false);

		Locale locale = Locale.of("eu", "ES");

		LocalizedValue localizedValue = new LocalizedValue(locale);

		localizedValue.addString(locale, "-2,505");

		DDMFormFieldValue ddmFormFieldValue =
			DDMFormValuesTestUtil.createDDMFormFieldValue(
				"double", localizedValue);

		_numericDDMFormFieldValueValidator.validate(
			ddmFormField, ddmFormFieldValue.getValue());
	}

	@Test
	public void testValidationWithNonrequiredFieldAndEmptyValue()
		throws Exception {

		DDMFormField ddmFormField = DDMFormTestUtil.createDDMFormField(
			"integer", "integer", "numeric", "integer", true, false, false);

		LocalizedValue localizedValue = new LocalizedValue(LocaleUtil.US);

		localizedValue.addString(LocaleUtil.US, "");

		DDMFormFieldValue ddmFormFieldValue =
			DDMFormValuesTestUtil.createDDMFormFieldValue(
				"integer", localizedValue);

		_numericDDMFormFieldValueValidator.validate(
			ddmFormField, ddmFormFieldValue.getValue());
	}

	@Test
	public void testValidationWithValidDouble() throws Exception {
		_validate("1".repeat(14) + "." + "1".repeat(16));
		_validate("1".repeat(30));
		_validate("2");
	}

	@Test
	public void testValidationWithValidInteger() throws Exception {
		DDMFormField ddmFormField = DDMFormTestUtil.createDDMFormField(
			"integer", "integer", "numeric", "integer", true, false, false);

		LocalizedValue localizedValue = new LocalizedValue(LocaleUtil.US);

		localizedValue.addString(LocaleUtil.US, "1");
		localizedValue.addString(LocaleUtil.BRAZIL, "2");

		DDMFormFieldValue ddmFormFieldValue =
			DDMFormValuesTestUtil.createDDMFormFieldValue(
				"integer", localizedValue);

		_numericDDMFormFieldValueValidator.validate(
			ddmFormField, ddmFormFieldValue.getValue());
	}

	private void _assertFailure(String valueString) {
		AssertUtils.assertFailure(
			DDMFormFieldValueValidationException.class,
			"\"" + valueString + "\" is not a double",
			() -> _validate(valueString));
	}

	private void _validate(String valueString) throws Exception {
		DDMFormField ddmFormField = DDMFormTestUtil.createDDMFormField(
			"double", "double", "numeric", "double", true, false, false);

		LocalizedValue localizedValue = new LocalizedValue(LocaleUtil.US);

		localizedValue.addString(LocaleUtil.US, valueString);

		DDMFormFieldValue ddmFormFieldValue =
			DDMFormValuesTestUtil.createDDMFormFieldValue(
				"double", localizedValue);

		_numericDDMFormFieldValueValidator.validate(
			ddmFormField, ddmFormFieldValue.getValue());
	}

	private NumericDDMFormFieldValueValidator
		_numericDDMFormFieldValueValidator;

}