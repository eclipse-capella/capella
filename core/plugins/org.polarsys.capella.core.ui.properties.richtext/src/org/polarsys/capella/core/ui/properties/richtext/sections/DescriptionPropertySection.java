/*******************************************************************************
 * Copyright (c) 2019, 2026 THALES GLOBAL SERVICES.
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
package org.polarsys.capella.core.ui.properties.richtext.sections;

import java.util.Collections;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.viewpoint.DRepresentationDescriptor;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.IPartListener;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.views.properties.tabbed.TabbedPropertySheetPage;
import org.eclipse.ui.views.properties.tabbed.TabbedPropertySheetWidgetFactory;
import org.polarsys.capella.core.ui.properties.fields.AbstractSemanticField;
import org.polarsys.capella.core.ui.properties.richtext.RichtextManager;
import org.polarsys.capella.core.ui.properties.richtext.fields.CapellaElementDescriptionGroup;
import org.polarsys.capella.core.ui.properties.richtext.fields.FallbackDescriptionGroup;
import org.polarsys.capella.core.ui.properties.sections.AbstractSection;
import org.polarsys.kitalpha.richtext.common.util.MDERichTextHelper;
import org.polarsys.kitalpha.richtext.widget.editor.MDERichTextEditor;

public abstract class DescriptionPropertySection extends AbstractSection {

  protected CapellaElementDescriptionGroup descriptionGroup;

  /**
   * In case Richtext is disabled, we replace Richtext widget by this text group.
   */
  protected FallbackDescriptionGroup descriptionFallbackGroup;

  private Composite descriptionParent;

  private IWorkbenchPage workbenchPage;

  private boolean sectionVisible;

  private boolean disposed;

  private final IPartListener editorListener = new IPartListener() {
    @Override
    public void partClosed(IWorkbenchPart part) {
      if (part instanceof MDERichTextEditor) {
        scheduleDescriptionRefresh();
      }
    }

    @Override
    public void partOpened(IWorkbenchPart part) {
      // Nothing to do.
    }

    @Override
    public void partActivated(IWorkbenchPart part) {
      // Nothing to do.
    }

    @Override
    public void partDeactivated(IWorkbenchPart part) {
      // Nothing to do.
    }

    @Override
    public void partBroughtToTop(IWorkbenchPart part) {
      // Nothing to do.
    }
  };

  /**
   * @see org.eclipse.ui.views.properties.tabbed.ISection#createControls(org.eclipse.swt.widgets.Composite,
   *      org.eclipse.ui.views.properties.tabbed.TabbedPropertySheetPage)
   */
  @Override
  public void createContents(Composite parent, TabbedPropertySheetPage aTabbedPropertySheetPage) {
    super.createContents(parent, aTabbedPropertySheetPage);
    descriptionParent = parent;
    createDescriptionWidget(getWidgetFactory(), parent);
    if (descriptionGroup != null && !isDisplayedInWizard() && aTabbedPropertySheetPage != null
        && aTabbedPropertySheetPage.getSite() != null) {
      workbenchPage = aTabbedPropertySheetPage.getSite().getPage();
      if (workbenchPage != null) {
        workbenchPage.addPartListener(editorListener);
      }
    }
    if (parent.getParent().getLayoutData() instanceof GridData parentData) {
      parentData.widthHint = 200; // Required for extra space in Page of Sections
    }
  }

  private void scheduleDescriptionRefresh() {
      if (disposed || !sectionVisible || /* refreshPending || */ descriptionParent == null || descriptionParent.isDisposed()) {
      return;
    }
    // Wait until the closed editor has been removed from the workbench editor list.
    descriptionParent.getDisplay().asyncExec(() -> {
      if (!disposed && sectionVisible && !descriptionParent.isDisposed() && descriptionParent.isVisible()
          && descriptionGroup != null && workbenchPage != null
          && !workbenchPage.getWorkbenchWindow().getWorkbench().isClosing()) {
        refresh();
      }
    });
  }

  @Override
  protected int getColumnCount() {
    return 1;
  }

  @Override
  public boolean shouldUseExtraSpace() {
    return true;
  }
  
  @Override
  public int getMinimumHeight() {
    // Required for extra space in Page of Sections
    return 50;
  }
  
  /**
   * Create description widget.
   * 
   * @param widgetFactory
   * @param textGroup
   */
  protected void createDescriptionWidget(TabbedPropertySheetWidgetFactory widgetFactory, Composite parent) {
    if (RichtextManager.getInstance().isRichTextEnabled()) {
      descriptionGroup = new CapellaElementDescriptionGroup(parent, widgetFactory, this);
    } else {
      descriptionFallbackGroup = new FallbackDescriptionGroup(parent, "", widgetFactory, true); //$NON-NLS-1$
      descriptionFallbackGroup.setDisplayedInWizard(isDisplayedInWizard());
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void dispose() {
    disposed = true;
    if (workbenchPage != null) {
      workbenchPage.removePartListener(editorListener);
      workbenchPage = null;
    }
    super.dispose();
    if (null != descriptionGroup) {
      descriptionGroup.dispose();
      descriptionGroup = null;
    }
  }

  @Override
  protected EObject adaptElement(EObject object) {
    // We want to add description on descriptors, so we don't adapt it to its semantic element
    if (object instanceof DRepresentationDescriptor) {
      return object;
    }
    return super.adaptElement(object);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void handleParentBackground(Color color, Composite parent) {
    // Do nothing.
  }

  @Override
  public void aboutToBeHidden() {
    sectionVisible = false;
    if (descriptionGroup != null) {
      descriptionGroup.aboutToBeHidden();
    }
    super.aboutToBeHidden();
  }

  @Override
  public void aboutToBeShown() {
    sectionVisible = true;
    if (descriptionGroup != null) {
      descriptionGroup.aboutToBeShown();
    }
    super.aboutToBeShown();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void setEnabled(boolean enabled) {
    // Disable the editor when someone else is editing the same feature
    if (null != descriptionGroup) {
      if (!enabled) {
        descriptionGroup.setEnabled(enabled);
      }
    } else {
      super.setEnabled(enabled);
    }
  }

  @Override
  protected void setInitialEnabledState(boolean enabled) {
    if (null != descriptionGroup) {
      if (enabled) {
        // Due to a richtext bug, we must disable and re-enable to activate the richtext widget
        descriptionGroup.setEnabled(false);
        descriptionGroup.setEnabled(true);
      } else {
        descriptionGroup.setEnabled(enabled);
      }
    } else {
      super.setInitialEnabledState(enabled);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<AbstractSemanticField> getSemanticFields() {
    if (descriptionFallbackGroup != null) {
      return Collections.singletonList(descriptionFallbackGroup);
    }
    return Collections.emptyList();
  }

  @Override
  public void refresh() {
    if (shouldRefresh()) {
      super.refresh();
    }
  }

  public boolean shouldRefresh() {
    return descriptionGroup == null || descriptionGroup.shouldRefresh();
  }

  @Override
  public void performFinish() {
    if (descriptionGroup != null) {
      descriptionGroup.save();
    }
  }
  
  @Override
  public void loadData(EObject object) {
    super.loadData(object);
    if (descriptionGroup != null) {
      descriptionGroup.setBaseHrefPath(MDERichTextHelper.getProjectPath(object));
    }
  }
}
