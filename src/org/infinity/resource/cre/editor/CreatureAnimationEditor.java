// Near Infinity - An Infinity Engine Browser and Editor
// Copyright (C) 2001 Jon Olav Hauglid
// See LICENSE.txt for license information

package org.infinity.resource.cre.editor;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import org.infinity.NearInfinity;
import org.infinity.gui.Center;
import org.infinity.gui.ChildFrame;
import org.infinity.icon.Icons;
import org.infinity.resource.Profile;

/**
 * Window of the creature animation editor.
 *
 * <p>
 * This is currently a placeholder that only provides the window itself.
 * </p>
 */
public class CreatureAnimationEditor extends ChildFrame {
  public static final String TITLE = "Creature Animation Editor";

  public CreatureAnimationEditor() {
    super(TITLE);
    init();
  }

  private void init() {
    setIconImage(Icons.ICON_CRE_VIEWER_24.getIcon().getImage());

    final JLabel placeholder = new JLabel("Supported game detected: " + Profile.getGame().getTitle()
        + ". No editing features are available yet.", SwingConstants.CENTER);
    getContentPane().setLayout(new BorderLayout());
    getContentPane().add(placeholder, BorderLayout.CENTER);

    setPreferredSize(new Dimension(640, 480));
    pack();
    Center.center(this, NearInfinity.getInstance().getBounds());
    setVisible(true);
  }
}
