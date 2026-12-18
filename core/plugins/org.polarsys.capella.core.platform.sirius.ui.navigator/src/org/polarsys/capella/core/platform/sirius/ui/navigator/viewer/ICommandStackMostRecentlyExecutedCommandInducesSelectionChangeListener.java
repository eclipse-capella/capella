/*******************************************************************************
 * Copyright (c) 2006, 2026 THALES GLOBAL SERVICES.
 * 
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 * 
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 *    Thales - initial API and implementation
 *******************************************************************************/
package org.polarsys.capella.core.platform.sirius.ui.navigator.viewer;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CommandStack;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.ui.progress.UIJob;

/**
 * Listener that gets notified whenever the most-recently executed
 * {@link Command} on the {@link CommandStack} induces a selection change.
 * 
 * @see NavigatorCommandStackListener
 */
public interface ICommandStackMostRecentlyExecutedCommandInducesSelectionChangeListener {

	/**
	 * Called whenever the most-recently executed {@link Command} induces a
	 * selection change.
	 * 
	 * Implementations that need to update the UI are responsible for setting up
	 * their changes on the UI thread, for instance through a {@link UIJob}.
	 * 
	 * @param newSelection the (maybe-{@code null}) new {@link ISelection}.
	 */
	void commandStackSelectionChanged(final ISelection newSelection);

}
