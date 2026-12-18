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
package org.polarsys.capella.core.model.helpers.listeners;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.transaction.NotificationFilter;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.TriggerListener;
import org.polarsys.capella.core.data.capellacommon.AbstractState;
import org.polarsys.capella.core.data.capellacommon.CapellacommonPackage;
import org.polarsys.capella.core.data.capellacommon.Region;
import org.polarsys.capella.core.data.capellacommon.StateTransition;
import org.polarsys.capella.core.model.helpers.StateExt;

/**
 * {@link TriggerListener} that maintains the semantic model integrity when {@link Region#getOwnedStates()} changes.
 */
public class CapellaModelDataListenerForAbstractStates extends TriggerListener {

  private final CapellaModelDataListener notificationFilter = new CapellaModelDataListener();

  public CapellaModelDataListenerForAbstractStates() {
    super(NotificationFilter.createFeatureFilter(CapellacommonPackage.Literals.REGION__OWNED_STATES)
        .and(NotificationFilter.createEventTypeFilter(Notification.ADD)
            .or(NotificationFilter.createEventTypeFilter(Notification.REMOVE))
            .or(NotificationFilter.createEventTypeFilter(Notification.ADD_MANY))
            .or(NotificationFilter.createEventTypeFilter(Notification.REMOVE_MANY))));
  }

  @Override
  protected Command trigger(TransactionalEditingDomain domain, Notification notification) {
    if (notificationFilter.filterNotification(notification)) {
      return null;
    }

    // Find out the AbstractStates that were changed by the notification.
    final Region region = (Region) notification.getNotifier();
    final boolean changeIsAddition = notification.getEventType() == Notification.ADD
        || notification.getEventType() == Notification.ADD_MANY;
    final Object newValueOfFeature = changeIsAddition ? notification.getNewValue() : notification.getOldValue();
    final List<AbstractState> abstractStatesInvolved = new ArrayList<>();
    if (newValueOfFeature instanceof Collection<?> values) {
      values.forEach(state -> abstractStatesInvolved.add((AbstractState) state));
    } else {
      abstractStatesInvolved.add((AbstractState) newValueOfFeature);
    }

    // Add a subsequent command to ensure the EReferences in the Region are up-to-date.
    return new RecordingCommand(domain, "Synchronize EReferences related to Region '%s'".formatted(region.getName())) {
      @Override
      protected void doExecute() {
        for (final AbstractState abstractState : abstractStatesInvolved) {
          updateEReferences(region, abstractState);
        }
      }
    };
  }

  private static void updateEReferences(final Region region, final AbstractState abstractState) {
    if (abstractState.eContainer() == region) {
      StateExt.initializeStateReferences(abstractState);
    } else {
      region.getInvolvedStates().remove(abstractState);
      if (region.eContainer() instanceof final AbstractState parent
          && (abstractState.eContainer() == null || abstractState.eContainer().eContainer() != parent)) {
        parent.getReferencedStates().remove(abstractState);
      }
      if (abstractState.eContainer() instanceof final Region newOwningRegion) {
        for (final StateTransition outgoingTransition : new ArrayList<>(abstractState.getOutgoing())) {
          if (outgoingTransition.eContainer() == region) {
            newOwningRegion.getOwnedTransitions().add(outgoingTransition);
          }
        }
      }
    }
  }
}
