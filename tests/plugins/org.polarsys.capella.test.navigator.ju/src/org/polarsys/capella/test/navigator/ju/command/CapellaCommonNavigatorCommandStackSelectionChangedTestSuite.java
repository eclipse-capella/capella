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
package org.polarsys.capella.test.navigator.ju.command;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.polarsys.capella.test.framework.api.BasicTestArtefact;
import org.polarsys.capella.test.framework.api.BasicTestSuite;
import org.polarsys.capella.test.navigator.ju.command.cases.TestCapellaCommonNavigatorAppliesSelectionOnlyOfLatestNotification;
import org.polarsys.capella.test.navigator.ju.command.cases.TestCapellaCommonNavigatorAppliesSelection;
import org.polarsys.capella.test.navigator.ju.command.cases.TestCapellaCommonNavigatorIgnoresNotificationAfterReturningToOriginalSelection;
import org.polarsys.capella.test.navigator.ju.command.cases.TestCapellaCommonNavigatorKeepsSelectionSetAfterNotification;

import junit.framework.Test;

public class CapellaCommonNavigatorCommandStackSelectionChangedTestSuite extends BasicTestSuite {
	/**
	 * Returns the suite. This is required to unary launch this test.
	 */
	public static Test suite() {
		return new CapellaCommonNavigatorCommandStackSelectionChangedTestSuite();
	}

	@Override
	protected List<? extends BasicTestArtefact> getTests() {
		return Stream
				.of(new TestCapellaCommonNavigatorAppliesSelection(),
						new TestCapellaCommonNavigatorKeepsSelectionSetAfterNotification(),
						new TestCapellaCommonNavigatorIgnoresNotificationAfterReturningToOriginalSelection(),
						new TestCapellaCommonNavigatorAppliesSelectionOnlyOfLatestNotification())
				.collect(Collectors.toCollection(ArrayList::new));
	}
}
