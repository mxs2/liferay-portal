/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.forms.web.internal.portlet.action.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.asset.kernel.service.AssetEntryLocalService;
import com.liferay.dynamic.data.lists.exception.NoSuchRecordException;
import com.liferay.dynamic.data.lists.model.DDLRecord;
import com.liferay.dynamic.data.lists.service.DDLRecordLocalService;
import com.liferay.layout.test.util.ContentLayoutTestUtil;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;
import com.liferay.portal.upload.test.util.UploadTestUtil;
import com.liferay.portal.workflow.kaleo.forms.model.KaleoProcess;
import com.liferay.portal.workflow.kaleo.forms.test.util.KaleoProcessTestUtil;

import jakarta.portlet.PortletException;

import java.util.Objects;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockMultipartHttpServletRequest;

/**
 * @author Mateus Xavier
 */
@RunWith(Arquillian.class)
public class UpdateRecordMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Test
	@TestInfo("LPD-119930")
	public void testProcessAction() throws Exception {
		KaleoProcess kaleoProcess = KaleoProcessTestUtil.addKaleoProcess(
			KaleoProcess.class.getName());

		DDLRecord ddlRecord = KaleoProcessTestUtil.addDDLRecord(kaleoProcess);

		_processAction(
			ddlRecord.getRecordId(), kaleoProcess.getDDLRecordSetId(),
			kaleoProcess);

		Assert.assertNotNull(
			_assetEntryLocalService.fetchEntry(
				KaleoProcess.class.getName(), ddlRecord.getRecordId()));
	}

	@Test
	@TestInfo("LPD-119930")
	public void testProcessActionWithDDLRecordFromAnotherKaleoProcess()
		throws Exception {

		KaleoProcess kaleoProcess1 = KaleoProcessTestUtil.addKaleoProcess(
			KaleoProcess.class.getName());

		KaleoProcess kaleoProcess2 = KaleoProcessTestUtil.addKaleoProcess(
			KaleoProcess.class.getName());

		DDLRecord ddlRecord = KaleoProcessTestUtil.addDDLRecord(kaleoProcess2);

		PortletException portletException = Assert.assertThrows(
			PortletException.class,
			() -> _processAction(
				ddlRecord.getRecordId(), kaleoProcess1.getDDLRecordSetId(),
				kaleoProcess1));

		NoSuchRecordException noSuchRecordException =
			(NoSuchRecordException)portletException.getCause();

		Assert.assertEquals(
			"No DDLRecord exists with the primary key " +
				ddlRecord.getRecordId(),
			noSuchRecordException.getMessage());

		Assert.assertNull(
			_assetEntryLocalService.fetchEntry(
				KaleoProcess.class.getName(), ddlRecord.getRecordId()));
	}

	@Test
	@TestInfo("LPD-119930")
	public void testProcessActionWithDDLRecordSetFromAnotherKaleoProcess()
		throws Exception {

		KaleoProcess kaleoProcess1 = KaleoProcessTestUtil.addKaleoProcess(
			KaleoProcess.class.getName());

		KaleoProcess kaleoProcess2 = KaleoProcessTestUtil.addKaleoProcess(
			KaleoProcess.class.getName());

		_processAction(0, kaleoProcess2.getDDLRecordSetId(), kaleoProcess1);

		Assert.assertEquals(
			1,
			_ddlRecordLocalService.getRecordsCount(
				kaleoProcess1.getDDLRecordSetId(),
				WorkflowConstants.STATUS_ANY));
		Assert.assertEquals(
			0,
			_ddlRecordLocalService.getRecordsCount(
				kaleoProcess2.getDDLRecordSetId(),
				WorkflowConstants.STATUS_ANY));
	}

	private void _processAction(
			long ddlRecordId, long ddlRecordSetId, KaleoProcess kaleoProcess)
		throws Exception {

		MockMultipartHttpServletRequest mockMultipartHttpServletRequest =
			new MockMultipartHttpServletRequest();

		mockMultipartHttpServletRequest.addParameter(
			"ddlRecordId", String.valueOf(ddlRecordId));
		mockMultipartHttpServletRequest.addParameter(
			"ddlRecordSetId", String.valueOf(ddlRecordSetId));
		mockMultipartHttpServletRequest.addParameter(
			"kaleoProcessId", String.valueOf(kaleoProcess.getKaleoProcessId()));

		Group group = _groupLocalService.getGroup(kaleoProcess.getGroupId());

		ThemeDisplay themeDisplay = ContentLayoutTestUtil.getThemeDisplay(
			_companyLocalService.getCompany(group.getCompanyId()), group,
			LayoutTestUtil.addTypePortletLayout(group.getGroupId()));

		mockMultipartHttpServletRequest.setAttribute(
			WebKeys.CURRENT_URL, _portal.getPortalURL(themeDisplay));
		mockMultipartHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest(
				mockMultipartHttpServletRequest);

		ReflectionTestUtil.setFieldValue(
			_mvcActionCommand, "portal",
			ProxyUtil.newProxyInstance(
				Portal.class.getClassLoader(), new Class<?>[] {Portal.class},
				(proxy, method, args) -> {
					if (!Objects.equals(
							method.getName(), "getUploadPortletRequest")) {

						return method.invoke(_portal, args);
					}

					return UploadTestUtil.createUploadPortletRequest(
						UploadTestUtil.createUploadServletRequest(
							mockMultipartHttpServletRequest, null, null),
						mockLiferayPortletActionRequest, StringPool.BLANK);
				}));

		try {
			_mvcActionCommand.processAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse());
		}
		finally {
			ReflectionTestUtil.setFieldValue(
				_mvcActionCommand, "portal", _portal);
		}
	}

	@Inject
	private AssetEntryLocalService _assetEntryLocalService;

	@Inject
	private CompanyLocalService _companyLocalService;

	@Inject
	private DDLRecordLocalService _ddlRecordLocalService;

	@Inject
	private GroupLocalService _groupLocalService;

	@Inject(filter = "mvc.command.name=/kaleo_forms_admin/update_record")
	private MVCActionCommand _mvcActionCommand;

	@Inject
	private Portal _portal;

}