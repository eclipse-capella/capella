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
import java.util.stream.Stream;

import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.ui.PlatformUI;
import org.polarsys.capella.core.platform.sirius.ui.navigator.view.CapellaCommonNavigator;
import org.polarsys.capella.test.framework.helpers.GuiActions;
import org.polarsys.capella.test.navigator.ju.model.NavigatorEmptyProject;

/**
 * Base test class to check that
 * {@link CapellaCommonNavigator#commandStackSelectionChanged(ISelection)} does
 * not overwrite a recent selection when its UI job completes.
 */
public abstract class CapellaCommonNavigatorCommandStackSelectionChangedTest extends NavigatorEmptyProject {

	protected CapellaCommonNavigator capellaNavigator;
	private final List<ISelection> selectionChanges = new ArrayList<>();
	private final ISelectionChangedListener selectionListener = event -> selectionChanges.add(event.getSelection());

	@Override
	protected void setUp() throws Exception {
		super.setUp();

		PlatformUI.getWorkbench().getDisplay().syncExec(() -> {
			capellaNavigator = (CapellaCommonNavigator) PlatformUI.getWorkbench().getActiveWorkbenchWindow()
					.getActivePage().findView(CapellaCommonNavigator.ID);
		});
		assertNotNull("The 'Project Explorer' view must be open", capellaNavigator);

		// Sanity check.
		PlatformUI.getWorkbench().getDisplay().syncExec(() -> {
			capellaNavigator.selectReveal(new StructuredSelection(EMPTYPROJECT));
		});
		GuiActions.flushASyncGuiJobs();
		checkNavigatorCurrentSelectionIs(EMPTYPROJECT);

		// Start listening for selections before running the test itself.
		PlatformUI.getWorkbench().getDisplay().syncExec(() -> {
			capellaNavigator.getCommonViewer().addSelectionChangedListener(selectionListener);
		});
	}

	@Override
	protected void tearDown() throws Exception {
		try {
			PlatformUI.getWorkbench().getDisplay().syncExec(() -> {
				capellaNavigator.getCommonViewer().removeSelectionChangedListener(selectionListener);
			});
		} finally {
			super.tearDown();
		}
	}

	/**
	 * Asserts that the current selection in the {@link CapellaCommonNavigator} is
	 * the given single element in a {@link StructuredSelection}.
	 * 
	 * @param expectedSelectedElement a (non-{@code null}) element that may be
	 *                                selected.
	 */
	protected final void checkNavigatorCurrentSelectionIs(final Object expectedSelectedElement) {
		final ISelection currentSelection = PlatformUI.getWorkbench().getDisplay()
				.syncCall(() -> capellaNavigator.getCommonViewer().getSelection());
		assertEquals(new StructuredSelection(expectedSelectedElement), currentSelection);
	}

	/**
	 * Asserts that the sequence of selections recorded in the
	 * {@link CapellaCommonNavigator}'s
	 * {@link CapellaCommonNavigator#getCommonViewer() viewer} is the given expected
	 * sequence.
	 * 
	 * @param expectedSequenceOfSelections a (non-{@code null}) array of
	 *                                     {@link ISelection}.
	 */
	protected final void checkSequenceOfSelectionsIs(final ISelection... expectedSequenceOfSelections) {
		final List<ISelection> expectedSelections = Stream.of(expectedSequenceOfSelections).toList();
		assertEquals("Unexpected sequence of selections", expectedSelections, selectionChanges);
	}
}
