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
package org.polarsys.capella.test.diagram.tools.ju.msm;

import java.util.List;

import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.sirius.business.api.session.Session;
import org.polarsys.capella.common.ef.command.AbstractReadWriteCommand;
import org.polarsys.capella.common.ef.internal.command.WorkspaceCommandStackImpl;
import org.polarsys.capella.core.data.capellacommon.AbstractState;
import org.polarsys.capella.core.data.capellacommon.CapellacommonFactory;
import org.polarsys.capella.core.data.capellacommon.Region;
import org.polarsys.capella.core.data.capellacommon.State;
import org.polarsys.capella.core.data.capellacommon.StateTransition;
import org.polarsys.capella.test.diagram.tools.ju.model.EmptyProject;
import org.polarsys.capella.test.framework.context.SessionContext;
import org.polarsys.capella.test.framework.helpers.TestHelper;

import junit.framework.AssertionFailedError;

/**
 * Checks pre-commit state synchronization, including bulk changes and undo/redo. Model preparation and scenario changes
 * are undone by the inherited tearDown().
 */
public class MSMStateSynchronizationTest extends EmptyProject {

  private final CapellacommonFactory factory = CapellacommonFactory.eINSTANCE;

  private Session session;
  private WorkspaceCommandStackImpl commandStack;
  private Region rootRegion;
  private State leftState;
  private State rightState;
  private Region leftFirstRegion;
  private Region leftSecondRegion;
  private Region rightFirstRegion;
  private Region rightSecondRegion;
  private State state1;
  private State state2;
  private StateTransition transitionFrom1To2;
  private AbstractState firstInitialState;
  private AbstractState secondInitialState;

  @Override
  protected void setUp() throws Exception {
    super.setUp();
    session = getSession(getRequiredTestModel());
    commandStack = (WorkspaceCommandStackImpl) session.getTransactionalEditingDomain().getCommandStack();
    rootRegion = new SessionContext(session).getSemanticElement(SA__SYSTEM__SYSTEM_STATE_MACHINE__DEFAULT_REGION);
    createTestModel();
  }

  private void createTestModel() {
    leftState = factory.createState();
    rightState = factory.createState();
    leftFirstRegion = factory.createRegion();
    leftSecondRegion = factory.createRegion();
    rightFirstRegion = factory.createRegion();
    rightSecondRegion = factory.createRegion();
    state1 = factory.createState();
    state2 = factory.createState();
    transitionFrom1To2 = factory.createStateTransition();
    firstInitialState = factory.createInitialPseudoState();
    secondInitialState = factory.createInitialPseudoState();

    runInSession(() -> {
      rootRegion.getOwnedStates().addAll(List.of(leftState, rightState));

      leftState.getOwnedRegions().addAll(List.of(leftFirstRegion, leftSecondRegion));
      leftFirstRegion.getOwnedStates().addAll(List.of(firstInitialState, state1, state2));
      leftFirstRegion.getOwnedTransitions().add(transitionFrom1To2);
      transitionFrom1To2.setSource(state1);
      transitionFrom1To2.setTarget(state2);

      rightState.getOwnedRegions().addAll(List.of(rightFirstRegion, rightSecondRegion));
    });
    assertStateIsInRegion(state1, leftFirstRegion);
    assertStateIsInRegion(state2, leftFirstRegion);
  }

  @Override
  public void test() {
    // Each scenario continues from the model left by the preceding scenario's redo.
    doTestAddingSecondInitialStateToRegion();
    doTestMovingStateBetweenRegionsOfSameParent();
    doTestMovingStateBetweenRegionsOfDifferentParents();
    doTestSeveralMovesAtOnce();
    doTestSeveralRemovalsAtOnce();
    doTestParentDeletion();
  }

  private void doTestAddingSecondInitialStateToRegion() {
    performChangeAndUndoRedo(() -> leftSecondRegion.getOwnedStates().add(secondInitialState), () -> {
      assertFalse(leftState.getReferencedStates().contains(secondInitialState));
      assertFalse(leftSecondRegion.getInvolvedStates().contains(secondInitialState));
    }, () -> assertStateIsInRegion(secondInitialState, leftSecondRegion));
  }

  private void doTestMovingStateBetweenRegionsOfSameParent() {
    performChangeAndUndoRedo(() -> leftSecondRegion.getOwnedStates().add(state1), () -> {
      assertStateIsInRegion(state1, leftFirstRegion);
      assertSame(leftFirstRegion, transitionFrom1To2.eContainer());
    }, () -> {
      assertStateIsInRegion(state1, leftSecondRegion);
      assertFalse(leftFirstRegion.getInvolvedStates().contains(state1));
      assertSame(leftSecondRegion, transitionFrom1To2.eContainer());
    });
  }

