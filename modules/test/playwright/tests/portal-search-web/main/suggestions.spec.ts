/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {expect, mergeTests} from '@playwright/test';

import {dataApiHelpersTest} from '../../../fixtures/dataApiHelpersTest';
import {isolatedLayoutTest} from '../../../fixtures/isolatedLayoutTest';
import {loginTest} from '../../../fixtures/loginTest';
import {searchAdminPageTest} from '../../../fixtures/searchAdminPageTest';
import {searchPageTest} from '../../../fixtures/searchPageTest';

export const test = mergeTests(
	dataApiHelpersTest,
	isolatedLayoutTest({type: 'portlet'}),
	loginTest(),
	searchAdminPageTest,
	searchPageTest
);

test(
	'Did you mean link keeps the current URL',
	{tag: '@LPD-119303'},
	async ({layout, page, searchAdminPage, searchPage}) => {
		await page.goto('/web/guest' + layout.friendlyURL);

		await searchPage.addPortlet('Search Bar', 'Search');

		await searchPage.addPortlet('Search Results', 'Search');

		await searchPage.addPortlet('Suggestions', 'Search');

		await searchPage.openSearchPortletConfiguration('Suggestions');

		await searchPage.selectPortletConfigurationsCheckbox([
			{
				label: 'if the number of search results does not meet the threshold',
				value: true,
			},
		]);

		await searchPage.savePortletConfiguration();

		await searchAdminPage.goto();

		await searchAdminPage.goToIndexActionsTab();

		await searchAdminPage.reindexAllSpellCheckDictionaries();

		const currentURL = `/web/guest${layout.friendlyURL}?query_parameter="value`;

		await expect(async () => {
			await page.goto(
				`/web/guest${layout.friendlyURL}?currentURL=${encodeURIComponent(currentURL)}&q=porrtal`
			);

			await expect(
				page.getByRole('link', {exact: true, name: 'portal'})
			).toHaveAttribute('href', /query_parameter="value/, {timeout: 5000});
		}).toPass({timeout: 60000});
	}
);
