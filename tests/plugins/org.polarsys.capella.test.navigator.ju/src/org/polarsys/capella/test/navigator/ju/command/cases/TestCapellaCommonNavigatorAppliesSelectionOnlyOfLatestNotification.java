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
import org.eclipse.ui.PlatformUI;
import org.polarsys.capella.test.framework.helpers.GuiActions;
import org.polarsys.capella.test.navigator.ju.command.CapellaCommonNavigatorCommandStackSelectionChangedTest;

/**
 * {@link CapellaCommonNavigatorCommandStackSelectionChangedTest} to ensure that
 * when several notifications come in, only the selection from the latest one
 * gets applied.
 */
public class TestCapellaCommonNavigatorAppliesSelectionOnlyOfLatestNotification
		extends CapellaCommonNavigatorCommandStackSelectionChangedTest {

	@Override
	protected void setUp() throws Exception {
		super.setUp();

		// Queue both requests before the UIJobs can apply their effect (i.e. update the
		// selection).
		PlatformUI.getWorkbench().getDisplay().syncExec(() -> {
			capellaNavigator.commandStackSelectionChanged(new StructuredSelection(OPERATIONAL_ANALYSIS));
			capellaNavigator.commandStackSelectionChanged(new StructuredSelection(SYSTEM_ANALYSIS));
		});

		// Let the UIJobs do their thing.
		GuiActions.flushASyncGuiJobs();
	}

	@Override
	public void test() {
		checkNavigatorCurrentSelectionIs(SYSTEM_ANALYSIS);
		checkSequenceOfSelectionsIs(new StructuredSelection(SYSTEM_ANALYSIS));
	}
}