  private void doTestMovingStateBetweenRegionsOfDifferentParents() {
    performChangeAndUndoRedo(() -> rightFirstRegion.getOwnedStates().add(state1), () -> {
      assertStateIsInRegion(state1, leftSecondRegion);
      assertFalse(rightState.getReferencedStates().contains(state1));
      assertSame(leftSecondRegion, transitionFrom1To2.eContainer());
    }, () -> {
      assertStateIsInRegion(state1, rightFirstRegion);
      assertFalse(leftState.getReferencedStates().contains(state1));
      assertFalse(leftSecondRegion.getInvolvedStates().contains(state1));
      assertSame(rightFirstRegion, transitionFrom1To2.eContainer());
    });
  }

  private void doTestSeveralMovesAtOnce() {
    performChangeAndUndoRedo(() -> {
      leftFirstRegion.getOwnedStates().add(state1);
      leftSecondRegion.getOwnedStates().add(state1);
      rightSecondRegion.getOwnedStates().addAll(List.of(state1, state2));
    }, () -> {
      assertStateIsInRegion(state1, rightFirstRegion);
      assertStateIsInRegion(state2, leftFirstRegion);
      assertSame(rightFirstRegion, transitionFrom1To2.eContainer());
    }, () -> {
      assertStateIsInRegion(state1, rightSecondRegion);
      assertStateIsInRegion(state2, rightSecondRegion);
      assertFalse(leftFirstRegion.getInvolvedStates().contains(state1));
      assertFalse(leftSecondRegion.getInvolvedStates().contains(state1));
      assertFalse(rightFirstRegion.getInvolvedStates().contains(state1));
      assertFalse(leftState.getReferencedStates().contains(state1));
      assertFalse(leftState.getReferencedStates().contains(state2));
      assertSame(rightSecondRegion, transitionFrom1To2.eContainer());
    });
  }

  private void doTestSeveralRemovalsAtOnce() {
    performChangeAndUndoRedo(() -> rightSecondRegion.getOwnedStates().removeAll(List.of(state1, state2)), () -> {
      assertStateIsInRegion(state1, rightSecondRegion);
      assertStateIsInRegion(state2, rightSecondRegion);
    }, () -> {
      assertFalse(state1.eContainer() instanceof Region);
      assertFalse(state2.eContainer() instanceof Region);
      assertFalse(rightSecondRegion.getInvolvedStates().contains(state1));
      assertFalse(rightSecondRegion.getInvolvedStates().contains(state2));
      assertFalse(rightState.getReferencedStates().contains(state1));
      assertFalse(rightState.getReferencedStates().contains(state2));
    });
  }

  private void doTestParentDeletion() {
    performChangeAndUndoRedo(() -> EcoreUtil.delete(leftState, true), () -> {
      assertSame(rootRegion, leftState.eContainer());
      assertStateIsInRegion(firstInitialState, leftFirstRegion);
      assertStateIsInRegion(secondInitialState, leftSecondRegion);
    }, () -> assertFalse(leftState.eContainer() instanceof Region));
  }

  private void runInSession(final Runnable modelChange) {
    TestHelper.getExecutionManager(session).execute(new AbstractReadWriteCommand() {
      @Override
      public void run() {
        modelChange.run();
      }
    });
  }

  private void performChangeAndUndoRedo(final Runnable semanticChange, final Runnable assertionsBeforeChange,
      final Runnable assertionsAfterChange) {
    assertionsBeforeChange.run();
    runInSession(semanticChange);
    assertionsAfterChange.run();

    try {
      assertTrue("Undo failed", commandStack.getOperationHistory()
          .undo(commandStack.getDefaultUndoContext(), new NullProgressMonitor(), null).isOK());
    } catch (final ExecutionException executionException) {
      final AssertionFailedError failure = new AssertionFailedError("Undo failed");
      failure.initCause(executionException);
      throw failure;
    }
    assertionsBeforeChange.run();

    try {
      assertTrue("Redo failed", commandStack.getOperationHistory()
          .redo(commandStack.getDefaultUndoContext(), new NullProgressMonitor(), null).isOK());
    } catch (final ExecutionException executionException) {
      final AssertionFailedError failure = new AssertionFailedError("Redo failed");
      failure.initCause(executionException);
      throw failure;
    }
    assertionsAfterChange.run();
  }

  private void assertStateIsInRegion(final AbstractState state, final Region region) {
    assertSame(region, state.eContainer());
    assertTrue(region.getInvolvedStates().contains(state));
    if (region.eContainer() instanceof AbstractState regionParent) {
      assertTrue(regionParent.getReferencedStates().contains(state));
    }
  }
}
