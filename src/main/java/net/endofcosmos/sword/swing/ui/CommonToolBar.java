/*
 * Copyright (c) 2000, 2008, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 *
 */


package net.endofcosmos.sword.swing.ui;

import net.endofcosmos.sword.swing.action.ActionManager;
import net.endofcosmos.sword.swing.action.StateChangeAction;
import net.endofcosmos.sword.swing.ui.CommonUI;
import net.endofcosmos.sword.swing.ui.StatusBar;
import net.endofcosmos.sword.swing.ui.ToggleActionPropertyChangeListener;

import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.*;

// Referenced classes of package net.endofcosmos.sword.swing.ui:
//            ToggleActionPropertyChangeListener, StatusBar, CommonUI

public abstract class CommonToolBar extends JToolBar
{

    protected CommonToolBar(ActionManager manager)
    {
        this(manager, net.endofcosmos.sword.swing.ui.StatusBar.getInstance());
    }

    protected CommonToolBar(ActionManager manager, net.endofcosmos.sword.swing.ui.StatusBar status)
    {
        this.manager = manager;
        statusBar = status;
        buttonSize = new Dimension(net.endofcosmos.sword.swing.ui.CommonUI.getButtconPrefSize());
        buttonInsets = new Insets(0, 0, 0, 0);
        addComponents();
    }

    protected abstract void addComponents();

    protected void addButton(Action action)
    {
        JButton button = add(action);
        configureButton(button, action);
    }

    protected void addToggleButton(StateChangeAction a)
    {
        addToggleButton(a, null);
    }

    protected void addToggleButton(StateChangeAction a, ButtonGroup group)
    {
        JToggleButton button = new JToggleButton(a);
        button.addItemListener(a);
        button.setSelected(a.isSelected());
        if(group != null)
            group.add(button);
        add(button);
        configureToggleButton(button, a);
    }

    protected void configureToggleButton(JToggleButton button, Action action)
    {
        configureButton(button, action);
        action.addPropertyChangeListener(new ToggleActionPropertyChangeListener(button));
    }

    protected void configureButton(AbstractButton button, Action action)
    {
        button.setToolTipText((String)action.getValue("Name"));
        button.setText("");
        button.addMouseListener(statusBar);
    }

    protected ActionManager manager;
    private Dimension buttonSize;
    private Insets buttonInsets;
    private net.endofcosmos.sword.swing.ui.StatusBar statusBar;
}
