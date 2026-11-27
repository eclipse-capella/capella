/*******************************************************************************
 * Copyright (c) 2026 THALES GLOBAL SERVICES.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Obeo - initial API and implementation
 *******************************************************************************/
package org.polarsys.capella.test.navigator.ju.command.cases;

import org.eclipse.jface.viewers.StructuredSelection;
import org.polarsys.capella.test.framework.helpers.GuiActions;
import org.polarsys.capella.test.navigator.ju.command.CapellaCommonNavigatorCommandStackSelectionChangedTest;

/**
 * {@link CapellaCommonNavigatorCommandStackSelectionChangedTest} to ensure that
 * when a single notification comes in, its selection gets applied.
 */
public class TestCapellaCommonNavigatorAppliesSelection extends CapellaCommonNavigatorCommandStackSelectionChangedTest {

	@Override
	protected void setUp() throws Exception {
		super.setUp();

		capellaNavigator.commandStackSelectionChanged(new StructuredSelection(OPERATIONAL_ANALYSIS));

		// Let the UIJob do its thing.
		GuiActions.flushASyncGuiJobs();
	}

	@Override
	public void test() {
		checkNavigatorCurrentSelectionIs(OPERATIONAL_ANALYSIS);
		checkSequenceOfSelectionsIs(new StructuredSelection(OPERATIONAL_ANALYSIS));
	}
}
